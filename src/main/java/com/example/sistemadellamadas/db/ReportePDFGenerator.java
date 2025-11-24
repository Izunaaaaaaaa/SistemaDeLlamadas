package com.example.sistemadellamadas.db;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.stream.Stream;

public class ReportePDFGenerator {

    /**
     * Genera un reporte PDF a partir de una TableView de JavaFX.
     * @param tableView La tabla con los datos a exportar.
     * @param filePath La ruta y nombre del archivo de salida (ej: C:/reporte.pdf).
     * @param reportTitle El título del documento.
     * @return true si la generación es exitosa.
     */
    public static boolean generateReport(TableView tableView, String filePath, String reportTitle) {
        Document document = new Document(PageSize.A4.rotate()); // Configura la página horizontal

        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            // 1. Añadir Título del Reporte (Centralizado y en morado)
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, new BaseColor(74, 20, 140)); // #4A148C
            Paragraph title = new Paragraph(reportTitle, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20f);
            document.add(title);

            // 2. Configurar la Tabla de iText (PdfPTable)
            int numColumns = tableView.getColumns().size();
            PdfPTable pdfTable = new PdfPTable(numColumns);
            pdfTable.setWidthPercentage(100);
            pdfTable.setSpacingBefore(10f);
            pdfTable.setSpacingAfter(10f);

            // 3. Añadir Encabezados de Columna
            Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);
            BaseColor headerColor = new BaseColor(156, 39, 176); // #9C27B0

            for (TableColumn column : (ObservableList<TableColumn>) tableView.getColumns()) {
                PdfPCell cell = new PdfPCell(new Phrase(column.getText(), headerFont));
                cell.setBackgroundColor(headerColor);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                pdfTable.addCell(cell);
            }

            // 4. Llenar la Tabla con los Datos
            ObservableList items = tableView.getItems();
            Font dataFont = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.BLACK);

            for (Object item : items) {
                // Iterar sobre las columnas para obtener los datos
                for (TableColumn column : (ObservableList<TableColumn>) tableView.getColumns()) {
                    // Usar PropertyValueFactory para obtener el valor del objeto
                    Object cellValue = column.getCellObservableValue(item).getValue();
                    String data = (cellValue != null) ? cellValue.toString() : "";

                    PdfPCell cell = new PdfPCell(new Phrase(data, dataFont));
                    pdfTable.addCell(cell);
                }
            }

            document.add(pdfTable);
            document.close();
            return true;

        } catch (DocumentException | IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}