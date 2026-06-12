package org.heyner.common.application.excel;

import org.heyner.common.application.port.in.WorkbookLifecycleUseCase;
import org.heyner.common.shared.test.TestInitializerFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ExcelWorkbookFactoryTest {
    private final ExcelWorkbookFactory workbookFactory = new ExcelWorkbookFactory();
    private final String baseDir = "target/temp-" + this.getClass().getSimpleName();
    private final String existingFile = baseDir + "/ClasseurTest.xlsx";

    @BeforeAll
    void beforeAll() throws IOException {
        TestInitializerFactory.action(this.getClass().getSimpleName());
    }

    @Test
    void openReturnsWorkbookWhenFileExists() {
        try (WorkbookLifecycleUseCase workbook = workbookFactory.open(existingFile)) {
            assertNotNull(workbook);
        } catch (IOException e) {
            fail(e.getMessage());
        }
    }

    @Test
    void createReturnsWorkbookWhenFileDoesNotExist() {
        String newFile = baseDir + "/FactoryCreate.xlsx";
        try {
            Files.deleteIfExists(Path.of(newFile));
        } catch (IOException e) {
            fail(e.getMessage());
        }

        try (WorkbookLifecycleUseCase workbook = workbookFactory.create(newFile)) {
            assertNotNull(workbook);
        } catch (IOException e) {
            fail(e.getMessage());
        }
    }

    @Test
    void createThenSaveCreatesFileOnDisk() {
        String newFile = baseDir + "/FactoryCreateAndSave.xlsx";
        try {
            Files.deleteIfExists(Path.of(newFile));
        } catch (IOException e) {
            fail(e.getMessage());
        }

        try (WorkbookLifecycleUseCase workbook = workbookFactory.create(newFile)) {
            workbook.save();
        } catch (IOException e) {
            fail(e.getMessage());
        }

        assertTrue(Files.exists(Path.of(newFile)));
    }

    @Test
    void openThrowsIllegalArgumentExceptionWhenPathIsNull() {
        assertThrows(IllegalArgumentException.class, () -> workbookFactory.open(null));
    }

    @Test
    void openThrowsIllegalArgumentExceptionWhenPathIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> workbookFactory.open("   "));
    }

    @Test
    void openThrowsIOExceptionWhenFileDoesNotExist() {
        assertThrows(IOException.class, () -> workbookFactory.open(baseDir + "/DoesNotExist.xlsx"));
    }

    @Test
    void createThrowsIllegalArgumentExceptionWhenPathIsNull() {
        assertThrows(IllegalArgumentException.class, () -> workbookFactory.create(null));
    }

    @Test
    void createThrowsIllegalArgumentExceptionWhenPathIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> workbookFactory.create("  "));
    }

    @Test
    void createThrowsIOExceptionWhenFileAlreadyExists() {
        assertThrows(IOException.class, () -> workbookFactory.create(existingFile));
    }
}

