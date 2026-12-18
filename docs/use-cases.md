# Cas d'usage du module Common

## Excel

| Cas d'usage | Acteur | Description | Entrées | Sorties |
|---|---|---|---|---|
| Ouvrir un fichier Excel | Application appelante | Ouvre un classeur existant. | Chemin du fichier | `ExcelFile` |
| Créer un fichier Excel | Application appelante | Crée un nouveau classeur Excel. | Chemin du fichier | `ExcelFile` |
| Lire une cellule | Application appelante | Lit une cellule via son adresse ou ses coordonnées. | Nom de feuille, adresse ou coordonnées | `Cell`, `String` |
| Copier une plage | Application appelante | Copie une plage de cellules d'une feuille source vers une feuille cible. | Feuille source, feuille cible, plage | Aucune |
| Copier une feuille | Application appelante | Copie le contenu d'une feuille source vers une feuille cible. | Feuille source, feuille cible | Numéro de la dernière ligne copiée |
| Supprimer la première ligne conditionnellement | Application appelante | Supprime la première ligne si une valeur recherchée est trouvée. | Feuille, valeur recherchée | Aucune |

## Parameter

| Cas d'usage | Acteur | Description | Entrées | Sorties |
|---|---|---|---|---|
| Charger les paramètres | Application appelante | Charge les paramètres depuis la source de configuration. | Chemin/fichier de configuration (selon implémentation) | Objet de paramètres |
| Lire une valeur de paramètre | Application appelante | Récupère la valeur associée à une clé. | Clé du paramètre | Valeur (`String`, `int`, `boolean`, etc.) |
| Vérifier l’existence d’un paramètre | Application appelante | Indique si une clé est définie. | Clé du paramètre | `boolean` |
| Mettre à jour une valeur de paramètre | Application appelante | Modifie la valeur d’un paramètre existant. | Clé, nouvelle valeur | Aucune |
| Persister les paramètres | Application appelante | Sauvegarde les paramètres modifiés. | Objet de paramètres / destination | Aucune |

## Prompt

| Cas d'usage | Acteur | Description | Entrées | Sorties |
|---|---|---|---|---|
| Afficher une question | Application appelante | Affiche un message de saisie à l'utilisateur. | Texte de la question | Aucune |
| Lire une saisie utilisateur | Utilisateur | Lit la réponse saisie au clavier. | (Question affichée en amont) | `String` |
| Lire une confirmation (Oui/Non) | Utilisateur | Demande une confirmation utilisateur. | Message de confirmation, valeur par défaut (optionnelle) | `boolean` |
| Lire une saisie avec valeur par défaut | Utilisateur | Retourne la saisie utilisateur ou une valeur par défaut si vide. | Message, valeur par défaut | `String` |
| Valider une saisie | Application appelante | Vérifie qu'une saisie respecte une règle (non vide, format, etc.). | Saisie, règle de validation | Saisie valide ou message d'erreur |