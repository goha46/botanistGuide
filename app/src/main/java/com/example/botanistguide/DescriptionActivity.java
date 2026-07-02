package com.example.botanistguide;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;

import java.io.File;

public class DescriptionActivity extends AppCompatActivity {
    private int id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_description);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        id = getIntent().getIntExtra("id", 0);
        setDescription();
    }

    private void setDescription() {
        try {
            if (id < 0 || id >= MainActivity.plantArrayList.size()) {
                Toast.makeText(this, "Ошибка: растение не найдено", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            Plant plant = MainActivity.plantArrayList.get(id);

            TextView name = findViewById(R.id.textView_plant_name_desciption);
            name.setText(plant.getName());

            TextView description = findViewById(R.id.textView_plant_description_desciption);
            description.setText("Описание: " + plant.getDescription());

            TextView wateringDays = findViewById(R.id.textView_plant_wateringDays_desciption);
            wateringDays.setText("Дни между поливами: " + plant.getWateringDays());

            ImageView image = findViewById(R.id.plant_image_description);

            // Загружаем изображение
            if (plant.getImagePath() != null && !plant.getImagePath().isEmpty()) {
                File imgFile = new File(plant.getImagePath());
                if (imgFile.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                    image.setImageBitmap(bitmap);
                } else {
                    image.setImageResource(R.drawable.ic_launcher_background);
                }
            } else if (plant.getPictureId() != null) {
                image.setImageResource(plant.getPictureId());
            } else {
                image.setImageResource(R.drawable.ic_launcher_background);
            }

            TextView plantingDays = findViewById(R.id.textView_plant_date_desciption);
            if (plant.getPlantingDate() != null && !plant.getPlantingDate().isEmpty()) {
                plantingDays.setText("Дата посадки: " + plant.getPlantingDate());
            } else {
                plantingDays.setText("Дата посадки: не назначена");
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка при загрузке данных", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    public void onClickBackButton(View v) {
        finish();
    }

    public void onClickEditButton(View v) {
        Intent intent = new Intent(DescriptionActivity.this, EditActivity.class);
        intent.putExtra("id", id);
        startActivity(intent);
    }

    public void onClickDeleteButton(View v) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Удаление растения")
                .setMessage("Вы уверены, что хотите удалить \"" +
                        MainActivity.plantArrayList.get(id).getName() + "\"?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    // Удаляем растение
                    MainActivity.plantArrayList.remove(id);
                    savePlants();
                    Toast.makeText(this, "Растение удалено", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void savePlants() {
        Gson gson = new Gson();
        String json = gson.toJson(MainActivity.plantArrayList);
        SharedPreferences prefs = getSharedPreferences("my_prefs", MODE_PRIVATE);
        prefs.edit().putString("plants_list", json).apply();
    }
}