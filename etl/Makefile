.PHONY: bdd manifeste download clean-parquet load etl clean help

PYTHON = poetry run --quiet python
export PYTHONPATH=/app

bdd:
	@echo "Test de la connexion à PostGreSQL"
	$(PYTHON) scripts/tester_connexion.py

manifeste:
	@echo "Récupération du manifeste des données disponibles."
	$(PYTHON) scripts/obtenir_manifeste.py

download:
	@echo "Téléchargement et concaténation des fichiers."
	$(PYTHON) scripts/telecharger_et_concatener.py

clean-parquet:
	@echo "Nettoyage des fichiers Parquet."
	$(PYTHON) scripts/nettoyer_parquet.py

load:
	@echo "Chargement dans la bdd."
	$(PYTHON) scripts/charger_postgres_schema_equipe.py

etl:
	@echo "Exécution complète de l'ETL."
	$(MAKE) bdd
	$(MAKE) manifeste
	$(MAKE) download
	$(MAKE) clean-parquet
	$(MAKE) load
	@echo "ETL terminé avec succès !"

clean:
	@echo "Nettoyage des fichiers temporaires."
	rm -rf __pycache__ *.pyc .pytest_cache
	find . -name "*.parquet" -type f -delete
	find . -name "*.tmp" -type f -delete

help:
	@echo ""
	@echo "=== Commandes disponibles ==="
	@echo "  make bdd              → Teste la connexion à la BD PostgreSQL"
	@echo "  make manifeste        → Télécharge le manifeste"
	@echo "  make download         → Télécharge et concaténe les fichiers"
	@echo "  make clean-parquet    → Nettoie les fichiers Parquet"
	@echo "  make load             → Charge les données dans PostgreSQL"
	@echo "  make etl              → Exécute tout l'ETL"
	@echo "  make clean            → Supprime les fichiers temporaires"
	@echo ""