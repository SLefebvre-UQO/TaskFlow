import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExcelExporter {
    private static final Logger logger = LoggerFactory.getLogger(TaskFlow.class);

    public boolean exportTasks(List<Task> tasks, String filePath) {

        if (tasks == null) {
            System.out.println("Erreur : aucune liste de tâches disponible.");
            logger.error("Erreur : aucune liste de tâches disponible.");
            return false;
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Liste des tâches");

            // Style de l'en-tête
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(
                    IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // Style des cellules
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // Titres des colonnes
            String[] headers = {
                    "ID", "Titre", "Priorité", "Échéance", "Statut"
            };

            Row headerRow = sheet.createRow(0);
            headerRow.setHeightInPoints(25);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Ajouter les tâches
            for (int i = 0; i < tasks.size(); i++) {

                Task task = tasks.get(i);
                Row row = sheet.createRow(i + 1);

                row.createCell(0).setCellValue(task.getId());
                row.createCell(1).setCellValue(task.getTitle());
                row.createCell(2).setCellValue(
                        task.getPriority().toString());

                row.createCell(3).setCellValue(
                        task.getDueDate() != null
                                ? task.getDueDate().toString()
                                : null);

                row.createCell(4).setCellValue(
                        task.getStatus().toString());

                for (int j = 0; j < headers.length; j++) {
                    row.getCell(j).setCellStyle(dataStyle);
                }

                row.setHeightInPoints(22);
            }

            // Ajuster la largeur des colonnes
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Ajouter un peu d'espace aux colonnes
            sheet.setColumnWidth(1, Math.max(
                    sheet.getColumnWidth(1), 5000));

            // Garder l'en-tête visible
            sheet.createFreezePane(0, 1);

            // Activer le filtre automatique
            sheet.setAutoFilter(
                    new org.apache.poi.ss.util.CellRangeAddress(
                            0, Math.max(0, tasks.size()),
                            0, headers.length - 1));

            // Enregistrer le fichier
            try (FileOutputStream output = new FileOutputStream(filePath)) {

                workbook.write(output);
            }

            System.out.println(
                    "Exportation réussie : " + filePath);
            logger.info(
                    "Exportation réussie : {}",
                    filePath);

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Erreur lors de l'exportation Excel : "
                            + e.getMessage());
            logger.error(
                    "Erreur lors de l'exportation Excel : "
                            + e.getMessage(),
                    e);

            return false;
        }
    }
}
