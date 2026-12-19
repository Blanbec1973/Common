# État d'avancement du plan

Base de lecture : code actuel du dépôt.

## Vue d'ensemble

Le découpage hexagonal et les adaptateurs techniques sont bien amorcés. Les ports d'entrée, la configuration, le prompt et le cycle de vie du workbook sont stabilisés, mais Apache POI remonte encore dans l'application. La priorité actuelle est donc de finaliser les contrats, retirer les dépendances techniques de l'API publique et verrouiller l'architecture par des tests.

## Plan priorisé

| # | Point de travail | Priorité | Statut | Commentaire |
|---:|---|---|---|---|
| 1 | Définir les frontières `domain` / `application` / `infrastructure` | P2 | ✅ Fait | Le découpage de base est en place. |
| 2 | Créer l'arborescence cible des packages | P2 | ✅ Fait | Les packages sont organisés autour de `application`, `infrastructure` et `shared`. |
| 3 | Lister les cas d'usage applicatifs | P1 | ✅ Fait | Les usages Excel, CLI et configuration sont identifiés. |
| 4 | Séparer le métier des détails techniques | P0 | 🟡 En cours | `ExcelFile` contient encore POI et beaucoup de logique technique. |
| 5 | Remplacer les ports sortants par de vrais contrats | P0 | ❌ À faire | `WorkbookPort` et `SpreadSheetPort` sont encore des squelettes. |
| 6 | Définir les ports entrants | P1 | ✅ Fait | `WorkbookLifecycleUseCase`, `WorkbookFactoryUseCase` et `SpreadsheetUseCase` existent. |
| 7 | Isoler le modèle de données utile | P0 | 🟡 Partiellement fait | Les requêtes existent, mais `CopySheetRequest` utilise encore `Sheet` POI. |
| 8 | Déplacer l'orchestration dans l'application | P1 | 🟡 En cours | `ExcelFile` reste à la fois façade, orchestration et adaptateur de services. |
| 9 | Laisser Apache POI dans l'infrastructure | P0 | 🟡 En cours | POI est présent dans les adaptateurs, mais ses types remontent dans l'application. |
| 10 | Clarifier le sens des dépendances | P0 | 🟡 En cours | `Parameter` dépend désormais de `ConfigurationPort`; les autres ports sortants restent à finaliser. |
| 11 | Préparer le socle de tests par couche | P1 | 🟡 Partiellement fait | La suite couvre 124 tests, dont 122 réussis et 2 désactivés sur ArchUnit. |
| 12 | Valider la migration sans régression | P1 | 🟡 En cours | Les tests restent verts, mais les règles d'architecture bloquantes restent désactivées. |
| 13 | Stabiliser `PromptPort` / `PromptUtil` | P2 | ✅ Fait | Le port et son adaptateur CLI sont en place. |
| 14 | Stabiliser `ConfigurationPort` / `Parameter` | P2 | ✅ Fait | `Parameter` reçoit `ConfigurationPort` et `Parameters` assemble l'adaptateur de configuration. |
| 15 | Stabiliser `WorkbookLifecycleUseCase` / `WorkbookFactoryUseCase` | P1 | ✅ Fait | Le cycle de vie du workbook est séparé de sa création. |
| 16 | Retirer l'API statique `open/create` de la cible finale | P1 | 🟡 Partiellement fait | Les méthodes restent disponibles comme API de transition. |
| 17 | Faire sortir les types POI de l'API publique | P0 | 🟡 En cours | `SpreadsheetUseCase`, `ExcelFile` et `CopySheetRequest` exposent encore POI. |
| 18 | Refaire `SpreadsheetUseCase` autour d'objets neutres | P0 | 🟡 En cours | Remplacer les feuilles, cellules et plages POI par des identifiants et requêtes métier. |
| 19 | Activer les contrôles ArchUnit bloquants | P1 | ❌ À faire | Réactiver les règles application/infrastructure et absence de cycles après refonte. |
| 20 | Finaliser la documentation et nettoyer le legacy | P2 | ❌ À faire | Après stabilisation des contrats : nettoyer les signatures, compléter le README et l'API publique. |

## Lecture rapide

Les fondations sont en place : séparation des packages, cas d'usage Excel/configuration/CLI, ports entrants et adaptateurs stabilisés. Les chantiers prioritaires sont désormais l'isolation complète d'Apache POI, l'implémentation des ports sortants, la simplification de `ExcelFile` et la stabilisation de `SpreadsheetUseCase`.

Ensuite seulement : réactiver ArchUnit, ajouter les tests de bordure et de régression, retirer l'API statique legacy, puis industrialiser la CI et compléter la documentation. La sécurité des dépendances, la qualité du code et les tests restent des sujets maintenus, sans bloquer sur ces points tant que les contrats applicatifs ne sont pas stabilisés.

## Qualité, sécurité et CI

- **Dépendances** : Log4j est en version 2.25.4, les dépendances sont récentes et aucun conflit connu n'est recensé.
- **Sécurité** : automatiser régulièrement les analyses Maven et Dependabot/Renovate pour détecter les nouvelles CVE.
- **Couverture** : mesurer les métriques à jour après la refonte. Cible proposée : plus de 90 % d'instructions et plus de 80 % de branches.
- **Tests** : conserver les tests d'application, d'infrastructure et d'intégration, puis ajouter des tests de ports et des cas limites.
- **CI/CD** : Maven `verify` est déjà exécuté avant le déploiement ; ajouter ensuite scanner de dépendances, analyse statique, qualité bloquante et publication automatisée.
- **Documentation** : après gel du contrat public, fournir un README d'installation, un guide d'intégration, un guide de contribution et la JavaDoc des API publiques.

## Migration Java 25

La cible de compilation Maven est Java 25 via `--release`, avec Maven Compiler Plugin 3.14.1.
Le workflow GitHub Actions utilise Temurin 25 et exécute `mvn verify` avant le déploiement.
JaCoCo 0.8.15 prend en charge les classes du JDK 25. Les contrôles ArchUnit sur les dépendances
`application`/`infrastructure` et les cycles restent différés jusqu'à la refonte correspondante ;
les autres contrôles d'architecture restent exécutés.

