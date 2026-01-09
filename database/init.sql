CREATE TABLE REGION (
    id_region INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom VARCHAR(255),
    CONSTRAINT region_nom_unique UNIQUE (nom)
);

CREATE TABLE DEPARTEMENT (
    id_departement INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom VARCHAR(255),
    id_region INTEGER NOT NULL,
    CONSTRAINT departement_nom_unique UNIQUE (nom),
    CONSTRAINT fk_region FOREIGN KEY (id_region) REFERENCES REGION(id_region) ON DELETE CASCADE
);

CREATE TABLE STATION (
    id_station INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    num_poste VARCHAR(8),
    nom VARCHAR(255),
    latitude NUMERIC(9, 6),
    longitude NUMERIC(9, 6),
    geom GEOMETRY(POINT, 4326),
    altitude INTEGER,
    id_departement INTEGER NOT NULL,
    CONSTRAINT num_poste_unique UNIQUE (num_poste),
    CONSTRAINT fk_departement FOREIGN KEY (id_departement) REFERENCES DEPARTEMENT(id_departement) ON DELETE CASCADE
);

CREATE TABLE PERIODE (
    id_periode INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    date_debut DATE,
    date_fin DATE
);

CREATE TABLE OBSERVATION (
    id_observation INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tm NUMERIC,
    tx NUMERIC,
    tn NUMERIC,
    txab NUMERIC,
    tnab INTEGER,
    rr NUMERIC,
    rrab NUMERIC,
    nbjrr10 INTEGER,
    nbjgelee INTEGER,
    nbjtx30 INTEGER,
    nbjtx35 INTEGER,
    fxiab INTEGER,
    nbjff16 INTEGER,
    inst INTEGER,
    nbsigma80 INTEGER,
    nbjneig INTEGER,
    umm INTEGER,
    etp NUMERIC,
    glot INTEGER,
    nbjgrel INTEGER,
    nbjorag INTEGER,
    nbjbrou INTEGER,
    id_station INTEGER NOT NULL,
    id_periode INTEGER,
    CONSTRAINT fk_station FOREIGN KEY (id_station) REFERENCES STATION(id_station) ON DELETE CASCADE,
    CONSTRAINT fk_periode FOREIGN KEY (id_periode) REFERENCES PERIODE(id_periode) ON DELETE CASCADE
);

CREATE TABLE LOG_ETL (
    id_log INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    date_log DATE NOT NULL,
    source VARCHAR(42) NOT NULL,
    statut VARCHAR(20) NOT NULL,
    nombre_lignes INT NOT NULL
);

CREATE TABLE UTILISATEUR (
    id_utilisateur INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom VARCHAR(42),
    prenom VARCHAR(42),
    mail VARCHAR(42) UNIQUE,
    mot_de_passe VARCHAR(255),
    role_utilisateur VARCHAR(42)
);

 CREATE TABLE TOKEN (
    id SERIAL PRIMARY KEY,
    token VARCHAR(255) UNIQUE,
    revoked BOOLEAN
);