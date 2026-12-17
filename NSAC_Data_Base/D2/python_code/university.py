
import customtkinter as ctk
from tkinter import ttk, messagebox
from database import get_connection


# ==========================================
# 1. LOAD UNIVERSITIES
# ==========================================

def load_universities():

    conn = get_connection()

    try:
        cursor = conn.cursor()

        cursor.execute("""
            SELECT
                university_key,
                name,
                country,
                local_time_zone,
                annual_credit_allowance,
                commanding_blocked
            FROM university
            ORDER BY university_key
        """)

        rows = cursor.fetchall()

        return rows

    finally:
        conn.close()


# ==========================================
# 2. UNIVERSITY PAGE
# ==========================================

def show_university_page(content_frame):

    selected_university_key = None

    # --------------------------------------
    # PAGE HEADING
    # --------------------------------------

    heading = ctk.CTkLabel(
        content_frame,
        text="Manage Universities",
        font=("Arial", 22, "bold"),
        text_color="#172554"
    )

    heading.pack(anchor="w", pady=10)


    # --------------------------------------
    # FORM FRAME
    # --------------------------------------

    form_frame = ctk.CTkFrame(
        content_frame,
        fg_color="white",
        corner_radius=10
    )

    form_frame.pack(
        fill="x",
        pady=10,
        padx=5
    )


    # --------------------------------------
    # UNIVERSITY KEY
    # --------------------------------------

    ctk.CTkLabel(
        form_frame,
        text="University Key"
    ).pack(anchor="w", padx=15, pady=(10, 0))

    key_entry = ctk.CTkEntry(
        form_frame,
        placeholder_text="Enter university key",
        width=300
    )

    key_entry.pack(anchor="w", padx=15, pady=5)


    # --------------------------------------
    # NAME
    # --------------------------------------

    ctk.CTkLabel(
        form_frame,
        text="University Name"
    ).pack(anchor="w", padx=15, pady=(5, 0))

    name_entry = ctk.CTkEntry(
        form_frame,
        placeholder_text="Enter university name",
        width=300
    )

    name_entry.pack(anchor="w", padx=15, pady=5)


    # --------------------------------------
    # COUNTRY
    # --------------------------------------

    ctk.CTkLabel(
        form_frame,
        text="Country"
    ).pack(anchor="w", padx=15, pady=(5, 0))

    country_entry = ctk.CTkEntry(
        form_frame,
        placeholder_text="Enter country",
        width=300
    )

    country_entry.pack(anchor="w", padx=15, pady=5)


    # --------------------------------------
    # LOCAL TIME ZONE
    # --------------------------------------

    ctk.CTkLabel(
        form_frame,
        text="Local Time Zone"
    ).pack(anchor="w", padx=15, pady=(5, 0))

    timezone_entry = ctk.CTkEntry(
        form_frame,
        placeholder_text="Example: Africa/Cairo",
        width=300
    )

    timezone_entry.pack(anchor="w", padx=15, pady=5)


    # --------------------------------------
    # ANNUAL CREDIT ALLOWANCE
    # --------------------------------------

    ctk.CTkLabel(
        form_frame,
        text="Annual Credit Allowance"
    ).pack(anchor="w", padx=15, pady=(5, 0))

    allowance_entry = ctk.CTkEntry(
        form_frame,
        placeholder_text="Enter credit allowance",
        width=300
    )

    allowance_entry.pack(anchor="w", padx=15, pady=5)


    # --------------------------------------
    # COMMANDING BLOCKED
    # --------------------------------------

    ctk.CTkLabel(
        form_frame,
        text="Commanding Blocked (0 = No, 1 = Yes)"
    ).pack(anchor="w", padx=15, pady=(5, 0))

    blocked_entry = ctk.CTkEntry(
        form_frame,
        placeholder_text="Enter 0 or 1",
        width=300
    )

    blocked_entry.insert(0, "0")

    blocked_entry.pack(anchor="w", padx=15, pady=(5, 15))


    # --------------------------------------
    # SEARCH FRAME
    # --------------------------------------

    search_frame = ctk.CTkFrame(
        content_frame,
        fg_color="transparent"
    )

    search_frame.pack(fill="x", pady=10)

    search_entry = ctk.CTkEntry(
        search_frame,
        placeholder_text="Search by key, name, or country...",
        width=300
    )

    search_entry.pack(side="left", padx=5)


    # --------------------------------------
    # TABLE FRAME
    # --------------------------------------

    table_frame = ctk.CTkFrame(
        content_frame,
        fg_color="white",
        corner_radius=10
    )

    table_frame.pack(
        fill="both",
        expand=True,
        pady=10,
        padx=5
    )


    # --------------------------------------
    # TABLE COLUMNS
    # --------------------------------------

    columns = (
        "University Key",
        "University Name",
        "Country",
        "Local Time Zone",
        "Annual Credit Allowance",
        "Commanding Blocked"
    )

    university_table = ttk.Treeview(
        table_frame,
        columns=columns,
        show="headings",
        height=10
    )

    column_widths = {
        "University Key": 120,
        "University Name": 260,
        "Country": 150,
        "Local Time Zone": 180,
        "Annual Credit Allowance": 190,
        "Commanding Blocked": 170
    }

    for column in columns:

        university_table.heading(
            column,
            text=column
        )

        university_table.column(
            column,
            width=column_widths[column],
            minwidth=100,
            anchor="center"
        )


    # Display table
    university_table.pack(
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
        command=university_table.yview
    )

    university_table.configure(
        yscrollcommand=scrollbar.set
    )

    scrollbar.pack(
        side="right",
        fill="y",
        pady=10
    )


    # ======================================
    # 3. REFRESH TABLE
    # ======================================

    def refresh_universities():

        nonlocal selected_university_key

        selected_university_key = None

        for item in university_table.get_children():
            university_table.delete(item)

        try:

            rows = load_universities()

            for row in rows:

                # Each database column goes into
                # its own Treeview column.
                university_table.insert(
                    "",
                    "end",
                    values=(
                        str(row[0]).strip(),
                        str(row[1]).strip(),
                        str(row[2]).strip(),
                        str(row[3]).strip(),
                        str(row[4]),
                        str(row[5])
                    )
                )

        except Exception as error:

            messagebox.showerror(
                "Database Error",
                str(error)
            )


    # ======================================
    # 4. SELECT UNIVERSITY
    # ======================================

    def select_university(event):

        nonlocal selected_university_key

        selected_items = university_table.selection()

        if not selected_items:
            return

        values = university_table.item(
            selected_items[0],
            "values"
        )

        selected_university_key = values[0]

        key_entry.delete(0, "end")
        key_entry.insert(0, values[0])

        name_entry.delete(0, "end")
        name_entry.insert(0, values[1])

        country_entry.delete(0, "end")
        country_entry.insert(0, values[2])

        timezone_entry.delete(0, "end")
        timezone_entry.insert(0, values[3])

        allowance_entry.delete(0, "end")
        allowance_entry.insert(0, values[4])

        blocked_entry.delete(0, "end")
        blocked_entry.insert(0, values[5])


    university_table.bind(
        "<<TreeviewSelect>>",
        select_university
    )


    # ======================================
    # 5. CLEAR FORM
    # ======================================

    def clear_form():

        nonlocal selected_university_key

        for entry in (
            key_entry,
            name_entry,
            country_entry,
            timezone_entry,
            allowance_entry
        ):

            entry.delete(0, "end")

        blocked_entry.delete(0, "end")
        blocked_entry.insert(0, "0")

        selected_university_key = None

        for item in university_table.selection():
            university_table.selection_remove(item)


    # ======================================
    # 6. VALIDATE FORM
    # ======================================

    def get_form_data():

        university_key = key_entry.get().strip()
        name = name_entry.get().strip()
        country = country_entry.get().strip()
        timezone = timezone_entry.get().strip()
        allowance_text = allowance_entry.get().strip()
        blocked_text = blocked_entry.get().strip()

        if not all((
            university_key,
            name,
            country,
            timezone,
            allowance_text,
            blocked_text
        )):

            messagebox.showwarning(
                "Missing Information",
                "Please fill in all fields."
            )

            return None

        try:

            allowance = float(allowance_text)

            if allowance < 0:
                raise ValueError

        except ValueError:

            messagebox.showwarning(
                "Invalid Allowance",
                "Enter a valid non-negative number."
            )

            return None

        if blocked_text not in ("0", "1"):

            messagebox.showwarning(
                "Invalid Value",
                "Commanding Blocked must be 0 or 1."
            )

            return None

        return (
            university_key,
            name,
            country,
            timezone,
            allowance,
            int(blocked_text)
        )


    # ======================================
    # 7. ADD UNIVERSITY
    # ======================================

    def add_university():

        data = get_form_data()

        if data is None:
            return

        conn = None

        try:

            conn = get_connection()
            cursor = conn.cursor()

            cursor.execute("""
                INSERT INTO university (
                    university_key,
                    name,
                    country,
                    local_time_zone,
                    annual_credit_allowance,
                    commanding_blocked
                )
                VALUES (?, ?, ?, ?, ?, ?)
            """, data)

            conn.commit()

            messagebox.showinfo(
                "Success",
                "University added successfully."
            )

            clear_form()
            refresh_universities()

        except Exception as error:

            if conn:
                conn.rollback()

            messagebox.showerror(
                "Insert Error",
                str(error)
            )

        finally:

            if conn:
                conn.close()


    # ======================================
    # 8. UPDATE UNIVERSITY
    # ======================================

    def update_university():

        if selected_university_key is None:

            messagebox.showwarning(
                "No Selection",
                "Select a university from the table first."
            )

            return

        data = get_form_data()

        if data is None:
            return

        conn = None

        try:

            conn = get_connection()
            cursor = conn.cursor()

            cursor.execute("""
                UPDATE university
                SET
                    name = ?,
                    country = ?,
                    local_time_zone = ?,
                    annual_credit_allowance = ?,
                    commanding_blocked = ?
                WHERE university_key = ?
            """, (
                data[1],
                data[2],
                data[3],
                data[4],
                data[5],
                selected_university_key
            ))

            if cursor.rowcount == 0:

                conn.rollback()

                messagebox.showwarning(
                    "Not Found",
                    "University was not found."
                )

                return

            conn.commit()

            messagebox.showinfo(
                "Success",
                "University updated successfully."
            )

            clear_form()
            refresh_universities()

        except Exception as error:

            if conn:
                conn.rollback()

            messagebox.showerror(
                "Update Error",
                str(error)
            )

        finally:

            if conn:
                conn.close()


    # ======================================
    # 9. DELETE UNIVERSITY
    # ======================================

    def delete_university():

        if selected_university_key is None:

            messagebox.showwarning(
                "No Selection",
                "Select a university from the table first."
            )

            return

        confirm = messagebox.askyesno(
            "Confirm Delete",
            "Are you sure you want to delete this university?"
        )

        if not confirm:
            return

        conn = None

        try:

            conn = get_connection()
            cursor = conn.cursor()

            cursor.execute("""
                DELETE FROM university
                WHERE university_key = ?
            """, (selected_university_key,))

            if cursor.rowcount == 0:

                conn.rollback()

                messagebox.showwarning(
                    "Not Found",
                    "University was not found."
                )

                return

            conn.commit()

            messagebox.showinfo(
                "Success",
                "University deleted successfully."
            )

            clear_form()
            refresh_universities()

        except Exception as error:

            if conn:
                conn.rollback()

            messagebox.showerror(
                "Delete Error",
                "Could not delete this university. "
                "It may be referenced by other records.\n\n"
                + str(error)
            )

        finally:

            if conn:
                conn.close()


    # ======================================
    # 10. SEARCH UNIVERSITY
    # ======================================

    def search_university():

        search_text = search_entry.get().strip()

        if not search_text:

            refresh_universities()
            return

        nonlocal selected_university_key
        selected_university_key = None

        conn = None

        try:

            conn = get_connection()
            cursor = conn.cursor()

            cursor.execute("""
                SELECT
                    university_key,
                    name,
                    country,
                    local_time_zone,
                    annual_credit_allowance,
                    commanding_blocked
                FROM university
                WHERE university_key LIKE ?
                   OR name LIKE ?
                   OR country LIKE ?
                ORDER BY university_key
            """, (
                f"%{search_text}%",
                f"%{search_text}%",
                f"%{search_text}%"
            ))

            rows = cursor.fetchall()

            for item in university_table.get_children():
                university_table.delete(item)

            for row in rows:

                university_table.insert(
                    "",
                    "end",
                    values=(
                        str(row[0]).strip(),
                        str(row[1]).strip(),
                        str(row[2]).strip(),
                        str(row[3]).strip(),
                        str(row[4]),
                        str(row[5])
                    )
                )

            if not rows:

                messagebox.showinfo(
                    "Search",
                    "No matching universities found."
                )

        except Exception as error:

            messagebox.showerror(
                "Search Error",
                str(error)
            )

        finally:

            if conn:
                conn.close()


    # ======================================
    # 11. BUTTONS
    # ======================================

    buttons_frame = ctk.CTkFrame(
        form_frame,
        fg_color="transparent"
    )

    buttons_frame.pack(
        anchor="w",
        padx=15,
        pady=10
    )


    ctk.CTkButton(
        buttons_frame,
        text="Add University",
        command=add_university
    ).pack(side="left", padx=5)


    ctk.CTkButton(
        buttons_frame,
        text="Update University",
        command=update_university
    ).pack(side="left", padx=5)


    ctk.CTkButton(
        buttons_frame,
        text="Delete University",
        command=delete_university,
        fg_color="#DC2626",
        hover_color="#B91C1C"
    ).pack(side="left", padx=5)


    ctk.CTkButton(
        buttons_frame,
        text="Clear Form",
        command=clear_form,
        fg_color="#64748B",
        hover_color="#475569"
    ).pack(side="left", padx=5)


    ctk.CTkButton(
        search_frame,
        text="Search",
        command=search_university
    ).pack(side="left", padx=5)


    ctk.CTkButton(
        search_frame,
        text="Show All",
        command=refresh_universities
    ).pack(side="left", padx=5)


    # ======================================
    # 12. INITIAL LOAD
    # ======================================

    refresh_universities()
