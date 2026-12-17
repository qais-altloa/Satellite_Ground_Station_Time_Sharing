from database import get_connection


def get_ground_station_utilization():

    conn = get_connection()

    try:
        cursor = conn.cursor()

        cursor.execute("""
            SELECT
                gs.ground_station_id,
                gs.name AS ground_station_name,
                gs.status,
                gs.capacity,

                COUNT(DISTINCT p.pass_id) AS total_passes,

                COUNT(DISTINCT c.contact_id) AS total_contacts,

                COUNT(DISTINCT CASE
                    WHEN c.is_successful = 1
                    THEN c.contact_id
                END) AS successful_contacts,

                COUNT(DISTINCT CASE
                    WHEN c.is_successful = 0
                    THEN c.contact_id
                END) AS failed_contacts,

                COALESCE(
                    SUM(
                        CASE
                            WHEN c.contact_id IS NOT NULL
                            THEN DATEDIFF(
                                SECOND,
                                c.start_time,
                                c.end_time
                            )
                            ELSE 0
                        END
                    ) / 60.0,
                    0
                ) AS actual_contact_minutes

            FROM ground_station gs

            LEFT JOIN [pass] p
                ON gs.ground_station_id = p.ground_station_id

            LEFT JOIN contact c
                ON p.pass_id = c.pass_id

            GROUP BY
                gs.ground_station_id,
                gs.name,
                gs.status,
                gs.capacity

            ORDER BY
                gs.name;
        """)

        rows = cursor.fetchall()

        return rows

    finally:
        conn.close()