# État d'avancement du plan

Base de lecture : version du code fournie dans `sources12-06.zip`.

## Vue d'ensemble

Le projet a bien avancé sur la structuration hexagonale et l'extraction des adaptateurs techniques.
Les ports d'entrée existent, la façade Excel est en train de se stabiliser, mais plusieurs contrats exposent encore directement Apache POI.
L'objectif suivant est donc surtout de **réduire le couplage POI dans l'API applicative** et de **remplacer les classes/ports placeholders par de vrais contrats**.

## Plan en 20 points

| # | Point de travail | Statut | Commentaire |
|---:|---|---|---|
| 1 | Définir les frontières `domain` / `application` / `infrastructure` | ✅ Fait | Le découpage de base est en place. |
| 2 | Créer l'arborescence cible des packages | ✅ Fait | Les packages sont organisés autour de `application`, `infrastructure` et `shared`. |
| 3 | Lister les cas d'usage applicatifs | ✅ Fait | Les usages Excel, CLI et config ont été identifiés. |
| 4 | Séparer le métier des détails techniques | 🟡 En cours | La séparation progresse, mais l'API applicative expose encore POI. |
| 5 | Définir les ports sortants | 🟡 Partiellement fait | `PromptPort` et `ConfigurationPort` existent, mais `WorkbookPort` et `SpreadSheetPort` sont encore des squelettes. |
| 6 | Définir les ports entrants | ✅ Fait | `WorkbookLifecycleUseCase`, `WorkbookFactoryUseCase` et `SpreadsheetUseCase` sont présents. |
| 7 | Isoler le modèle de données utile | 🟡 Partiellement fait | `CopySheetRequest` et `DeleteFirstLineRequest` existent, mais `CopySheetRequest` utilise encore `Sheet` POI. |
| 8 | Déplacer l'orchestration dans l'application | 🟡 En cours | `ExcelFile` joue le rôle de façade, mais contient encore beaucoup de logique d'orchestration. |
| 9 | Laisser Apache POI dans l'infrastructure | 🟡 En cours | Les adaptateurs POI sont regroupés, mais des types POI remontent encore dans l'API applicative. |
| 10 | Clarifier le sens des dépendances | 🟡 En cours | La direction est bonne, mais `SpreadsheetUseCase` et certains modèles gardent des dépendances techniques. |
| 11 | Préparer le socle de tests par couche | 🟡 Partiellement fait | Les tests d'infrastructure et de façade existent déjà, mais la couche application reste à stabiliser. |
| 12 | Valider la migration sans régression | 🟡 En cours | Les refactorings successifs gardent le comportement, mais le legacy n'est pas encore complètement éteint. |
| 13 | Stabiliser `PromptPort` / `PromptUtil` | ✅ Fait | Le port et son adaptateur CLI sont en place. |
| 14 | Stabiliser `ConfigurationPort` / `Parameter` | ✅ Fait | La config est portée par l'infrastructure et isolée de l'application. |
| 15 | Stabiliser `WorkbookLifecycleUseCase` / `WorkbookFactoryUseCase` | ✅ Fait | Le cycle de vie du workbook est séparé de sa création. |
| 16 | Retirer l'API statique `open/create` de la cible finale | 🟡 Partiellement fait | Les méthodes sont dépréciées, mais encore présentes. |
| 17 | Faire sortir les types POI de l'API publique | 🟡 En cours | `SpreadsheetUseCase` et `CopySheetRequest` exposent encore `Sheet`, `Cell` et `CellRangeAddress`. |
| 18 | Refaire `SpreadsheetUseCase` autour d'objets de requête | 🟡 En cours | Les `request objects` existent déjà pour la copie/suppression, mais le port reste à refondre. |
| 19 | Remplacer les classes placeholders `WorkbookPort` / `SpreadSheetPort` | ❌ À faire | Ce sont encore des squelettes, pas de vrais contrats. |
| 20 | Finaliser la documentation et nettoyer le legacy | ❌ À faire | Il restera à épurer les signatures et les dépendances restantes une fois l'API stabilisée. |

## Lecture rapide

Les points les plus avancés sont :
- les frontières de couches,
- l'arborescence des packages,
- les ports d'entrée,
- `PromptPort`, `ConfigurationPort` et le cycle de vie du workbook.

Les points les plus importants à terminer maintenant sont :
- faire disparaître POI de l'API publique,
- remplacer les squelettes de ports sortants,
- rendre `SpreadsheetUseCase` plus applicatif,
- retirer progressivement l'API statique de transition.

## Stabilisation avant Java 25

La cible de compilation reste Java 21 pour cette étape. La compilation Maven utilise `--release`
et le pipeline Azure est aligné sur JDK 21. Les contrôles ArchUnit sur les dépendances
`application`/`infrastructure` et les cycles restent différés jusqu'à la refonte correspondante ;
les autres contrôles d'architecture restent exécutés.
JaCoCo est en version 0.8.15 pour que son agent prenne en charge les classes du JDK 25 utilisé
localement, tout en conservant la cible de compilation Java 21.

