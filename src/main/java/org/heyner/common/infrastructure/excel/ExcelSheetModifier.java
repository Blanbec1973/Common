package org.heyner.common.infrastructure.excel;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.heyner.common.application.model.DeleteFirstLineRequest;
import org.heyner.common.application.port.out.SpreadSheetPort;


public class ExcelSheetModifier implements SpreadSheetPort {
    private static final Logger logger = LogManager.getLogger(ExcelSheetModifier.class);
    private final Workbook workbook;

    public ExcelSheetModifier(Workbook workbook) {
        if (workbook == null) {
            throw new IllegalArgumentException("Le classeur ne peut pas être null");
        }
        this.workbook = workbook;
    }
    /**
     * Supprime la première ligne si elle contient la chaîne spécifiée.
     *
     * @param request le nom de la feuille et la chaîne à rechercher
     * @throws IllegalArgumentException si les paramètres sont invalides
     */
    public void deleteFirstLineContaining(DeleteFirstLineRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La requête ne peut pas être null");
        }

        Sheet sheet = workbook.getSheet(request.sheetName());
        if (sheet == null) {
            throw new IllegalArgumentException("La feuille n'existe pas : " + request.sheetName());
        }

        if (sheet.getRow(0) == null) {
            throw new IllegalArgumentException("Première ligne de la feuille inexistante");
        }

        if (request.searchValue().equals(sheet.getRow(0).getCell(0).getStringCellValue())) {
            removeRow((XSSFSheet) sheet, 0);
            logger.info("Première ligne supprimée");
        } else {
            Object cellValue = sheet.getRow(0).getCell(0).getStringCellValue();
            logger.info("Première cellule {} <> {} ==> suppression de la première ligne ignorée",
                    cellValue, request.searchValue());
        }
    }

    /**
     * Supprime une ligne spécifique d'une feuille.
     *
     * @param sheet La feuille Excel
     * @param rowIndex L'index de la ligne à supprimer (0-indexé)
     * @throws IllegalArgumentException si les paramètres sont invalides
     */
    public void removeRow(XSSFSheet sheet, int rowIndex) {
        if (sheet == null) {
            throw new IllegalArgumentException("La feuille ne peut pas être null");
        }
        if (rowIndex < 0) {
            throw new IllegalArgumentException("L'index de ligne doit être positif ou nul");
        }
        ExcelWriter.removeRow(sheet, rowIndex);
    }

    /**
     * Crée une nouvelle feuille dans le workbook.
     *
     * @param sheetName Le nom de la nouvelle feuille
     * @return La feuille créée
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    public Sheet createSheet(Workbook workbook, String sheetName) {
        if (sheetName == null || sheetName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la feuille à créer ne peut pas être null ou vide");
        }

        return workbook.createSheet(sheetName);
    }
}
