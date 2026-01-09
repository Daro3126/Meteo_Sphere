from pathlib import Path
import sys
RACINE = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(RACINE))

import io, gzip, csv
import pandas as pd
import requests
from pathlib import Path
from tqdm import tqdm
from config.config import DOSSIER_MANIFESTES, DOSSIER_BRUTES, DOSSIER_INTER, DOSSIER_JOURNAUX
from scripts.outils import init_logger


LOG = init_logger(DOSSIER_JOURNAUX / "etl.log")

def lire_manifeste(path: Path):
    if not path.exists():
        raise FileNotFoundError(f"Manifeste introuvable: {path}")
    return pd.read_csv(path, sep=";", dtype=str)

def telecharger(res):
    url = res["url"]
    nom = Path(url).name  
    cible = DOSSIER_BRUTES / nom
    if cible.exists():
        return cible
    r = requests.get(url, timeout=180)
    r.raise_for_status()
    cible.write_bytes(r.content)
    return cible

def lire_gz_csv(path_gz: Path) -> pd.DataFrame:
    raw = path_gz.read_bytes()
    with gzip.GzipFile(fileobj=io.BytesIO(raw)) as gz:
        data = gz.read()
    
    df = pd.read_csv(io.BytesIO(data), sep=";", dtype=str)
    return df

def main():
    DOSSIER_BRUTES.mkdir(parents=True, exist_ok=True)
    DOSSIER_INTER.mkdir(parents=True, exist_ok=True)
    man = DOSSIER_MANIFESTES / "manifeste.csv"
    dfm = lire_manifeste(man)

    tableaux = []
    for _, res in tqdm(dfm.iterrows(), total=len(dfm), desc="Téléchargements"):
        gz = telecharger(res)
        dft = lire_gz_csv(gz)
        dft["dep"] = res["departement"]
        dft["periode_fichier"] = res["periode"]
        dft["__source_title"] = res["titre"]
        tableaux.append(dft)

    df = pd.concat(tableaux, ignore_index=True)
    cible = DOSSIER_INTER / "mensuelles_france.parquet"
    df.to_parquet(cible, engine="pyarrow", index=False)
    LOG.info(f"Parquet écrit : {cible} ({len(df)} lignes, {len(df.columns)} colonnes)")

if __name__ == "__main__":
    main()
