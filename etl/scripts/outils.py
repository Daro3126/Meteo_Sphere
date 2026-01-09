from pathlib import Path
import sys
RACINE = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(RACINE))




import logging
from pathlib import Path

def init_logger(fichier_log: Path):
    logging.basicConfig(
        level=logging.INFO,
        format="%(asctime)s [%(levelname)s] %(message)s",
        handlers=[
            logging.FileHandler(fichier_log, encoding="utf-8"),
            logging.StreamHandler()
        ],
    )
    return logging.getLogger("ETL")
