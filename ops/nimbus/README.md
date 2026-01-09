# Nimbus - Monitoring & Orchestration Server

Nimbus est un serveur de monitoring et d'orchestration en temps réel qui fournit des métriques PostgreSQL, des métriques système et la gestion de conteneurs Docker via des endpoints WebSocket et HTTP.

## Fonctionnalités

- **Monitoring PostgreSQL en temps réel**
    - Connexions actives
    - Verrous bloquants
    - Transactions par base de données
    - Activité des tables (scans séquentiels et indexés)
    - Utilisation des index

- **Métriques système**
    - CPU, mémoire, disque
    - Processus système

- **Gestion Docker**
    - Statut des conteneurs en temps réel
    - Démarrage, arrêt et redémarrage de conteneurs

## Prérequis

- **Go 1.21+** installé sur votre système
- Reste du projet meteo-sphere

## Installation

### 1. Cloner le projet

```bash
git clone git@gitlabvigan.iem:m1projettutore2025-2026-groupe2/meteo-sphere.git
cd meteo-sphere/ops/nimbus
```

### 2. Installer les dépendances

```bash
go mod download
```

### 3. Structure du projet

Assurez-vous d'avoir la structure suivante :

```
nimbus/
├── main.go
├── go.sum
├── go.mod
├── postgres/
│   └── postgres.go
├── docker/
│   └── docker.go
├── metrics/
│   └── metrics.go
└── static/
    └── index.html
    └── styles.css
    └── script.js
```

## Lancement

### Démarrage du serveur

```bash
go run main.go
```

Le serveur démarre sur le port **9812** :
```
Server started on port 9812...
```

### Accéder à l'interface graphique

Ouvrez votre navigateur sur :
```
http://localhost:9812
```

## Endpoints API

### WebSocket - PostgreSQL

| Endpoint | Description |
|----------|-------------|
| `ws://localhost:9812/ws/db/active-connection` | Connexions actives |
| `ws://localhost:9812/ws/db/blocking-locks` | Verrous bloquants |
| `ws://localhost:9812/ws/db/database-transactions` | Statistiques de transactions |
| `ws://localhost:9812/ws/db/table-activity` | Activité des tables |
| `ws://localhost:9812/ws/db/index-activity` | Activité des index |

### WebSocket - Système & Docker

| Endpoint | Description |
|----------|-------------|
| `ws://localhost:9812/metrics` | Métriques système (mise à jour: 1s) |
| `ws://localhost:9812/ws/docker/status` | Statut des conteneurs Docker (mise à jour: 5s) |

### HTTP - Docker Management

| Méthode | Endpoint | Paramètres | Description |
|---------|----------|------------|-------------|
| `GET` | `/status` | - | Liste tous les conteneurs |
| `POST` | `/start` | `containerID` | Démarrer un conteneur |
| `POST` | `/stop` | `containerID` | Arrêter un conteneur |
| `POST` | `/restart` | `containerID` | Redémarrer un conteneur |


## Permissions Docker

Si vous rencontrez des erreurs d'accès Docker, assurez-vous que l'utilisateur a les permissions suffisantes :

```bash
# Ajouter votre utilisateur au groupe docker
sudo usermod -aG docker $USER

# Redémarrer la session ou exécuter
newgrp docker
```

## Format des données

### Exemple de réponse WebSocket (active-connection)

```json
[
  {
    "pid": 12345,
    "utilisateur": "admin",
    "application": "psql",
    "etat": "idle",
    "requete": "SELECT * FROM users;",
    "debut_requete": "2025-11-14T10:30:00Z"
  }
]
```

### Exemple de réponse HTTP (status)

```json
{
  "containers": [
    {
      "id": "abc123",
      "name": "postgres-db",
      "state": "running",
      "status": "Up 2 hours"
    }
  ],
  "count": 1
}
```

