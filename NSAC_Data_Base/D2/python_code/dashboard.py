import os

import customtkinter as ctk
from PIL import Image, ImageDraw


PROFILE_NAME = "NSAC Team"
LOGO_PATH = os.path.abspath(
    os.path.join(os.path.dirname(__file__), "..", "..", "nsac_logo_clean.png")
)


def show_dashboard_page(content_frame, navigate_to_page):
    page_background = ctk.CTkFrame(
        content_frame,
        fg_color="#061528",
        corner_radius=0
    )
    page_background.place(x=0, y=0, relwidth=1, relheight=1)

    name_box = ctk.CTkFrame(
        content_frame,
        fg_color="#FFFFFF",
        corner_radius=14,
        width=320,
        height=66
    )
    name_box.place(relx=0.5, rely=0.1, anchor="center")
    ctk.CTkLabel(
        name_box,
        text=PROFILE_NAME,
        font=("Segoe UI", 30, "bold"),
        text_color="#14243A"
    ).pack(expand=True)

    if os.path.exists(LOGO_PATH):
        logo = Image.open(LOGO_PATH).convert("RGBA")
        corner_mask = Image.new("L", logo.size, 0)
        ImageDraw.Draw(corner_mask).rounded_rectangle(
            (0, 0, logo.width - 1, logo.height - 1),
            radius=int(logo.width * 0.08),
            fill=255
        )
        logo.putalpha(corner_mask)
        logo_image = ctk.CTkImage(
            light_image=logo,
            dark_image=logo,
            size=(420, 420)
        )
        ctk.CTkLabel(
            content_frame,
            text="",
            image=logo_image,
            fg_color="transparent"
        ).place(relx=0.5, rely=0.59, anchor="center")
