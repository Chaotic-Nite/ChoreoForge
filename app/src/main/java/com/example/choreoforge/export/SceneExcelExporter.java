package com.example.choreoforge.export;

import android.content.ContentResolver;
import android.net.Uri;

import androidx.annotation.NonNull;

import com.example.choreoforge.database.ChoreoAction;
import com.example.choreoforge.database.Combatant;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class SceneExcelExporter {

    public void export(ContentResolver resolver, SceneExportData data, Uri destination) throws Exception {

        if (data == null) {
            throw new IllegalArgumentException("Scene export data is missing.");
        }

        if (destination == null) {
            throw new IllegalArgumentException("Excel destination is missing.");
        }

        try (OutputStream output = resolver.openOutputStream(destination, "w")) {
            if (output == null) {
                throw new IllegalStateException("Unable to open the selected export location.");
            }

            exportToStream(data, output);
        }
    }

    void exportToStream(SceneExportData data, OutputStream output) throws Exception {
        if (data == null) {
            throw new IllegalArgumentException("Scene export data is missing.");
        }

        if (output == null) {
            throw new IllegalArgumentException("Excel output stream is missing.");
        }

        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            addFile(zip, "[Content_Types].xml", contentTypes());
            addFile(zip, "_rels/.rels", rootRelationships());
            addFile(zip, "xl/workbook.xml", workbook());
            addFile(zip, "xl/_rels/workbook.xml.rels", workbookRelationships());
            addFile(zip, "xl/styles.xml", styles());
            addFile(zip, "xl/worksheets/sheet1.xml", sceneInformationSheet(data));
            addFile(zip, "xl/worksheets/sheet2.xml", choreographySheet(data));
        }
    }

    private void addFile(ZipOutputStream zip, String path, String contents) throws Exception {
        zip.putNextEntry(new ZipEntry(path));
        zip.write(contents.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private String contentTypes() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
                "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
                "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
                "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>" +
                "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>" +
                "<Override PartName=\"/xl/worksheets/sheet2.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>" +
                "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>" +
                "</Types>";
    }

    private String rootRelationships() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
                "<Relationship Id=\"rId1\" " +
                "Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" " +
                "Target=\"xl/workbook.xml\"/>" +
                "</Relationships>";
    }

    private String workbook() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" " +
                "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">" +
                "<sheets>" +
                "<sheet name=\"Scene Information\" sheetId=\"1\" r:id=\"rId1\"/>" +
                "<sheet name=\"Choreography\" sheetId=\"2\" r:id=\"rId2\"/>" +
                "</sheets></workbook>";
    }

    private String workbookRelationships() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
                "<Relationship Id=\"rId1\" " +
                "Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" " +
                "Target=\"worksheets/sheet1.xml\"/>" +
                "<Relationship Id=\"rId2\" " +
                "Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" " +
                "Target=\"worksheets/sheet2.xml\"/>" +
                "<Relationship Id=\"rId3\" " +
                "Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" " +
                "Target=\"styles.xml\"/>" +
                "</Relationships>";
    }

    private String styles() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">" +

                "<fonts count=\"2\">" +
                "<font><sz val=\"11\"/><color rgb=\"FF000000\"/><name val=\"Calibri\"/></font>" +
                "<font><b/><color rgb=\"FF000000\"/><sz val=\"11\"/><name val=\"Calibri\"/></font>" +
                "</fonts>" +

                "<fills count=\"4\">" +
                "<fill><patternFill patternType=\"none\"/></fill>" +
                "<fill><patternFill patternType=\"gray125\"/></fill>" +
                "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFEAE3F2\"/><bgColor indexed=\"64\"/></patternFill></fill>" +
                "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFF5F1F8\"/><bgColor indexed=\"64\"/></patternFill></fill>" +
                "</fills>" +

                "<borders count=\"2\">" +
                "<border><left/><right/><top/><bottom/><diagonal/></border>" +
                "<border><left style=\"thin\"><color rgb=\"FFD5CCDF\"/></left>" +
                "<right style=\"thin\"><color rgb=\"FFD5CCDF\"/></right>" +
                "<top style=\"thin\"><color rgb=\"FFD5CCDF\"/></top>" +
                "<bottom style=\"thin\"><color rgb=\"FFD5CCDF\"/></bottom>" +
                "<diagonal/></border>" +
                "</borders>" +

                "<cellStyleXfs count=\"1\">" +
                "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/>" +
                "</cellStyleXfs>" +

                "<cellXfs count=\"5\">" +

                "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>" +

                "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"1\" xfId=\"0\" applyAlignment=\"1\">" +
                "<alignment horizontal=\"center\" vertical=\"center\" wrapText=\"1\"/>" +
                "</xf>" +

                "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyAlignment=\"1\">" +
                "<alignment horizontal=\"center\" vertical=\"center\" wrapText=\"1\"/>" +
                "</xf>" +

                "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyAlignment=\"1\">" +
                "<alignment horizontal=\"center\" vertical=\"center\" wrapText=\"1\"/>" +
                "</xf>" +

                "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyAlignment=\"1\">" +
                "<alignment horizontal=\"center\" vertical=\"center\" wrapText=\"1\"/>" +
                "</xf>" +

                "</cellXfs>" +
                "</styleSheet>";
    }

    private String sceneInformationSheet(SceneExportData data) {
        List<String[]> rows = new ArrayList<>();

        rows.add(new String[]{safe(data.getScene().getName()), "", ""});
        rows.add(new String[]{safe(data.getScene().getDescription()), "", ""});
        rows.add(new String[]{"Number of Combatants", "", String.valueOf(data.getScene().getNumberOfFighters())});
        rows.add(new String[]{"Weapon Classification", "", safe(data.getScene().getWeaponClassification())});
        rows.add(new String[]{"", "", ""});
        rows.add(new String[]{"COMBATANTS", "", ""});
        rows.add(new String[]{"Letter", "Name", "Weapon Classification"});

        for (Combatant combatant : data.getCombatants()) {
            rows.add(new String[]{
                    safe(combatant.getLetter()),
                    safe(combatant.getName()),
                    safe(combatant.getWeaponClassification())
            });
        }

        rows.add(new String[]{"", "", ""});
        rows.add(new String[]{"SEQUENCES", "", ""});

        for (SceneExportData.SequenceData sequenceData : data.getSequences()) {
            rows.add(new String[]{safe(sequenceData.getSequence().getName()), "", ""});
        }

        return buildSheet(rows, null, null);
    }

    private String choreographySheet(SceneExportData data) {

        List<String[]> rows = new ArrayList<>();

        int combatantCount = data.getCombatants().size();
        int totalColumns = combatantCount == 0 ? 1 : (combatantCount * 2);

        String[] titleRow = new String[totalColumns];
        titleRow[0] = safe(data.getScene().getName());
        rows.add(titleRow);

        String[] header = new String[totalColumns];

        for (int i = 0; i < combatantCount; i++) {
            Combatant combatant = data.getCombatants().get(i);

            int column = 1 + (i * 2);

            header[column] = safe(combatant.getLetter()) + " - " + safe(combatant.getName());
        }

        rows.add(header);

        List<Integer> sequenceHeadingRows = new ArrayList<>();

        for (SceneExportData.SequenceData sequenceData : data.getSequences()) {
            String[] sequenceHeading = new String[totalColumns];

            sequenceHeading[0] = safe(sequenceData.getSequence().getName());

            rows.add(sequenceHeading);

            sequenceHeadingRows.add(rows.size());

            String description = safe(sequenceData.getSequence().getDescription());

            if (!description.isEmpty()) {
                String[] descriptionRow = new String[totalColumns];
                descriptionRow[0] = description;
                rows.add(descriptionRow);
            }

            for (SceneExportData.RowData rowData : sequenceData.getRows()) {

                String[] cells = new String[totalColumns];
                cells[0] = safe(rowData.getRow().getCountLabel());

                for (int i = 0; i < combatantCount; i++) {

                    Combatant combatant = data.getCombatants().get(i);
                    int column = 1 + (i * 2);

                    StringBuilder cell = new StringBuilder();

                    for (ChoreoAction action : rowData.getActions()) {
                        if (action.getCombatantId() != combatant.getCombatantId()) {
                            continue;
                        }

                        if (cell.length() > 0) {
                            cell.append("\n\n");
                        }

                        cell.append(safe(action.getName()));

                        String notes = safe(action.getNotes());

                        if (!notes.isEmpty()) {
                            cell.append("\n");
                            cell.append(notes);
                        }
                    }

                    cells[column] = cell.toString();
                }

                rows.add(cells);
            }

            rows.add(new String[totalColumns]);
        }

        return buildChoreographySheet(
                rows,
                sequenceHeadingRows,
                totalColumns
        );
    }

    private String buildChoreographySheet(List<String[]> rows, List<Integer> sequenceHeadingRows, int totalColumns) {

        StringBuilder xml = new StringBuilder();

        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        xml.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
        xml.append("<sheetViews><sheetView workbookViewId=\"0\">");
        xml.append("<pane ySplit=\"2\" topLeftCell=\"A3\" ")
                .append("activePane=\"bottomLeft\" state=\"frozen\"/>");
        xml.append("</sheetView></sheetViews>");
        xml.append("<sheetFormatPr defaultRowHeight=\"30\"/>");
        xml.append("<cols>");

        xml.append("<col min=\"1\" max=\"1\" width=\"14\" customWidth=\"1\"/>");

        for (int i = 0; i < totalColumns - 1; i++) {
            int column = i + 2;

            if (i % 2 == 0) {
                xml.append("<col min=\"")
                        .append(column)
                        .append("\" max=\"")
                        .append(column)
                        .append("\" width=\"30\" customWidth=\"1\"/>");
            } else {
                xml.append("<col min=\"")
                        .append(column)
                        .append("\" max=\"")
                        .append(column)
                        .append("\" width=\"3\" customWidth=\"1\"/>");
            }
        }

        xml.append("</cols>");

        xml.append("<sheetData>");

        for (int r = 0; r < rows.size(); r++) {
            String[] cells = rows.get(r);

            int rowNumber = r + 1;

            xml.append("<row r=\"")
                    .append(rowNumber)
                    .append("\">");

            for (int c = 0; c < cells.length; c++) {
                String value = cells[c] == null ? "" : cells[c];

                if (value.isEmpty()) {
                    continue;
                }

                int style;

                if (rowNumber == 1 || rowNumber == 2 ||
                        sequenceHeadingRows.contains(rowNumber)) {
                    style = 1;
                } else {
                    style = 3;
                }

                String reference = columnName(c + 1) + rowNumber;

                xml.append("<c r=\"")
                        .append(reference)
                        .append("\" t=\"inlineStr\" s=\"")
                        .append(style)
                        .append("\"><is><t xml:space=\"preserve\">")
                        .append(escape(value))
                        .append("</t></is></c>");
            }

            xml.append("</row>");
        }

        xml.append("</sheetData>");

        xml.append("<mergeCells count=\"")
                .append(sequenceHeadingRows.size() + 1)
                .append("\">");

        String lastColumn = columnName(totalColumns);

        xml.append("<mergeCell ref=\"A1:")
                .append(lastColumn)
                .append("1\"/>");

        for (int row : sequenceHeadingRows) {
            xml.append("<mergeCell ref=\"A")
                    .append(row)
                    .append(":")
                    .append(lastColumn)
                    .append(row)
                    .append("\"/>");
        }

        xml.append("</mergeCells>");
        xml.append("</worksheet>");

        return xml.toString();
    }

    private String buildSheet(List<String[]> rows, List<Integer> headerRows, Object unused) {

        StringBuilder xml = new StringBuilder();

        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        xml.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
        xml.append("<sheetViews><sheetView workbookViewId=\"0\">");
        xml.append("<pane ySplit=\"1\" topLeftCell=\"A2\" ")
                .append("activePane=\"bottomLeft\" state=\"frozen\"/>");
        xml.append("</sheetView></sheetViews>");
        xml.append("<sheetFormatPr defaultRowHeight=\"24\"/>");
        xml.append("<cols>");
        xml.append("<col min=\"1\" max=\"1\" width=\"24\" customWidth=\"1\"/>");
        xml.append("<col min=\"2\" max=\"2\" width=\"28\" customWidth=\"1\"/>");
        xml.append("<col min=\"3\" max=\"3\" width=\"30\" customWidth=\"1\"/>");
        xml.append("</cols>");

        xml.append("<sheetData>");

        for (int r = 0; r < rows.size(); r++) {
            String[] cells = rows.get(r);
            int rowNumber = r + 1;

            xml.append("<row r=\"")
                    .append(rowNumber)
                    .append("\">");

            for (int c = 0; c < cells.length; c++) {
                String value = cells[c] == null ? "" : cells[c];

                if (value.isEmpty()) {
                    continue;
                }

                int style = 3;

                if (rowNumber == 1) {
                    style = 1;
                } else if (rowNumber == 2) {
                    style = 2;
                } else if (value.equals("COMBATANTS") || value.equals("SEQUENCES")) {
                    style = 1;
                } else if (rowNumber == 7) {
                    style = 1;
                } else if (rowNumber == 3 || rowNumber == 4) {
                    style = 3;
                }

                String reference = columnName(c + 1) + rowNumber;

                xml.append("<c r=\"")
                        .append(reference)
                        .append("\" t=\"inlineStr\" s=\"")
                        .append(style)
                        .append("\"><is><t xml:space=\"preserve\">")
                        .append(escape(value))
                        .append("</t></is></c>");
            }

            xml.append("</row>");
        }

        xml.append("</sheetData>");

        List<String> mergedRanges = createMergedRanges(rows, xml);

        for (String range : mergedRanges) {
            xml.append("<mergeCell ref=\"")
                    .append(range)
                    .append("\"/>");
        }

        xml.append("</mergeCells>");

        xml.append("</worksheet>");

        return xml.toString();
    }

    @NonNull
    private static List<String> createMergedRanges(List<String[]> rows, StringBuilder xml) {
        List<String> mergedRanges = new ArrayList<>();
        mergedRanges.add("A1:C1");
        mergedRanges.add("A2:C2");
        mergedRanges.add("A3:B3");
        mergedRanges.add("A4:B4");
        mergedRanges.add("A6:C6");

        int sequencesHeadingRow = 11;

        for (int i = 0; i < rows.size(); i++) {
            if ("SEQUENCES".equals(rows.get(i)[0])) {
                sequencesHeadingRow = i + 1;
                break;
            }
        }

        mergedRanges.add("A" + sequencesHeadingRow + ":C" + sequencesHeadingRow);

        for (int i = sequencesHeadingRow + 1; i < rows.size(); i++) {
            String[] row = rows.get(i);

            if (row[0] != null && !row[0].isEmpty()) {
                mergedRanges.add("A" + (i + 1) + ":C" + (i + 1));
            }
        }

        xml.append("<mergeCells count=\"")
                .append(mergedRanges.size())
                .append("\">");
        return mergedRanges;
    }

    private String columnName(int column) {

        StringBuilder name = new StringBuilder();

        while (column > 0) {
            int remainder = (column - 1) % 26;
            name.insert(0, (char) ('A' + remainder));
            column = (column - 1) / 26;
        }

        return name.toString();
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private String escape(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}