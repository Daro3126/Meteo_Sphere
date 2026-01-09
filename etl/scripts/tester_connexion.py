from pathlib import Path
import sys
RACINE = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(RACINE))


from sqlalchemy import create_engine, text
from config.config import url_connexion_sqlalchemy

def main():
    try:
        engine = create_engine(url_connexion_sqlalchemy(), future=True)
        with engine.connect() as conn:
            v = conn.execute(text("SELECT version();")).scalar()
            print("Connexion OK :", v)
    except Exception as e:
        print("Erreur de connexion :", e)

if __name__ == "__main__":
    main()
