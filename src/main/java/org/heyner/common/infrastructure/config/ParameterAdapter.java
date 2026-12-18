package org.heyner.common.infrastructure.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.heyner.common.application.port.out.ConfigurationPort;

import java.io.IOException;
import java.io.InputStream;
import java.io.FileInputStream;
import java.util.Properties;

/**
 * Classe utilitaire pour la gestion des paramètres de configuration.
 * Permet de charger et d'accéder aux propriétés depuis des fichiers de configuration.
 *
 * @author Projet Common
 * @version 4.0
 * @since 3.0
 */
public class ParameterAdapter implements ConfigurationPort {
    private final Properties prop;
    private static final Logger logger = LogManager.getLogger(ParameterAdapter.class);

    /**
     * Constructeur qui charge les propriétés depuis un fichier de configuration.
     * Implémente une logique de fallback : essaie d'abord de charger comme fichier externe,
     * puis depuis le classpath si le fichier externe n'est pas trouvé.
     *
     * @param nomFichier Le nom/chemin du fichier de configuration
     * @throws IllegalArgumentException si le nom du fichier est null ou vide
     */
    public ParameterAdapter(String nomFichier) {
        if (nomFichier == null || nomFichier.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du fichier de configuration ne peut pas être null ou vide");
        }

        prop = new Properties();
        boolean loaded = false;

        // 1. Essayer de charger comme fichier externe (chemin absolu ou relatif)
        try (FileInputStream input = new FileInputStream(nomFichier)) {
            prop.load(input);
            loaded = true;
            logger.info("Configuration chargée avec succès depuis le fichier externe '{}'", nomFichier);
        } catch (IOException _) {
            logger.warn("Fichier externe non trouvé ou illisible : {}", nomFichier);
        }

        // 2. Fallback : charger depuis le classpath (dans le JAR)
        if (!loaded) {
            try (InputStream input = getClass().getClassLoader().getResourceAsStream(nomFichier)) {
                if (input != null) {
                    prop.load(input);
                    logger.info("Configuration chargée avec succès depuis le classpath '{}'", nomFichier);
                } else {
                    logger.error("Impossible de charger le fichier de propriétés '{}' (ni externe ni dans le classpath)", nomFichier);
                }
            } catch (IOException e) {
                logger.error("Erreur lors du chargement de la configuration depuis le classpath '{}': {}", nomFichier, e.getMessage(), e);
            }
        }
    }

    /**
     * Récupère la valeur d'une propriété depuis le fichier de configuration.
     *
     * @param nomProperty Le nom de la propriété à récupérer
     * @return La valeur de la propriété, ou null si elle n'existe pas ou si le paramètre est invalide
     */
    @Override
    public String getProperty(String nomProperty) {
        if (nomProperty == null || nomProperty.trim().isEmpty()) {
            logger.warn("Nom de propriété null ou vide fourni à getProperty()");
            return null;
        }
        return prop.getProperty(nomProperty);
    }

    /**
     * Récupère la version de l'application depuis la configuration.
     *
     * @return La version de l'application, ou null si non définie
     */
    public String getVersion() {
        return prop.getProperty("version");
    }
}

