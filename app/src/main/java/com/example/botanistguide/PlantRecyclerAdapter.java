package com.example.botanistguide;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

public class PlantRecyclerAdapter extends RecyclerView.Adapter<PlantRecyclerAdapter.ViewHolder> {
    private final LayoutInflater inflater;
    private final List<Plant> plantList;
    private OnItemClickListener clickListener;
    private OnItemLongClickListener longClickListener;

    public interface OnItemClickListener {
        void onItemClick(Plant plant, int position);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Plant plant, int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }

    public PlantRecyclerAdapter(Context context, List<Plant> plantList) {
        this.inflater = LayoutInflater.from(context);
        this.plantList = plantList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.plant_resycle_view_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Plant plant = plantList.get(position);
        holder.nameText.setText(plant.getName());

        if (plant.getPlantingDate() != null && !plant.getPlantingDate().isEmpty()) {
            holder.dateText.setText("Дата посадки: " + plant.getPlantingDate());
        } else {
            holder.dateText.setText("Дата посадки: не назначена");
        }

        // Загружаем изображение
        if (plant.getImagePath() != null) {
            File imgFile = new File(plant.getImagePath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                holder.image.setImageBitmap(bitmap);
            } else {
                holder.image.setImageResource(R.drawable.ic_launcher_background);
            }
        } else if (plant.getPictureId() != null) {
            holder.image.setImageResource(plant.getPictureId());
        } else {
            holder.image.setImageResource(R.drawable.ic_launcher_background);
        }
    }

    @Override
    public int getItemCount() {
        return plantList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView nameText;
        final TextView dateText;

        ViewHolder(View view) {
            super(view);
            image = view.findViewById(R.id.imageView);
            nameText = view.findViewById(R.id.nameText);
            dateText = view.findViewById(R.id.plantingDate);

            // Обычный клик - просмотр
            view.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && clickListener != null) {
                    clickListener.onItemClick(plantList.get(position), position);
                }
            });

            // Долгий клик - контекстное меню
            view.setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && longClickListener != null) {
                    longClickListener.onItemLongClick(plantList.get(position), position);
                    return true;
                }
                return false;
            });
        }
    }
}