from pathlib import Path
import sys
RACINE = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(RACINE))
import csv
import re
from datetime import datetime
from pathlib import Path

import requests

from config.config import (
    URL_DATASET_API,
    PERIODES_VOULEES,
    DOSSIER_MANIFESTES,
    DOSSIER_JOURNAUX,
)
from scripts.outils import init_logger

LOG = init_logger(DOSSIER_JOURNAUX / "etl.log")


def normaliser_departement(dep: str) -> str:
    if not dep:
        return ""
    dep = dep.strip().upper()
    if dep in {"2A", "2B"}:
        return dep
    if re.fullmatch(r"\d{3}", dep): 
        return dep
    if re.fullmatch(r"\d{1,2}", dep):  
        return dep.zfill(2)
    return dep

def extraire_dep_periode_depuis_texte(texte: str) -> tuple[str, str]:  
    dep = ""
    periode = "" 
    m_per = re.search(r"\b(19|20)\d{2}-(19|20)\d{2}\b", texte)
    if m_per:
        periode = m_per.group(0)

    
    for pat in [
        r"MENSQ[_-](2A|2B|\d{2,3})[_-]",
        r"MENS[_-]departement[_-](2A|2B|\d{2,3})[_-]",
        r"[_-](2A|2B|\d{2,3})[_-]periode[_-]",
        r"[_-](2A|2B|\d{2,3})[_-](?:previous|periode|PERIODE|PREVIOUS)[_-]",
    ]:
        m_dep = re.search(pat, texte.upper())
        if m_dep:
            dep = m_dep.group(1)
            break

    
    if not dep:
        fragments = re.split(r"[^\w]+", texte.upper())
        for frag in fragments:
            if re.fullmatch(r"(2A|2B|\d{2,3})", frag):
                dep = frag
                break

    dep = normaliser_departement(dep)
    return dep, periode

def periode_voulue(periode: str, title: str, url: str) -> bool:
    
    if not PERIODES_VOULEES or all(not p for p in PERIODES_VOULEES):
        return True
    for p in PERIODES_VOULEES:
        if not p:
            continue
        if periode == p:
            return True
        
        if p in title or p in url:
            return True
    return False

def parse_datetime_souple(val: str) -> datetime | None:
    if not val:
        return None
    for fmt in (
        "%Y-%m-%dT%H:%M:%S.%f%z",
        "%Y-%m-%dT%H:%M:%S%z",
        "%Y-%m-%dT%H:%M:%S",
        "%Y-%m-%d %H:%M:%S%z",
        "%Y-%m-%d %H:%M:%S",
        "%d/%m/%Y %H:%M",
    ):
        try:
            return datetime.strptime(val, fmt)
        except Exception:
            continue
    return None

def main():
    DOSSIER_MANIFESTES.mkdir(parents=True, exist_ok=True)
    cible = DOSSIER_MANIFESTES / "manifeste.csv"
    diag  = DOSSIER_MANIFESTES / "diagnostic_ressources.csv"

    LOG.info(f"Interrogation API open data : {URL_DATASET_API}")
    try:
        r = requests.get(URL_DATASET_API, timeout=90)
        r.raise_for_status()
        data = r.json()
    except Exception as e:
        LOG.exception(f"Erreur lors de l'appel API : {e}")
        return

    ressources = data.get("resources", [])
    LOG.info(f"{len(ressources)} ressources trouvées")

    lignes_gardees = []
    lignes_diag = []

    for res in ressources:
        title = (res.get("title") or res.get("name") or "").strip()
        url = (res.get("url") or "").strip()
        filesize = res.get("filesize") or res.get("size") or ""
        last_modified = res.get("last_modified") or res.get("updated_at") or res.get("created_at") or ""

        reason = ""
        keep = True

        if not url:
            keep = False
            reason = "pas d'URL"

        dep, periode = extraire_dep_periode_depuis_texte(title)
        if (not dep or not periode) and url:
            dep2, per2 = extraire_dep_periode_depuis_texte(url)
            dep = dep or dep2
            periode = periode or per2

        if not dep:
            keep = False
            reason = reason or "dep introuvable"

        if not periode:
            
            if PERIODES_VOULEES and any(PERIODES_VOULEES):
                keep = False
                reason = reason or "periode introuvable"
            else:
                reason = reason or "periode vide (ok car filtrage désactivé)"
        
        if keep and not url.lower().endswith(".csv.gz"):
            keep = False
            reason = "pas .csv.gz"

        if keep and not periode_voulue(periode, title, url):
            keep = False
            reason = f"periode non voulue ({periode})"

        lignes_diag.append({
            "title": title, "url": url, "dep": dep, "periode": periode,
            "filesize": filesize, "last_modified": last_modified,
            "keep": "1" if keep else "0", "raison": reason
        })

        if keep:
            lignes_gardees.append({
                "titre": title,
                "departement": dep,
                "periode": periode,
                "url": url,
                "taille_octets": filesize,
                "modification": last_modified,
            })

    with open(diag, "w", newline="", encoding="utf-8") as f:
        cols = ["title","url","dep","periode","filesize","last_modified","keep","raison"]
        w = csv.DictWriter(f, fieldnames=cols, delimiter=";")
        w.writeheader()
        w.writerows(lignes_diag)
    LOG.info(f"Diagnostic écrit : {diag} ({len(lignes_diag)} ressources)")

    if not lignes_gardees:
        LOG.error("Aucune ressource retenue après filtrage. Regarder le fichier diagnostic pour comprendre.")
        return

    dedup = {}
    for row in lignes_gardees:
        key = (row["departement"], row["periode"])
        cur = dedup.get(key)
        if cur is None:
            dedup[key] = row
        else:
            d_new = parse_datetime_souple(row["modification"])
            d_old = parse_datetime_souple(cur["modification"])
            if (d_new and d_old and d_new > d_old) or (d_new and not d_old):
                dedup[key] = row
            elif (not d_new and not d_old):
                try:
                    if int(row["taille_octets"] or 0) > int(cur["taille_octets"] or 0):
                        dedup[key] = row
                except Exception:
                    pass

    lignes_finales = list(dedup.values())
    lignes_finales.sort(key=lambda x: (x["periode"], x["departement"]))

    with open(cible, "w", newline="", encoding="utf-8") as f:
        colonnes = ["titre","departement","periode","url","taille_octets","modification"]
        w = csv.DictWriter(f, fieldnames=colonnes, delimiter=";")
        w.writeheader()
        w.writerows(lignes_finales)

    LOG.info(f"Manifeste écrit : {cible} ({len(lignes_finales)} lignes)")
    deps = sorted({r["departement"] for r in lignes_finales if r.get("departement")})
    LOG.info(f"Départements couverts: {len(deps)} exemples: {deps[:20]}")

if __name__ == "__main__":
    main()
