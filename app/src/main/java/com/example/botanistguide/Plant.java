package com.example.botanistguide;

import android.os.Parcel;
import android.os.Parcelable;

public class Plant implements Parcelable {
    private String name;
    private String plantingDate;
    private int wateringDays;
    private String description;
    private String imagePath; // теперь храним путь к файлу
    private Integer pictureId; // оставляем для обратной совместимости

    // Новый конструктор с путем к файлу
    public Plant(String name, String plantingDate, int wateringDays, String description, String imagePath) {
        this.name = name;
        this.plantingDate = plantingDate;
        this.wateringDays = wateringDays;
        this.description = description;
        this.imagePath = imagePath;
        this.pictureId = null;
    }

    // Старый конструктор для ресурсов (оставляем)
    public Plant(String name, String plantingDate, int wateringDays, String description, int pictureId) {
        this.name = name;
        this.plantingDate = plantingDate;
        this.wateringDays = wateringDays;
        this.description = description;
        this.pictureId = pictureId;
        this.imagePath = null;
    }

    public Plant(String name, int wateringDays, String description, int pictureId) {
        this.name = name;
        this.wateringDays = wateringDays;
        this.description = description;
        this.pictureId = pictureId;
        this.imagePath = null;
    }

    // Геттеры и сеттеры
    public void setName(String name) {
        this.name = name;
    }

    public void setWateringDays(int wateringDays) {
        this.wateringDays = wateringDays;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPlantingDate(String plantingDate) {
        this.plantingDate = plantingDate;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getName() {
        return name;
    }

    public String getPlantingDate() {
        return plantingDate;
    }

    public int getWateringDays() {
        return wateringDays;
    }

    public String getDescription() {
        return description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public Integer getPictureId() {
        return pictureId;
    }

    // Parcelable implementation
    protected Plant(Parcel in) {
        name = in.readString();
        plantingDate = in.readString();
        description = in.readString();
        wateringDays = in.readInt();
        imagePath = in.readString();
        pictureId = in.readInt();
        if (pictureId == 0) { // Проверка на null
            pictureId = null;
        }
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(name);
        dest.writeString(plantingDate);
        dest.writeString(description);
        dest.writeInt(wateringDays);
        dest.writeString(imagePath);
        dest.writeInt(pictureId != null ? pictureId : 0);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Plant> CREATOR = new Creator<Plant>() {
        @Override
        public Plant createFromParcel(Parcel in) {
            return new Plant(in);
        }

        @Override
        public Plant[] newArray(int size) {
            return new Plant[size];
        }
    };
}