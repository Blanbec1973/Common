package org.heyner.common.infrastructure.excel;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.heyner.common.application.model.DeleteFirstLineRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PoiExcelFileAdapterTest {

    @TempDir
    Path tempDir;

    @Test
    void openAndSavePreservesWorkbookContents() throws Exception {
        Path path = tempDir.resolve("existing.xlsx");
        createWorkbookFixture(path, "value");

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);
            adapter.save();
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook(path.toFile())) {
            assertEquals("value", workbook.getSheet("Data").getRow(0).getCell(0).getStringCellValue());
        }
    }

    @Test
    void createAndSaveCreatesWorkbookOnDisk() throws Exception {
        Path path = tempDir.resolve("created.xlsx");

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.create(path);
            adapter.save();
        }

        assertTrue(Files.exists(path));
        try (XSSFWorkbook workbook = new XSSFWorkbook(path.toFile())) {
            assertEquals(0, workbook.getNumberOfSheets());
        }
    }

    @Test
    void createSheetAddsSheetToWorkbookAndSavesIt() throws Exception {
        Path path = tempDir.resolve("create-sheet.xlsx");

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.create(path);
            adapter.createSheet("Data");
            adapter.save();
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook(path.toFile())) {
            assertEquals(1, workbook.getNumberOfSheets());
            assertEquals("Data", workbook.getSheetAt(0).getSheetName());
        }
    }

    @Test
    void createSheetRejectsDuplicateName() throws IOException {
        Path path = tempDir.resolve("duplicate-sheet.xlsx");

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.create(path);
            adapter.createSheet("Data");

            assertThrows(IllegalArgumentException.class, () -> adapter.createSheet("Data"));
        }
    }

    @Test
    void createSheetRejectsCallWhenWorkbookIsNotOpen() {
        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();

        assertThrows(IllegalStateException.class, () -> adapter.createSheet("Data"));
    }

    @Test
    void evaluateFormulaCellStoresCalculatedValue() throws Exception {
        Path path = tempDir.resolve("formula.xlsx");
        createFormulaWorkbookFixture(path);

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);
            adapter.evaluateFormulaCell("Data", 0, 2);
            adapter.save();
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook(path.toFile())) {
            assertEquals("A1+B1", workbook.getSheet("Data").getRow(0).getCell(2).getCellFormula());
            assertEquals(5.0, workbook.getSheet("Data").getRow(0).getCell(2).getNumericCellValue(), 0.001);
        }
    }

    @Test
    void evaluateFormulaCellRejectsCallWhenWorkbookIsNotOpen() {
        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();

        assertThrows(IllegalStateException.class, () -> adapter.evaluateFormulaCell("Data", 0, 0));
    }

    @Test
    void evaluateFormulaCellRejectsMissingSheet() throws IOException {
        Path path = tempDir.resolve("formula-missing-sheet.xlsx");
        createFormulaWorkbookFixture(path);

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);
            assertThrows(IllegalArgumentException.class, () -> adapter.evaluateFormulaCell("Missing", 0, 0));
        }
    }

    @Test
    void evaluateFormulaCellRejectsMissingRow() throws IOException {
        Path path = tempDir.resolve("formula-missing-row.xlsx");
        createFormulaWorkbookFixture(path);

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);
            assertThrows(IllegalArgumentException.class, () -> adapter.evaluateFormulaCell("Data", 1, 0));
        }
    }

    @Test
    void evaluateFormulaCellRejectsMissingCell() throws IOException {
        Path path = tempDir.resolve("formula-missing-cell.xlsx");
        createFormulaWorkbookFixture(path);

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);
            assertThrows(IllegalArgumentException.class, () -> adapter.evaluateFormulaCell("Data", 0, 3));
        }
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void openRejectsNullOrBlankPath(String path) {
        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();
        assertThrows(IllegalArgumentException.class,
                () -> adapter.open(path == null ? null : Path.of(path)));
    }

    @Test
    void openRejectsMissingFile() {
        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();
        assertThrows(IOException.class, () -> adapter.open(tempDir.resolve("missing.xlsx")));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void createRejectsNullOrBlankPath(String path) {
        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();
        assertThrows(IllegalArgumentException.class,
                () -> adapter.create(path == null ? null : Path.of(path)));
    }

    @Test
    void createRejectsExistingFile() throws IOException {
        Path path = Files.createFile(tempDir.resolve("existing.xlsx"));

        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();
        assertThrows(IOException.class, () -> adapter.create(path));
    }

    @Test
    void removeRowShiftsFollowingRowsAndSavesChange() throws Exception {
        Path path = tempDir.resolve("rows.xlsx");
        createWorkbookFixture(path, "first", "removed", "last");

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);
            adapter.removeRow("Data", 1);
            adapter.save();
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook(path.toFile())) {
            assertEquals("first", workbook.getSheet("Data").getRow(0).getCell(0).getStringCellValue());
            assertEquals("last", workbook.getSheet("Data").getRow(1).getCell(0).getStringCellValue());
            assertNull(workbook.getSheet("Data").getRow(2));
        }
    }

    @Test
    void removeRowDeletesLastRow() throws Exception {
        Path path = tempDir.resolve("last-row.xlsx");
        createWorkbookFixture(path, "first", "last");

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);
            adapter.removeRow("Data", 1);
            adapter.save();
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook(path.toFile())) {
            assertEquals("first", workbook.getSheet("Data").getRow(0).getCell(0).getStringCellValue());
            assertNull(workbook.getSheet("Data").getRow(1));
        }
    }

    @Test
    void removeRowRejectsMissingSheet() throws IOException {
        Path path = tempDir.resolve("missing-sheet.xlsx");
        createWorkbookFixture(path, "value");

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);
            assertThrows(IllegalArgumentException.class, () -> adapter.removeRow("Missing", 0));
        }
    }

    @Test
    void removeRowRejectsNegativeIndex() {
        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();
        assertThrows(IllegalArgumentException.class, () -> adapter.removeRow("Data", -1));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void removeRowRejectsNullOrBlankSheetName(String sheetName) {
        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();
        assertThrows(IllegalArgumentException.class, () -> adapter.removeRow(sheetName, 0));
    }

    @Test
    void deleteFirstLineContainingDeletesMatchingFirstRowAndSavesChange() throws Exception {
        Path path = tempDir.resolve("delete-first-line.xlsx");
        createWorkbookFixture(path, "header", "first data row", "second data row");

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);
            adapter.deleteFirstLineContaining(new DeleteFirstLineRequest("Data", "header"));
            adapter.save();
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook(path.toFile())) {
            assertEquals("first data row", workbook.getSheet("Data").getRow(0).getCell(0).getStringCellValue());
            assertEquals("second data row", workbook.getSheet("Data").getRow(1).getCell(0).getStringCellValue());
            assertNull(workbook.getSheet("Data").getRow(2));
        }
    }

    @Test
    void deleteFirstLineContainingLeavesFirstRowWhenSearchValueDoesNotMatch() throws Exception {
        Path path = tempDir.resolve("delete-first-line-no-match.xlsx");
        createWorkbookFixture(path, "not the header", "first data row");

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);
            adapter.deleteFirstLineContaining(new DeleteFirstLineRequest("Data", "header"));
            adapter.save();
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook(path.toFile())) {
            assertEquals("not the header", workbook.getSheet("Data").getRow(0).getCell(0).getStringCellValue());
            assertEquals("first data row", workbook.getSheet("Data").getRow(1).getCell(0).getStringCellValue());
        }
    }

    @Test
    void deleteFirstLineContainingRejectsMissingSheet() throws IOException {
        Path path = tempDir.resolve("delete-first-line-missing-sheet.xlsx");
        createWorkbookFixture(path, "header");

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);
            assertThrows(IllegalArgumentException.class,
                    () -> adapter.deleteFirstLineContaining(new DeleteFirstLineRequest("Missing", "header")));
        }
    }

    @Test
    void deleteFirstLineContainingRejectsCallWhenWorkbookIsNotOpen() {
        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();

        assertThrows(IllegalStateException.class,
                () -> adapter.deleteFirstLineContaining(new DeleteFirstLineRequest("Data", "header")));
    }

    @Test
    void rowCountCountsOnlyNonBlankCellsInColumn() throws Exception {
        Path path = tempDir.resolve("row-count.xlsx");
        createRowCountFixture(path);

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);

            assertEquals(2, adapter.rowCount("Data", 1));
        }
    }

    @Test
    void rowCountReturnsNullForMissingSheet() throws IOException {
        Path path = tempDir.resolve("missing-row-count-sheet.xlsx");
        createWorkbookFixture(path, "value");

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);

            assertNull(adapter.rowCount("Missing", 0));
        }
    }

    @Test
    void rowCountRejectsCallWhenWorkbookIsNotOpen() {
        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();

        assertThrows(IllegalStateException.class, () -> adapter.rowCount("Data", 0));
    }

    @Test
    void getCellValueReadsCellsByAddressAndCoordinates() throws Exception {
        Path path = tempDir.resolve("cell-values.xlsx");
        createCellValueFixture(path);

        try (PoiExcelFileAdapter adapter = new PoiExcelFileAdapter()) {
            adapter.open(path);

            assertEquals("by address", adapter.getCellValue("Data", "A1"));
            assertEquals("by coordinates", adapter.getCellValue("Data", 1, 1));
        }
    }

    @Test
    void getCellValueRejectsCallWhenWorkbookIsNotOpen() {
        PoiExcelFileAdapter adapter = new PoiExcelFileAdapter();

        assertThrows(IllegalStateException.class, () -> adapter.getCellValue("Data", "A1"));
        assertThrows(IllegalStateException.class, () -> adapter.getCellValue("Data", 0, 0));
    }

    private void createWorkbookFixture(Path path, String... rowValues) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             OutputStream outputStream = Files.newOutputStream(path)) {
            Sheet sheet = workbook.createSheet("Data");
            for (int rowIndex = 0; rowIndex < rowValues.length; rowIndex++) {
                sheet.createRow(rowIndex)
                        .createCell(0)
                        .setCellValue(rowValues[rowIndex]);
            }
            workbook.write(outputStream);
        }
    }

    private void createCellValueFixture(Path path) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             OutputStream outputStream = Files.newOutputStream(path)) {
            Sheet sheet = workbook.createSheet("Data");
            sheet.createRow(0).createCell(0).setCellValue("by address");
            sheet.createRow(1).createCell(1).setCellValue("by coordinates");
            workbook.write(outputStream);
        }
    }

    private void createFormulaWorkbookFixture(Path path) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             OutputStream outputStream = Files.newOutputStream(path)) {
            Sheet sheet = workbook.createSheet("Data");
            sheet.createRow(0).createCell(0).setCellValue(2);
            sheet.getRow(0).createCell(1).setCellValue(3);
            sheet.getRow(0).createCell(2).setCellFormula("A1+B1");
            workbook.write(outputStream);
        }
    }

    private void createRowCountFixture(Path path) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             OutputStream outputStream = Files.newOutputStream(path)) {
            Sheet sheet = workbook.createSheet("Data");
            sheet.createRow(0).createCell(1).setCellValue("first");
            sheet.createRow(1).createCell(1).setBlank();
            sheet.createRow(2).createCell(1).setCellValue(10);
            sheet.createRow(3).createCell(0).setCellValue("other column");
            workbook.write(outputStream);
        }
    }
}
