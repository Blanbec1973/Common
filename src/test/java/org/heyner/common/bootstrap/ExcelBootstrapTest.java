package org.heyner.common.bootstrap;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.heyner.common.api.ExcelService;
import org.heyner.common.application.model.DeleteFirstLineRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExcelBootstrapTest {

    @TempDir
    Path tempDir;

    @Test
    void createWorkbookReturnsServiceBoundToSavedWorkbook() throws IOException {
        Path path = tempDir.resolve("created.xlsx");

        try (ExcelService workbook = ExcelBootstrap.createWorkbook(path)) {
            workbook.save();
        }

        assertTrue(Files.exists(path));
    }

    @Test
    void openReturnsServiceForExistingWorkbook() throws IOException {
        Path path = tempDir.resolve("existing.xlsx");
        try (ExcelService workbook = ExcelBootstrap.createWorkbook(path)) {
            workbook.save();
        }

        try (ExcelService workbook = ExcelBootstrap.open(path)) {
            workbook.save();
        }
    }

    @Test
    void openRejectsMissingWorkbook() {
        Path path = tempDir.resolve("missing.xlsx");

        assertThrows(IOException.class, () -> ExcelBootstrap.open(path));
    }

    @Test
    void createSheetIsAvailableThroughPublicService() throws Exception {
        Path path = tempDir.resolve("create-sheet.xlsx");

        try (ExcelService excel = ExcelBootstrap.createWorkbook(path)) {
            excel.createSheet("Data");
            excel.save();
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook(path.toFile())) {
            assertEquals(1, workbook.getNumberOfSheets());
            assertEquals("Data", workbook.getSheetAt(0).getSheetName());
        }
    }

    @Test
    void createWorkbookRejectsExistingFile() throws IOException {
        Path path = tempDir.resolve("existing.xlsx");
        Files.createFile(path);

        assertThrows(IOException.class, () -> ExcelBootstrap.createWorkbook(path));
    }

    @Test
    void removeRowIsAvailableThroughPublicService() throws Exception {
        Path path = tempDir.resolve("rows.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             OutputStream outputStream = Files.newOutputStream(path)) {
            workbook.createSheet("Data").createRow(0).createCell(0).setCellValue("first");
            workbook.getSheet("Data").createRow(1).createCell(0).setCellValue("remove");
            workbook.getSheet("Data").createRow(2).createCell(0).setCellValue("last");
            workbook.write(outputStream);
        }

        try (ExcelService excel = ExcelBootstrap.open(path)) {
            excel.removeRow("Data", 1);
            excel.save();
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook(path.toFile())) {
            assertEquals("last", workbook.getSheet("Data").getRow(1).getCell(0).getStringCellValue());
        }
    }

    @Test
    void deleteFirstLineContainingIsAvailableThroughPublicService() throws Exception {
        Path path = tempDir.resolve("delete-first-line.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             OutputStream outputStream = Files.newOutputStream(path)) {
            workbook.createSheet("Data").createRow(0).createCell(0).setCellValue("header");
            workbook.getSheet("Data").createRow(1).createCell(0).setCellValue("first data row");
            workbook.write(outputStream);
        }

        try (ExcelService excel = ExcelBootstrap.open(path)) {
            excel.deleteFirstLineContaining(new DeleteFirstLineRequest("Data", "header"));
            excel.save();
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook(path.toFile())) {
            assertEquals("first data row", workbook.getSheet("Data").getRow(0).getCell(0).getStringCellValue());
            assertNull(workbook.getSheet("Data").getRow(1));
        }
    }

    @Test
    void rowCountIsAvailableThroughPublicService() throws Exception {
        Path path = tempDir.resolve("row-count.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             OutputStream outputStream = Files.newOutputStream(path)) {
            workbook.createSheet("Data").createRow(0).createCell(1).setCellValue("first");
            workbook.getSheet("Data").createRow(1).createCell(1).setBlank();
            workbook.getSheet("Data").createRow(2).createCell(1).setCellValue("last");
            workbook.write(outputStream);
        }

        try (ExcelService excel = ExcelBootstrap.open(path)) {
            assertEquals(2, excel.rowCount("Data", 1));
        }
    }

    @Test
    void getCellValueIsAvailableThroughPublicService() throws Exception {
        Path path = tempDir.resolve("cell-values.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             OutputStream outputStream = Files.newOutputStream(path)) {
            workbook.createSheet("Data").createRow(0).createCell(0).setCellValue("by address");
            workbook.getSheet("Data").createRow(1).createCell(1).setCellValue("by coordinates");
            workbook.write(outputStream);
        }

        try (ExcelService excel = ExcelBootstrap.open(path)) {
            assertEquals("by address", excel.getCellValue("Data", "A1"));
            assertEquals("by coordinates", excel.getCellValue("Data", 1, 1));
        }
    }

    @Test
    void evaluateFormulaCellIsAvailableThroughPublicService() throws Exception {
        Path path = tempDir.resolve("formula.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             OutputStream outputStream = Files.newOutputStream(path)) {
            workbook.createSheet("Data").createRow(0).createCell(0).setCellValue(2);
            workbook.getSheet("Data").getRow(0).createCell(1).setCellValue(3);
            workbook.getSheet("Data").getRow(0).createCell(2).setCellFormula("A1+B1");
            workbook.write(outputStream);
        }

        try (ExcelService excel = ExcelBootstrap.open(path)) {
            excel.evaluateFormulaCell("Data", 0, 2);
            excel.save();
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook(path.toFile())) {
            assertEquals(5.0, workbook.getSheet("Data").getRow(0).getCell(2).getNumericCellValue(), 0.001);
        }
    }
}
