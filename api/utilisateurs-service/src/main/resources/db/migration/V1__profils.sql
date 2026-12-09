CREATE TABLE profils (
    utilisateur_id VARCHAR(255) PRIMARY KEY,
    nom_affiche VARCHAR(80) NOT NULL,
    biographie VARCHAR(1000) NOT NULL,
    ville VARCHAR(100) NOT NULL,
    modifie_le TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);
