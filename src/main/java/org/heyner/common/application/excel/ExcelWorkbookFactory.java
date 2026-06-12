package org.heyner.common.application.excel;

import org.heyner.common.application.port.in.WorkbookFactoryUseCase;
import org.heyner.common.application.port.in.WorkbookLifecycleUseCase;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ExcelWorkbookFactory implements WorkbookFactoryUseCase {

    /**
     * Ouvre un fichier Excel existant en mode lecture/écriture.
     *
     * @param path Le chemin du fichier Excel à ouvrir
     * @return Une nouvelle instance d'ExcelFile
     * @throws IOException si le fichier n'existe pas ou ne peut pas être ouvert
     * @throws IllegalArgumentException si le chemin est null ou vide
     */
    @Override
    public WorkbookLifecycleUseCase open(String path) throws IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin du fichier ne peut pas être null ou vide");
        }
        Path pathFile = Paths.get(path);
        if (!Files.exists(pathFile)) {
            throw new IOException("Le fichier spécifié n'existe pas : " + path);
        }
        return new ExcelFile(path, true);
    }

    /**
     * Crée un nouveau fichier Excel.
     *
     * @param path Le chemin où créer le fichier Excel
     * @return Une nouvelle instance d'ExcelFile
     * @throws IOException si le fichier ne peut pas être créé
     * @throws IllegalArgumentException si le chemin est null ou vide
     */
    @Override
    public WorkbookLifecycleUseCase create(String path) throws IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin du fichier ne peut pas être null ou vide");
        }
        Path pathFile = Paths.get(path);
        if (Files.exists(pathFile)) {
            throw new IOException("Le fichier spécifié existe déjà : " + path);
        }
        return new ExcelFile(path, false);
    }
}
