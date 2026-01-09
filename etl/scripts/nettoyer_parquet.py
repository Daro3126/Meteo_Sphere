from pathlib import Path
import sys
RACINE = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(RACINE))






import numpy as np
import pandas as pd
from config.config import DOSSIER_INTER, DOSSIER_JOURNAUX
from scripts.outils import init_logger


LOG = init_logger(DOSSIER_JOURNAUX / "etl.log")


RENOMS = {
    "NUM_POSTE": "num_poste",
    "NOM_USUEL": "nom",
    "LAT": "latitude",
    "LON": "longitude",
    "ALTI": "altitude",
    "AAAAMM": "aaaamm",
    "TM": "tm",
    "TN": "tn",
    "TX": "tx",
    "TXAB": "txab",
    "TNAB": "tnab",
    "RRAB": "rrab",
    "RR": "rr",
    "QTM": "qtm",
    "QTN": "qtn",
    "QTX": "qtx",
    "QRR": "qrr",
    "NBJRR10": "nbjrr10",
    "NBJGELEE": "nbjgelee",
    "NBJTX30": "nbjtx30",
    "NBJTX35": "nbjtx35",
    "FXIAB": "fxiab",
    "NBJFF16": "nbjff16",
    "INST": "inst",
    "NBSIGMA80": "nbsigma80",
    "NBJNEIG": "nbjneig",
    "UMM": "umm",
    "ETP": "etp",
    "GLOT": "glot",
    "NBJGREL": "nbjgrel",
    "NBJORAG": "nbjorag",
    "NBJBROU": "nbjbrou"
}
 
def main():
    src = DOSSIER_INTER / "mensuelles_france.parquet"
    dst = DOSSIER_INTER / "mensuelles_france_propres.parquet"
    LOG.info(f"Lecture: {src}")
    df = pd.read_parquet(src)

    df = df.rename(columns={k: v for k, v in RENOMS.items() if k in df.columns})


    if "aaaamm" in df.columns:
        df["annee"] = (df["aaaamm"].astype(str).str[:4]).astype("Int64")
        df["mois"] = (df["aaaamm"].astype(str).str[4:6]).astype("Int64")
        df["date"] = pd.to_datetime(
            df["annee"].astype(str) + "-" + df["mois"].astype(str) + "-01",
            errors="coerce"
        ).dt.date


    for c in ["latitude","longitude","altitude","tm","tn","tx","rr"]:
        if c in df.columns:
            df[c] = pd.to_numeric(df[c], errors="coerce")
            df[c] = df[c].replace({np.inf: np.nan, -np.inf: np.nan})

    for c in ["qtm","qtn","qtx","qrr","annee","mois","station_id"]:
        if c in df.columns:
            df[c] = pd.to_numeric(df[c], errors="coerce").astype("Int64")

   
    colonnes = [c for c in [
    "num_poste", "nom", "latitude", "longitude", "altitude", "dep",
    "date", "annee", "mois",
    "tm", "tn", "tx", "rr","txab","tnab","rrab",
    "qtm", "qtn", "qtx", "qrr",
    "nbjrr10", "nbjgelee", "nbjtx30", "nbjtx35",
    "fxiab", "nbjff16", "inst", "nbsigma80",
    "nbjneig", "umm", "etp", "glot",
    "nbjgrel", "nbjorag", "nbjbrou",
    "periode_fichier", "__source_title"
    ] if c in df.columns]

    df = df[colonnes].drop_duplicates(subset=["num_poste", "date", "dep"])

    # ---- AJOUT : ne garder que les lignes sans valeurs nulles sur les colonnes météo ----
    colonnes_meteo = ["tm","tn","tx","rr","qtm","qtn","qtx","qrr"]
    colonnes_meteo = [c for c in colonnes_meteo if c in df.columns]  # sécurité si certaines colonnes manquent
    df = df.dropna(subset=colonnes_meteo, how='any')
    # -------------------------------------------------------------------

    print(df.columns.tolist())

    LOG.info(f"Écriture: {dst} ({len(df)} lignes / {len(df.columns)} colonnes)")
    df.to_parquet(dst, index=False)

if __name__ == "__main__":
    main()
