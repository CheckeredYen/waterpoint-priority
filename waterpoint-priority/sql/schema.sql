CREATE INDEX idx_water_points_location
    ON water_points USING GIST (location);