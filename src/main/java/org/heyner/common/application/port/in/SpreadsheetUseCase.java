package org.heyner.common.application.port.in;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.heyner.common.application.model.DeleteFirstLineRequest;

public interface SpreadsheetUseCase {
    void copySheet(Sheet sheetIn, Sheet sheetOut, boolean ignoreFirstLine, int rowOffset);
    void copyRange(Sheet inputSheet, Sheet outputSheet, CellRangeAddress range);
    void deleteFirstLineContaining(DeleteFirstLineRequest request);
    Sheet createSheet(String sheetName);
    void removeRow(String sheetName, int rowIndex);
    Cell getCell(String sheetName, String address);
    Cell getCell(String sheetName, int rowNum, int colNum);
    String getCellValue(String sheetName, String address);
    String getCellValue(String sheetName, int colNum, int rowNum);
    Integer rowCount(String sheetName, int colNum);
    void evaluateFormulaCell(Cell cell);
}