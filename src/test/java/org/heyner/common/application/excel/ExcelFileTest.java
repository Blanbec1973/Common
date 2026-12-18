package org.heyner.common.application.excel;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.heyner.common.application.model.CopySheetRequest;
import org.heyner.common.application.model.DeleteFirstLineRequest;
import org.heyner.common.shared.test.TestInitializerFactory;
import org.heyner.common.infrastructure.excel.ExcelConstants;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ExcelFileTest {
    private final String fileName1 = "target/temp-" + this.getClass().getSimpleName() + "/ClasseurTest.xlsx";
    private final String fileName2 = "target/temp-" + this.getClass().getSimpleName() + "/SuppressionLigne.xlsx";
    private final String newFileName = "target/temp-" + this.getClass().getSimpleName() + "/NewFile.xlsx";
    private final String notDeleteFileName = "target/temp-" + this.getClass().getSimpleName() + "/notDeleteFileName.xlsx";
    private final ExcelWorkbookFactory workbookFactory = new ExcelWorkbookFactory();

    private ExcelFile openExcel(String path) throws IOException {
        return (ExcelFile) workbookFactory.open(path);
    }

    private ExcelFile createExcel(String path) throws IOException {
        return (ExcelFile) workbookFactory.create(path);
    }

    @BeforeAll
    void beforeAll() throws IOException {
        TestInitializerFactory.action(this.getClass().getSimpleName());
    }

    @Test
    void testGetCellValue() {
        assertDoesNotThrow(() -> {
            try(ExcelFile excelFile = openExcel(fileName1)) {
                assertEquals("15", excelFile.getCellValue("Sheet1", "A1"));
                assertEquals("20", excelFile.getCellValue("Sheet1", "D5"));
                assertEquals(10,excelFile.getCell("Sheet1","D1").getNumericCellValue());
                assertEquals(20,excelFile.getCell("Sheet1",1,3).getNumericCellValue());
            }
        });

    }

    @Test
    void testDeleteLine() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName2)) {
                excelFile.deleteFirstLineContaining(new DeleteFirstLineRequest(ExcelConstants.DEFAULT_SHEET, ExcelConstants.AR_HISTORIC_HEADER));
                excelFile.save();
            }
        });

        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile2 = openExcel(fileName2)) {
                assertEquals("From Date", excelFile2.getCellValue(ExcelConstants.DEFAULT_SHEET, 0, 0));
            }
        });
    }

    @Test
    void notDeleteLine() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile=createExcel(notDeleteFileName)) {
                Sheet sheet = excelFile.createSheet("TestSheet");
                Row row = sheet.createRow(0);
                row.createCell(0).setCellValue("toto");
                row.createCell(1).setCellValue(1);
                row.createCell(2).setCellValue("toto");

                excelFile.deleteFirstLineContaining(new DeleteFirstLineRequest("TestSheet", "NotFound"));
                excelFile.save();
            }
        });

        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile2 = openExcel(notDeleteFileName)){
                Sheet sheet = excelFile2.getWorkBook().getSheet("TestSheet");

                assertEquals("toto",sheet.getRow(0).getCell(0).getStringCellValue());
                assertEquals(1,sheet.getRow(0).getCell(1).getNumericCellValue());
                assertEquals("toto",sheet.getRow(0).getCell(2).getStringCellValue());

            }
        });

    }
    @Test
    void testRowCount() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1))
            {
                assertEquals(5, excelFile.rowCount("Sheet1", 3));
            }
        });
    }

    @Test
    void testNewFile() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile=createExcel(newFileName)) {
                Sheet sheet = excelFile.createSheet("TestSheet");
                Sheet sheet2 = excelFile.createSheet("TestSheet2");
                Row row = sheet.createRow(0);
                row.createCell(0).setCellValue(1);
                row.createCell(1).setCellValue(2);
                row.createCell(2).setCellFormula("A1+B1");
                row.createCell(3).setCellValue("Value");

                excelFile.evaluateFormulaCell(row.getCell(2));
                excelFile.copySheet(new CopySheetRequest(sheet, sheet2, false, 0));
                excelFile.evaluateFormulaCell(excelFile.getWorkBook().getSheet("TestSheet2").getRow(0).getCell(2));

                excelFile.save();
            }
        });

        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile2 = openExcel(newFileName)){
                Sheet sheet = excelFile2.getWorkBook().getSheet("TestSheet");
                Sheet sheet2 = excelFile2.getWorkBook().getSheet("TestSheet2");

                assertEquals(1,sheet.getRow(0).getCell(0).getNumericCellValue());
                assertEquals(2,sheet.getRow(0).getCell(1).getNumericCellValue());
                assertEquals(3,sheet.getRow(0).getCell(2).getNumericCellValue());
                assertEquals("Value",sheet.getRow(0).getCell(3).getStringCellValue());

                assertEquals(1,sheet2.getRow(0).getCell(0).getNumericCellValue());
                assertEquals(2,sheet2.getRow(0).getCell(1).getNumericCellValue());
                assertEquals(3,sheet2.getRow(0).getCell(2).getNumericCellValue());
                assertEquals("Value",sheet2.getRow(0).getCell(3).getStringCellValue());

            }
        });
    }
    @Test
    void shouldThrowIOExceptionOnInvalidPath() {
        assertThrows(IOException.class, () -> openExcel("///invalid/path.xlsx"));
    }

    @Test
    void testOpenWithNullPath() {
        assertThrows(IllegalArgumentException.class, () -> openExcel(null));
    }

    @Test
    void testOpenWithEmptyPath() {
        assertThrows(IllegalArgumentException.class, () -> openExcel(""));
    }

    @Test
    void testCreateWithNullPath() {
        assertThrows(IllegalArgumentException.class, () -> createExcel(null));
    }

    @Test
    void testCreateWithEmptyPath() {
        assertThrows(IllegalArgumentException.class, () -> createExcel(""));
    }

    @Test
    void testGetCellWithNullSheet() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.getCell(null, "A1"));
            }
        });
    }

    @Test
    void testGetCellWithEmptySheet() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.getCell("", "A1"));
            }
        });
    }

    @Test
    void testGetCellWithNullAddress() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.getCell("Sheet1", null));
            }
        });
    }

    @Test
    void testGetCellWithEmptyAddress() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.getCell("Sheet1", ""));
            }
        });
    }

    @Test
    void testGetCellWithNegativeRow() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.getCell("Sheet1", -1, 0));
            }
        });
    }

    @Test
    void testGetCellWithNegativeCol() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.getCell("Sheet1", 0, -1));
            }
        });
    }

    @Test
    void testGetCellValueWithNullSheet() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.getCellValue(null, "A1"));
            }
        });
    }

    @Test
    void testGetCellValueWithEmptySheet() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.getCellValue("", "A1"));
            }
        });
    }

    @Test
    void testGetCellValueWithNullAddress() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.getCellValue("Sheet1", null));
            }
        });
    }

    @Test
    void testGetCellValueWithEmptyAddress() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.getCellValue("Sheet1", ""));
            }
        });
    }

    @Test
    void testGetCellValueWithNegativeRow() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.getCellValue("Sheet1", -1, 0));
            }
        });
    }

    @Test
    void testGetCellValueWithNegativeCol() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.getCellValue("Sheet1", 0, -1));
            }
        });
    }

    @Test
    void testEvaluateFormulaCellWithNull() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.evaluateFormulaCell(null));
            }
        });
    }

    @Test
    void deleteFirstLineContainingWithNullRequest() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.deleteFirstLineContaining(null));
            }
        });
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
    void deleteFirstLineContainingWithNonExistentSheet() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class,
                    () -> excelFile.deleteFirstLineContaining(new DeleteFirstLineRequest("SheetDoesNotExist", "value")));
            }
        });
    }

    @Test
    void testRemoveRowWithNullSheet() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.removeRow(null, 0));
            }
        });
    }

    @Test
    void testRemoveRowWithNegativeRowIndex() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                Sheet sheet = excelFile.getWorkBook().getSheet("Sheet1");
                assertThrows(IllegalArgumentException.class, () -> excelFile.removeRow((org.apache.poi.xssf.usermodel.XSSFSheet) sheet, -1));
            }
        });
    }

    @Test
    void testCopyRangeWithNullExcelOut() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.copyRange(null, "Sheet1", "Sheet1", null));
            }
        });
    }

    @Test
    void testCopyRangeWithNullSheetIn() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1);
                 ExcelFile excelOut = createExcel("temp.xlsx")) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.copyRange(excelOut, null, "Sheet1", null));
            }
        });
    }

    @Test
    void testCopyRangeWithEmptySheetIn() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1);
                 ExcelFile excelOut = createExcel("temp.xlsx")) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.copyRange(excelOut, "", "Sheet1", null));
            }
        });
    }

    @Test
    void testCopyRangeWithNullSheetOut() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1);
                 ExcelFile excelOut = createExcel("temp.xlsx")) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.copyRange(excelOut, "Sheet1", null, null));
            }
        });
    }

    @Test
    void testCopyRangeWithEmptySheetOut() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1);
                 ExcelFile excelOut = createExcel("temp.xlsx")) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.copyRange(excelOut, "Sheet1", "", null));
            }
        });
    }

    @Test
    void testCopyRangeWithoutTileRange() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1);
                 ExcelFile excelOut = createExcel("temp.xlsx")) {
                assertThrows(IllegalStateException.class, () -> excelFile.copyRange(excelOut, "Sheet1", "Sheet1", null));
            }
        });
    }

    @Test
    void testRowCountWithNullSheet() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.rowCount(null, 0));
            }
        });
    }

    @Test
    void testRowCountWithEmptySheet() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.rowCount("", 0));
            }
        });
    }

    @Test
    void testRowCountWithNegativeCol() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = openExcel(fileName1)) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.rowCount("Sheet1", -1));
            }
        });
    }

    @Test
    void testCreateSheetWithNullName() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = createExcel("temp.xlsx")) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.createSheet(null));
            }
        });
    }

    @Test
    void testCreateSheetWithEmptyName() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = createExcel("temp.xlsx")) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.createSheet(""));
            }
        });
    }

    @Test
    void copySheetWithNullRequest() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = createExcel("temp.xlsx")) {
                assertThrows(IllegalArgumentException.class, () -> excelFile.copySheet(null));
            }
        });
    }

    @Test
    void copySheetWithNullSourceSheetInRequest() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = createExcel("temp.xlsx")) {
                Sheet sheetOut = excelFile.createSheet("Out");
                assertThrows(IllegalArgumentException.class, () -> excelFile.copySheet(new CopySheetRequest(null, sheetOut, false, 0)));
            }
        });
    }

    @Test
    void copySheetWithNullTargetSheetInRequest() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = createExcel("temp.xlsx")) {
                Sheet sheetIn = excelFile.createSheet("In");
                assertThrows(IllegalArgumentException.class, () -> excelFile.copySheet(new CopySheetRequest(sheetIn, null, false, 0)));
            }
        });
    }

    @Test
    void copySheetWithNegativeOffsetInRequest() {
        assertDoesNotThrow(() -> {
            try (ExcelFile excelFile = createExcel("temp.xlsx")) {
                Sheet sheetIn = excelFile.createSheet("In");
                Sheet sheetOut = excelFile.createSheet("Out");
                assertThrows(IllegalArgumentException.class, () -> excelFile.copySheet(new CopySheetRequest(sheetIn, sheetOut, false, -1)));
            }
        });
    }
}