package com.example.choreoforge.scene;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.choreoforge.R;
import com.example.choreoforge.database.Scene;

import java.util.ArrayList;
import java.util.List;

public class SceneAdapter extends RecyclerView.Adapter<SceneAdapter.SceneViewHolder> {

    public interface OnSceneClickListener {
        void onSceneClick(Scene scene);
    }

    public interface OnSceneDeleteListener {
        void onSceneDelete(Scene scene);
    }

    private List<Scene> scenes = new ArrayList<>();
    private final OnSceneClickListener listener;
    private OnSceneDeleteListener deleteListener;

    public SceneAdapter(OnSceneClickListener listener) {
        this.listener = listener;
    }

    public void setOnSceneDeleteListener(OnSceneDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void setScenes(List<Scene> scenes) {
        this.scenes = new ArrayList<>(scenes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SceneViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_scene, parent, false);

        return new SceneViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SceneViewHolder holder, int position) {
        Scene scene = scenes.get(position);

        holder.name.setText(scene.getName());
        String description = scene.getDescription();
        holder.fighterCount.setText("Fighters / Actors: " + scene.getNumberOfFighters());
        holder.weaponClassification.setText("Weapons: " + scene.getWeaponClassification());

        holder.itemView.setOnClickListener(view -> listener.onSceneClick(scene));

        if (description == null || description.trim().isEmpty()) {
            holder.description.setVisibility(View.GONE);
        } else {
            holder.description.setVisibility(View.VISIBLE);
            holder.description.setText(description);
        }

        holder.deleteButton.setOnClickListener(view -> {
            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Delete Scene")
                    .setMessage("Are you sure you want to delete \"" +  scene.getName() +
                                    "\"?\n\nThis will also delete its combatants " +
                                    "and all choreography associated with it."
                    )
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (deleteListener != null) {
                            deleteListener.onSceneDelete(scene);
                        }
                    })
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return scenes.size();
    }

    static class SceneViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView description;
        TextView fighterCount;
        TextView weaponClassification;
        ImageButton deleteButton;

        public SceneViewHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.sceneName);
            description = itemView.findViewById(R.id.sceneDescription);
            fighterCount = itemView.findViewById(R.id.sceneFighterCount);
            weaponClassification = itemView.findViewById(
                    R.id.sceneWeaponClassification);
            deleteButton = itemView.findViewById(R.id.btnDeleteScene);
        }
    }
}