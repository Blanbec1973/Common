package org.heyner.common.application.excel;

import org.heyner.common.api.ExcelService;
import org.heyner.common.application.model.DeleteFirstLineRequest;
import org.heyner.common.application.port.out.ExcelFilePort;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public final class DefaultExcelService implements ExcelService {

    private final ExcelFilePort excelFilePort;

    public DefaultExcelService(ExcelFilePort excelFilePort) {
        this.excelFilePort = Objects.requireNonNull(excelFilePort, "Le port Excel ne peut pas être null");
    }

    @Override
    public void save() {
        excelFilePort.save();
    }

    @Override
    public void close() throws IOException {
        excelFilePort.close();
    }

    @Override
    public void copySheet(Path source, Path target) {
        excelFilePort.copySheet(source, target);
    }

    @Override
    public void removeRow(String sheetName, int rowIndex) {
        excelFilePort.removeRow(sheetName, rowIndex);
    }

    @Override
    public Integer rowCount(String sheetName, int colNum) {
        if (sheetName == null || sheetName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la feuille ne peut pas être null ou vide");
        }
        if (colNum < 0) {
            throw new IllegalArgumentException("Le numéro de colonne doit être positif ou nul");
        }
        return excelFilePort.rowCount(sheetName, colNum);
    }

    @Override
    public String getCellValue(String sheetName, String address) {
        if (sheetName == null || sheetName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la feuille ne peut pas être null ou vide");
        }
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("L'adresse de la cellule ne peut pas être null ou vide");
        }
        return excelFilePort.getCellValue(sheetName, address);
    }

    @Override
    public String getCellValue(String sheetName, int colNum, int rowNum) {
        if (sheetName == null || sheetName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la feuille ne peut pas être null ou vide");
        }
        if (colNum < 0) {
            throw new IllegalArgumentException("Le numéro de colonne doit être positif ou nul");
        }
        if (rowNum < 0) {
            throw new IllegalArgumentException("Le numéro de ligne doit être positif ou nul");
        }
        return excelFilePort.getCellValue(sheetName, colNum, rowNum);
    }

    @Override
    public void deleteFirstLineContaining(DeleteFirstLineRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La requête ne peut pas être null");
        }
        if (request.sheetName() == null || request.sheetName().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la feuille ne peut pas être null ou vide");
        }
        if (request.searchValue() == null || request.searchValue().trim().isEmpty()) {
            throw new IllegalArgumentException("La valeur de recherche ne peut pas être null ou vide");
        }

        excelFilePort.deleteFirstLineContaining(request);
    }

    @Override
    public void createSheet(String sheetName) {
        if (sheetName == null || sheetName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la feuille ne peut pas être null ou vide");
        }
        excelFilePort.createSheet(sheetName);
    }

    @Override
    public void evaluateFormulaCell(String sheetName, int rowNum, int colNum) {
        if (sheetName == null || sheetName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la feuille ne peut pas être null ou vide");
        }
        if (rowNum < 0) {
            throw new IllegalArgumentException("Le numéro de ligne doit être positif ou nul");
        }
        if (colNum < 0) {
            throw new IllegalArgumentException("Le numéro de colonne doit être positif ou nul");
        }
        excelFilePort.evaluateFormulaCell(sheetName, rowNum, colNum);
    }
}
    