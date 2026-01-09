# config/config.py

import os
from pathlib import Path
from dotenv import load_dotenv

# Charger le .env depuis la racine du projet
RACINE = Path(__file__).resolve().parents[1]
load_dotenv(RACINE / ".env")


# Variables PostgreSQL / Docker
PG_HOST = os.getenv("PG_HOST")         
PG_PORT = int(os.getenv("PG_PORT", "5432"))
PG_BASE = os.getenv("POSTGRES_DB")
PG_UTIL = os.getenv("POSTGRES_USER")
PG_MDP  = os.getenv("POSTGRES_PASSWORD")


# Variables spécifiques à l'ETL
ID_DATASET = os.getenv("ID_DATASET")
PERIODES_VOULEES = [p.strip() for p in os.getenv("PERIODES_VOULEES", "").split(",") if p]


# Dossiers
DOSSIER_DONNEES = Path(os.getenv("DOSSIER_DONNEES", RACINE / "donnees"))
DOSSIER_MANIFESTES = DOSSIER_DONNEES / "manifestes"
DOSSIER_BRUTES = DOSSIER_DONNEES / "brutes"
DOSSIER_INTER = DOSSIER_DONNEES / "intermediaires"
DOSSIER_JOURNAUX = Path(os.getenv("DOSSIER_JOURNAUX", RACINE / "journaux"))
DOSSIER_JOURNAUX.mkdir(parents=True, exist_ok=True)


# API Dataset
URL_DATASET_API = f"https://www.data.gouv.fr/api/1/datasets/{ID_DATASET}/" if ID_DATASET else None


# Fonction de connexion SQLAlchemy
def url_connexion_sqlalchemy():
    if all([PG_UTIL, PG_MDP, PG_HOST, PG_PORT, PG_BASE]):
        return f"postgresql+psycopg://{PG_UTIL}:{PG_MDP}@{PG_HOST}:{PG_PORT}/{PG_BASE}"
    else:
        raise ValueError("Les variables d'environnement PostgreSQL ne sont pas toutes définies.")
