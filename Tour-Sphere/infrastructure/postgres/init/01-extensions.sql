-- Enable PostGIS so the `postgis` geo provider works in production.
-- Executed once on first database initialisation, before Flyway runs.
CREATE EXTENSION IF NOT EXISTS postgis;
