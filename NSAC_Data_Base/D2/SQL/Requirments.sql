
-- Query 1: Count satellites for each university Aggregate 

SELECT
    u.university_key,
    u.name AS university_name,
    u.country,
    COUNT(s.satellite_id) AS total_satellites
FROM university u
LEFT JOIN satellite s
    ON u.university_key = s.university_key
GROUP BY
    u.university_key,
    u.name,
    u.country
ORDER BY
    total_satellites DESC;




-- Query 2: Total satellite data rate per university Aggregate

SELECT
    u.university_key,
    u.name AS university_name,
    u.country,
    CASE
        WHEN SUM(s.data_rate) IS NULL THEN 0
        ELSE SUM(s.data_rate)
    END AS total_data_rate
FROM university u
LEFT JOIN satellite s
    ON u.university_key = s.university_key
GROUP BY
    u.university_key,
    u.name,
    u.country
ORDER BY
    total_data_rate DESC;



-- Query 3: Satellites with an above-average data rate subqueries

SELECT
    satellite_id,
    name,
    university_key,
    data_rate
FROM satellite
WHERE data_rate > (
    SELECT AVG(data_rate)
    FROM satellite
)
ORDER BY data_rate DESC;



-- Query 4: Universities with satellites above the average data rate subqueries

SELECT
    u.university_key,
    u.name AS university_name,
    u.country
FROM university u
WHERE u.university_key IN (
    SELECT s.university_key
    FROM satellite s
    WHERE s.data_rate > (
        SELECT AVG(data_rate)
        FROM satellite
    )
)
ORDER BY u.name;



-- Query 5: Contact details with satellite and ground station information JOIN involving table
/* 
- We want to retrieve contact information and identify:
- Which satellite was involved?
- Which ground station handled the pass?
- When did the contact start and end?
- Was the contact successful? */


SELECT
    c.contact_id,
    s.name AS satellite_name,
    gs.name AS ground_station_name,
    c.start_time,
    c.end_time,
    c.status,
    c.is_successful
FROM contact c
INNER JOIN pass p
    ON c.pass_id = p.pass_id
INNER JOIN satellite s
    ON p.satellite_id = s.satellite_id
INNER JOIN ground_station gs
    ON p.ground_station_id = gs.ground_station_id
ORDER BY c.start_time;




-- Query 6: Contact requests with operator, satellite, and university details JOIN involving table
/*  Who submitted each contact request, which satellite is involved,
    and which university does the operator belong to? */

SELECT
    cr.request_id,
    o.name AS operator_name,
    u.name AS university_name,
    s.name AS satellite_name,
    cr.submitted_at,
    cr.outcome,
    cr.rejection_reason
FROM contact_request cr
INNER JOIN operator o
    ON cr.operator_id = o.operator_id
INNER JOIN satellite s
    ON cr.satellite_id = s.satellite_id
INNER JOIN university u
    ON o.university_key = u.university_key
ORDER BY cr.submitted_at DESC;





/*
We want to know, for each ground station:
- How many contacts were handled?
- How many contacts were successful?
- How many contacts failed? */


-- Query 7: Contact statistics for each ground station non-trivial SQL queries

SELECT
    gs.ground_station_id,
    gs.name AS ground_station_name,
    COUNT(c.contact_id) AS total_contacts,
    SUM(
        CASE
            WHEN c.is_successful = 1 THEN 1
            ELSE 0
        END
    ) AS successful_contacts,
    SUM(
        CASE
            WHEN c.is_successful = 0 THEN 1
            ELSE 0
        END
    ) AS failed_contacts
FROM ground_station gs
LEFT JOIN pass p
    ON gs.ground_station_id = p.ground_station_id
LEFT JOIN contact c
    ON p.pass_id = c.pass_id
GROUP BY
    gs.ground_station_id,
    gs.name
ORDER BY total_contacts DESC;


/* 

We want to retrieve information about each satellite's frequency licenses:
- Which university owns the satellite?
- What is the satellite's name?
- Which frequency band does it use?
- What frequency is licensed?
- When is the license valid?
- What is its current status?
*/

-- Query 8 — Satellite Frequency License Information. non-trivial sql query



SELECT
    u.name AS university_name,
    s.name AS satellite_name,
    fb.band_name,
    fb.band_range,
    fl.frequency,
    fl.valid_from,
    fl.valid_to,
    fl.status
FROM university u
INNER JOIN satellite s
    ON u.university_key = s.university_key
LEFT JOIN frequency_license fl
    ON s.satellite_id = fl.satellite_id
LEFT JOIN frequency_band fb
    ON fl.frequency_band_id = fb.frequency_band_id
ORDER BY
    u.name,
    s.name;


