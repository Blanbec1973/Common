package org.heyner.common.infrastructure.excel;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFRangeCopier;

public class ExcelSheetCopier {
    private static final Logger logger = LogManager.getLogger(ExcelSheetCopier.class);
    /**
     * Copie une cellule d'une ligne à une autre.
     *
     * @param sourceCell La cellule source
     * @param destCell La cellule destination
     */
    public void copyCell(Cell sourceCell, Cell destCell) {
        if (sourceCell == null || destCell == null) {
            throw new IllegalArgumentException("Les cellules source et destination ne peuvent pas être null");
        }
        CellType cellType = sourceCell.getCellType();

        switch (cellType) {
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(sourceCell)) {
                    destCell.setCellValue(sourceCell.getDateCellValue());
                } else {
                    destCell.setCellValue(sourceCell.getNumericCellValue());
                }
            }
            case FORMULA -> destCell.setCellFormula(sourceCell.getCellFormula());
            case STRING -> destCell.setCellValue(sourceCell.getStringCellValue());
            case BLANK -> destCell.setBlank();
            case BOOLEAN -> destCell.setCellValue(sourceCell.getBooleanCellValue());
            default -> throw new IllegalArgumentException("Type de cellule non pris en charge : " + cellType);
        }
    }

    /**
     * Copie une plage de cellules entre deux feuilles Excel.
     *
     * @param inputSheet La feuille source
     * @param outputSheet La feuille destination
     * @param tileRange La plage de cellules à copier (identiques source et cible)
     *
     * @throws IllegalArgumentException si les paramètres sont invalides
     */
    public void copyRange(Sheet inputSheet, Sheet outputSheet, CellRangeAddress tileRange) {

        RangeCopier rangeCopier = new XSSFRangeCopier(inputSheet, outputSheet);
        rangeCopier.copyRange(tileRange, tileRange);
    }

    /**
     * Copie le contenu d'une feuille vers une autre.
     *
     * @param sheetIn La feuille source
     * @param sheetOut La feuille destination
     * @param ignoreFirstLine true pour ignorer la première ligne lors de la copie
     * @param rowOffset L'offset de ligne pour le départ de la copie
     * @return Le numéro de la dernière ligne copiée
     * @throws IllegalArgumentException si les paramètres sont invalides
     */
    public Integer copySheet(Sheet sheetIn, Sheet sheetOut, boolean ignoreFirstLine, int rowOffset) {
        if (sheetIn == null) {
            throw new IllegalArgumentException("La feuille source ne peut pas être null");
        }
        if (sheetOut == null) {
            throw new IllegalArgumentException("La feuille destination ne peut pas être null");
        }
        if (rowOffset < 0) {
            throw new IllegalArgumentException("L'offset de ligne doit être positif ou nul");
        }

        logger.info("Début du transfert de feuille : {}", sheetIn.getSheetName());
        int rowNum = rowOffset;
        for (Row sourceRow : sheetIn) {
            if ((sourceRow.getRowNum() == 0 && !ignoreFirstLine) || sourceRow.getRowNum() != 0) {
                logger.debug("Création de la ligne {}", rowNum);
                Row destRow = sheetOut.createRow(rowNum++);
                copyRow(sourceRow, destRow);
            }
        }
        return rowNum;
    }

    /**
     * Copie une ligne d'une feuille à une autre.
     *
     * @param sourceRow La ligne source
     * @param destRow La ligne destination
     */
    private void copyRow(Row sourceRow, Row destRow) {
        for (Cell sourceCell : sourceRow) {
            Cell destCell = destRow.createCell(sourceCell.getColumnIndex());
            copyCell(sourceCell, destCell);
        }
    }
}
