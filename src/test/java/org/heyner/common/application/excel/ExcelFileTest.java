package org.heyner.common.application.excel;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.heyner.common.application.model.CopySheetRequest;
import org.heyner.common.application.model.DeleteFirstLineRequest;
import org.heyner.common.shared.test.TestInitializerFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ExcelFileTest {
    private final String fileName1 = "target/temp-" + this.getClass().getSimpleName() + "/ClasseurTest.xlsx";
    private final String newFileName = "target/temp-" + this.getClass().getSimpleName() + "/NewFile.xlsx";

    private ExcelFile openExcel(String path) throws IOException {
        return new ExcelFile(path, true);
    }

    private ExcelFile createExcel(String path) throws IOException {
        return new ExcelFile(path, false);
    }

    @BeforeAll
    void beforeAll() throws IOException {
        TestInitializerFactory.action(this.getClass().getSimpleName());
    }

    @Test
    void testGetCell() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1)) {
            assertEquals(10, excelFile.getCell("Sheet1", "D1").getNumericCellValue());
            assertEquals(20, excelFile.getCell("Sheet1", 1, 3).getNumericCellValue());
        }
    }

    @Test
    void testNewFile() throws IOException {
        try (ExcelFile excelFile = createExcel(newFileName)) {
            Sheet sheet = excelFile.getWorkBook().createSheet("TestSheet");
            Sheet sheet2 = excelFile.getWorkBook().createSheet("TestSheet2");
            Row row = sheet.createRow(0);
            row.createCell(0).setCellValue(1);
            row.createCell(1).setCellValue(2);
            row.createCell(2).setCellFormula("A1+B1");
            row.createCell(3).setCellValue("Value");

            excelFile.copySheet(new CopySheetRequest(sheet, sheet2, false, 0));

            excelFile.save();
        }

        try (ExcelFile excelFile2 = openExcel(newFileName)) {
            Sheet sheet = excelFile2.getWorkBook().getSheet("TestSheet");
            Sheet sheet2 = excelFile2.getWorkBook().getSheet("TestSheet2");

            assertEquals(1, sheet.getRow(0).getCell(0).getNumericCellValue());
            assertEquals(2, sheet.getRow(0).getCell(1).getNumericCellValue());
            assertEquals("A1+B1", sheet.getRow(0).getCell(2).getCellFormula());
            assertEquals("Value", sheet.getRow(0).getCell(3).getStringCellValue());

            assertEquals(1, sheet2.getRow(0).getCell(0).getNumericCellValue());
            assertEquals(2, sheet2.getRow(0).getCell(1).getNumericCellValue());
            assertEquals("A1+B1", sheet2.getRow(0).getCell(2).getCellFormula());
            assertEquals("Value", sheet2.getRow(0).getCell(3).getStringCellValue());
        }
    }
    @Test
    void testGetCellWithNullSheet() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1)) {
            assertThrows(IllegalArgumentException.class, () -> excelFile.getCell(null, "A1"));
        }
    }

    @Test
    void testGetCellWithEmptySheet() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1)) {
            assertThrows(IllegalArgumentException.class, () -> excelFile.getCell("", "A1"));
        }
    }

    @Test
    void testGetCellWithNullAddress() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1)) {
            assertThrows(IllegalArgumentException.class, () -> excelFile.getCell("Sheet1", null));
        }
    }

    @Test
    void testGetCellWithEmptyAddress() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1)) {
            assertThrows(IllegalArgumentException.class, () -> excelFile.getCell("Sheet1", ""));
        }
    }

    @Test
    void testGetCellWithNegativeRow() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1)) {
            assertThrows(IllegalArgumentException.class, () -> excelFile.getCell("Sheet1", -1, 0));
        }
    }

    @Test
    void testGetCellWithNegativeCol() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1)) {
            assertThrows(IllegalArgumentException.class, () -> excelFile.getCell("Sheet1", 0, -1));
        }
    }

    @Test
    void deleteFirstLineContainingWithNullSheetNameInRequest() {
        assertThrows(IllegalArgumentException.class, () -> new DeleteFirstLineRequest(null, "test"));
    }

    @Test
    void deleteFirstLineContainingWithEmptySheetNameInRequest() {
        assertThrows(IllegalArgumentException.class, () -> new DeleteFirstLineRequest("", "test"));
    }

    @Test
    void deleteFirstLineContainingWithNullSearchValueInRequest() {
        assertThrows(IllegalArgumentException.class, () -> new DeleteFirstLineRequest("Sheet1", null));
    }

    @Test
    void testCopyRangeWithNullExcelOut() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1)) {
            assertThrows(IllegalArgumentException.class, () -> excelFile.copyRange(null, "Sheet1", "Sheet1", null));
        }
    }

    @Test
    void testCopyRangeWithNullSheetIn() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1);
             ExcelFile excelOut = createExcel("temp.xlsx")) {
            assertThrows(IllegalArgumentException.class, () -> excelFile.copyRange(excelOut, null, "Sheet1", null));
        }
    }

    @Test
    void testCopyRangeWithEmptySheetIn() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1);
             ExcelFile excelOut = createExcel("temp.xlsx")) {
            assertThrows(IllegalArgumentException.class, () -> excelFile.copyRange(excelOut, "", "Sheet1", null));
        }
    }

    @Test
    void testCopyRangeWithNullSheetOut() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1);
             ExcelFile excelOut = createExcel("temp.xlsx")) {
            assertThrows(IllegalArgumentException.class, () -> excelFile.copyRange(excelOut, "Sheet1", null, null));
        }
    }

    @Test
    void testCopyRangeWithEmptySheetOut() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1);
             ExcelFile excelOut = createExcel("temp.xlsx")) {
            assertThrows(IllegalArgumentException.class, () -> excelFile.copyRange(excelOut, "Sheet1", "", null));
        }
    }

    @Test
    void testCopyRangeWithoutTileRange() throws IOException {
        try (ExcelFile excelFile = openExcel(fileName1);
             ExcelFile excelOut = createExcel("temp.xlsx")) {
            assertThrows(IllegalStateException.class, () -> excelFile.copyRange(excelOut, "Sheet1", "Sheet1", null));
        }
    }

    @Test
    void copySheetWithNullRequest() throws IOException {
        try (ExcelFile excelFile = createExcel("temp.xlsx")) {
            assertThrows(IllegalArgumentException.class, () -> excelFile.copySheet(null));
        }
    }

    @Test
    void copySheetWithNullSourceSheetInRequest() throws IOException {
        try (ExcelFile excelFile = createExcel("temp.xlsx")) {
            Sheet sheetOut = excelFile.getWorkBook().createSheet("Out");
            assertThrows(IllegalArgumentException.class, () -> new CopySheetRequest(null, sheetOut, false, 0));
        }
    }

    @Test
    void copySheetWithNullTargetSheetInRequest() throws IOException {
        try (ExcelFile excelFile = createExcel("temp.xlsx")) {
            Sheet sheetIn = excelFile.getWorkBook().createSheet("In");
            assertThrows(IllegalArgumentException.class, () -> new CopySheetRequest(sheetIn, null, false, 0));
        }
    }

    @Test
    void copySheetWithNegativeOffsetInRequest() throws IOException {
        try (ExcelFile excelFile = createExcel("temp.xlsx")) {
            Sheet sheetIn = excelFile.getWorkBook().createSheet("In");
            Sheet sheetOut = excelFile.getWorkBook().createSheet("Out");
            assertThrows(IllegalArgumentException.class, () -> new CopySheetRequest(sheetIn, sheetOut, false, -1));
        }
    }
}