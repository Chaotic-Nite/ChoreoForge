package com.example.choreoforge.movement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import android.content.Context;
import android.view.ContextThemeWrapper;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.choreoforge.R;
import com.example.choreoforge.database.movement.MovementTemplate;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public class MovementTemplateAdapterTest {

    private Context getThemedContext() {
        Context context = ApplicationProvider.getApplicationContext();
        return new ContextThemeWrapper(context, R.style.Theme_ChoreoForge);
    }

    @Test
    public void adapterDisplaysMovementInformation() {
        Context context = getThemedContext();

        MovementTemplate template = createTemplate("Cut 1", "A descending cut.", "Attack");

        MovementTemplateAdapter adapter = new MovementTemplateAdapter(Collections.singletonList(template), movement -> { });
        FrameLayout parent = new FrameLayout(context);

        MovementTemplateAdapter.MovementViewHolder holder = adapter.onCreateViewHolder(parent, 0);

        adapter.onBindViewHolder(holder, 0);

        TextView name = holder.itemView.findViewById(R.id.movementName);
        TextView category = holder.itemView.findViewById(R.id.movementCategory);
        TextView description = holder.itemView.findViewById(R.id.movementDescription);

        assertEquals("Cut 1", name.getText().toString());
        assertEquals("Attack", category.getText().toString());
        assertEquals("A descending cut.", description.getText().toString());
    }

    @Test
    public void adapterDisplaysFallbackForEmptyDescription() {
        Context context = getThemedContext();

        MovementTemplate template = createTemplate("Duck", "   ", "Footwork");
        MovementTemplateAdapter adapter = new MovementTemplateAdapter(Collections.singletonList(template), movement -> { });
        FrameLayout parent = new FrameLayout(context);

        MovementTemplateAdapter.MovementViewHolder holder = adapter.onCreateViewHolder(parent, 0);

        adapter.onBindViewHolder(holder, 0);

        TextView description = holder.itemView.findViewById(R.id.movementDescription);

        assertEquals("No description available.", description.getText().toString());
    }

    @Test
    public void clickingMovementInvokesListener() {
        Context context = getThemedContext();

        MovementTemplate template = createTemplate("Parry 1", "A defensive movement.", "Defense");

        AtomicReference<MovementTemplate> clickedTemplate = new AtomicReference<>();

        MovementTemplateAdapter adapter = new MovementTemplateAdapter(Collections.singletonList(template), clickedTemplate::set);

        FrameLayout parent = new FrameLayout(context);

        MovementTemplateAdapter.MovementViewHolder holder = adapter.onCreateViewHolder(parent, 0);

        adapter.onBindViewHolder(holder, 0);

        holder.itemView.performClick();

        assertSame(template, clickedTemplate.get());
    }

    @Test
    public void itemCountMatchesTemplateList() {
        MovementTemplate first = createTemplate("Cut 1", "Description", "Attack");

        MovementTemplate second = createTemplate("Parry 1", "Description", "Defense");

        MovementTemplateAdapter adapter = new MovementTemplateAdapter(Arrays.asList(first, second), movement -> { });

        assertEquals(2, adapter.getItemCount());
    }

    private MovementTemplate createTemplate(
            String name, String description, String category) {

        return new MovementTemplate(name, description, category,false, false, null, false);
    }
}