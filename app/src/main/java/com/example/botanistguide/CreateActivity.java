package com.example.botanistguide;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CreateActivity extends AppCompatActivity {

    private ImageView plantImageView;
    private String currentPhotoPath = null;

    // Launcher для выбора фото из галереи
    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        try {
                            // Сохраняем выбранное изображение в внутреннее хранилище
                            saveImageToInternalStorage(imageUri);
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Ошибка при сохранении фото", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

    // Launcher для фото с камеры
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    // Фото уже сохранено по пути currentPhotoPath
                    setPic();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create);

        plantImageView = findViewById(R.id.create_plant_image);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void onSelectImageClick(View v) {
        // Диалог выбора источника фото
        String[] options = {"Выбрать из галереи", "Сделать фото"};

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Выберите фото")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // Выбрать из галереи
                        openGallery();
                    } else {
                        // Сделать фото
                        openCamera();
                    }
                })
                .show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Toast.makeText(this, "Ошибка при создании файла", Toast.LENGTH_SHORT).show();
            }

            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        "com.example.botanistguide.fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                cameraLauncher.launch(takePictureIntent);
            }
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(null);
        File image = File.createTempFile(
                imageFileName,
                ".jpg",
                storageDir
        );
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void saveImageToInternalStorage(Uri imageUri) throws IOException {
        Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);

        // Сохраняем в внутреннее хранилище
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "PLANT_" + timeStamp + ".jpg";

        File storageDir = getExternalFilesDir(null);
        File imageFile = new File(storageDir, imageFileName);

        FileOutputStream fos = new FileOutputStream(imageFile);
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
        fos.close();

        currentPhotoPath = imageFile.getAbsolutePath();
        setPic();
    }

    private void setPic() {
        if (currentPhotoPath != null) {
            // Получаем размеры ImageView
            int targetW = plantImageView.getWidth();
            int targetH = plantImageView.getHeight();

            if (targetW == 0 || targetH == 0) {
                targetW = 400;
                targetH = 400;
            }

            BitmapFactory.Options bmOptions = new BitmapFactory.Options();
            bmOptions.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(currentPhotoPath, bmOptions);

            int photoW = bmOptions.outWidth;
            int photoH = bmOptions.outHeight;

            int scaleFactor = Math.min(photoW / targetW, photoH / targetH);

            bmOptions.inJustDecodeBounds = false;
            bmOptions.inSampleSize = scaleFactor;
            bmOptions.inPurgeable = true;

            Bitmap bitmap = BitmapFactory.decodeFile(currentPhotoPath, bmOptions);
            plantImageView.setImageBitmap(bitmap);
        }
    }

    public void onClickCreate(View v) {
        EditText nameEdit = findViewById(R.id.create_name_editText);
        String name = nameEdit.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Введите название растения", Toast.LENGTH_SHORT).show();
            return;
        }

        EditText dateEdit = findViewById(R.id.create_data_editText);
        String date = dateEdit.getText().toString().trim();

        EditText wateringDaysEdit = findViewById(R.id.create_wateringDays_editText);
        String wateringDaysStr = wateringDaysEdit.getText().toString().trim();

        if (wateringDaysStr.isEmpty()) {
            Toast.makeText(this, "Введите количество дней между поливами", Toast.LENGTH_SHORT).show();
            return;
        }

        int wateringDays = Integer.parseInt(wateringDaysStr);

        EditText descriptionEdit = findViewById(R.id.create_description_editText);
        String description = descriptionEdit.getText().toString().trim();

        // Создаем растение с путем к фото вместо resource ID
        Plant createPlant = new Plant(name, date, wateringDays, description, currentPhotoPath);

        MainActivity.plantArrayList.add(createPlant);

        Intent intent = new Intent(CreateActivity.this, MainActivity.class);
        startActivity(intent);
    }

    public void onClickCancel(View v) {
        Intent intent = new Intent(CreateActivity.this, MainActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onStop() {
        super.onStop();
        Gson gson = new Gson();
        String json = gson.toJson(MainActivity.plantArrayList);
        SharedPreferences prefs = getSharedPreferences("my_prefs", MODE_PRIVATE);
        prefs.edit().putString("plants_list", json).apply();
    }
}