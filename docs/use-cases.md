# Cas d'usage du module Common

## Excel

### Ouvrir un fichier Excel
Acteur : application appelante

Description :
Permet d'ouvrir un classeur existant.

Entrées :
- chemin du fichier

Sorties :
- ExcelFile

---

### Créer un fichier Excel

Entrées :
- chemin du fichier

Sorties :
- ExcelFile

---

### Lire une cellule

Entrées :
- nom de feuille
- adresse ou coordonnées

Sorties :
- Cell
- String

---

### Copier une plage

Entrées :
- feuille source
- feuille cible
- plage

Sorties :
- aucune

---

### Copier une feuille

Entrées :
- feuille source
- feuille cible

Sorties :
- numéro dernière ligne copiée

---

### Supprimer la première ligne conditionnellement

Entrées :
- feuille
- valeur recherchée

Sorties :
- aucune