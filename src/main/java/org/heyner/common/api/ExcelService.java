package org.heyner.common.api;

import java.io.IOException;
import java.nio.file.Path;

public interface ExcelService extends AutoCloseable {
    void save();
    @Override
    void close() throws IOException;

    Integer rowCount(String sheetName, int colNum);
    String getCellValue(String sheetName, String address);
    String getCellValue(String sheetName, int colNum, int rowNum);
    
    void copySheet(Path source, Path target);

    void removeRow(String sheetName, int rowIndex);
}