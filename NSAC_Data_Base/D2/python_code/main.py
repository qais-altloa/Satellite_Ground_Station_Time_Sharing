
import customtkinter as ctk
from database import get_connection
from tkinter import ttk, messagebox
from reports import get_ground_station_utilization
from university import show_university_page
from university_operator import show_university_operator_page
from dashboard import show_dashboard_page


# ==========================================
# 1. APPLICATION SETTINGS
# ==========================================

# Application Theme
ctk.set_appearance_mode("light")
ctk.set_default_color_theme("blue")

# Color Palette
BG_COLOR = "#F4F7FB"
SIDEBAR_COLOR = "#14243A"
PRIMARY_COLOR = "#2563EB"
CARD_COLOR = "#FFFFFF"
TEXT_COLOR = "#1E293B"
MUTED_COLOR = "#64748B"

# ==========================================
# 2. DATABASE FUNCTIONS
# ==========================================

def load_operators():

    conn = get_connection()

    try:
        cursor = conn.cursor()

        cursor.execute("""
            SELECT
                operator_id,
                university_key,
                name,
                email,
                phone,
                role
            FROM operator
        """)

        rows = cursor.fetchall()

        operators = []

        for row in rows:
            operators.append((
                row[0],
                row[1],
                row[2],
                row[3],
                row[4],
                row[5]
            ))

        return operators

    finally:
        conn.close()


# ==========================================
# 3. MAIN WINDOW
# ==========================================

app = ctk.CTk()

app.configure(fg_color=BG_COLOR)

app.title("NSAC - Ground Station Management")
app.geometry("1200x750")
app.minsize(950, 600)


# ==========================================
# 4. SIDEBAR
# ==========================================

sidebar = ctk.CTkFrame(
    app,
    width=245,
    corner_radius=0,
    fg_color="#14243A"
)

sidebar.pack(side="left", fill="y")
sidebar.pack_propagate(False)


logo = ctk.CTkLabel(
    sidebar,
    text="NSAC",
    font=("Segoe UI", 30, "bold"),
    text_color="#FFFFFF"
)

logo.pack(pady=(35, 5))


subtitle = ctk.CTkLabel(
    sidebar,
    text="GROUND STATION MANAGEMENT",
    font=("Segoe UI", 10, "bold"),
    text_color="#94A3B8"
)

subtitle.pack(pady=(0, 35))


# ==========================================
# 5. MAIN AREA
# ==========================================

main_area = ctk.CTkFrame(
    app,
    corner_radius=0,
    fg_color="#F1F5F9"
)

main_area.pack(
    side="right",
    fill="both",
    expand=True
)


# ==========================================
# 6. PAGE TITLE
# ==========================================

page_title = ctk.CTkLabel(
    main_area,
    text="Dashboard",
    font=("Arial", 28, "bold"),
    text_color="#172554"
)

page_title.pack(
    anchor="w",
    padx=30,
    pady=(30, 10)
)


# ==========================================
# 7. CONTENT FRAME
# ==========================================

content_frame = ctk.CTkFrame(
    main_area,
    fg_color="transparent"
)

content_frame.pack(
    fill="both",
    expand=True,
    padx=30,
    pady=20
)


# ==========================================
# 8. CLEAR PREVIOUS PAGE
# ==========================================

def clear_content():

    for widget in content_frame.winfo_children():
        widget.destroy()


# Store sidebar buttons

nav_buttons = {}

# ==========================================
# 9. DISPLAY PAGES
# ==========================================

def show_page(page_name):

    clear_content()

    page_title.configure(text=page_name)


    # --------------------------------------
    # DASHBOARD
    # --------------------------------------

    if page_name == "Dashboard":

         show_dashboard_page(content_frame, navigate_to_page)

    elif page_name == "Universities":

        show_university_page(content_frame)

    elif page_name == "University-Operator":

        show_university_operator_page(content_frame)


    # --------------------------------------
    # OPERATORS PAGE
    # --------------------------------------

    elif page_name == "Operators":

        # ==================================
        # A. PAGE HEADING
        # ==================================

        heading = ctk.CTkLabel(
            content_frame,
            text="Manage Operators",
            font=("Arial", 22, "bold"),
            text_color="#172554"
        )

        heading.pack(anchor="w", pady=10)


        # ==================================
        # B. FORM FRAME
        # ==================================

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


        # ==================================
        # C. INPUT FIELDS
        # ==================================

        university_label = ctk.CTkLabel(
            form_frame,
            text="University Key"
        )

        university_label.pack(
            anchor="w",
            padx=15,
            pady=(10, 0)
        )

        university_entry = ctk.CTkEntry(
            form_frame,
            placeholder_text="Enter university key",
            width=300
        )

        university_entry.pack(
            anchor="w",
            padx=15,
            pady=5
        )


        name_label = ctk.CTkLabel(
            form_frame,
            text="Name"
        )

        name_label.pack(
            anchor="w",
            padx=15,
            pady=(5, 0)
        )

        name_entry = ctk.CTkEntry(
            form_frame,
            placeholder_text="Enter operator name",
            width=300
        )

        name_entry.pack(
            anchor="w",
            padx=15,
            pady=5
        )


        email_label = ctk.CTkLabel(
            form_frame,
            text="Email"
        )

        email_label.pack(
            anchor="w",
            padx=15,
            pady=(5, 0)
        )

        email_entry = ctk.CTkEntry(
            form_frame,
            placeholder_text="Enter email",
            width=300
        )

        email_entry.pack(
            anchor="w",
            padx=15,
            pady=5
        )


        phone_label = ctk.CTkLabel(
            form_frame,
            text="Phone"
        )

        phone_label.pack(
            anchor="w",
            padx=15,
            pady=(5, 0)
        )

        phone_entry = ctk.CTkEntry(
            form_frame,
            placeholder_text="Enter phone",
            width=300
        )

        phone_entry.pack(
            anchor="w",
            padx=15,
            pady=5
        )


        role_label = ctk.CTkLabel(
            form_frame,
            text="Role"
        )

        role_label.pack(
            anchor="w",
            padx=15,
            pady=(5, 0)
        )

        role_entry = ctk.CTkEntry(
            form_frame,
            placeholder_text="Enter role",
            width=300
        )

        role_entry.pack(
            anchor="w",
            padx=15,
            pady=(5, 15)
        )


        # ==================================
        # D. SELECTED OPERATOR ID
        # ==================================

        selected_operator_id = None


        # ==================================
        # E. SEARCH FRAME
        # ==================================

        search_frame = ctk.CTkFrame(
            content_frame,
            fg_color="transparent"
        )

        search_frame.pack(
            fill="x",
            pady=10
        )


        search_entry = ctk.CTkEntry(
            search_frame,
            placeholder_text="Search by name or email...",
            width=300
        )

        search_entry.pack(
            side="left",
            padx=5
        )


        # ==================================
        # F. TABLE FRAME
        # ==================================

        table_frame = ctk.CTkFrame(
            content_frame,
            fg_color="white",
            corner_radius=10
        )

        table_frame.pack(
            fill="both",
            expand=True,
            pady=15
        )


        # ==================================
        # G. TABLE COLUMNS
        # ==================================

        columns = (
            "ID",
            "University",
            "Name",
            "Email",
            "Phone",
            "Role"
        )


        operators_table = ttk.Treeview(
            table_frame,
            columns=columns,
            show="headings",
            height=10
        )


        for column in columns:

            operators_table.heading(
                column,
                text=column
            )

            operators_table.column(
                column,
                width=130,
                anchor="center"
            )


        # ==================================
        # H. REFRESH OPERATORS TABLE
        # ==================================

        def refresh_operators():

            nonlocal selected_operator_id

            # Reset the selected operator
            selected_operator_id = None

            # Clear old rows
            for item in operators_table.get_children():
                operators_table.delete(item)

            # Load all records from SQL Server
            for operator in load_operators():

                operators_table.insert(
                    "",
                    "end",
                    values=(
                        operator[0],
                        operator[1],
                        operator[2],
                        operator[3],
                        operator[4],
                        operator[5]
                    )
                )


        # ==================================
        # I. SELECT OPERATOR
        # ==================================

        def select_operator(event):

            nonlocal selected_operator_id

            selected_item = operators_table.focus()

            if selected_item:

                operator = operators_table.item(
                    selected_item,
                    "values"
                )

                selected_operator_id = operator[0]


                university_entry.delete(0, "end")
                university_entry.insert(0, operator[1])


                name_entry.delete(0, "end")
                name_entry.insert(0, operator[2])


                email_entry.delete(0, "end")
                email_entry.insert(0, operator[3])


                phone_entry.delete(0, "end")
                phone_entry.insert(0, operator[4])


                role_entry.delete(0, "end")
                role_entry.insert(0, operator[5])


        operators_table.bind(
            "<<TreeviewSelect>>",
            select_operator
        )


        # ==================================
        # J. ADD OPERATOR
        # ==================================

        def add_operator():

            university_key = university_entry.get().strip()
            name = name_entry.get().strip()
            email = email_entry.get().strip()
            phone = phone_entry.get().strip()
            role = role_entry.get().strip()


            if not all([
                university_key,
                name,
                email,
                phone,
                role
            ]):

                messagebox.showwarning(
                    "Missing Information",
                    "Please fill in all fields."
                )

                return


            conn = None

            try:

                conn = get_connection()
                cursor = conn.cursor()

                cursor.execute("""
                    INSERT INTO operator
                        (university_key, name, email, phone, role)
                    VALUES (?, ?, ?, ?, ?)
                """, (
                    university_key,
                    name,
                    email,
                    phone,
                    role
                ))

                conn.commit()

                refresh_operators()

                messagebox.showinfo(
                    "Success",
                    "Operator added successfully!"
                )


            except Exception as error:

                if conn:
                    conn.rollback()

                messagebox.showerror(
                    "Add Error",
                    str(error)
                )


            finally:

                if conn:
                    conn.close()


        # ==================================
        # K. UPDATE OPERATOR
        # ==================================

        def update_operator():

            if selected_operator_id is None:

                messagebox.showwarning(
                    "No Selection",
                    "Please select an operator first."
                )

                return


            university_key = university_entry.get().strip()
            name = name_entry.get().strip()
            email = email_entry.get().strip()
            phone = phone_entry.get().strip()
            role = role_entry.get().strip()


            if not all([
                university_key,
                name,
                email,
                phone,
                role
            ]):

                messagebox.showwarning(
                    "Missing Information",
                    "Please fill in all fields."
                )

                return


            conn = None

            try:

                conn = get_connection()
                cursor = conn.cursor()

                cursor.execute("""
                    UPDATE operator
                    SET university_key = ?,
                        name = ?,
                        email = ?,
                        phone = ?,
                        role = ?
                    WHERE operator_id = ?
                """, (
                    university_key,
                    name,
                    email,
                    phone,
                    role,
                    selected_operator_id
                ))

                conn.commit()

                refresh_operators()

                messagebox.showinfo(
                    "Success",
                    "Operator updated successfully!"
                )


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


        # ==================================
        # L. DELETE OPERATOR
        # ==================================

        def delete_operator():

            nonlocal selected_operator_id

            if selected_operator_id is None:

                messagebox.showwarning(
                    "No Selection",
                    "Please select an operator first."
                )

                return


            confirm = messagebox.askyesno(
                "Confirm Deletion",
                "Are you sure you want to delete this operator?"
            )

            if not confirm:
                return


            conn = None

            try:

                conn = get_connection()
                cursor = conn.cursor()

                cursor.execute("""
                    DELETE FROM operator
                    WHERE operator_id = ?
                """, (selected_operator_id,))


                if cursor.rowcount == 0:

                    messagebox.showwarning(
                        "Not Found",
                        "The selected operator no longer exists."
                    )

                    return


                conn.commit()

                # Clear the form
                clear_form()

                # Refresh the table
                refresh_operators()

                messagebox.showinfo(
                    "Success",
                    "Operator deleted successfully!"
                )


            except Exception as error:

                if conn:
                    conn.rollback()

                messagebox.showerror(
                    "Delete Error",
                    str(error)
                )


            finally:

                if conn:
                    conn.close()


        # ==================================
        # M. CLEAR FORM
        # ==================================

        def clear_form():

            nonlocal selected_operator_id

            university_entry.delete(0, "end")
            name_entry.delete(0, "end")
            email_entry.delete(0, "end")
            phone_entry.delete(0, "end")
            role_entry.delete(0, "end")

            selected_operator_id = None

            # Remove table selection
            for item in operators_table.selection():
                operators_table.selection_remove(item)


        # ==================================
        # N. SEARCH OPERATOR
        # ==================================

        def search_operator():

            nonlocal selected_operator_id

            search_text = search_entry.get().strip()

            # Empty search displays all operators
            if not search_text:

                refresh_operators()
                return


            conn = None

            try:

                conn = get_connection()
                cursor = conn.cursor()

                cursor.execute("""
                    SELECT
                        operator_id,
                        university_key,
                        name,
                        email,
                        phone,
                        role
                    FROM operator
                    WHERE name LIKE ?
                       OR email LIKE ?
                """, (
                    f"%{search_text}%",
                    f"%{search_text}%"
                ))


                rows = cursor.fetchall()

                # Reset previous selection
                selected_operator_id = None

                # Clear old table rows
                for item in operators_table.get_children():
                    operators_table.delete(item)

                # Display matching records
                for operator in rows:

                    operators_table.insert(
                        "",
                        "end",
                        values=(
                            operator[0],
                            operator[1],
                            operator[2],
                            operator[3],
                            operator[4],
                            operator[5]
                        )
                    )


                if not rows:

                    messagebox.showinfo(
                        "Search Results",
                        "No matching operators found."
                    )


            except Exception as error:

                messagebox.showerror(
                    "Search Error",
                    str(error)
                )


            finally:

                if conn:
                    conn.close()


        # ==================================
        # O. BUTTONS FRAME
        # ==================================

        buttons_frame = ctk.CTkFrame(
            form_frame,
            fg_color="transparent"
        )

        buttons_frame.pack(
            anchor="w",
            padx=15,
            pady=10
        )


        # Add button
        add_button = ctk.CTkButton(
            buttons_frame,
            text="Add Operator",
            command=add_operator,
            width=150,
            fg_color="#2563EB"
        )

        add_button.pack(
            side="left",
            padx=(0, 10)
        )


        # Update button
        update_button = ctk.CTkButton(
            buttons_frame,
            text="Update Operator",
            command=update_operator,
            width=150,
            fg_color="#0F766E"
        )

        update_button.pack(side="left")


        # Delete button
        delete_button = ctk.CTkButton(
            buttons_frame,
            text="Delete Operator",
            command=delete_operator,
            width=150,
            fg_color="#DC2626",
            hover_color="#B91C1C"
        )

        delete_button.pack(
            side="left",
            padx=10
        )


        # Clear button
        clear_button = ctk.CTkButton(
            buttons_frame,
            text="Clear Form",
            command=clear_form,
            width=150,
            fg_color="#64748B",
            hover_color="#475569"
        )

        clear_button.pack(
            side="left",
            padx=10
        )


        # ==================================
        # P. SEARCH BUTTONS
        # ==================================

        search_button = ctk.CTkButton(
            search_frame,
            text="Search",
            command=search_operator,
            width=100
        )

        search_button.pack(
            side="left",
            padx=5
        )


        show_all_button = ctk.CTkButton(
            search_frame,
            text="Show All",
            command=refresh_operators,
            width=100,
            fg_color="#64748B"
        )

        show_all_button.pack(
            side="left",
            padx=5
        )


        # ==================================
        # Q. SCROLLBAR
        # ==================================

        scrollbar = ttk.Scrollbar(
            table_frame,
            orient="vertical",
            command=operators_table.yview
        )

        operators_table.configure(
            yscrollcommand=scrollbar.set
        )


        operators_table.pack(
            side="left",
            fill="both",
            expand=True,
            padx=10,
            pady=10
        )

        scrollbar.pack(
            side="right",
            fill="y",
            pady=10
        )


        # ==================================
        # R. LOAD INITIAL RECORDS
        # ==================================

        refresh_operators()


    # --------------------------------------
    # REPORTS PAGE
    # --------------------------------------

    # --------------------------------------
    # REPORTS PAGE
    # --------------------------------------

    elif page_name == "Reports":

        # Page heading
        heading = ctk.CTkLabel(
            content_frame,
            text="Ground Station Utilization Report",
            font=("Arial", 22, "bold"),
            text_color="#172554"
        )

        heading.pack(anchor="w", pady=10)

        description = ctk.CTkLabel(
            content_frame,
            text="Overview of passes, contacts, and ground station usage.",
            font=("Arial", 13),
            text_color="#64748B"
        )

        description.pack(anchor="w", pady=(0, 15))

        # Summary cards frame
        summary_frame = ctk.CTkFrame(
            content_frame,
            fg_color="transparent"
        )

        summary_frame.pack(
            fill="x",
            pady=10
        )

        # Create four cards
        card_data = [
            ("Total Stations", "0", "#E0ECFF", "#1D4ED8"),
            ("Total Passes", "0", "#DCFCE7", "#15803D"),
            ("Total Contacts", "0", "#F3E8FF", "#7E22CE"),
            ("Contact Minutes", "0", "#FEF3C7", "#B45309")
        ]

        summary_labels = []

        for title, value, bg_color, text_color in card_data:

            card = ctk.CTkFrame(
                summary_frame,
                fg_color=bg_color,
                corner_radius=12
            )

            card.pack(
                side="left",
                fill="both",
                expand=True,
                padx=6,
                pady=5
            )

            title_label = ctk.CTkLabel(
                card,
                text=title,
                font=("Segoe UI", 12, "bold"),
                text_color=text_color
            )

            title_label.pack(
                anchor="w",
                padx=15,
                pady=(12, 3)
            )

            value_label = ctk.CTkLabel(
                card,
                text=value,
                font=("Segoe UI", 26, "bold"),
                text_color=text_color
            )

            value_label.pack(
                anchor="w",
                padx=15,
                pady=(0, 12)
            )

            summary_labels.append(value_label)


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
            "ID",
            "Ground Station",
            "Status",
            "Capacity",
            "Total Passes",
            "Total Contacts",
            "Successful",
            "Failed",
            "Minutes"
        )

        report_table = ttk.Treeview(
            table_frame,
            columns=columns,
            show="headings",
            height=10
        )

        # Professional table styling
        style = ttk.Style()

        style.theme_use("clam")

        style.configure(
            "Treeview",
            background="#FFFFFF",
            foreground="#1E293B",
            rowheight=38,
            fieldbackground="#FFFFFF",
            font=("Segoe UI", 11)
        )

        style.configure(
            "Treeview.Heading",
            background="#E2E8F0",
            foreground="#172554",
            font=("Segoe UI", 11, "bold"),
            padding=10
        )

        style.map(
            "Treeview",
            background=[("selected", "#BFDBFE")],
            foreground=[("selected", "#1E3A8A")]
        )

        # Alternating row colors
        report_table.tag_configure(
            "evenrow",
            background="#FFFFFF"
        )

        report_table.tag_configure(
            "oddrow",
            background="#F1F5F9"
        )



        for column in columns:

            report_table.heading(
                column,
                text=column
            )

            report_table.column(
                column,
                width=110,
                anchor="center"
            )

        # Load report data
        def refresh_report():

            # Clear old rows
            for item in report_table.get_children():
                report_table.delete(item)

            try:
                rows = get_ground_station_utilization()

                # Calculate summary values

                total_stations = len(rows)
                total_passes = sum(row[4] for row in rows)
                total_contacts = sum(row[5] for row in rows)
                total_minutes = sum(float(row[8]) for row in rows)

                # Update the four summary cards'

                summary_labels[0].configure(text=str(total_stations))
                summary_labels[1].configure(text=str(total_passes))
                summary_labels[2].configure(text=str(total_contacts))
                summary_labels[3].configure(text=f"{total_minutes:.1f}")


                for index, row in enumerate(rows):

                    row_tag = "evenrow" if index % 2 == 0 else "oddrow"

                    report_table.insert(
                        "",
                        "end",
                        values=(
                            row[0],
                            row[1],
                            row[2],
                            row[3],
                            row[4],
                            row[5],
                            row[6],
                            row[7],
                            round(float(row[8]), 2)
                        ),
                        tags=(row_tag,)
                    )

                if not rows:
                    messagebox.showinfo(
                        "Report",
                        "No ground station data found."
                    )

            except Exception as error:

                messagebox.showerror(
                    "Report Error",
                    str(error)
                )

        # Refresh button
        refresh_button = ctk.CTkButton(
            content_frame,
            text="Refresh Report",
            command=refresh_report,
            width=150,
            fg_color="#2563EB"
        )

        refresh_button.pack(
            anchor="w",
            pady=10
        )

        # Scrollbar
        scrollbar = ttk.Scrollbar(
            table_frame,
            orient="vertical",
            command=report_table.yview
        )

        report_table.configure(
            yscrollcommand=scrollbar.set
        )

        report_table.pack(
            side="left",
            fill="both",
            expand=True,
            padx=10,
            pady=10
        )

        scrollbar.pack(
            side="right",
            fill="y",
            pady=10
        )

        # Load report automatically
        refresh_report()



# ==========================================
# 10. SIDEBAR NAVIGATION
# ==========================================

pages = [
    "Dashboard",
    "Universities",
    "Operators",
    "University-Operator",
    "Satellites",
    "Ground Stations",
    "Contact Requests",
    "Pass Scheduling",
    "Conflicts",
    "Reports"
]


nav_buttons = {}


def navigate_to_page(page_name):
    show_page(page_name)

    for name, button in nav_buttons.items():
        is_active = name == page_name
        button.configure(
            fg_color="#2563EB" if is_active else "#1E293B",
            hover_color="#1D4ED8" if is_active else "#253650",
            text_color="#FFFFFF" if is_active else "#CBD5E1",
            font=("Arial", 12, "bold" if is_active else "normal")
        )


for page in pages:

    button = ctk.CTkButton(
        sidebar,
        text=page,
        height=42,
        corner_radius=9,
        anchor="w",
        fg_color="#1E293B",
        hover_color="#253650",
        text_color="#CBD5E1",
        font=("Arial", 12),
        command=lambda name=page: navigate_to_page(name)
    )

    button.pack(
        fill="x",
        padx=14,
        pady=4
    )
    nav_buttons[page] = button


# ==========================================
# 11. SHOW INITIAL PAGE
# ==========================================

navigate_to_page("Dashboard")


# ==========================================
# 12. START APPLICATION
# ==========================================

app.mainloop()
