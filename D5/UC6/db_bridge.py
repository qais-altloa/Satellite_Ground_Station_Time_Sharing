import json
import sys
import datetime
import decimal
import pyodbc

CONN_STR = (
    "DRIVER={ODBC Driver 18 for SQL Server};"
    "SERVER=LAPTOP-IP8LLJ7P;"
    "DATABASE=NSAC_system;"
    "Trusted_Connection=yes;"
    "TrustServerCertificate=yes;"
)


def esc(val):
    if val is None:
        return "\\N"
    if isinstance(val, datetime.datetime):
        s = val.strftime("%Y-%m-%dT%H:%M:%S")
    elif isinstance(val, datetime.date):
        s = val.strftime("%Y-%m-%d")
    elif isinstance(val, bool):
        s = "1" if val else "0"
    elif isinstance(val, decimal.Decimal):
        s = format(val, "f")
    else:
        s = str(val)
    return (
        s.replace("\\", "\\\\")
        .replace("\t", "\\t")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
    )


def main():
    conn = pyodbc.connect(CONN_STR)
    cursor = conn.cursor()

    for line in sys.stdin:
        line = line.strip()
        if not line:
            continue
        try:
            req = json.loads(line)
            op = req["op"]
            sql = req["sql"]
            params = req.get("params", [])

            if op == "query":
                cursor.execute(sql, params)
                cols = [d[0] for d in cursor.description] if cursor.description else []
                rows = cursor.fetchall()
                sys.stdout.write("OK\t" + str(len(rows)))
                for c in cols:
                    sys.stdout.write("\t" + esc(c))
                sys.stdout.write("\n")
                for row in rows:
                    sys.stdout.write("\t".join(esc(v) for v in row) + "\n")
                sys.stdout.flush()

            elif op == "execute":
                cursor.execute(sql, params)
                rc = cursor.rowcount
                conn.commit()
                sys.stdout.write(f"OK\t{rc}\n")
                sys.stdout.flush()

            elif op == "insert":
                cursor.execute(sql, params)
                cursor.execute("SELECT CAST(SCOPE_IDENTITY() AS INT)")
                row = cursor.fetchone()
                new_id = row[0] if row and row[0] is not None else 0
                conn.commit()
                sys.stdout.write(f"OK\t{new_id}\n")
                sys.stdout.flush()

            else:
                sys.stdout.write("ERR\tUnknown op\n")
                sys.stdout.flush()

        except Exception as e:
            try:
                conn.rollback()
            except Exception:
                pass
            sys.stdout.write("ERR\t" + esc(str(e)) + "\n")
            sys.stdout.flush()


if __name__ == "__main__":
    main()
