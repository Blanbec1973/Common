package org.heyner.common.application.port.in;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;

public interface SpreadsheetUseCase {
    void copySheet(Sheet sheetIn, Sheet sheetOut, boolean ignoreFirstLine, int rowOffset);
    void copyRange(Sheet inputSheet, Sheet outputSheet, CellRangeAddress range);
    Cell getCell(String sheetName, String address);
    Cell getCell(String sheetName, int rowNum, int colNum);
}