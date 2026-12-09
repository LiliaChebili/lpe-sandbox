CREATE TABLE annonces (
    id UUID PRIMARY KEY,
    titre VARCHAR(120) NOT NULL,
    description VARCHAR(3000) NOT NULL,
    type VARCHAR(4) NOT NULL CHECK (type IN ('DON', 'TROC')),
    auteur_id VARCHAR(255) NOT NULL,
    cree_le TIMESTAMP WITH TIME ZONE NOT NULL,
    retire_le TIMESTAMP WITH TIME ZONE,
    retire_par VARCHAR(255),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT retrait_coherent CHECK ((retire_le IS NULL AND retire_par IS NULL) OR (retire_le IS NOT NULL AND retire_par IS NOT NULL))
);
CREATE INDEX annonces_actives_date ON annonces (retire_le, cree_le DESC);
CREATE INDEX annonces_type_date ON annonces (type, retire_le, cree_le DESC);
