\set ON_ERROR_STOP on

-- Simulated forecast fixture: this file is preview-only unless explicitly run
-- with psql -v apply=YES. It uses only an existing OPEN DINNER target,
-- that target's MANAGER, and 5 to 20 existing STUDENT accounts. Five students
-- suffice because each meal gets both vote and attendance statuses. It never
-- creates users or changes existing meals.
--
-- The five simulated meals are placed on the five calendar days before the
-- selected target. A conflict with the meals(meal_date, meal_type) unique
-- constraint aborts the insert rather than changing existing data.

WITH target AS (
    SELECT m.id, m.title, m.meal_date, m.created_by AS manager_id
    FROM meals m
    JOIN users manager ON manager.id = m.created_by
    WHERE m.meal_type = 'DINNER'
      AND m.status = 'OPEN'
      AND m.meal_date >= CURRENT_DATE
      AND manager.role = 'MANAGER'
    ORDER BY m.meal_date, m.id
    LIMIT 1
),
sample_students AS (
    SELECT id
    FROM users
    WHERE role = 'STUDENT'
    ORDER BY id
    LIMIT 20
)
SELECT
    target.id AS target_meal_id,
    target.title AS target_meal_title,
    target.meal_date AS target_meal_date,
    target.manager_id,
    (SELECT count(*) FROM sample_students) AS sampled_student_count,
    (SELECT array_agg(id ORDER BY id) FROM sample_students) AS sampled_student_ids,
    CASE WHEN target.id IS NULL THEN NULL ELSE (
        SELECT count(*)
        FROM meals existing
        WHERE existing.meal_type = 'DINNER'
          AND existing.meal_date >= target.meal_date - 5
          AND existing.meal_date < target.meal_date
    ) END AS conflicting_historical_meals,
    (SELECT count(*)
     FROM meals marked
     WHERE marked.description =
         'SIMULATED DATA ONLY | ZeroPlate forecast fixture | sample-forecast-data.sql v1'
    ) AS existing_fixture_meals
FROM (SELECT 1 AS preview_row) preview
LEFT JOIN target ON TRUE;

\if :{?apply}
\if :apply
BEGIN;

DO $sample_forecast$
DECLARE
    fixture_marker CONSTANT TEXT :=
        'SIMULATED DATA ONLY | ZeroPlate forecast fixture | sample-forecast-data.sql v1';
    target RECORD;
    student_ids BIGINT[];
    student_count INTEGER;
    sample_meal_id BIGINT;
    sample_meal_date DATE;
    yes_count INTEGER;
    present_count INTEGER;
    prepared_count INTEGER;
    leftover_count INTEGER;
    index_value INTEGER;
    date_offsets INTEGER[] := ARRAY[5, 4, 3, 2, 1];
    yes_ratios NUMERIC[] := ARRAY[0.40, 0.50, 0.60, 0.70, 0.80];
    present_ratios NUMERIC[] := ARRAY[0.60, 0.70, 0.80, 0.90, 0.75];
    prepared_ratios NUMERIC[] := ARRAY[1.10, 1.15, 1.20, 1.25, 1.18];
    leftover_ratios NUMERIC[] := ARRAY[0.08, 0.12, 0.10, 0.15, 0.09];
    prepared_offsets INTEGER[] := ARRAY[1, 2, 3, 4, 5];
    leftover_offsets INTEGER[] := ARRAY[0, 0, 1, 1, 2];
BEGIN
    SELECT m.id, m.title, m.meal_date, m.created_by AS manager_id
    INTO target
    FROM meals m
    JOIN users manager ON manager.id = m.created_by
    WHERE m.meal_type = 'DINNER'
      AND m.status = 'OPEN'
      AND m.meal_date >= CURRENT_DATE
      AND manager.role = 'MANAGER'
    ORDER BY m.meal_date, m.id
    LIMIT 1;

    IF NOT FOUND THEN
        RAISE EXCEPTION
            'No eligible target found: need an OPEN DINNER meal dated today or later, created by an existing MANAGER.';
    END IF;

    SELECT array_agg(sampled.id ORDER BY sampled.id)
    INTO student_ids
    FROM (
        SELECT id
        FROM users
        WHERE role = 'STUDENT'
        ORDER BY id
        LIMIT 20
    ) sampled;

    student_count := COALESCE(cardinality(student_ids), 0);
    IF student_count < 5 THEN
        RAISE EXCEPTION
            'Insufficient students: need at least 5 existing STUDENT accounts; found %.',
            student_count;
    END IF;

    IF EXISTS (
        SELECT 1
        FROM meals existing
        WHERE existing.meal_type = 'DINNER'
          AND existing.meal_date >= target.meal_date - 5
          AND existing.meal_date < target.meal_date
    ) THEN
        RAISE EXCEPTION
            'Historical date conflict: one or more DINNER meals already exist in the five dates before target meal % (date %). No existing meal will be changed.',
            target.id, target.meal_date;
    END IF;

    IF EXISTS (
        SELECT 1
        FROM meals marked
        WHERE marked.description = fixture_marker
    ) THEN
        RAISE EXCEPTION
            'Fixture marker already exists. Review/clean the existing simulated fixture before rerunning this script.';
    END IF;

    RAISE NOTICE
        'Creating simulated forecast history for target meal % (%, manager %), using student IDs %.',
        target.id, target.meal_date, target.manager_id, student_ids;

    FOR index_value IN 1..5 LOOP
        sample_meal_date := target.meal_date - date_offsets[index_value];
        yes_count := GREATEST(
            1,
            LEAST(
                student_count - 1,
                ROUND(student_count * yes_ratios[index_value])::INTEGER
            )
        );
        present_count := GREATEST(
            1,
            LEAST(
                student_count - 1,
                ROUND(student_count * present_ratios[index_value])::INTEGER
            )
        );
        prepared_count := GREATEST(
            present_count,
            ROUND(student_count * prepared_ratios[index_value])::INTEGER
                + prepared_offsets[index_value]
        );
        leftover_count := LEAST(
            prepared_count - 1,
            GREATEST(
                1,
                ROUND(prepared_count * leftover_ratios[index_value])::INTEGER
                    + leftover_offsets[index_value]
            )
        );

        INSERT INTO meals (
            title,
            description,
            meal_date,
            meal_type,
            voting_deadline,
            status,
            created_by,
            created_at,
            updated_at
        )
        VALUES (
            'Simulated Forecast Dinner ' || index_value,
            fixture_marker,
            sample_meal_date,
            'DINNER',
            (sample_meal_date - 1) + TIME '18:00',
            'CLOSED',
            target.manager_id,
            CURRENT_TIMESTAMP,
            CURRENT_TIMESTAMP
        )
        RETURNING id INTO sample_meal_id;

        FOR student_index IN 1..student_count LOOP
            INSERT INTO meal_votes (
                meal_id,
                student_id,
                vote,
                created_at,
                updated_at
            )
            VALUES (
                sample_meal_id,
                student_ids[student_index],
                CASE WHEN student_index <= yes_count THEN 'YES' ELSE 'NO' END,
                CURRENT_TIMESTAMP,
                CURRENT_TIMESTAMP
            );

            INSERT INTO meal_attendance (
                meal_id,
                student_id,
                status,
                marked_by,
                marked_at
            )
            VALUES (
                sample_meal_id,
                student_ids[student_index],
                CASE
                    WHEN student_index <= present_count THEN 'PRESENT'
                    ELSE 'ABSENT'
                END,
                target.manager_id,
                CURRENT_TIMESTAMP
            );
        END LOOP;

        INSERT INTO food_consumption (
            meal_id,
            prepared_servings,
            leftover_servings,
            recorded_by,
            recorded_at
        )
        VALUES (
            sample_meal_id,
            prepared_count,
            leftover_count,
            target.manager_id,
            CURRENT_TIMESTAMP
        );

        RAISE NOTICE
            'Created simulated meal % on %: YES %, PRESENT %, ABSENT %, prepared %, leftover %.',
            sample_meal_id,
            sample_meal_date,
            yes_count,
            present_count,
            student_count - present_count,
            prepared_count,
            leftover_count;
    END LOOP;
END
$sample_forecast$;

COMMIT;
\else
\echo 'Preview only; no data was changed. To create the fixture, rerun with -v apply=YES.'
\endif
\else
\echo 'Preview only; no data was changed. To create the fixture, rerun with -v apply=YES.'
\endif
