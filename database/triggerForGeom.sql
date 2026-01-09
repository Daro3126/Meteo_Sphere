CREATE OR REPLACE FUNCTION maj_geom_station()
RETURNS TRIGGER AS
$$
BEGIN
    -- Met à jour la colonne geom à partir de latitude et longitude
    NEW.geom := ST_SetSRID(ST_MakePoint(NEW.longitude, NEW.latitude), 4326);
    RETURN NEW;
END;
$$
LANGUAGE plpgsql;


CREATE TRIGGER trig_geom_station
BEFORE INSERT OR UPDATE ON station
FOR EACH ROW
EXECUTE FUNCTION maj_geom_station();
