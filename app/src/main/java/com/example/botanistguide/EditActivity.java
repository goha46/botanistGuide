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

public class EditActivity extends AppCompatActivity {
    private int id;
    private ImageView imageView;
    private String currentPhotoPath = null;

    // Launcher для выбора фото из галереи
    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        try {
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
                    setPic();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        imageView = findViewById(R.id.imageEdit);
        id = getIntent().getIntExtra("id", 0);

        // Добавляем кнопку для смены фото
        imageView.setOnClickListener(v -> showImageSourceDialog());

        setPreviousData();
    }

    private void showImageSourceDialog() {
        String[] options = {"Выбрать из галереи", "Сделать фото"};

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Изменить фото")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        openGallery();
                    } else {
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
            int targetW = imageView.getWidth();
            int targetH = imageView.getHeight();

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
            imageView.setImageBitmap(bitmap);
        }
    }

    public void onClickEdit(View v) {
        try {
            EditText name = findViewById(R.id.nameEdit);
            String nameText = name.getText().toString().trim();

            if (nameText.isEmpty()) {
                Toast.makeText(this, "Введите название растения", Toast.LENGTH_SHORT).show();
                return;
            }

            Plant plant = MainActivity.plantArrayList.get(id);
            plant.setName(nameText);

            EditText wateringDays = findViewById(R.id.wateringDaysEdit);
            String wateringDaysText = wateringDays.getText().toString().trim();

            if (!wateringDaysText.isEmpty()) {
                try {
                    plant.setWateringDays(Integer.parseInt(wateringDaysText));
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Количество дней должно быть числом", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            EditText plantingData = findViewById(R.id.editTextDate);
            plant.setPlantingDate(plantingData.getText().toString().trim());

            EditText description = findViewById(R.id.editDescription);
            plant.setDescription(description.getText().toString().trim());

            // Обновляем фото если было выбрано новое
            if (currentPhotoPath != null) {
                plant.setImagePath(currentPhotoPath);
            }

            savePlants();

            Toast.makeText(this, "Изменения сохранены", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(EditActivity.this, DescriptionActivity.class);
            intent.putExtra("id", id);
            startActivity(intent);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка при сохранении", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        savePlants();
    }

    private void savePlants() {
        Gson gson = new Gson();
        String json = gson.toJson(MainActivity.plantArrayList);
        SharedPreferences prefs = getSharedPreferences("my_prefs", MODE_PRIVATE);
        prefs.edit().putString("plants_list", json).apply();
    }

    private void setPreviousData() {
        try {
            Plant plant = MainActivity.plantArrayList.get(id);

            EditText name = findViewById(R.id.nameEdit);
            name.setText(plant.getName());

            EditText wateringDays = findViewById(R.id.wateringDaysEdit);
            wateringDays.setText(String.valueOf(plant.getWateringDays()));

            EditText plantingData = findViewById(R.id.editTextDate);
            if (plant.getPlantingDate() != null) {
                plantingData.setText(plant.getPlantingDate());
            }

            EditText description = findViewById(R.id.editDescription);
            if (plant.getDescription() != null) {
                description.setText(plant.getDescription());
            }

            // Загружаем текущее фото
            if (plant.getImagePath() != null && !plant.getImagePath().isEmpty()) {
                File imgFile = new File(plant.getImagePath());
                if (imgFile.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                    imageView.setImageBitmap(bitmap);
                }
            } else if (plant.getPictureId() != null) {
                imageView.setImageResource(plant.getPictureId());
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка при загрузке данных", Toast.LENGTH_SHORT).show();
        }
    }
}