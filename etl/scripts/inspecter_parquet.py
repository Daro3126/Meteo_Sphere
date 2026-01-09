from pathlib import Path
import sys
RACINE = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(RACINE))
import pandas as pd
from config.config import DOSSIER_INTER, DOSSIER_JOURNAUX
from scripts.outils import init_logger


LOG = init_logger(DOSSIER_JOURNAUX / "etl.log")

def main():
    p = DOSSIER_INTER / "mensuelles_france.parquet"
    LOG.info(f"Lecture: {p}")
    df = pd.read_parquet(p)
    LOG.info(f"Shape: {df.shape}")
    print("--- Colonnes (10 premières) ---")
    print(list(df.columns)[:10], "...")
    print("\n--- Aperçu ---")
    print(df.head(5))
    print("\n--- Départements distincts ---")
    print(sorted(df["dep"].dropna().unique())[:20])

if __name__ == "__main__":
    main()
