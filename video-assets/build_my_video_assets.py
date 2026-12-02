from __future__ import annotations

import math
import textwrap
from pathlib import Path

import cv2
from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parents[1]
SOURCE_VIDEO = Path(r"D:\gun demo\Desktop\Desktop 2026.12.02 - 21.13.26.06.mp4")
OUTPUT = ROOT / "video-assets" / "own-recording-edit"
SLIDES = OUTPUT / "chapter-slides"
STILLS = OUTPUT / "source-stills"
WIDTH, HEIGHT = 1920, 1080

NAVY = "#091426"
NAVY_2 = "#10213A"
INK = "#162235"
WHITE = "#F8FAFC"
MUTED = "#A9B7C8"
GOLD = "#D4A44C"
GREEN = "#58C99B"
RED = "#F08A8A"
PANEL = "#F4F6F8"
LINE = "#293A52"

FONT_REGULAR = Path(r"C:\Windows\Fonts\segoeui.ttf")
FONT_BOLD = Path(r"C:\Windows\Fonts\segoeuib.ttf")
FONT_SEMIBOLD = Path(r"C:\Windows\Fonts\seguisb.ttf")
FONT_MONO = Path(r"C:\Windows\Fonts\consola.ttf")
FONT_MONO_BOLD = Path(r"C:\Windows\Fonts\consolab.ttf")


def font(path: Path, size: int) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(str(path), size)


def add_text(
    draw: ImageDraw.ImageDraw,
    xy: tuple[int, int],
    text: str,
    size: int,
    color: str = WHITE,
    bold: bool = False,
    mono: bool = False,
    width: int | None = None,
    spacing: int = 14,
) -> int:
    chosen = FONT_MONO_BOLD if mono and bold else FONT_MONO if mono else FONT_BOLD if bold else FONT_REGULAR
    text_font = font(chosen, size)
    x, y = xy
    lines: list[str] = []
    for paragraph in text.split("\n"):
        if width:
            lines.extend(textwrap.wrap(paragraph, width=max(8, width // max(8, size // 2))) or [""])
        else:
            lines.append(paragraph)
    for line in lines:
        draw.text((x, y), line, font=text_font, fill=color)
        y += size + spacing
    return y


def base_slide(title: str, part: str, slide_number: int) -> tuple[Image.Image, ImageDraw.ImageDraw]:
    image = Image.new("RGB", (WIDTH, HEIGHT), NAVY)
    draw = ImageDraw.Draw(image)
    for x in range(0, WIDTH, 80):
        draw.line((x, 0, x, HEIGHT), fill="#142640", width=1)
    for y in range(0, HEIGHT, 80):
        draw.line((0, y, WIDTH, y), fill="#142640", width=1)

    draw.rectangle((54, 43, 112, 101), fill=GOLD)
    add_text(draw, (69, 58), "HBS", 22, NAVY, bold=True)
    add_text(draw, (130, 48), "Hotel Booking System", 25, WHITE, bold=True)
    add_text(draw, (131, 82), "COMP603 / ENSE600  |  Project 2", 16, MUTED)
    add_text(draw, (1702, 50), part.upper(), 18, MUTED, bold=True)
    add_text(draw, (1694, 995), f"{slide_number:02d} / 11", 16, MUTED, mono=True)
    add_text(draw, (58, 96), "", 1)
    draw.rectangle((58, 133, 145, 140), fill=GOLD)
    add_text(draw, (58, 166), title, 50, WHITE, bold=True)
    return image, draw


def add_footer(draw: ImageDraw.ImageDraw, text: str) -> None:
    draw.line((58, 1004, 1862, 1004), fill=LINE, width=2)
    add_text(draw, (58, 1022), text, 17, MUTED)


def rounded_image(
    base: Image.Image,
    image_path: Path,
    box: tuple[int, int, int, int],
    radius: int = 18,
) -> None:
    left, top, right, bottom = box
    target_w = right - left
    target_h = bottom - top
    image = Image.open(image_path).convert("RGB")
    scale = min(target_w / image.width, target_h / image.height)
    resized = image.resize((int(image.width * scale), int(image.height * scale)), Image.Resampling.LANCZOS)
    draw_x = left + (target_w - resized.width) // 2
    draw_y = top + (target_h - resized.height) // 2
    mask = Image.new("L", resized.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, resized.width - 1, resized.height - 1), radius=radius, fill=255)
    shadow = Image.new("RGBA", (resized.width + 26, resized.height + 26), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).rounded_rectangle(
        (8, 8, shadow.width - 9, shadow.height - 9),
        radius=radius,
        fill=(0, 0, 0, 125),
    )
    base.paste(shadow, (draw_x - 13, draw_y - 13), shadow)
    base.paste(resized, (draw_x, draw_y), mask)


def extract_application_stills(targets: list[tuple[float, str]]) -> dict[str, Path]:
    capture = cv2.VideoCapture(str(SOURCE_VIDEO))
    if not capture.isOpened():
        raise RuntimeError(f"Could not open video: {SOURCE_VIDEO}")
    fps = capture.get(cv2.CAP_PROP_FPS)
    frame_targets = {round(timestamp * fps): name for timestamp, name in targets}
    results: dict[str, Path] = {}
    index = 0
    while True:
        grabbed = capture.grab()
        if not grabbed:
            break
        if index in frame_targets:
            ok, frame = capture.retrieve()
            if not ok:
                raise RuntimeError(f"Could not read frame at {index / fps:.2f}s")
            image = Image.fromarray(cv2.cvtColor(frame, cv2.COLOR_BGR2RGB))
            crop = image.crop((310, 131, 1610, 920))
            path = STILLS / frame_targets[index]
            crop.save(path)
            results[frame_targets[index]] = path
        index += 1
    capture.release()
    if len(results) != len(targets):
        raise RuntimeError("One or more requested video timestamps were not found.")
    return results


def title_slide() -> Image.Image:
    image = Image.new("RGB", (WIDTH, HEIGHT), NAVY)
    draw = ImageDraw.Draw(image)
    for x in range(0, WIDTH, 80):
        draw.line((x, 0, x, HEIGHT), fill="#142640", width=1)
    for y in range(0, HEIGHT, 80):
        draw.line((0, y, WIDTH, y), fill="#142640", width=1)
    draw.rectangle((72, 64, 134, 126), fill=GOLD)
    add_text(draw, (88, 78), "HBS", 24, NAVY, bold=True)
    add_text(draw, (160, 66), "HOTEL BOOKING SYSTEM", 22, MUTED, bold=True)
    add_text(draw, (72, 285), "Hotel Booking System", 72, WHITE, bold=True)
    add_text(draw, (76, 390), "Assignment 2: Swing GUI, Derby and JUnit 4", 30, "#CBD5E1")
    draw.rectangle((76, 485, 840, 491), fill=GOLD)
    add_text(draw, (76, 530), "System demonstration", 30, WHITE, bold=True)
    add_text(draw, (76, 582), "The same hotel topic, extended with a desktop interface,\nembedded database and automated tests.", 24, MUTED)
    add_text(draw, (76, 910), "COMP603 / ENSE600  |  Group 79  |  Wang Linkai 26365689", 20, MUTED)
    return image


def ai_role_slide() -> Image.Image:
    image, draw = base_slide("Where GenAI helped, and what I reviewed", "Part 1", 2)
    rows = [
        ("01", "Mapped the Project 2 requirements against the existing hotel CUI."),
        ("02", "Drafted the Swing screens, Derby schema, JDBC DAOs and service classes."),
        ("03", "Proposed JUnit 4 tests for database access and booking rules."),
        ("04", "Generated a first overlap query that did not satisfy the date boundary."),
        ("05", "My review: check the workflow, compile and run the system, inspect test evidence."),
    ]
    y = 270
    for number, text in rows:
        draw.ellipse((82, y + 3, 138, y + 59), fill=GOLD)
        add_text(draw, (95, y + 12), number, 20, NAVY, bold=True)
        add_text(draw, (168, y), text, 27, WHITE, bold=False, width=1540)
        y += 128
    add_footer(draw, "The final judgement remains with the student; generated designs and code are treated as reviewable drafts.")
    return image


def prompt_slide() -> Image.Image:
    image, draw = base_slide("Representative prompts", "Part 1", 3)
    prompts = [
        (
            "01",
            "Design the Swing workflow and layered service structure for the existing hotel model.",
        ),
        (
            "02",
            "Use Derby Embedded through DAO interfaces; keep SQL out of the GUI and services.",
        ),
        (
            "03",
            "Write JUnit 4 tests for database operations, invalid input and booking boundary rules.",
        ),
    ]
    y = 250
    for number, prompt in prompts:
        draw.rounded_rectangle((74, y, 1846, y + 168), radius=18, outline=LINE, width=2)
        add_text(draw, (106, y + 37), number, 28, GOLD, bold=True, mono=True)
        add_text(draw, (198, y + 31), f'"{prompt}"', 26, WHITE, width=1590)
        y += 198
    add_footer(draw, "AI output was compiled, executed and checked against the business rules before acceptance.")
    return image


def build_test_slide() -> Image.Image:
    image, draw = base_slide("Build and test evidence", "Part 1", 4)
    add_text(draw, (78, 260), ".\u005cmvnw.cmd clean test", 34, GOLD, bold=True, mono=True)
    add_text(draw, (78, 340), "10", 118, GREEN, bold=True)
    add_text(draw, (245, 375), "tests passed", 34, WHITE, bold=True)
    add_text(draw, (78, 510), "Failures", 23, MUTED)
    add_text(draw, (325, 498), "0", 50, WHITE, bold=True)
    add_text(draw, (520, 510), "Errors", 23, MUTED)
    add_text(draw, (670, 498), "0", 50, WHITE, bold=True)
    add_text(draw, (865, 510), "Build", 23, MUTED)
    add_text(draw, (1005, 498), "SUCCESS", 50, GREEN, bold=True)
    add_text(
        draw,
        (78, 664),
        "Coverage includes authentication, guest validation, booking overlap boundaries,\n"
        "check-out billing, invalid dates, maintenance state and Derby persistence.",
        25,
        WHITE,
        width=1720,
    )
    add_footer(draw, "The recording shows the actual Maven output from this project.")
    return image


def login_dashboard_slide(login: Path, dashboard: Path) -> Image.Image:
    image, draw = base_slide("Staff sign-in and dashboard", "Part 2", 5)
    add_text(draw, (78, 245), "Secure entry", 22, GOLD, bold=True)
    add_text(draw, (980, 245), "Live operational summary", 22, GOLD, bold=True)
    rounded_image(image, login, (58, 290, 900, 890))
    rounded_image(image, dashboard, (960, 290, 1862, 890))
    add_footer(draw, "Default staff account: admin / admin123. Dashboard totals are read from Derby.")
    return image


def booking_slide(guests: Path, booking: Path) -> Image.Image:
    image, draw = base_slide("Guest-first booking workflow", "Part 2", 6)
    add_text(draw, (78, 240), "1  Find or register the guest", 22, GOLD, bold=True)
    add_text(draw, (980, 240), "2  Check dates and available rooms", 22, GOLD, bold=True)
    rounded_image(image, guests, (58, 282, 900, 890))
    rounded_image(image, booking, (960, 282, 1862, 890))
    add_footer(draw, "BookingService checks maintenance and active-date overlap before the reservation is stored.")
    return image


def lifecycle_slide(bookings: Path, reports: Path) -> Image.Image:
    image, draw = base_slide("Reservation lifecycle and invoicing", "Part 2", 7)
    add_text(draw, (78, 240), "Status changes", 22, GOLD, bold=True)
    add_text(draw, (980, 240), "Generated invoice", 22, GOLD, bold=True)
    rounded_image(image, bookings, (58, 282, 900, 890))
    rounded_image(image, reports, (960, 282, 1862, 890))
    add_footer(draw, "Check-out produces room charge + 5% service + 10% tax, then releases the room.")
    return image


def architecture_slide() -> Image.Image:
    image, draw = base_slide("Layered architecture and Derby schema", "Part 3", 8)
    rounded_image(
        image,
        ROOT / "report-assets" / "diagrams" / "architecture.png",
        (56, 238, 1120, 832),
        radius=14,
    )
    rounded_image(
        image,
        ROOT / "report-assets" / "diagrams" / "database_schema.png",
        (1160, 238, 1864, 832),
        radius=14,
    )
    add_text(draw, (58, 858), "Presentation", 22, WHITE, bold=True)
    add_text(draw, (505, 858), "Services", 22, WHITE, bold=True)
    add_text(draw, (790, 858), "DAO / JDBC", 22, WHITE, bold=True)
    add_footer(draw, "DatabaseManager is a Singleton. RoomFactory creates room types. HotelEventBus uses Observer.")
    return image


def defect_slide() -> Image.Image:
    image, draw = base_slide("AI defect and corrected overlap rule", "Part 4", 9)
    add_text(draw, (78, 235), "BEFORE", 22, RED, bold=True)
    add_text(
        draw,
        (78, 284),
        "check_in <= new_check_in\nAND check_out >= new_check_out",
        30,
        RED,
        bold=True,
        mono=True,
        spacing=10,
    )
    add_text(draw, (78, 430), "A late-portion overlap was allowed.", 25, WHITE, width=730)
    add_text(draw, (980, 235), "AFTER", 22, GREEN, bold=True)
    add_text(
        draw,
        (980, 284),
        "check_in < new_check_out\nAND check_out > new_check_in",
        30,
        GREEN,
        bold=True,
        mono=True,
        spacing=10,
    )
    add_text(draw, (980, 430), "Adjacent stays remain valid; true overlaps are rejected.", 25, WHITE, width=800)
    draw.line((950, 224, 950, 505), fill=LINE, width=2)
    add_text(draw, (78, 610), "Regression test", 20, GOLD, bold=True)
    add_text(
        draw,
        (78, 652),
        "rejectsLatePortionOverlapWhenExistingStayEndsInsideNewRange",
        25,
        WHITE,
        bold=True,
        mono=True,
        width=1720,
    )
    add_text(draw, (78, 760), "Test commit: f8d8033", 24, GOLD, bold=True, mono=True)
    add_text(draw, (520, 760), "Fix commit: fc3a96f", 24, GOLD, bold=True, mono=True)
    add_text(draw, (1010, 760), "Final result: 10 / 10 pass", 24, GREEN, bold=True, mono=True)
    add_footer(draw, "The Git history preserves the failing regression test before the fix.")
    return image


def persistence_slide(still: Path) -> Image.Image:
    image, draw = base_slide("Derby keeps the hotel data", "Part 3", 10)
    rounded_image(image, still, (530, 245, 1350, 880))
    add_text(draw, (78, 300), "Persistent state", 28, GOLD, bold=True)
    add_text(
        draw,
        (78, 360),
        "Guests, reservations and invoices remain after the application closes and reopens.",
        24,
        WHITE,
        width=390,
    )
    add_text(draw, (78, 530), "Embedded database", 20, MUTED, bold=True)
    add_text(draw, (78, 570), "data / hotel-booking-db", 22, WHITE, mono=True)
    add_text(draw, (78, 665), "No database service", 20, MUTED, bold=True)
    add_text(draw, (78, 705), "No manual setup", 22, WHITE)
    add_footer(draw, "The screenshot is taken from the recorded application after the demonstration data was created.")
    return image


def summary_slide() -> Image.Image:
    image, draw = base_slide("Demonstration complete", "Part 5", 11)
    add_text(draw, (92, 260), "Delivered", 24, GOLD, bold=True)
    items = [
        ("Swing GUI", "Staff workflow with guest-first booking"),
        ("Derby Embedded", "Persistent rooms, bookings and invoices"),
        ("Architecture", "Layered services, DAO interfaces and JDBC"),
        ("JUnit 4", "10 tests passing, including a regression case"),
    ]
    y = 330
    for index, (heading, detail) in enumerate(items, start=1):
        add_text(draw, (92, y), f"{index:02d}", 30, GOLD, bold=True, mono=True)
        add_text(draw, (180, y - 4), heading, 31, WHITE, bold=True)
        add_text(draw, (520, y), detail, 23, MUTED)
        draw.line((92, y + 60, 1820, y + 60), fill=LINE, width=1)
        y += 118
    add_text(draw, (92, 840), "Thank you", 46, WHITE, bold=True)
    add_text(draw, (92, 905), "Hotel Booking System  |  Group 79  |  Wang Linkai 26365689", 21, MUTED)
    return image


def contact_sheet(paths: list[Path]) -> None:
    thumbs: list[Image.Image] = []
    for path in paths:
        image = Image.open(path).convert("RGB")
        thumbs.append(image.resize((384, 216), Image.Resampling.LANCZOS))
    columns = 3
    rows = math.ceil(len(thumbs) / columns)
    sheet = Image.new("RGB", (columns * 384, rows * 216), "#DDE3EA")
    for index, thumb in enumerate(thumbs):
        sheet.paste(thumb, ((index % columns) * 384, (index // columns) * 216))
    sheet.save(OUTPUT / "contact-sheet.jpg", quality=92)


def main() -> None:
    if not SOURCE_VIDEO.is_file():
        raise FileNotFoundError(SOURCE_VIDEO)
    SLIDES.mkdir(parents=True, exist_ok=True)
    STILLS.mkdir(parents=True, exist_ok=True)
    for stale in STILLS.glob("*.png"):
        stale.unlink()

    stills = extract_application_stills([
        (70.0, "03-guests.png"),
        (100.0, "04-booking.png"),
        (160.0, "05-bookings.png"),
        (170.0, "06-reports.png"),
        (210.0, "07-persisted-state.png"),
    ])
    login = ROOT / "report-assets" / "screenshots" / "login.png"
    dashboard = ROOT / "report-assets" / "screenshots" / "dashboard.png"
    guests = stills["03-guests.png"]
    booking = stills["04-booking.png"]
    bookings = stills["05-bookings.png"]
    reports = stills["06-reports.png"]
    persisted = stills["07-persisted-state.png"]

    slides = {
        "01-title.png": title_slide(),
        "02-ai-role.png": ai_role_slide(),
        "03-prompts.png": prompt_slide(),
        "04-build-test.png": build_test_slide(),
        "05-login-dashboard.png": login_dashboard_slide(login, dashboard),
        "06-guest-booking.png": booking_slide(guests, booking),
        "07-lifecycle-reports.png": lifecycle_slide(bookings, reports),
        "08-architecture.png": architecture_slide(),
        "09-defect-fix.png": defect_slide(),
        "10-persistence.png": persistence_slide(persisted),
        "11-summary.png": summary_slide(),
    }
    for name, image in slides.items():
        image.save(SLIDES / name, quality=95)
    contact_sheet([SLIDES / name for name in slides])
    print(OUTPUT)


if __name__ == "__main__":
    main()
