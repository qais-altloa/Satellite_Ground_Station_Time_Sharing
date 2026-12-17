import customtkinter as ctk
from tkinter import ttk, messagebox
from database import get_connection




def get_university_operators():

    conn = get_connection()

    try:
        cursor = conn.cursor()

        cursor.execute("""
            SELECT
                u.university_key,
                u.name AS university_name,
                u.country,
                o.operator_id,
                o.name AS operator_name,
                o.email,
                o.role
            FROM university u
            INNER JOIN operator o
                ON u.university_key = o.university_key
            ORDER BY u.name, o.name;
        """)

        return cursor.fetchall()

    finally:
        conn.close()


def show_university_operator_page(content_frame):

    # Page heading
    heading = ctk.CTkLabel(
        content_frame,
        text="University and Operator Records",
        font=("Arial", 22, "bold"),
        text_color="#172554"
    )

    heading.pack(anchor="w", pady=10)

    # Description
    description = ctk.CTkLabel(
        content_frame,
        text="View universities and their registered operators.",
        font=("Arial", 13),
        text_color="#64748B"
    )

    description.pack(anchor="w", pady=(0, 15))

    # Table frame
    table_frame = ctk.CTkFrame(
        content_frame,
        fg_color="white",
        corner_radius=10
    )

    table_frame.pack(
        fill="both",
        expand=True,
        pady=10
    )

    # Table columns
    columns = (
        "University Key",
        "University",
        "Country",
        "Operator ID",
        "Operator Name",
        "Email",
        "Role"
    )

    join_table = ttk.Treeview(
        table_frame,
        columns=columns,
        show="headings",
        height=12
    )

    # Configure columns
    widths = {
        "University Key": 110,
        "University": 210,
        "Country": 130,
        "Operator ID": 100,
        "Operator Name": 150,
        "Email": 200,
        "Role": 120
    }

    for column in columns:

        join_table.heading(
            column,
            text=column
        )

        join_table.column(
            column,
            width=widths[column],
            anchor="center"
        )

    join_table.pack(
        side="left",
        fill="both",
        expand=True,
        padx=10,
        pady=10
    )

    # Scrollbar
    scrollbar = ttk.Scrollbar(
        table_frame,
        orient="vertical",
        command=join_table.yview
    )

    join_table.configure(
        yscrollcommand=scrollbar.set
    )

    scrollbar.pack(
        side="right",
        fill="y"
    )

    # Load JOIN results
    def refresh_join():

        for item in join_table.get_children():
            join_table.delete(item)

        try:

            rows = get_university_operators()

            for row in rows:

                join_table.insert(
                    "",
                    "end",
                    values=(
                        row[0],
                        row[1],
                        row[2],
                        row[3],
                        row[4],
                        row[5],
                        row[6]
                    )
                )

            if not rows:

                messagebox.showinfo(
                    "JOIN Results",
                    "No matching university and operator records found."
                )

        except Exception as error:

            messagebox.showerror(
                "JOIN Error",
                str(error)
            )

    # Refresh button
    refresh_button = ctk.CTkButton(
        content_frame,
        text="Refresh Records",
        command=refresh_join,
        width=150,
        fg_color="#2766F0"
    )

    refresh_button.pack(
        anchor="w",
        pady=10
    )

    # Load automatically
    refresh_join()