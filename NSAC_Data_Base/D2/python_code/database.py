
import pyodbc

def get_connection():
    connection = pyodbc.connect(
        "DRIVER={};"
        "SERVER=;"
        "DATABASE="
        "Trusted_Connection=yes;"
        "TrustServerCertificate=yes;"
    )
    return connection


if __name__ == "__main__":
    try:
        conn = get_connection()
        print("Connected to NSAC_system successfully!")

        cursor = conn.cursor()
        cursor.execute("SELECT DB_NAME()")

        print("Database:", cursor.fetchone()[0])

        conn.close()

    except pyodbc.Error as error:
        print("Connection failed:")
        print(error)

