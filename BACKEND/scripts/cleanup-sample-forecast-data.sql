\set ON_ERROR_STOP on

-- Cleanup is preview-only unless explicitly run with psql -v apply=YES.
-- The exact description marker is exclusive to sample-forecast-data.sql.
-- Review the preview before applying cleanup.

SELECT
    m.id AS simulated_meal_id,
    m.title,
    m.meal_date,
    m.created_by AS manager_id,
    (SELECT count(*) FROM meal_votes v WHERE v.meal_id = m.id) AS vote_rows,
    (SELECT count(*) FROM meal_attendance a WHERE a.meal_id = m.id)
        AS attendance_rows,
    (SELECT count(*) FROM food_consumption c WHERE c.meal_id = m.id)
        AS consumption_rows
FROM meals m
WHERE m.description =
    'SIMULATED DATA ONLY | ZeroPlate forecast fixture | sample-forecast-data.sql v1'
ORDER BY m.meal_date, m.id;

\if :{?apply}
\if :apply
BEGIN;

DELETE FROM meal_votes v
USING meals m
WHERE v.meal_id = m.id
  AND m.description =
      'SIMULATED DATA ONLY | ZeroPlate forecast fixture | sample-forecast-data.sql v1';

DELETE FROM meal_attendance a
USING meals m
WHERE a.meal_id = m.id
  AND m.description =
      'SIMULATED DATA ONLY | ZeroPlate forecast fixture | sample-forecast-data.sql v1';

DELETE FROM food_consumption c
USING meals m
WHERE c.meal_id = m.id
  AND m.description =
      'SIMULATED DATA ONLY | ZeroPlate forecast fixture | sample-forecast-data.sql v1';

DELETE FROM meals
WHERE description =
    'SIMULATED DATA ONLY | ZeroPlate forecast fixture | sample-forecast-data.sql v1';

COMMIT;
\else
\echo 'Preview only; no data was changed. To remove the fixture, rerun with -v apply=YES.'
\endif
\else
\echo 'Preview only; no data was changed. To remove the fixture, rerun with -v apply=YES.'
\endif
