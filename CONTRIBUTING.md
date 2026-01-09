# Guide de contribution

Ce document définit les conventions et bonnes pratiques à suivre pour le projet.

## Table des matières

1. [Convention de nommage des branches](#convention-de-nommage-des-branches)
2. [Conventions Python](#conventions-python)
3. [Conventions Java](#conventions-java)
4. [Conventions Go](#conventions-go)
5. [Conventions JavaScript](#conventions-javascript)
6. [Workflow Git](#workflow-git)

---

## Convention de nommage des branches

**Format :**

```
<domaine>/<fonctionnalité>
```

| Domaine   | Exemple de branche                      |
| --------- | --------------------------------------- |
| back-end  | `back-end/authentification-utilisateur` |
| front-end | `front-end/tableau-bord-admin`          |
| devops    | `devops/pipeline-deploiement`           |
| etl       | `etl/extraction-donnees-clients`        |
| bdd       | `bdd/migration-schema`                  |
| qualite   | `qualite/test-automatisation`           |

**Règles :**

* Minuscules uniquement
* Séparer les mots par des tirets (`-`)
* Fonctionnalité en français

---

## Conventions Python

| Élément    | Casse        | Langue / Remarques                            |
| ---------- | ------------ | --------------------------------------------- |
| Fichiers   | `snake_case` | Français pour la donnée métier, anglais sinon |
| Variables  | `snake_case` | Français pour la donnée métier, anglais sinon |
| Fonctions  | `snake_case` | Français pour la donnée métier, anglais sinon |
| Classes    | `PascalCase` | Français pour la donnée métier, anglais sinon |
| Constantes | `ALL_CAPS`   | Français pour la donnée métier, anglais sinon |

---

## Conventions Java

| Élément    | Casse        | Langue / Remarques                            |
| ---------- | ------------ | --------------------------------------------- |
| Fichiers   | `PascalCase` | Nom du fichier = Nom de la classe             |
| Packages   | minuscules   | Séparés par des points                        |
| Variables  | `camelCase`  | Français pour la donnée métier, anglais sinon |
| Méthodes   | `camelCase`  | Français pour la donnée métier, anglais sinon |
| Classes    | `PascalCase` | Français pour la donnée métier, anglais sinon |
| Interfaces | `PascalCase` | Peut commencer par `I`                        |

---

## Conventions Go

| Élément              | Casse                      | Langue / Remarques                            |
| -------------------- | -------------------------- | --------------------------------------------- |
| Fichiers             | minuscules                 | Pas d’underscore, nom court et descriptif     |
| Packages             | minuscules                 | Anglais sauf donnée métier                    |
| Variables            | `camelCase`                | Français pour la donnée métier, anglais sinon |
| Fonctions            | `camelCase`                | Exportées : `PascalCase`                      |
| Structs / Interfaces | `PascalCase`               | Français pour la donnée métier, anglais sinon |
| Constantes           | `PascalCase` ou `ALL_CAPS` | Anglais sauf donnée métier                    |

---

## Conventions JavaScript

| Élément    | Casse                  | Langue / Remarques                            |
| ---------- | ---------------------- | --------------------------------------------- |
| Fichiers   | `kebab-case`           | Modules en anglais sauf logique métier        |
| Variables  | `camelCase`            | Français pour la donnée métier, anglais sinon |
| Fonctions  | `camelCase`            | Français pour la donnée métier, anglais sinon |
| Classes    | `PascalCase`           | Français pour la donnée métier, anglais sinon |
| Constantes | `SCREAMING_SNAKE_CASE` | Français pour la donnée métier, anglais sinon |

---

## Workflow Git

### Messages de commit

**Format :**

```
<type>(<composant>): <description courte>
```

| Type     | Utilisation                    |
| -------- | ------------------------------ |
| feat     | Nouvelle fonctionnalité        |
| fix      | Correction de bug              |
| docs     | Documentation                  |
| style    | Formatage, ponctuation         |
| refactor | Refactorisation du code        |
| test     | Ajout ou modification de tests |
| chore    | Tâches de maintenance          |

**Exemples :**

```
feat(user): ajout de l'authentification par email
fix(stats): correction du calcul de la canicule
docs(infra): mise à jour du guide d'installation
refactor(user): optimisation de la requête utilisateurs
test(region): ajout des tests pour le service région
chore(ci): mise à jour du pipeline CI/CD
```
