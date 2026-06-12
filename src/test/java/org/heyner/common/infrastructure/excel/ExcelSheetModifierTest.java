package org.heyner.common.infrastructure.excel;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExcelSheetModifierTest {
    private ExcelSheetModifier sheetModifier;
    private Workbook workbook;
    private XSSFSheet sheet;

    @BeforeEach
    void setUp() {
        sheetModifier = new ExcelSheetModifier();
        workbook = new XSSFWorkbook();
        sheet = (XSSFSheet) workbook.createSheet("TestSheet");
    }

    @Test
    void deleteFirstLineContainingWhenStringMatches() {
        Row row = sheet.createRow(0);
        row.createCell(0).setCellValue("SearchString");
        row.createCell(1).setCellValue("Value2");

        Row row2 = sheet.createRow(1);
        row2.createCell(0).setCellValue("NextRow");

        sheetModifier.deleteFirstLineContaining(sheet, "SearchString");

        assertEquals("NextRow", sheet.getRow(0).getCell(0).getStringCellValue());
    }

    @Test
    void deleteFirstLineContainingWhenStringDoesNotMatch() {
        Row row = sheet.createRow(0);
        row.createCell(0).setCellValue("OriginalString");
        row.createCell(1).setCellValue("Value2");

        Row row2 = sheet.createRow(1);
        row2.createCell(0).setCellValue("SecondRow");

        sheetModifier.deleteFirstLineContaining(sheet, "DifferentString");

        assertEquals("OriginalString", sheet.getRow(0).getCell(0).getStringCellValue());
        assertEquals("SecondRow", sheet.getRow(1).getCell(0).getStringCellValue());
    }

    @Test
    void deleteFirstLineContainingThrowsExceptionWhenSheetIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> sheetModifier.deleteFirstLineContaining(null, "test"));
    }

    @Test
    void deleteFirstLineContainingThrowsExceptionWhenStringIsNull() {
        Row row = sheet.createRow(0);
        row.createCell(0).setCellValue("Test");

        assertThrows(IllegalArgumentException.class,
            () -> sheetModifier.deleteFirstLineContaining(sheet, null));
    }

    @Test
    void deleteFirstLineContainingThrowsExceptionWhenFirstRowDoesNotExist() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> sheetModifier.deleteFirstLineContaining(sheet, "SearchString"));

        assertEquals("Première ligne de la feuille inexistante", exception.getMessage());
    }

    @Test
    void deleteFirstLineContainingThrowsExceptionWhenFirstRowIsMissingEvenIfOtherRowsExist() {
        Row row = sheet.createRow(1);
        row.createCell(0).setCellValue("Data");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> sheetModifier.deleteFirstLineContaining(sheet, "Data"));

        assertEquals("Première ligne de la feuille inexistante", exception.getMessage());
    }

    @Test
    void removeRowDeletesSpecificRow() {
        sheet.createRow(0).createCell(0).setCellValue("Row1");
        sheet.createRow(1).createCell(0).setCellValue("Row2");
        sheet.createRow(2).createCell(0).setCellValue("Row3");

        sheetModifier.removeRow(sheet, 1);

        assertEquals("Row1", sheet.getRow(0).getCell(0).getStringCellValue());
        assertEquals("Row3", sheet.getRow(1).getCell(0).getStringCellValue());
    }

    @Test
    void removeRowDeletesFirstRow() {
        sheet.createRow(0).createCell(0).setCellValue("Row1");
        sheet.createRow(1).createCell(0).setCellValue("Row2");

        sheetModifier.removeRow(sheet, 0);

        assertEquals("Row2", sheet.getRow(0).getCell(0).getStringCellValue());
    }

    @Test
    void removeRowThrowsExceptionWhenSheetIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> sheetModifier.removeRow(null, 0));
    }

    @Test
    void removeRowThrowsExceptionWhenRowIndexIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> sheetModifier.removeRow(sheet, -1));
    }

    @Test
    void createSheetReturnsNewSheet() {
        Sheet newSheet = sheetModifier.createSheet(workbook, "NewSheet");

        assertNotNull(newSheet);
        assertEquals("NewSheet", newSheet.getSheetName());
        assertEquals(2, workbook.getNumberOfSheets());
    }

    @Test
    void createSheetMultipleSheets() {
        Sheet sheet1 = sheetModifier.createSheet(workbook, "Sheet1");
        Sheet sheet2 = sheetModifier.createSheet(workbook, "Sheet2");

        assertNotNull(sheet1);
        assertNotNull(sheet2);
        assertEquals("Sheet1", sheet1.getSheetName());
        assertEquals("Sheet2", sheet2.getSheetName());
        assertEquals(3, workbook.getNumberOfSheets());
    }

    @Test
    void createSheetThrowsExceptionWhenSheetNameIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> sheetModifier.createSheet(workbook, null));
    }

    @Test
    void createSheetThrowsExceptionWhenSheetNameIsEmpty() {
        assertThrows(IllegalArgumentException.class,
            () -> sheetModifier.createSheet(workbook, ""));
    }

    @Test
    void createSheetThrowsExceptionWhenSheetNameContainsOnlyWhitespace() {
        assertThrows(IllegalArgumentException.class,
            () -> sheetModifier.createSheet(workbook, "   \t  "));
    }
}
