package com.example.choreoforge.export;

import android.content.ContentResolver;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;

import com.example.choreoforge.database.ChoreoAction;
import com.example.choreoforge.database.Combatant;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class ScenePdfExporter {

    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;

    private static final float MARGIN = 36;
    private static final float BOTTOM_LIMIT = PAGE_HEIGHT - 42;

    private static final int LAVENDER = android.graphics.Color.rgb(234, 227, 242);
    private static final int BORDER = android.graphics.Color.rgb(213, 204, 223);
    private static final int BLACK = android.graphics.Color.BLACK;
    private static final int WHITE = android.graphics.Color.WHITE;

    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint boldPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cellPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private PdfDocument document;
    private PdfDocument.Page page;
    private Canvas canvas;

    private float currentY;
    private int pageNumber;

    public ScenePdfExporter() {
        textPaint.setColor(BLACK);
        textPaint.setTextSize(9);
        textPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        textPaint.setTextAlign(Paint.Align.CENTER);

        boldPaint.setColor(BLACK);
        boldPaint.setTextSize(10);
        boldPaint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        boldPaint.setTextAlign(Paint.Align.CENTER);

        cellPaint.setStyle(Paint.Style.FILL);
        borderPaint.setColor(BORDER);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(0.8f);
    }

    public void export(ContentResolver resolver, SceneExportData data, Uri destination) throws Exception {

        if (data == null) {
            throw new IllegalArgumentException("Scene export data is missing.");
        }

        if (destination == null) {
            throw new IllegalArgumentException("PDF destination is missing.");
        }

        try (OutputStream output = resolver.openOutputStream(destination, "w")) {
            if (output == null) {
                throw new IllegalStateException("Unable to open the selected PDF destination.");
            }

            exportToStream(data, output);
        }
    }

    void exportToStream(SceneExportData data, OutputStream output) throws Exception {
        if (data == null) {
            throw new IllegalArgumentException("Scene export data is missing.");
        }

        if (output == null) {
            throw new IllegalArgumentException("PDF output stream is missing.");
        }

        PdfDocument pdfDocument = new PdfDocument();

        try {
            document = pdfDocument;
            page = null;
            canvas = null;
            currentY = MARGIN;
            pageNumber = 0;

            drawSceneInformation(data);
            drawChoreography(data);

            finishPage();
            pdfDocument.writeTo(output);

            output.flush();

        } finally {

            if (page != null) {
                finishPage();
            }

            pdfDocument.close();

            document = null;
            page = null;
            canvas = null;
        }
    }

    private void startPage() {
        pageNumber++;

        PdfDocument.PageInfo pageInfo =
                new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create();

        page = document.startPage(pageInfo);
        canvas = page.getCanvas();

        canvas.drawColor(WHITE);

        currentY = MARGIN;
    }

    private void finishPage() {
        if (page != null) {
            document.finishPage(page);
            page = null;
            canvas = null;
        }
    }

    private void ensureSpace(float requiredHeight) {
        if (currentY + requiredHeight > BOTTOM_LIMIT) {
            finishPage();
            startPage();
        }
    }

    private void drawSceneInformation(SceneExportData data) {
        startPage();

        drawTitle(data.getScene().getName());

        drawWrappedText(data.getScene().getDescription(), PAGE_WIDTH - (MARGIN * 2), 11);

        currentY += 12;

        drawSectionHeader("SCENE INFORMATION");

        float tableWidth = PAGE_WIDTH - (MARGIN * 2);
        float labelWidth = tableWidth * 0.45f;
        float valueWidth = tableWidth - labelWidth;

        drawInformationRow(
                "Number of Combatants",
                String.valueOf(data.getScene().getNumberOfFighters()),
                labelWidth,
                valueWidth
        );

        drawInformationRow(
                "Weapon Classification",
                data.getScene().getWeaponClassification(),
                labelWidth,
                valueWidth
        );

        currentY += 14;

        drawSectionHeader("COMBATANTS");

        List<String> headers = new ArrayList<>();
        headers.add("Letter");
        headers.add("Name");
        headers.add("Weapon Classification");

        float[] widths = {
                tableWidth * 0.18f,
                tableWidth * 0.37f,
                tableWidth * 0.45f
        };

        drawTableRow(headers, widths, true, null, null, null);

        for (Combatant combatant : data.getCombatants()) {
            List<String> values = new ArrayList<>();

            values.add(combatant.getLetter());
            values.add(combatant.getName());
            values.add(combatant.getWeaponClassification());

            drawTableRow(values, widths, false, headers, null, null);
        }
        currentY += 14;

        drawSectionHeader("SEQUENCES");

        for (SceneExportData.SequenceData sequenceData : data.getSequences()) {
            ensureSpace(38);
            drawWrappedText(sequenceData.getSequence().getName(), tableWidth, 11);
            String description = sequenceData.getSequence().getDescription();

            if (description != null && !description.trim().isEmpty()) {
                drawWrappedText(description, tableWidth, 9);
            }

            currentY += 8;
        }

        finishPage();
    }

    private void drawTitle(String title) {
        float height = 38;
        ensureSpace(height);

        drawFilledCell(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + height, LAVENDER);
        drawCenteredText(title, PAGE_WIDTH / 2f, currentY + 24, boldPaint);

        currentY += height + 14;
    }

    private void drawSectionHeader(String title) {
        float height = 25;
        ensureSpace(height);

        drawFilledCell(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + height, LAVENDER);
        drawCenteredText(title, PAGE_WIDTH / 2f, currentY + 17, boldPaint);

        currentY += height;
    }

    private void drawInformationRow(String label, String value, float labelWidth, float valueWidth) {
        List<String> values = new ArrayList<>();
        values.add(label);
        values.add(value);

        drawTableRow(values, new float[]{labelWidth, valueWidth}, false, null, null, null);
    }

    private void drawChoreography(SceneExportData data) {
        List<Combatant> combatants = data.getCombatants();

        if (data.getSequences().isEmpty()) {
            return;
        }

        startPage();

        drawTitle(data.getScene().getName() + " - CHOREOGRAPHY");

        float tableWidth = PAGE_WIDTH - (MARGIN * 2);
        float countWidth = 65;
        int combatantCount = Math.max(1, combatants.size());
        float combatantWidth = (tableWidth - countWidth) / combatantCount;
        float[] widths = new float[combatantCount + 1];

        widths[0] = countWidth;

        for (int i = 1; i < widths.length; i++) {
            widths[i] = combatantWidth;
        }

        List<String> headers = new ArrayList<>();
        headers.add("Count");

        for (Combatant combatant : combatants) {
            headers.add(safe(combatant.getLetter()) + " - " + safe(combatant.getName()));
        }

        if (combatants.isEmpty()) {
            headers.add("No Combatants");
        }

        drawTableRow(headers, widths, true, null, null, null);

        for (SceneExportData.SequenceData sequenceData : data.getSequences()) {
            if (currentY + 45 > BOTTOM_LIMIT) {
                finishPage();
                startPage();

                drawContinuationHeader(data.getScene().getName(), sequenceData.getSequence().getName(), headers, widths);
            } else {
                currentY += 8;
                drawSectionHeader(sequenceData.getSequence().getName());
            }

            String description = sequenceData.getSequence().getDescription();

            if (description != null && !description.trim().isEmpty()) {
                drawWrappedText(description, tableWidth, 9);
                currentY += 5;
            }

            for (SceneExportData.RowData rowData : sequenceData.getRows()) {
                List<String> values = new ArrayList<>();

                values.add(rowData.getRow().getCountLabel());

                for (Combatant combatant : combatants) {
                    StringBuilder actionText = new StringBuilder();

                    for (ChoreoAction action : rowData.getActions()) {
                        if (action.getCombatantId() != combatant.getCombatantId()) {
                            continue;
                        }

                        if (actionText.length() > 0) {
                            actionText.append("\n\n");
                        }

                        actionText.append(safe(action.getName()));
                        String notes = safe(action.getNotes());

                        if (!notes.isEmpty()) {
                            actionText.append("\n").append(notes);
                        }
                    }

                    values.add(actionText.toString());
                }

                if (combatants.isEmpty()) {
                    values.add("");
                }

                drawTableRow(values, widths, false, headers, data.getScene().getName(), sequenceData.getSequence().getName());
            }
        }

        finishPage();
    }

    private void drawContinuationHeader(String sceneName, String sequenceName, List<String> headers, float[] widths) {
        float titleHeight = 28;

        drawFilledCell(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY + titleHeight, LAVENDER);
        drawCenteredText(sceneName + " - CHOREOGRAPHY (CONTINUED)", PAGE_WIDTH / 2f, currentY + 19, boldPaint);

        currentY += titleHeight + 6;

        drawSectionHeader(sequenceName);
        drawTableRow(headers, widths, true, null, null, null);
    }
    private void drawTableRow(List<String> values, float[] widths, boolean header,
                              List<String> continuationHeaders, String sceneName, String sequenceName) {
        float padding = 6;
        float lineHeight = 12;

        List<List<String>> wrappedColumns = new ArrayList<>();

        int maxLines = 1;

        for (int i = 0; i < values.size(); i++) {
            List<String> lines = wrapText(safe(values.get(i)), widths[i] - (padding * 2),
                    header ? boldPaint : textPaint);

            wrappedColumns.add(lines);
            maxLines = Math.max(maxLines, lines.size());
        }

        float rowHeight = Math.max(25, (maxLines * lineHeight) + (padding * 2));

        if (currentY + rowHeight > BOTTOM_LIMIT) {
            finishPage();
            startPage();

            if (continuationHeaders != null) {
                if (sceneName != null && sequenceName != null) {
                    drawContinuationHeader(sceneName, sequenceName, continuationHeaders, widths);
                } else {
                    drawTitle("SCENE INFORMATION - CONTINUED");
                    drawSectionHeader("COMBATANTS");

                    drawTableRow(continuationHeaders, widths, true, null, null, null);
                }
            }
        }

        float x = MARGIN;

        for (int i = 0; i < values.size(); i++) {
            float right = x + widths[i];

            if (header) {
                drawFilledCell(x, currentY, right, currentY + rowHeight, LAVENDER);
            } else {
                drawFilledCell(x, currentY, right, currentY + rowHeight, WHITE);
            }

            canvas.drawRect(x, currentY, right, currentY + rowHeight, borderPaint);

            List<String> lines = wrappedColumns.get(i);

            float totalTextHeight = lines.size() * lineHeight;
            float textY = currentY + ((rowHeight - totalTextHeight) / 2f) +9;

            Paint paint = header ? boldPaint : textPaint;

            for (String line : lines) {
                drawCenteredText(line, x + (widths[i] / 2f), textY, paint);

                textY += lineHeight;
            }

            x = right;
        }

        currentY += rowHeight;
    }

    private void drawFilledCell(float left, float top, float right, float bottom, int color) {
        cellPaint.setColor(color);
        canvas.drawRect(new RectF(left, top, right, bottom), cellPaint);
        canvas.drawRect(left, top, right, bottom, borderPaint);
    }
    private void drawCenteredText(String text, float x, float y, Paint paint) {
        canvas.drawText(text, x, y, paint);
    }

    private void drawWrappedText(String text, float width, float textSize) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }

        textPaint.setTextSize(textSize);

        List<String> lines = wrapText(text, width, textPaint);

        float lineHeight = textSize + 4;
        float height = lines.size() * lineHeight + 8;

        ensureSpace(height);

        for (String line : lines) {
            drawCenteredText(line, PAGE_WIDTH / 2f, currentY + textSize, textPaint);

            currentY += lineHeight;
        }

        currentY += 8;
    }

    private List<String> wrapText(String text, float maxWidth, Paint paint) {
        List<String> lines = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            lines.add("");
            return lines;
        }

        String[] paragraphs = text.split("\n", -1);

        for (String paragraph : paragraphs) {
            String[] words = paragraph.split("\\s+");
            StringBuilder line = new StringBuilder();

            for (String word : words) {
                String candidate = line.length() == 0 ? word : line + " " + word;

                if (paint.measureText(candidate) > maxWidth && line.length() > 0) {
                    lines.add(line.toString());
                    line = new StringBuilder(word);

                } else {
                    line = new StringBuilder(candidate);
                }
            }

            lines.add(line.toString());
        }

        return lines;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}