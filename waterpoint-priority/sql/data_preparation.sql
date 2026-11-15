CREATE TABLE staging_wpdx_ken (lat_deg TEXT,
lon_deg TEXT,
status_id TEXT,
report_date TEXT,
source TEXT,
water_source_clean TEXT,
water_tech_clean TEXT,
clean_country_id TEXT,
clean_country_name TEXT,
clean_adm1 TEXT,
clean_adm2 TEXT,
clean_adm3 TEXT,
clean_adm4 TEXT,
activity_id TEXT,
scheme_id TEXT,
wpdx_id TEXT,
install_year TEXT,
installer TEXT,
rehab_year TEXT,
rehabilitator TEXT,
management_clean TEXT,
pay_clean TEXT,
status_clean TEXT,
fecal_coliform_presence TEXT,
fecal_coliform_value TEXT,
subjective_quality TEXT,
notes TEXT,
local_population TEXT,
assigned_population TEXT,
facility_type TEXT,
water_source_category TEXT,
water_tech_category TEXT,
created_timestamp TEXT,
dataset_title TEXT,
rehab_priority TEXT,
would_gain_access TEXT,
usage_cap TEXT,
criticality TEXT,
pressure TEXT,
distance_to_primary TEXT,
distance_to_secondary TEXT,
distance_to_tertiary TEXT,
distance_to_city TEXT,
distance_to_town TEXT,
is_urban TEXT,
days_since_report TEXT,
staleness TEXT,
prediction_yes_0y TEXT,
prediction_yes_2y TEXT,
prediction_no_0y TEXT,
prediction_no_2y TEXT,
predicted_status_0y TEXT,
predicted_status_2y TEXT,
predicted_category TEXT);

SELECT COUNT(*) FROM staging_wpdx_ken;

SELECT clean_adm2, status_clean, dataset_title
FROM staging_wpdx_ken
WHERE dataset_title LIKE '%2011-2012%'
LIMIT 3;

SELECT status_clean, COUNT (*) AS total
FROM staging_wpdx_ken
GROUP BY status_clean
ORDER BY total DESC;

SELECT * FROM staging_wpdx_ken WHERE status_clean LIKE '#%';
DELETE  FROM staging_wpdx_ken WHERE status_clean LIKE '#%';

CASE
WHEN status_clean IN ('Functional, not in use', 'Functional') THEN 'Functional'
WHEN status_clean IN ('Non-Functional', 'Functional, needs repair', 'Non-Functional, dry season') THEN 'Non-Functional'
ELSE 'exclude'
END AS label 
From stagind_wpdx_ken
GROUP BY label
ORDER BY TOTAL DESC;

SELECT
COUNT(*)     AS total_rows,
COUNT(install_year)   AS has_install_year
FROM staging_wpdx_ken;

SELECT
COUNT(*)     AS total_rows,
COUNT(rehab_year)    AS has_rehab_year
FROM staging_wpdx_ken;

SELECT
COUNT (*) AS total_rows,
COUNT (install_year_clean) AS has_age,
COUNT (water_tech_clean) AS has_tech,
COUNT (water_source_clean) AS has_source,
COUNT (management_clean) AS has_management,
COUNT (pay_clean) AS has_pay,
COUNT (subjective_quality) AS has_quality,
COUNT (local_population) AS has_population,
COUNT (is_urban) AS has_urban,
COUNT (distance_to_town) AS has_town,
COUNT (distance_to_primary) AS has_road_distance

FROM wpdx_training;

SELECT dataset_title,
       COUNT(*) AS total,
       COUNT(pay_clean) AS has_pay
FROM wpdx_training
GROUP BY dataset_title
ORDER BY total DESC;


SELECT COUNT(*) FROM staging_wpdx_ken;                          -- expect 21,953
SELECT label, COUNT(*) FROM wpdx_labelled GROUP BY label;       -- expect 6,721 / 15,229 / 3
SELECT label, COUNT(*) FROM wpdx_training GROUP BY label;       -- expect 6,721 / 3,050


CREATE VIEW wpdx_features AS
SELECT
LEFT(report_date, 4)::INT - install_year_clean AS age_at_report,
    water_tech_clean,
    water_source_clean,
	management_clean,
	subjective_quality,
	is_urban,
	local_population::NUMERIC AS local_population,
	distance_to_town::NUMERIC AS distance_to_town,
	distance_to_primary::NUMERIC AS distance_to_primary,
	label
	FROM wpdx_training;

SELECT * FROM wpdx_features LIMIT 5;

SELECT MIN(age_at_report) AS youngest,
       MAX(age_at_report) AS oldest
FROM wpdx_features;

SELECT
dataset_title,
subjective_quality,
COUNT (*) as quality_count
FROM wpdx_training
GROUP BY
dataset_title,
subjective_quality
ORDER BY dataset_title, quality_count DESC;

SELECT
is_urban,
COUNT (*) AS urban_count
FROM 
wpdx_features 
GROUP BY
is_urban;



SELECT dataset_title, management_clean, COUNT(*) AS total
FROM wpdx_training
GROUP BY dataset_title, management_clean
ORDER BY dataset_title, total DESC;

SELECT dataset_title, water_tech_clean, COUNT(*) AS total
FROM wpdx_training
GROUP BY dataset_title, water_tech_clean
ORDER BY dataset_title, total DESC;

SELECT management_clean,
       COUNT(*) AS total,
       SUM(CASE WHEN label = 'non_functional' THEN 1 ELSE 0 END) AS non_functional
FROM wpdx_training
WHERE dataset_title = 'Virtual Kenya_Busia, Kajiado, Kiambu, Kisumu_2012'
GROUP BY management_clean
ORDER BY total DESC;


SELECT management_clean,
       COUNT(*) AS total,
       SUM(CASE WHEN label = 'non_functional' THEN 1 ELSE 0 END) AS non_functional
FROM wpdx_training
WHERE dataset_title = 'USAID_KIWASH_Kenya_2021'
GROUP BY management_clean
ORDER BY total DESC;


SELECT DISTINCT water_tech_clean
FROM wpdx_training
ORDER BY water_tech_clean;

SELECT
    CASE
        WHEN water_tech_clean IS NULL THEN 'unknown'
        WHEN water_tech_clean = 'Public Tapstand' THEN 'public_tapstand'
        WHEN water_tech_clean IN ('Hand Pump - Afridev', 'Hand Pump - India Mark',
                                  'Hand Pump - Nira', 'Hand Pump - Tara',
                                  'Hand Pump - Mono', 'Hand Pump - SWN 80')
            THEN 'piston_hand_pump'
        WHEN water_tech_clean = 'Hand Pump - Rope' THEN 'rope_pump'
        WHEN water_tech_clean = 'Motorized Pump' THEN 'motorized_pump'
        WHEN water_tech_clean = 'Hand Pump' THEN 'hand_pump_unspecified'
        WHEN water_tech_clean IN ('Hydram Pump', 'Rope and Bucket') THEN 'other'
        ELSE 'check_me'
    END AS tech_group,
    COUNT(*) AS total
FROM wpdx_training
GROUP BY tech_group
ORDER BY total DESC;


DROP VIEW wpdx_features;

CREATE VIEW wpdx_features AS
SELECT
    LEFT(report_date, 4)::INT - install_year_clean AS age_at_report,
    CASE
        WHEN water_tech_clean IS NULL THEN 'unknown'
        WHEN water_tech_clean = 'Public Tapstand' THEN 'public_tapstand'
        WHEN water_tech_clean IN ('Hand Pump - Afridev', 'Hand Pump - India Mark',
                                  'Hand Pump - Nira', 'Hand Pump - Tara',
                                  'Hand Pump - Mono', 'Hand Pump - SWN 80')
            THEN 'piston_hand_pump'
        WHEN water_tech_clean = 'Hand Pump - Rope' THEN 'rope_pump'
        WHEN water_tech_clean = 'Motorized Pump' THEN 'motorized_pump'
        WHEN water_tech_clean = 'Hand Pump' THEN 'hand_pump_unspecified'
        WHEN water_tech_clean IN ('Hydram Pump', 'Rope and Bucket') THEN 'other'
        ELSE 'check_me'
    END AS tech_group,
    water_source_clean,
    management_clean,
    is_urban,
    local_population::NUMERIC AS local_population,
    distance_to_town::NUMERIC AS distance_to_town,
    distance_to_primary::NUMERIC AS distance_to_primary,
    label
FROM wpdx_training;