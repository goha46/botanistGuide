package com.example.botanistguide;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    public static ArrayList<Plant> plantArrayList = new ArrayList<>();
    private PlantRecyclerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (plantArrayList.isEmpty()) {
            addSavedPlants();
        }

        if (plantArrayList.isEmpty()) {
            setData();
        }

        recyclerViewSet();
    }

    @Override
    protected void onStop() {
        super.onStop();
        savePlants();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Обновляем список при возвращении на главный экран
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void recyclerViewSet() {
        RecyclerView recyclerView = findViewById(R.id.recyclerViewPlant);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PlantRecyclerAdapter(this, plantArrayList);
        recyclerView.setAdapter(adapter);

        // Обычный клик - просмотр
        adapter.setOnItemClickListener((plant, position) -> {
            Intent intent = new Intent(MainActivity.this, DescriptionActivity.class);
            intent.putExtra("id", position);
            startActivity(intent);
        });

        // Долгий клик - контекстное меню (редактирование/удаление)
        adapter.setOnItemLongClickListener((plant, position) -> {
            showContextMenu(plant, position);
        });
    }

    private void showContextMenu(Plant plant, int position) {
        String[] options = {"Редактировать", "Удалить"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Выберите действие")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // Редактировать
                        Intent intent = new Intent(MainActivity.this, EditActivity.class);
                        intent.putExtra("id", position);
                        startActivity(intent);
                    } else {
                        // Удалить
                        showDeleteConfirmationDialog(plant, position);
                    }
                })
                .show();
    }

    private void showDeleteConfirmationDialog(Plant plant, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Удаление растения")
                .setMessage("Вы уверены, что хотите удалить \"" + plant.getName() + "\"?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    // Удаляем растение
                    plantArrayList.remove(position);
                    adapter.notifyItemRemoved(position);
                    savePlants();

                    // Показываем уведомление
                    androidx.appcompat.app.AlertDialog.Builder successBuilder =
                            new androidx.appcompat.app.AlertDialog.Builder(this);
                    successBuilder.setTitle("Успешно")
                            .setMessage("Растение удалено")
                            .setPositiveButton("ОК", null)
                            .show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void savePlants() {
        Gson gson = new Gson();
        String json = gson.toJson(plantArrayList);
        SharedPreferences prefs = getSharedPreferences("my_prefs", MODE_PRIVATE);
        prefs.edit().putString("plants_list", json).apply();
    }

    public void createButtonOnClick(View v) {
        Intent intent = new Intent(MainActivity.this, CreateActivity.class);
        startActivity(intent);
    }

    private void addSavedPlants() {
        SharedPreferences prefs = getSharedPreferences("my_prefs", MODE_PRIVATE);
        Gson gson = new Gson();
        String json = prefs.getString("plants_list", "");
        Type type = new TypeToken<List<Plant>>() {}.getType();
        List<Plant> savedPlants = gson.fromJson(json, type);
        if (savedPlants != null && !savedPlants.isEmpty()) {
            plantArrayList.addAll(savedPlants);
        }
    }

    private void setData() {
        plantArrayList.add(new Plant("Шиповник", null, 6,
                "Предпочитает полное солнце (6–8 часов в день), но может расти в полутени. Лучше всего подходит рыхлая, дренированная, слабокислая или нейтральная почва (pH 5,5–7,0).\n" +
                        "\n" +
                        "Не переносит заболачивания – корни могут загнить. Перелив опаснее недолива! Проверяйте почву – если верхний слой (3–5 см) сухой, можно поливать.\n" +
                        "\n" +
                        "После полива мульчируйте (опилки, компост) для сохранения влаги. Весна (апрель): Азотные удобрения (мочевина, перегной) для роста зелени.\n" +
                        "\n" +
                        "Лето (июнь): Фосфорно-калийные (зола, суперфосфат) для цветения.\n" +
                        "\n" +
                        "Осень (сентябрь): Калий (калимагнезия) для подготовки к зиме.", R.drawable.images));

        plantArrayList.add(new Plant("Малина", null, 8,
                "Семейство: Розовые (Rosaceae)\n" +
                        "Тип: Листопадный полукустарник\n" +
                        "Высота: 1,5–2,5 м\n" +
                        "Побеги: Двухлетние (первый год – зелёные, второй – одревесневшие, плодоносящие)\n" +
                        "Листья: Овальные, зубчатые, зелёные сверху, белесые снизу\n" +
                        "Цветки: Белые, собраны в кисти\n" +
                        "Плоды: Сборные костянки (красные, жёлтые или чёрные в зависимости от сорта)\n" +
                        "Период плодоношения: Обычная малина – июнь-июль", R.drawable.rasberry));

        plantArrayList.add(new Plant("Кактус", null, 20,
                "Кактусы — это суккулентные растения, приспособленные к жизни в засушливых условиях. Их стебли покрыты толстой кожицей, уменьшающей испарение воды, а вместо листьев у большинства видов есть колючки, которые защищают от животных и помогают собирать влагу из воздуха.\n\n" +
                        "Советы по уходу: Кактусы нуждаются в ярком солнечном свете — идеально подойдут южные или западные окна. Полив должен быть умеренным: летом — раз в 1–2 недели, зимой — раз в 3–4 недели.", R.drawable.cactus));

        plantArrayList.add(new Plant("Орхидея", null, 11,
                "Орхидеи — одни из самых изысканных и разнообразных комнатных растений, известных своими необычными цветами и изящными формами. Большинство домашних орхидей относятся к роду Фаленопсис.\n\n" +
                        "Советы по уходу: Орхидеи предпочитают яркий, но рассеянный свет — прямые солнечные лучи могут вызвать ожоги листьев. Идеальная температура — от +18°C до +25°C днём.", R.drawable.orchid));

        plantArrayList.add(new Plant("Мак", null, 8,
                "Мак — однолетнее или многолетнее травянистое растение, известное своими крупными, шелковистыми цветами с нежными, смятыми лепестками.\n\n" +
                        "Советы по уходу: Мак предпочитает открытые солнечные участки с хорошо дренированной почвой, нейтральной или слабощелочной реакции. Полив требуется умеренный, только в засушливые периоды.", R.drawable.poppy));

        plantArrayList.add(new Plant("Чай", null, 15,
                "Чайное растение (Camellia sinensis) — вечнозеленый кустарник или небольшое дерево, выращиваемое ради молодых листьев и почек, из которых производят чай.\n\n" +
                        "Советы по уходу: Чайное растение предпочитает теплый и влажный климат с рассеянным солнечным светом. Почва должна быть кислой (pH 5,5–6,5), рыхлой и хорошо дренированной.", R.drawable.tea));
    }

    public static void addInPlantList(Plant plant) {
        plantArrayList.add(plant);
    }
}