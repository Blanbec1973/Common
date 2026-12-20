package org.heyner.common.infrastructure.excel;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFFormulaEvaluator;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.heyner.common.application.model.DeleteFirstLineRequest;
import org.heyner.common.application.port.out.ExcelFilePort;
import org.heyner.common.shared.exception.ExcelWriteException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PoiExcelFileAdapter implements ExcelFilePort {
    private static final Logger logger = LogManager.getLogger(PoiExcelFileAdapter.class);
    private Workbook workbook;
    private XSSFFormulaEvaluator formulaEvaluator;
    private ExcelSheetModifier sheetModifier;
    private ExcelReader reader;
    private String fileName;
    
    @Override
    public void open(Path path) throws IOException {
        if (path == null || path.toString().trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin du fichier ne peut pas être null ou vide");
        }
       
        if (!Files.exists(path)) {
            throw new IOException("Le fichier spécifié n'existe pas : " + path);
        }

        File file = path.toFile();
        fileName = file.getAbsolutePath();
        logger.info("Ouverture du fichier existant {}", file.getAbsolutePath());
            try(FileInputStream fileInputStream = new FileInputStream(file)) {
                workbook = new XSSFWorkbook(fileInputStream);
            }
        
        formulaEvaluator = (XSSFFormulaEvaluator) workbook.getCreationHelper().createFormulaEvaluator();
        sheetModifier = new ExcelSheetModifier(workbook);
        reader = new ExcelReader(workbook);
        //writer = new ExcelWriter(workbook, name);
        //sheetCopier = new ExcelSheetCopier();
        //sheetModifier = new ExcelSheetModifier(workbook);
        //this.spreadSheetPort = spreadSheetPort;
    }

    @Override
    public void create(Path path) throws IOException {
        if (path == null || path.toString().trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin du fichier ne peut pas être null ou vide");
        }
       
        if (Files.exists(path)) {
            throw new IOException("Le fichier spécifié existe déjà : " + path);
        }
        File file = path.toFile();
        fileName = file.getAbsolutePath();
        logger.info("Création d'un nouveau classeur pour {}", file.getAbsolutePath());
        workbook = new XSSFWorkbook();
        
        formulaEvaluator = (XSSFFormulaEvaluator) workbook.getCreationHelper().createFormulaEvaluator();
        sheetModifier = new ExcelSheetModifier(workbook);
        reader = new ExcelReader(workbook);
    }

    @Override
    public void save() {
        try(FileOutputStream outputStream = new FileOutputStream(this.fileName)) {
            workbook.write(outputStream);
        } catch (IOException e) {
            logger.error("Error saving Excel file: {}", this.fileName, e);
            throw new ExcelWriteException("Unable to write Excel file: " + this.fileName, e);
        }
        logger.info("Saving OK for {}",this.fileName);
    }

    @Override
    public void close() throws IOException {
        workbook.close();
    }

    @Override
    public void copySheet(Path source, Path target) {
        // Implémentation technique avec Apache POI
    }

    @Override
    public void removeRow(String sheetName, int rowIndex) {
        if (sheetName == null || sheetName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la feuille ne peut pas être null ou vide");
        }
        if (rowIndex < 0) {
            throw new IllegalArgumentException("L'index de ligne doit être positif ou nul");
        }
        if (workbook == null) {
            throw new IllegalStateException("Aucun classeur n'est ouvert");
        }

        XSSFSheet sheet = (XSSFSheet) workbook.getSheet(sheetName);
        if (sheet == null) {
            throw new IllegalArgumentException("La feuille n'existe pas : " + sheetName);
        }
        sheetModifier.removeRow(sheet, rowIndex);
    }

    @Override
    public Integer rowCount(String sheetName, int colNum) {
        if (workbook == null) {
            throw new IllegalStateException("Aucun classeur n'est ouvert");
        }
        if (workbook.getSheet(sheetName) == null) {
            return null;
        }
        return reader.rowCount(sheetName, colNum);
    }

    @Override
    public String getCellValue(String sheetName, String address) {
        if (workbook == null) {
            throw new IllegalStateException("Aucun classeur n'est ouvert");
        }
        return reader.getCellValue(sheetName, address);
    }

    @Override
    public String getCellValue(String sheetName, int colNum, int rowNum) {
        if (workbook == null) {
            throw new IllegalStateException("Aucun classeur n'est ouvert");
        }
        return reader.getCellValue(sheetName, colNum, rowNum);
    }

    @Override
    public void deleteFirstLineContaining(DeleteFirstLineRequest request) {
        if (workbook == null) {
            throw new IllegalStateException("Aucun classeur n'est ouvert");
        }

        XSSFSheet sheet = (XSSFSheet) workbook.getSheet(request.sheetName());
        if (sheet == null) {
            throw new IllegalArgumentException("La feuille n'existe pas : " + request.sheetName());
        }

        sheetModifier.deleteFirstLineContaining(request);
    }

    @Override
    public void createSheet(String sheetName) {
        if (workbook == null) {
            throw new IllegalStateException("Aucun classeur n'est ouvert");
        }
        if (workbook.getSheet(sheetName) != null) {
            throw new IllegalArgumentException("La feuille existe déjà : " + sheetName);
        }
        sheetModifier.createSheet(workbook, sheetName);
    }

    @Override
    public void evaluateFormulaCell(String sheetName, int rowNum, int colNum) {
        if (workbook == null) {
            throw new IllegalStateException("Aucun classeur n'est ouvert");
        }

        XSSFSheet sheet = (XSSFSheet) workbook.getSheet(sheetName);
        if (sheet == null) {
            throw new IllegalArgumentException("La feuille n'existe pas : " + sheetName);
        }

        Row row = sheet.getRow(rowNum);
        if (row == null) {
            throw new IllegalArgumentException("La ligne n'existe pas : " + rowNum);
        }
        Cell cell = row.getCell(colNum);
        if (cell == null) {
            throw new IllegalArgumentException("La cellule n'existe pas aux coordonnées indiquées");
        }
        formulaEvaluator.evaluateFormulaCell(cell);
    }
}