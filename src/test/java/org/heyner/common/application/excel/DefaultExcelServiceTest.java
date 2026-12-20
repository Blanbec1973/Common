package org.heyner.common.application.excel;

import org.heyner.common.application.port.out.ExcelFilePort;
import org.heyner.common.application.model.DeleteFirstLineRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultExcelServiceTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void rowCountRejectsNullOrBlankSheetNameBeforeCallingPort(String sheetName) {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertThrows(IllegalArgumentException.class, () -> service.rowCount(sheetName, 0));
        assertFalse(port.rowCountCalled);
    }

    @Test
    void rowCountRejectsNegativeColumnBeforeCallingPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertThrows(IllegalArgumentException.class, () -> service.rowCount("Data", -1));
        assertFalse(port.rowCountCalled);
    }

    @Test
    void rowCountDelegatesValidRequestToPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        port.rowCountResult = 3;
        DefaultExcelService service = new DefaultExcelService(port);

        assertEquals(3, service.rowCount("Data", 2));
        assertTrue(port.rowCountCalled);
        assertEquals("Data", port.sheetName);
        assertEquals(2, port.columnIndex);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void getCellValueByAddressRejectsNullOrBlankSheetNameBeforeCallingPort(String sheetName) {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertThrows(IllegalArgumentException.class, () -> service.getCellValue(sheetName, "A1"));
        assertFalse(port.getCellValueByAddressCalled);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void getCellValueByAddressRejectsNullOrBlankAddressBeforeCallingPort(String address) {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertThrows(IllegalArgumentException.class, () -> service.getCellValue("Data", address));
        assertFalse(port.getCellValueByAddressCalled);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void getCellValueByCoordinatesRejectsNullOrBlankSheetNameBeforeCallingPort(String sheetName) {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertThrows(IllegalArgumentException.class, () -> service.getCellValue(sheetName, 0, 0));
        assertFalse(port.getCellValueByCoordinatesCalled);
    }

    @Test
    void getCellValueByCoordinatesRejectsNegativeColumnBeforeCallingPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertThrows(IllegalArgumentException.class, () -> service.getCellValue("Data", -1, 0));
        assertFalse(port.getCellValueByCoordinatesCalled);
    }

    @Test
    void getCellValueByCoordinatesRejectsNegativeRowBeforeCallingPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertThrows(IllegalArgumentException.class, () -> service.getCellValue("Data", 0, -1));
        assertFalse(port.getCellValueByCoordinatesCalled);
    }

    @Test
    void getCellValueByAddressDelegatesValidRequestToPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertEquals("cell value", service.getCellValue("Data", "B2"));
        assertTrue(port.getCellValueByAddressCalled);
        assertEquals("Data", port.sheetName);
        assertEquals("B2", port.address);
    }

    @Test
    void getCellValueByCoordinatesDelegatesValidRequestToPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertEquals("cell value", service.getCellValue("Data", 1, 2));
        assertTrue(port.getCellValueByCoordinatesCalled);
        assertEquals("Data", port.sheetName);
        assertEquals(1, port.columnIndex);
        assertEquals(2, port.rowIndex);
    }

    @Test
    void deleteFirstLineContainingRejectsNullRequestBeforeCallingPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertThrows(IllegalArgumentException.class, () -> service.deleteFirstLineContaining(null));
        assertFalse(port.deleteFirstLineContainingCalled);
    }

    @Test
    void deleteFirstLineContainingRejectsBlankSearchValueBeforeCallingPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);
        DeleteFirstLineRequest request = new DeleteFirstLineRequest("Data", "  ");

        assertThrows(IllegalArgumentException.class, () -> service.deleteFirstLineContaining(request));
        assertFalse(port.deleteFirstLineContainingCalled);
    }

    @Test
    void deleteFirstLineContainingDelegatesValidRequestToPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);
        DeleteFirstLineRequest request = new DeleteFirstLineRequest("Data", "header");

        service.deleteFirstLineContaining(request);

        assertTrue(port.deleteFirstLineContainingCalled);
        assertSame(request, port.deleteFirstLineRequest);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void createSheetRejectsNullOrBlankNameBeforeCallingPort(String sheetName) {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertThrows(IllegalArgumentException.class, () -> service.createSheet(sheetName));
        assertFalse(port.createSheetCalled);
    }

    @Test
    void createSheetDelegatesNameToPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        service.createSheet("Data");

        assertTrue(port.createSheetCalled);
        assertEquals("Data", port.createdSheetName);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void evaluateFormulaCellRejectsNullOrBlankSheetNameBeforeCallingPort(String sheetName) {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertThrows(IllegalArgumentException.class, () -> service.evaluateFormulaCell(sheetName, 0, 0));
        assertFalse(port.evaluateFormulaCellCalled);
    }

    @Test
    void evaluateFormulaCellRejectsNegativeRowBeforeCallingPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertThrows(IllegalArgumentException.class, () -> service.evaluateFormulaCell("Data", -1, 0));
        assertFalse(port.evaluateFormulaCellCalled);
    }

    @Test
    void evaluateFormulaCellRejectsNegativeColumnBeforeCallingPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        assertThrows(IllegalArgumentException.class, () -> service.evaluateFormulaCell("Data", 0, -1));
        assertFalse(port.evaluateFormulaCellCalled);
    }

    @Test
    void evaluateFormulaCellDelegatesCoordinatesToPort() {
        RecordingExcelFilePort port = new RecordingExcelFilePort();
        DefaultExcelService service = new DefaultExcelService(port);

        service.evaluateFormulaCell("Data", 4, 2);

        assertTrue(port.evaluateFormulaCellCalled);
        assertEquals("Data", port.formulaSheetName);
        assertEquals(4, port.formulaRowNum);
        assertEquals(2, port.formulaColNum);
    }

    private static final class RecordingExcelFilePort implements ExcelFilePort {
        private boolean rowCountCalled;
        private boolean getCellValueByAddressCalled;
        private boolean getCellValueByCoordinatesCalled;
        private boolean deleteFirstLineContainingCalled;
        private boolean createSheetCalled;
        private String sheetName;
        private String address;
        private String createdSheetName;
        private String formulaSheetName;
        private int columnIndex;
        private int rowIndex;
        private int formulaRowNum;
        private int formulaColNum;
        private Integer rowCountResult;
        private DeleteFirstLineRequest deleteFirstLineRequest;
        private boolean evaluateFormulaCellCalled;

        @Override
        public void open(Path path) {
            // No-op for testing
        }

        @Override
        public void create(Path path) {
            // No-op for testing
        }

        @Override
        public void save() {
            // No-op for testing
        }

        @Override
        public void close() {
            // No-op for testing
        }

        @Override
        public Integer rowCount(String sheetName, int colNum) {
            rowCountCalled = true;
            this.sheetName = sheetName;
            columnIndex = colNum;
            return rowCountResult;
        }

        @Override
        public void copySheet(Path source, Path target) {
            // No-op for testing
        }

        @Override
        public void removeRow(String sheetName, int rowIndex) {
            // No-op for testing
        }

        @Override
        public void deleteFirstLineContaining(DeleteFirstLineRequest request) {
            deleteFirstLineContainingCalled = true;
            deleteFirstLineRequest = request;
        }

        @Override
        public String getCellValue(String sheetName, String address) {
            getCellValueByAddressCalled = true;
            this.sheetName = sheetName;
            this.address = address;
            return "cell value";
        }

        @Override
        public String getCellValue(String sheetName, int colNum, int rowNum) {
            getCellValueByCoordinatesCalled = true;
            this.sheetName = sheetName;
            columnIndex = colNum;
            rowIndex = rowNum;
            return "cell value";
        }

        @Override
        public void createSheet(String sheetName) {
            createSheetCalled = true;
            createdSheetName = sheetName;
        }

        @Override
        public void evaluateFormulaCell(String sheetName, int rowNum, int colNum) {
            evaluateFormulaCellCalled = true;
            formulaSheetName = sheetName;
            formulaRowNum = rowNum;
            formulaColNum = colNum;
        }
    }
}
