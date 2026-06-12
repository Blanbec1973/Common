package org.heyner.common.infrastructure.excel;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.heyner.common.application.model.CopySheetRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class ExcelSheetCopierTest {
    private ExcelSheetCopier sheetCopier;
    private Workbook workbook;
    private Sheet sourceSheet;
    private Sheet destSheet;

    @BeforeEach
    void setUp() {
        sheetCopier = new ExcelSheetCopier();
        workbook = new XSSFWorkbook();
        sourceSheet = workbook.createSheet("Source");
        destSheet = workbook.createSheet("Destination");
    }

    @Test
    void copyCellWithNumericValue() {
        Row sourceRow = sourceSheet.createRow(0);
        Cell sourceCell = sourceRow.createCell(0);
        sourceCell.setCellValue(42.5);

        Row destRow = destSheet.createRow(0);
        Cell destCell = destRow.createCell(0);

        sheetCopier.copyCell(sourceCell, destCell);

        assertEquals(42.5, destCell.getNumericCellValue());
    }

    @Test
    void copyCellWithStringValue() {
        Row sourceRow = sourceSheet.createRow(0);
        Cell sourceCell = sourceRow.createCell(0);
        sourceCell.setCellValue("TestString");

        Row destRow = destSheet.createRow(0);
        Cell destCell = destRow.createCell(0);

        sheetCopier.copyCell(sourceCell, destCell);

        assertEquals("TestString", destCell.getStringCellValue());
    }

    @Test
    void copyCellWithBooleanValue() {
        Row sourceRow = sourceSheet.createRow(0);
        Cell sourceCell = sourceRow.createCell(0);
        sourceCell.setCellValue(true);

        Row destRow = destSheet.createRow(0);
        Cell destCell = destRow.createCell(0);

        sheetCopier.copyCell(sourceCell, destCell);

        assertTrue(destCell.getBooleanCellValue());
    }

    @Test
    void copyCellWithBlankCell() {
        Row sourceRow = sourceSheet.createRow(0);
        Cell sourceCell = sourceRow.createCell(0);
        sourceCell.setBlank();

        Row destRow = destSheet.createRow(0);
        Cell destCell = destRow.createCell(0);

        sheetCopier.copyCell(sourceCell, destCell);

        assertEquals(CellType.BLANK, destCell.getCellType());
    }

    @Test
    void copyCellWithFormulaValue() {
        Row sourceRow = sourceSheet.createRow(0);
        Cell sourceCell = sourceRow.createCell(0);
        sourceCell.setCellFormula("A1+B1");

        Row destRow = destSheet.createRow(0);
        Cell destCell = destRow.createCell(0);

        sheetCopier.copyCell(sourceCell, destCell);

        assertEquals("A1+B1", destCell.getCellFormula());
    }

    @Test
    void copyCellWithDateValue() {
        Row sourceRow = sourceSheet.createRow(0);
        Cell sourceCell = sourceRow.createCell(0);
        sourceCell.setCellStyle(workbook.createCellStyle());
        sourceCell.getCellStyle().setDataFormat((short) 14);
        Date date = new Date();
        sourceCell.setCellValue(date);

        Row destRow = destSheet.createRow(0);
        Cell destCell = destRow.createCell(0);

        sheetCopier.copyCell(sourceCell, destCell);

        assertEquals(sourceCell.getDateCellValue(), destCell.getDateCellValue());
    }

    @Test
    void copyCellThrowsExceptionWhenSourceCellIsNull() {
        Row destRow = destSheet.createRow(0);
        Cell destCell = destRow.createCell(0);

        assertThrows(IllegalArgumentException.class,
            () -> sheetCopier.copyCell(null, destCell));
    }

    @Test
    void copyCellThrowsExceptionWhenDestCellIsNull() {
        Row sourceRow = sourceSheet.createRow(0);
        Cell sourceCell = sourceRow.createCell(0);
        sourceCell.setCellValue("Test");

        assertThrows(IllegalArgumentException.class,
            () -> sheetCopier.copyCell(sourceCell, null));
    }

    @Test
    void copyRangeCopiesToDestinationSheet() {
        for (int i = 0; i < 3; i++) {
            Row row = sourceSheet.createRow(i);
            for (int j = 0; j < 3; j++) {
                row.createCell(j).setCellValue("Cell" + i + "-" + j);
            }
        }

        CellRangeAddress range = new CellRangeAddress(0, 2, 0, 2);
        sheetCopier.copyRange(sourceSheet, destSheet, range);

        assertEquals("Cell0-0", destSheet.getRow(0).getCell(0).getStringCellValue());
        assertEquals("Cell2-2", destSheet.getRow(2).getCell(2).getStringCellValue());
    }

    @Test
    void copySheetCopiesAllRowsWithoutIgnoringFirst() {
        Row sourceRow0 = sourceSheet.createRow(0);
        sourceRow0.createCell(0).setCellValue("Header");
        sourceRow0.createCell(1).setCellValue("Value");

        Row sourceRow1 = sourceSheet.createRow(1);
        sourceRow1.createCell(0).setCellValue("Data1");
        sourceRow1.createCell(1).setCellValue("Value1");

        Integer lastRow = sheetCopier.copySheet(new CopySheetRequest(sourceSheet, destSheet, false, 0));

        assertEquals("Header", destSheet.getRow(0).getCell(0).getStringCellValue());
        assertEquals("Data1", destSheet.getRow(1).getCell(0).getStringCellValue());
        assertEquals(2, lastRow);
    }

    @Test
    void copySheetIgnoresFirstRow() {
        Row sourceRow0 = sourceSheet.createRow(0);
        sourceRow0.createCell(0).setCellValue("Header");

        Row sourceRow1 = sourceSheet.createRow(1);
        sourceRow1.createCell(0).setCellValue("Data1");

        Row sourceRow2 = sourceSheet.createRow(2);
        sourceRow2.createCell(0).setCellValue("Data2");

        Integer lastRow = sheetCopier.copySheet(new CopySheetRequest(sourceSheet, destSheet, true, 0));

        assertEquals("Data1", destSheet.getRow(0).getCell(0).getStringCellValue());
        assertEquals("Data2", destSheet.getRow(1).getCell(0).getStringCellValue());
        assertEquals(2, lastRow);
    }

    @Test
    void copySheetWithRowOffset() {
        Row sourceRow = sourceSheet.createRow(0);
        sourceRow.createCell(0).setCellValue("Data");

        Row destRow0 = destSheet.createRow(0);
        destRow0.createCell(0).setCellValue("Existing");

        sheetCopier.copySheet(new CopySheetRequest(sourceSheet, destSheet, false, 1));

        assertEquals("Existing", destSheet.getRow(0).getCell(0).getStringCellValue());
        assertEquals("Data", destSheet.getRow(1).getCell(0).getStringCellValue());
    }

    @Test
    void copySheetReturnsCorrectLastRowNumber() {
        for (int i = 0; i < 5; i++) {
            sourceSheet.createRow(i).createCell(0).setCellValue("Row" + i);
        }

        Integer lastRow = sheetCopier.copySheet(new CopySheetRequest(sourceSheet, destSheet, false, 0));

        assertEquals(5, lastRow);
    }

    @Test
    void copySheetRequestThrowsExceptionWhenSourceSheetIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new CopySheetRequest(null, destSheet, false, 0));
    }

    @Test
    void copySheetRequestThrowsExceptionWhenDestSheetIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new CopySheetRequest(sourceSheet, null, false, 0));
    }

    @Test
    void copySheetRequestThrowsExceptionWhenRowOffsetIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new CopySheetRequest(sourceSheet, destSheet, false, -1));
    }

    @Test
    void copySheetWithMultipleCellTypes() {
        Row sourceRow = sourceSheet.createRow(0);
        sourceRow.createCell(0).setCellValue("String");
        sourceRow.createCell(1).setCellValue(123.45);
        sourceRow.createCell(2).setCellValue(true);
        sourceRow.createCell(3).setCellFormula("A1");

        Integer lastRow = sheetCopier.copySheet(new CopySheetRequest(sourceSheet, destSheet, false, 0));

        assertEquals("String", destSheet.getRow(0).getCell(0).getStringCellValue());
        assertEquals(123.45, destSheet.getRow(0).getCell(1).getNumericCellValue());
        assertTrue(destSheet.getRow(0).getCell(2).getBooleanCellValue());
        assertEquals("A1", destSheet.getRow(0).getCell(3).getCellFormula());
        assertEquals(1, lastRow);
    }

    @Test
    void copySheetWithEmptySheet() {
        Integer lastRow = sheetCopier.copySheet(new CopySheetRequest(sourceSheet, destSheet, false, 0));

        assertEquals(0, lastRow);
    }

    @Test
    void copySheetPreservesColumnCount() {
        Row sourceRow = sourceSheet.createRow(0);
        sourceRow.createCell(0).setCellValue("Col0");
        sourceRow.createCell(1).setCellValue("Col1");
        sourceRow.createCell(2).setCellValue("Col2");

        sheetCopier.copySheet(new CopySheetRequest(sourceSheet, destSheet, false, 0));
        Row destRow = destSheet.getRow(0);

        assertEquals("Col0", destRow.getCell(0).getStringCellValue());
        assertEquals("Col1", destRow.getCell(1).getStringCellValue());
        assertEquals("Col2", destRow.getCell(2).getStringCellValue());
    }
}

