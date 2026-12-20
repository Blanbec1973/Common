package org.heyner.common.api;

import java.io.IOException;
import java.nio.file.Path;

import org.heyner.common.application.model.DeleteFirstLineRequest;

public interface ExcelService extends AutoCloseable {
    void save();
    @Override
    void close() throws IOException;

    Integer rowCount(String sheetName, int colNum);
    String getCellValue(String sheetName, String address);
    String getCellValue(String sheetName, int colNum, int rowNum);
    
    void createSheet(String sheetName);
    void copySheet(Path source, Path target);
    void deleteFirstLineContaining(DeleteFirstLineRequest request);
    void removeRow(String sheetName, int rowIndex);
    void evaluateFormulaCell(String sheetName, int rowNum, int colNum);
}