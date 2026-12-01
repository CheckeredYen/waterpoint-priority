CREATE INDEX idx_water_points_location
    ON water_points USING GIST (location);

ALTER TABLE water_points ADD COLUMN nearest_working_km NUMERIC(6,2);

UPDATE water_points wp
SET nearest_working_km = (
    SELECT ST_Distance(wp.location, other.location) / 1000
    FROM water_points other
    WHERE other.status = 'functional'
      AND other.water_point_id <> wp.water_point_id
    ORDER BY wp.location <-> other.location
    LIMIT 1
);

SELECT COUNT(*), COUNT(nearest_working_km), MIN(nearest_working_km), MAX(nearest_working_km)
FROM water_points;

