package org.heyner.common.application.port.out;

import java.io.IOException;
import java.nio.file.Path;

import org.heyner.common.application.model.DeleteFirstLineRequest;

/**
 * ExcelFilePort
 */
public interface ExcelFilePort extends AutoCloseable {
    void open(Path path) throws IOException;
    void create(Path path) throws IOException;
    void save();
    @Override
    void close() throws IOException;
    
    Integer rowCount(String sheetName, int colNum);
    String getCellValue(String sheetName, String address);
    String getCellValue(String sheetName, int colNum, int rowNum);
    
    void copySheet(Path source, Path target);
    void removeRow(String sheetName, int rowIndex);
    void deleteFirstLineContaining(DeleteFirstLineRequest request);
    void createSheet(String sheetName);
    void evaluateFormulaCell(String sheetName, int rowNum, int colNum);
}
