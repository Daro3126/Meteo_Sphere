# Météo Sphère

Application de visualisation des données météorologiques et climatiques de Météo France

## Services
- Springboot
- Angular
- PostgresSQL
- Redis
- ETL (python)

## Prérequis

- Docker
- Docker Compose 

## Lancement de l'application
1. **Cloner le projet**
```bash
    git clone git@gitlabvigan.iem:m1projettutore2025-2026-groupe2/meteo-sphere.git
    cd meteo-sphere
```

2. **Construire les conteneurs des services**
```bash
    docker-compose up -d --build
```

3. **Vérifier que les services sont démarrés**
```bash
   docker-compose ps
```


### Commandes Docker utiles

```bash
# Arrêter tous les services
docker-compose down

# Voir les logs d'un service spécifique
docker-compose logs -f <service>

# Redémarrer un service
docker-compose restart <service>

# Rebuild et relancer après des modifications
docker-compose up -d --build
```
## Variables d'environnement

### Chiffrement
Ouvrir Git Bash :

```bash
openssl enc -aes-256-cbc -salt -in .env -out .env.enc
````

* Saisir un mot de passe pour protéger le fichier.

### Déchiffrement

Pour récupérer le fichier original :

```bash
openssl enc -aes-256-cbc -d -in .env.enc -out .env
```

* Saisir le même mot de passe utilisé pour le chiffrement.


### Wiki
- [Accéder au wiki GitLab](https://gitlabvigan.iem/m1projettutore2025-2026-groupe2/meteo-sphere/-/wikis/home)
