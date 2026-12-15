package com.example.choreoforge.movement;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.choreoforge.R;
import com.example.choreoforge.database.movement.MovementTemplate;

import java.util.List;

public class MovementTemplateAdapter extends RecyclerView.Adapter<MovementTemplateAdapter.MovementViewHolder> {

    public interface OnMovementClickListener {
        void onMovementClick(MovementTemplate template);
    }

    private final List<MovementTemplate> templates;
    private final OnMovementClickListener listener;

    public MovementTemplateAdapter(List<MovementTemplate> templates, OnMovementClickListener listener) {
        this.templates = templates;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MovementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movement_template, parent, false);

        return new MovementViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovementViewHolder holder, int position) {
        MovementTemplate template = templates.get(position);

        holder.name.setText(template.getName());
        holder.category.setText(template.getCategory());

        String description = template.getDescription();

        holder.description.setText(description == null || description.trim().isEmpty() ? "No description available." : description);

        holder.itemView.setOnClickListener(view -> listener.onMovementClick(template));
    }

    @Override
    public int getItemCount() {
        return templates.size();
    }

    static class MovementViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView category;
        TextView description;

        MovementViewHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.movementName);
            category = itemView.findViewById(R.id.movementCategory);
            description = itemView.findViewById(R.id.movementDescription);
        }
    }
}