package org.heyner.common.application.excel;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.heyner.common.application.model.CopySheetRequest;
import org.heyner.common.infrastructure.excel.ExcelSheetCopier;
import org.heyner.common.shared.exception.ExcelWriteException;
import org.heyner.common.infrastructure.excel.ExcelReader;
import org.heyner.common.infrastructure.excel.ExcelWriter;
import org.heyner.common.shared.Messages;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * Classe principale pour la manipulation des fichiers Excel (.xlsx).
 * Fournit des fonctionnalités de lecture, écriture et manipulation avancée des feuilles Excel.
 * Implémente AutoCloseable pour une gestion automatique des ressources.
 *
 * @author Projet Common
 * @version 4.0
 * @since 3.0
 */
@SuppressWarnings("unused")
public class ExcelFile implements AutoCloseable {
    private static final Logger logger = LogManager.getLogger(ExcelFile.class);
    private final Workbook workbook;
    private final ExcelReader reader;
    private final ExcelWriter writer;
    private final ExcelSheetCopier sheetCopier;


    /**
     * Constructeur package-privé pour l'initialisation interne.
     *
     * @param name Le nom/chemin du fichier
     * @param openIfExists true pour ouvrir un fichier existant, false pour en créer un nouveau
     * @throws IOException en cas d'erreur d'E/S
     */
    ExcelFile(String name, boolean openIfExists) throws IOException {
        File file = new File(name);
        if (openIfExists && file.exists()) {
            logger.info("Ouverture du fichier existant {}", name);
            try(FileInputStream fileInputStream = new FileInputStream(name)) {
                workbook = new XSSFWorkbook(fileInputStream);
            }
        } else {
            logger.info("Création d'un nouveau classeur pour {}", name);
            workbook = new XSSFWorkbook();
        }
        reader = new ExcelReader(workbook);
        writer = new ExcelWriter(workbook, name);
        sheetCopier = new ExcelSheetCopier();
    }

    /**
     * Sauvegarde le fichier Excel sur le disque.
     *
     * @throws ExcelWriteException en cas d'erreur d'écriture
     */
    public void save() throws ExcelWriteException {
        writer.save();
    }

    /**
     * Récupère une cellule par son adresse (ex: "A1").
     *
     * @param sheet Le nom de la feuille
     * @param address L'adresse de la cellule (ex: "A1", "B2")
     * @return La cellule correspondante, ou null si elle n'existe pas
     * @throws IllegalArgumentException si les paramètres sont invalides
     */
    public Cell getCell(String sheet, String address) {
        if (sheet == null || sheet.trim().isEmpty()) {
            throw new IllegalArgumentException(Messages.NULL_OU_VIDE);
        }
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("L'adresse de la cellule ne peut pas être null ou vide");
        }
        return reader.getCell(sheet, address);
    }

    /**
     * Récupère une cellule par ses coordonnées numériques.
     *
     * @param sheet Le nom de la feuille
     * @param rowNum Le numéro de ligne (0-indexé)
     * @param colNum Le numéro de colonne (0-indexé)
     * @return La cellule correspondante, ou null si elle n'existe pas
     * @throws IllegalArgumentException si les paramètres sont invalides
     */
    Cell getCell(String sheet, int rowNum, int colNum) {
        if (sheet == null || sheet.trim().isEmpty()) {
            throw new IllegalArgumentException(Messages.NULL_OU_VIDE);
        }
        if (rowNum < 0 || colNum < 0) {
            throw new IllegalArgumentException("Les numéros de ligne et colonne doivent être positifs ou nuls");
        }
        return reader.getCell(sheet, rowNum, colNum);
    }

    /**
     * Retourne le workbook Apache POI sous-jacent.
     *
     * @return Le workbook POI
     */
    public Workbook getWorkBook() {
        return workbook;
    }

    /**
     * Copie une plage de cellules entre deux fichiers Excel.
     *
     * @param excelOut Le fichier Excel de destination
     * @param sheetIn Le nom de la feuille source
     * @param sheetOut Le nom de la feuille destination
     * @throws IllegalArgumentException si les paramètres sont invalides
     */
    public void copyRange(ExcelFile excelOut, String sheetIn, String sheetOut, CellRangeAddress tileRange) {
        if (excelOut == null) {
            throw new IllegalArgumentException("Le fichier Excel de destination ne peut pas être null");
        }
        if (sheetIn == null || sheetIn.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la feuille source ne peut pas être null ou vide");
        }
        if (sheetOut == null || sheetOut.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la feuille destination ne peut pas être null ou vide");
        }
        if (tileRange == null) {
            throw new IllegalStateException("La plage de cellules (tileRange) doit être défini avant la copie");
        }

        sheetCopier.copyRange(this.getWorkBook().getSheet(sheetIn), excelOut.getWorkBook().getSheet(sheetOut), tileRange);
    }

    /**
     * Ferme le fichier Excel et libère les ressources.
     *
     */
    public void close() throws IOException {
        workbook.close();
    }

    /**
     * Copie le contenu d'une feuille vers une autre.
     *
     * @param request Les paramètres de copie de la feuille
     * @return Le numéro de la dernière ligne copiée
     * @throws IllegalArgumentException si les paramètres sont invalides
     */
    public Integer copySheet(CopySheetRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La requête de copie de feuille ne peut pas être null");
        }
        return sheetCopier.copySheet(request);

    }

}

