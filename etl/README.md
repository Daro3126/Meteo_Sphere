# ETL Météo-Sphère

Pipeline d'**Extraction**, **Transformation** et **Chargement** (ETL) des données météorologiques mensuelles de Météo-France (Open Data) vers PostgreSQL pour le projet **Météo-Sphère**.

---

## Méthode 1 : Utilisation avec Docker

### Prérequis
- Docker
- Docker Compose
- Poetry

### Installation
```bash
git clone git@gitlabvigan.iem:m1projettutore2025-2026-groupe2/meteo-sphere.git
cd meteo-sphere/etl
```

### Utilisation

````bash
docker exec -it ETL make etl
````
---


##  Structure de l'ETL

```
meteo-sphere/
└── etl/
    ├── scripts/
    │   ├── tester_connexion.py
    │   ├── obtenir_manifeste.py
    │   ├── telecharger_et_concatener.py
    │   ├── nettoyer_parquet.py
    │   └── charger_postgres_schema_equipe.py
    ├── donnees/
    ├── pyproject.toml
    ├── Makefile
    ├── .env.example
    └── README.md
```
---
