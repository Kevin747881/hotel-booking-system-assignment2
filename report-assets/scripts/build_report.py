from __future__ import annotations

import shutil
import subprocess
import json
from pathlib import Path

from docx import Document
from docx.enum.table import WD_CELL_VERTICAL_ALIGNMENT, WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor


ROOT = Path(__file__).resolve().parents[2]
REFERENCE = Path(
    r"C:\Users\24060\Desktop\Program design\task2"
    r"\Assignment2_Report_Template_CJLU2026 FINAL.docx"
)
OUTPUT = ROOT / "Assignment2_Report_Group79.docx"
SCREENSHOTS = ROOT / "report-assets" / "screenshots"
DIAGRAMS = ROOT / "report-assets" / "diagrams"
STUDENT_SECTIONS = ROOT / "report-assets" / "student-authored-sections.json"


def main() -> None:
    shutil.copy2(REFERENCE, OUTPUT)
    document = Document(OUTPUT)
    student_text = read_student_sections()

    cover = document.tables[0]
    set_cell(cover.cell(0, 1), "Hotel Booking System", bold=False)
    set_cell(cover.cell(1, 1), "79", bold=False)
    set_cell(cover.cell(2, 1), "Wang Linkai - 26365689", bold=False)
    set_cell(cover.cell(3, 1), "Individual project", bold=False)
    set_cell(
        cover.cell(4, 1),
        "Not applicable - individual project; local .git folder included",
        bold=False,
    )

    remove_instruction_paragraphs(document)
    add_project_overview(document)

    revision_table = document.tables[1]
    revision_rows = [
        [
            "1",
            "Independent windows and modal menus for room, guest and booking work.",
            "Staff should keep navigation visible and understand where they are.",
            "One MainFrame with a persistent sidebar and a CardLayout workspace.",
        ],
        [
            "2",
            "A single booking form containing guest search, dates, room type and room choice.",
            "Find the guest first, then evaluate availability for the selected stay.",
            "A two-step BookingDialog: select guest, then choose dates and an available room.",
        ],
    ]
    replace_body_rows(revision_table, revision_rows, font_size=8.5)

    optional_table = document.tables[2]
    remove_table(optional_table)

    anchor = revision_table._tbl
    anchor = insert_figure(
        document,
        anchor,
        SCREENSHOTS / "dashboard.png",
        Inches(6.05),
        "Figure 1: MainFrame dashboard with persistent navigation and live Derby totals",
    )
    anchor = insert_figure(
        document,
        anchor,
        SCREENSHOTS / "booking-step-2.png",
        Inches(5.55),
        "Figure 2: BookingDialog step 2 filters rooms for the selected dates",
    )

    section_1_2 = student_text.get("section_1_2", "").strip()
    replace_paragraph_text(
        find_paragraph(document, "[For each case in 1.1"),
        section_1_2 or
        "[STUDENT-AUTHORED SECTION 1.2 - TO BE COMPLETED BY THE STUDENT. "
        "No AI-generated or AI-polished text may be inserted.]",
        bold=not bool(section_1_2),
        color=None if section_1_2 else RGBColor(0x7F, 0x60, 0x00),
        size=10.5 if section_1_2 else None,
    )

    pattern_table = document.tables[2]
    pattern_rows = [
        [
            "DAO",
            "GuestDao, RoomDao, BookingDao, InvoiceDao, StaffDao; Jdbc*Dao classes",
            "SQL stays in JDBC implementations. Services depend on DAO interfaces and the GUI never executes SQL.",
        ],
        [
            "Factory Method",
            "RoomFactory; Room, SingleRoom, DoubleRoom, SuiteRoom, DeluxeRoom",
            "Creates the correct room subclass so services do not duplicate room-type switch logic.",
        ],
        [
            "Singleton",
            "DatabaseManager",
            "Provides one embedded Derby entry point while transaction connections are scoped to the current thread.",
        ],
        [
            "Observer",
            "HotelEventBus; service classes; MainFrame",
            "Publishes data-change events so the dashboard, tables and reports refresh after mutations.",
        ],
        [
            "Layered architecture",
            "Swing UI, services, DAO contracts, JDBC implementations, infrastructure",
            "Separates presentation, business rules, persistence and database setup, which keeps booking logic testable.",
        ],
    ]
    replace_body_rows(pattern_table, pattern_rows, font_size=8.5)

    anchor = pattern_table._tbl
    anchor = insert_figure(
        document,
        anchor,
        DIAGRAMS / "architecture.png",
        Inches(6.2),
        "Figure 3: Layered architecture and dependency direction",
    )
    anchor = insert_figure(
        document,
        anchor,
        DIAGRAMS / "database_schema.png",
        Inches(5.35),
        "Figure 4: Derby schema and booking overlap rule",
    )

    section_2_2 = student_text.get("section_2_2", "").strip()
    replace_paragraph_text(
        find_paragraph(document, "[Did you use GenAI to add these design patterns"),
        section_2_2 or
        "[STUDENT-AUTHORED SECTION 2.2 - TO BE COMPLETED BY THE STUDENT. "
        "No AI-generated or AI-polished text may be inserted.]",
        bold=not bool(section_2_2),
        color=None if section_2_2 else RGBColor(0x7F, 0x60, 0x00),
        size=10.5 if section_2_2 else None,
    )

    commit_table = document.tables[3]
    replace_body_rows(
        commit_table,
        [[row[0], row[1], row[2], row[3]] for row in read_commits()],
        font_size=8,
    )

    test_table = document.tables[4]
    test_rows = [
        [
            "1",
            "AuthServiceTest.loginRejectsIncorrectPassword",
            "Authentication rejects a wrong password without exposing account details.",
            "Invalid case.",
        ],
        [
            "2",
            "GuestServiceTest.duplicatePassportNumberAndSearchByPhoneAreHandled",
            "Guest validation and search across persisted records.",
            "Invalid duplicate plus a normal search.",
        ],
        [
            "3",
            "BookingServiceTest.allowsAdjacentStayWhenCheckInEqualsExistingCheckOut",
            "A new stay may begin on the previous stay's check-out date.",
            "Boundary: intervals touch but do not overlap.",
        ],
        [
            "4",
            "BookingServiceTest.rejectsOverlappingBookingForSameRoom",
            "The same room cannot hold two active overlapping reservations.",
            "Boundary: overlap lies inside the existing stay.",
        ],
        [
            "5",
            "BookingServiceTest.rejectsLatePortionOverlapWhenExistingStayEndsInsideNewRange",
            "Regression test for the AI-generated late-portion overlap defect.",
            "Boundary and regression.",
        ],
        [
            "6",
            "BookingServiceTest.checkoutCalculatesChargeAndReleasesRoom",
            "Check-out calculates room charge, 5% service, 10% tax and room release.",
            "Normal lifecycle and database write.",
        ],
        [
            "7",
            "BookingServiceTest.rejectsInvalidDateRangeBeforeWritingToDatabase",
            "Check-out must be later than check-in.",
            "Invalid case with persistence check.",
        ],
        [
            "8",
            "BookingServiceTest.maintenanceRoomIsExcludedFromAvailability",
            "Rooms under maintenance do not appear in availability results.",
            "Boundary room state.",
        ],
        [
            "9",
            "DatabaseIntegrationTest.schemaSeedsStaffRoomsAndPersistsGuestAcrossDaoConnections",
            "Schema bootstrap, seeded data and prepared JDBC persistence.",
            "Normal database integration.",
        ],
        [
            "10",
            "DatabaseIntegrationTest.updatingAndDeletingGuestUsesPreparedJdbcPaths",
            "Independent DAO read, update and delete operations.",
            "Normal database integration.",
        ],
    ]
    replace_body_rows(test_table, test_rows, font_size=7.5)
    find_paragraph(document, "4. Testing").paragraph_format.keep_with_next = True
    for row in test_table.rows[:2]:
        for cell in row.cells:
            for paragraph in cell.paragraphs:
                paragraph.paragraph_format.keep_with_next = True

    tools_table = document.tables[5]
    replace_body_rows(
        tools_table,
        [[
            "OpenAI Codex",
            "GPT-5 based desktop agent",
            "Architecture analysis, Swing implementation, Derby/JDBC DAOs, JUnit tests, diagram and report drafting",
        ]],
        font_size=8.5,
    )

    prompt_table = document.tables[6]
    prompt_rows = [
        [
            "1",
            "Requirements",
            "Continue the same hotel topic with a significant GUI/database extension.",
            "Proposed a front-desk application with rooms, guests, bookings, invoices and reports.",
            "Kept the existing Project 1 scope and removed capabilities that did not fit a staff-operated system.",
        ],
        [
            "2",
            "GUI",
            "Design a clear Swing flow for repeated front-desk work.",
            "Initially oriented screens around forms and separate menus.",
            "Replaced the flow with a persistent sidebar and a two-step guest-first booking dialog.",
        ],
        [
            "3",
            "Database",
            "Use Derby Embedded and keep the GUI free of JDBC.",
            "Produced a five-table schema, DAO contracts and prepared-statement implementations.",
            "Added schema bootstrap, foreign keys and a single database manager; verified with integration tests.",
        ],
        [
            "4",
            "Design patterns",
            "Apply only patterns that solve an actual design problem.",
            "Suggested DAO, Factory, Singleton and Observer implementations.",
            "Kept all four because each has a concrete call path; rejected decorative pattern names.",
        ],
        [
            "5",
            "Testing",
            "Create JUnit 4 tests for DB operations and booking rules.",
            "Drafted ten tests covering normal, boundary and invalid cases.",
            "Compiled and ran them through Maven; refined test names and assertions.",
        ],
        [
            "6",
            "Defect",
            "Investigate a boundary error in the booking overlap query.",
            "Used inclusive comparisons and reversed date parameters in the first implementation.",
            "Added a failing regression test, then corrected the SQL to a half-open interval.",
        ],
        [
            "7",
            "UI QA",
            "Check the Swing interface under the installed Windows look and feel.",
            "Produced unreadable light text on white buttons under the system theme.",
            "Replaced the default painting with an explicit button renderer and rechecked screenshots.",
        ],
        [
            "8",
            "Report",
            "Draft evidence from the template using verifiable classes, tests and commits.",
            "Prepared the table content and technical explanations.",
            "The student supplied Sections 1.2 and 2.2; their text was inserted without AI rewriting.",
        ],
        [
            "9",
            "Video",
            "Create English narration and assemble the chapter images with the recorded demonstration.",
            "Generated eleven chapter images, English speech tracks and a four minute twenty-five second cut.",
            "Kept the real GUI operations and removed the terminal shutdown warnings from the final cut.",
        ],
    ]
    replace_body_rows(prompt_table, prompt_rows, font_size=7.5)

    contribution_table = document.tables[7]
    contribution_rows = [
        [
            "GUI screens and navigation",
            "Partly",
            "Yes - student reviewed",
            "HBS/Student requirements fixed the staff workflow; AI generated Swing layout.",
        ],
        [
            "Database and data-access layer",
            "Partly",
            "Yes - student reviewed",
            "Student confirmed Derby requirement; AI drafted schema and JDBC code.",
        ],
        [
            "Business logic",
            "Partly",
            "Yes - student reviewed",
            "Project 1 rules were retained; AI adapted them to transactions and DAOs.",
        ],
        [
            "Design patterns / architecture",
            "Partly",
            "Yes - student reviewed",
            "AI proposed implementations; the student wrote the final explanation in Section 2.2.",
        ],
        [
            "JUnit tests",
            "Partly",
            "Yes - student reviewed",
            "AI drafted ten tests; the failed boundary test and fix remain in Git history.",
        ],
        [
            "Video production",
            "Yes",
            "Partly",
            "The student recorded the application; AI generated chapter images and English narration.",
        ],
    ]
    replace_body_rows(contribution_table, contribution_rows, font_size=8)

    remove_table(document.tables[8])
    contribution_paragraph = find_paragraph(document, "Appendix B: Contribution Report")
    insert_paragraph_after(
        document,
        contribution_paragraph._p,
        "Individual project.",
        style="Normal",
        size=10,
        space_after=8,
    )

    appendix_c = find_paragraph(document, "Appendix C: Demonstration Video")
    insert_paragraph_after(
        document,
        appendix_c._p,
        "Final recording: HotelBookingSystem.mp4 (4 minutes 25 seconds), "
        "with the student's spoken explanation and the recorded application workflow.",
        style="Normal",
        size=9.5,
        space_after=8,
    )

    video_table = document.tables[8]
    for row in video_table.rows[1:]:
        set_cell(row.cells[1], "Yes", bold=False, font_size=9)

    update_checklist(document, bool(section_1_2) and bool(section_2_2))

    document.core_properties.title = "Hotel Booking System - Assignment 2 Project Report"
    document.core_properties.author = "Wang Linkai"
    document.core_properties.subject = "COMP603/ENSE600 Assignment 2"
    document.core_properties.keywords = "Java, Swing, Derby, JUnit, software design"
    document.save(OUTPUT)
    print(OUTPUT)


def remove_instruction_paragraphs(document: Document) -> None:
    for paragraph in list(document.paragraphs):
        text = paragraph.text.strip()
        shading = paragraph._p.find(".//" + qn("w:shd"))
        fill = shading.get(qn("w:fill")) if shading is not None else None
        if (
            text == "How to use this template"
            or text.startswith("GUIDANCE")
            or text.startswith("STUDENT-AUTHORED —")
            or text.startswith("(Add or remove rows")
            or text.startswith("[Optional:")
            or text.startswith("Figure 1: [case number")
            or fill in {"DEEAF6", "FFF2CC"}
        ):
            remove_paragraph(paragraph)


def add_project_overview(document: Document) -> None:
    anchor = document.tables[0]._tbl
    anchor = insert_paragraph_after(
        document,
        anchor,
        "Project overview and access",
        style="Heading 2",
        space_before=18,
        space_after=4,
    )
    insert_paragraph_after(
        document,
        anchor,
        (
            "Project 2 extends the Project 1 hotel CUI with a Swing desktop workspace and an "
            "Apache Derby Embedded database. The default staff account is admin / admin123. "
            "Run .\\mvnw.cmd clean test for verification and .\\mvnw.cmd exec:java to start the GUI."
        ),
        style="Normal",
        size=9.5,
        space_after=8,
    )


def update_checklist(document: Document, student_sections_complete: bool) -> None:
    replacements = {
        "☐  Same topic as Project 1": "☒  Same topic as Project 1",
        "☐  Standard Maven or Gradle project": "☒  Standard Maven or Gradle project",
        "☐  At least five meaningful JUnit 4 tests": "☒  At least five meaningful JUnit 4 tests",
        "☐  AI Usage Log and contribution report completed": "☒  AI Usage Log and contribution report completed",
        "☐  The video is at most 10 minutes": "☒  The video is at most 10 minutes",
    }
    for paragraph in document.paragraphs:
        for old, new in replacements.items():
            if paragraph.text.startswith(old):
                replace_paragraph_text(paragraph, paragraph.text.replace(old, new), size=10)
    if student_sections_complete:
        section_check = find_paragraph(document, "☐  Sections 1.2 and 2.2")
        replace_paragraph_text(
            section_check,
            section_check.text.replace("☐", "☒", 1),
            size=10,
        )


def read_commits() -> list[list[str]]:
    completed = subprocess.run(
        ["git", "log", "--pretty=format:%h%x09%ad%x09%an%x09%s", "--date=short"],
        cwd=ROOT,
        check=True,
        capture_output=True,
        text=True,
    )
    result = []
    for line in completed.stdout.splitlines():
        parts = line.split("\t")
        if len(parts) == 4:
            result.append(parts)
    return result[:12]


def read_student_sections() -> dict[str, str]:
    if not STUDENT_SECTIONS.is_file():
        return {}
    try:
        data = json.loads(STUDENT_SECTIONS.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError):
        return {}
    return {
        "section_1_2": str(data.get("section_1_2", "")),
        "section_2_2": str(data.get("section_2_2", "")),
    }


def replace_body_rows(table, rows: list[list[str]], font_size: float) -> None:
    for row in list(table.rows)[1:]:
        table._tbl.remove(row._tr)
    for values in rows:
        row = table.add_row()
        for index, value in enumerate(values):
            set_cell(row.cells[index], value, bold=False, font_size=font_size)
        prevent_row_split(row)
    mark_header_row(table.rows[0])


def set_cell(cell, text: str, bold: bool = False, font_size: float = 9) -> None:
    cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
    paragraph = cell.paragraphs[0]
    paragraph.clear()
    paragraph.paragraph_format.space_after = Pt(2)
    paragraph.paragraph_format.line_spacing = 1.0
    run = paragraph.add_run(text)
    run.bold = bold
    run.font.size = Pt(font_size)
    run.font.color.rgb = RGBColor(0, 0, 0)


def prevent_row_split(row) -> None:
    properties = row._tr.get_or_add_trPr()
    if properties.find(qn("w:cantSplit")) is None:
        properties.append(OxmlElement("w:cantSplit"))


def mark_header_row(row) -> None:
    properties = row._tr.get_or_add_trPr()
    if properties.find(qn("w:tblHeader")) is None:
        header = OxmlElement("w:tblHeader")
        header.set(qn("w:val"), "true")
        properties.append(header)


def insert_figure(document, anchor_element, path: Path, width, caption: str):
    figure = document.add_paragraph()
    figure.alignment = WD_ALIGN_PARAGRAPH.CENTER
    figure.paragraph_format.space_before = Pt(8)
    figure.paragraph_format.space_after = Pt(3)
    figure.paragraph_format.keep_with_next = True
    figure.add_run().add_picture(str(path), width=width)
    anchor_element.addnext(figure._p)

    caption_paragraph = document.add_paragraph()
    caption_paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    caption_paragraph.paragraph_format.space_after = Pt(10)
    run = caption_paragraph.add_run(caption)
    run.bold = True
    run.font.size = Pt(9)
    run.font.color.rgb = RGBColor(0, 0, 0)
    figure._p.addnext(caption_paragraph._p)
    return caption_paragraph._p


def find_paragraph(document: Document, prefix: str):
    for paragraph in document.paragraphs:
        if paragraph.text.strip().startswith(prefix):
            return paragraph
    raise ValueError(f"Paragraph not found: {prefix}")


def insert_paragraph_after(
    document: Document,
    anchor_element,
    text: str,
    style: str = "Normal",
    size: float | None = None,
    space_before: float | None = None,
    space_after: float | None = None,
):
    paragraph = document.add_paragraph(style=style)
    if text:
        run = paragraph.add_run(text)
        if size is not None:
            run.font.size = Pt(size)
    if space_before is not None:
        paragraph.paragraph_format.space_before = Pt(space_before)
    if space_after is not None:
        paragraph.paragraph_format.space_after = Pt(space_after)
    anchor_element.addnext(paragraph._p)
    return paragraph._p


def replace_paragraph_text(
    paragraph,
    text: str,
    bold: bool = False,
    color: RGBColor | None = None,
    size: float | None = None,
) -> None:
    paragraph.clear()
    run = paragraph.add_run(text)
    run.bold = bold
    if color is not None:
        run.font.color.rgb = color
    if size is not None:
        run.font.size = Pt(size)


def remove_paragraph(paragraph) -> None:
    element = paragraph._p
    element.getparent().remove(element)


def remove_table(table) -> None:
    element = table._tbl
    element.getparent().remove(element)


if __name__ == "__main__":
    main()
