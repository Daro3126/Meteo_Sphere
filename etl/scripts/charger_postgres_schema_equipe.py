from pathlib import Path
import sys
RACINE = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(RACINE))
import datetime as dt
import pandas as pd
from sqlalchemy import create_engine, text
from config.config import url_connexion_sqlalchemy, DOSSIER_INTER, DOSSIER_JOURNAUX
from scripts.outils import init_logger

from donnees import departements


LOG = init_logger(DOSSIER_JOURNAUX / "etl.log")

def upsert_regions(conn, numero_departement):
    nb = 0
    for dep in numero_departement["dep"]:
        dep_str = str(dep).zfill(2)  # format "01", "02", ...
        if dep_str in departements:
            nom_region = departements[dep_str]["region"]

            req = text("""
                INSERT INTO region (nom)
                VALUES (:nom_region)
                ON CONFLICT(nom) DO NOTHING;
            """)

            conn.execute(req, dict(nom_region=nom_region))
            nb += 1
        else:
            # Si le département est inconnu, on log juste un warning
            LOG.warning(f"Département {dep_str} inconnu dans le dictionnaire 'departements'.")
    return nb

def upsert_departements(conn, numero_departement):
    nb = 0
    for dep in numero_departement["dep"]:
        dep_str = str(dep).zfill(2)
        if dep_str in departements:
            nom_dep = departements[dep_str]["nom"]
            nom_region = departements[dep_str]["region"]

            # Récupérer l'id_region depuis la table region
            id_region = conn.execute(
                text("SELECT id_region FROM region WHERE nom = :nom_region"),
                dict(nom_region=nom_region)
            ).scalar()  # .scalar() récupère directement la valeur

            if id_region is None:
                LOG.warning(f"Région '{nom_region}' pour le département {dep_str} non trouvée.")
                continue 

            req = text("""
                INSERT INTO departement (nom, id_region)
                VALUES (:nom, :id_region)
                ON CONFLICT(nom) DO NOTHING;
            """)

            conn.execute(req, dict(nom=nom_dep, id_region=id_region))
            nb += 1
        else:
            LOG.warning(f"Département {dep_str} inconnu dans le dictionnaire 'departements'.")
    return nb

def upsert_stations(conn, dfdim):
    nb = 0
    for _, r in dfdim.iterrows():
        dep_str = str(r.get("dep") or "").zfill(2)
        if dep_str not in departements:
            LOG.warning(f"Département {dep_str} inconnu pour la station {r.get('nom_station')}")
            continue

        nom_dep = departements[dep_str]["nom"]

        # Récupérer l'id_departement
        id_departement = conn.execute(
            text("SELECT id_departement FROM departement WHERE nom = :nom_dep"),
            dict(nom_dep=nom_dep)
        ).scalar()

        if id_departement is None:
            LOG.warning(f"Département '{nom_dep}' non trouvé dans la base pour la station {r.get('nom_station')}")
            continue

        req = text("""
            INSERT INTO station (num_poste, nom, latitude, longitude, altitude, id_departement)
            VALUES (:num_poste, :nom_station, :latitude, :longitude, :altitude, :id_departement)
            ON CONFLICT (num_poste)
            DO UPDATE SET
                nom = EXCLUDED.nom,
                latitude = EXCLUDED.latitude,
                longitude = EXCLUDED.longitude,
                altitude = EXCLUDED.altitude,
                id_departement = EXCLUDED.id_departement;
        """)

        params = dict(
            num_poste=str(r["num_poste"]),
            nom_station = str(r["nom"]) if pd.notna(r["nom"]) else "",
            latitude=float(r["latitude"]) if pd.notna(r["latitude"]) else None,
            longitude=float(r["longitude"]) if pd.notna(r["longitude"]) else None,
            altitude=int(r["altitude"]) if pd.notna(r["altitude"]) else None,
            id_departement=id_departement
        )

        conn.execute(req, params)
        nb += 1

    return nb

def upsert_periodes(conn, dfdim):
    nb = 0
    req = text("""
        INSERT INTO periode (date_debut, date_fin)
        VALUES (:date_debut, :date_fin)
        ON CONFLICT DO NOTHING;
    """)

    for _, r in dfdim.iterrows():
        params = dict(
            date_debut=r["date_debut"],
            date_fin=r["date_fin"]
        )
        conn.execute(req, params)
        nb += 1

    return nb

def inserer_observations(conn, dfobs):
    """
    Insère les observations météorologiques dans la base PostgreSQL.
    Ne garde que les observations où tn et tx sont présentes.
    """
    nb = 0

    # Préparer la requête d'insertion
    ins = text("""
        INSERT INTO observation (
            tm, tn, tx, txab, tnab, rr, rrab,
            nbjrr10, nbjgelee, nbjtx30, nbjtx35,
            fxiab, nbjff16, inst, nbsigma80,
            nbjneig, umm, etp, glot,
            nbjgrel, nbjorag, nbjbrou,
            id_station, id_periode
        )
        VALUES (
            :tm, :tn, :tx, :txab, :tnab, :rr, :rrab,
            :nbjrr10, :nbjgelee, :nbjtx30, :nbjtx35,
            :fxiab, :nbjff16, :inst, :nbsigma80,
            :nbjneig, :umm, :etp, :glot,
            :nbjgrel, :nbjorag, :nbjbrou,
            :id_station, :id_periode
        )
        ON CONFLICT DO NOTHING
    """)


    for _, r in dfobs.iterrows():
        # Récupérer id_station
        id_station = conn.execute(
            text("SELECT id_station FROM station WHERE num_poste = :num_poste"),
            dict(num_poste=str(r["num_poste"]))
        ).scalar()
        if id_station is None:
            LOG.warning(f"Station {r['num_poste']} non trouvée, observation ignorée.")
            continue

        # Récupérer id_periode depuis la date
        id_periode = conn.execute(
            text("SELECT id_periode FROM periode WHERE date_debut <= :date AND date_fin >= :date"),
            dict(date=r["date_debut"])
        ).scalar()
        if id_periode is None:
            LOG.warning(f"Période pour la date {r['date_debut']} non trouvée, observation ignorée.")
            continue

        # Construire le dictionnaire de paramètres
        params = {}
        for col in r.index:
            val = r[col]
            if pd.isna(val):
                params[col] = None
            elif col in ["tm", "tn", "tx", "txab", "tnab", "rr", "rrab", "etp"]:
                # colonnes float
                params[col] = float(val)
            elif col in ["date_debut", "date_fin", "date"]:
                # colonnes date -> on laisse tel quel
                params[col] = val
            else:
                # colonnes int (nbjrr10, nbjgelee, ...)
                try:
                    params[col] = int(val)
                except (ValueError, TypeError):
                    params[col] = None

        params["id_station"] = id_station
        params["id_periode"] = id_periode

        # Exécuter l'insertion
        conn.execute(ins, params)
        nb += 1

    return nb


def log_etl(conn, sources, statut: str, nb_lignes: int):
    req = text("""
        INSERT INTO log_etl (date_log, source, statut, nombre_lignes)
        VALUES (CURRENT_DATE, :source, :statut, :nb)
    """)

    # Normalisation de sources
    if isinstance(sources, pd.Series):
        sources = sources.tolist()
    elif isinstance(sources, str):
        sources = [sources]

    for source in sources:
        conn.execute(req, dict(source=source, statut=statut, nb=nb_lignes))


def main(arg):
    cible = DOSSIER_INTER / "mensuelles_france_propres.parquet"
    LOG.info(f"Lecture parquet propre: {cible}")
    df = pd.read_parquet(cible)
    df = df.groupby("num_poste").head(1) 
    df = df.head(arg)
    
    numero_departement = df[["dep"]].drop_duplicates()

    df_station = df[["num_poste","nom","latitude","longitude","altitude", "dep"]].drop_duplicates()
    df_periode = df[["date"]].drop_duplicates().sort_values("date")

    # Calcul de date_debut et date_fin pour chaque mois
    df_periode["date_debut"] = df_periode["date"].values
    df_periode["date_fin"] = df_periode["date"].values + pd.offsets.MonthEnd(0)

    # Garde uniquement les colonnes finales
    df_periode = df_periode[["date_debut", "date_fin"]]
   
    df_obs = df[[
    "num_poste","tm","tn","tx","rr","txab","tnab","rrab","nbjrr10","nbjgelee","nbjtx30","nbjtx35","fxiab","nbjff16","inst","nbsigma80",
    "nbjneig","umm","etp","glot","nbjgrel","nbjorag","nbjbrou","date"
    ]].copy()
    df_obs["date_debut"] = df_obs["date"].values
    df_obs["date_fin"] = df_obs["date"].values + pd.offsets.MonthEnd(0)


# Garde toutes les colonnes nécessaires
    cols_finales = ["num_poste","tm","tn","tx","txab","tnab","rr","rrab","nbjrr10","nbjgelee","nbjtx30","nbjtx35","fxiab","nbjff16","inst","nbsigma80","nbjneig",
    "umm","etp","glot","nbjgrel","nbjorag","nbjbrou","date_debut","date_fin"]
    df_obs = df_obs[cols_finales]

    df_logs_etl = df[["__source_title"]].drop_duplicates()
    
    engine = create_engine(url_connexion_sqlalchemy(), future=True)
    total = 0
    with engine.begin() as conn:

        nregion = upsert_regions(conn, numero_departement)

        ndepartement = upsert_departements(conn, numero_departement)
        
        LOG.info("UPSERT stations…")
        nsta = upsert_stations(conn, df_station)
        LOG.info(f"Stations traitées: {nsta}")
        
        LOG.info("UPSERT périodes…")
        nper = upsert_periodes(conn, df_periode)
        LOG.info(f"Périodes traitées: {nper}")
        
        LOG.info("Insertion observations… (peut prendre du temps)")
        nobs = inserer_observations(conn, df_obs)
        
        total = nobs
        
        LOG.info(f"Observations insérées/mises à jour: {nobs}")
        log_etl(conn, df_logs_etl, "SUCCES", total)


    LOG.info("Chargement terminé.")

if __name__ == "__main__":
    arg = int(sys.argv[1]) if len(sys.argv) > 1 else 10000 
    main(arg)
