-- Sørg for at lokal database har en egen 'appbruker'-bruker på samme måte som spesifisert i Nais-specen - slik at
-- Flyway-migreringene kan gi rettigheter til denne brukeren

DO
$do$
  BEGIN
    IF EXISTS (SELECT FROM pg_catalog.pg_roles WHERE  rolname = 'appbruker') THEN
      RAISE NOTICE 'Role "appbruker" already exists. Skipping.';
    ELSE
      CREATE ROLE appbruker LOGIN PASSWORD 'test';
    END IF;
  END
$do$;
