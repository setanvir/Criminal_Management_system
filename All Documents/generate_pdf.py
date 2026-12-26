from pathlib import Path


def escape(text):
    return text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")


def text(commands, x, y, value, size=10):
    commands.append(
        f"BT /F1 {size} Tf {x} {y} Td ({escape(value)}) Tj ET"
    )


def line(commands, x1, y1, x2, y2):
    commands.append(f"{x1} {y1} m {x2} {y2} l S")


def box(commands, x, y, width, height, title, fields):
    commands.append(f"{x} {y} {width} {height} re S")
    line(commands, x, y + height - 20, x + width, y + height - 20)
    text(commands, x + 7, y + height - 14, title, 9)
    for index, field in enumerate(fields):
        text(commands, x + 7, y + height - 35 - index * 13, field, 7)


def make_page(draw):
    commands = ["0.7 w"]
    draw(commands)
    return ("\n".join(commands)).encode("ascii", "replace")


def page_one(commands):
    text(commands, 42, 754, "CRIMINAL MANAGEMENT SYSTEM", 20)
    text(commands, 42, 731, "Modern Java Swing desktop application", 11)
    text(commands, 42, 690, "PROJECT DESCRIPTION", 13)
    text(commands, 42, 668, "A local academic records application for criminal, case, and investigation", 10)
    text(commands, 42, 652, "assignment data. The redesign uses OOP, searchable tables, validation, and a", 10)
    text(commands, 42, 636, "dashboard while preserving the original Swing workflows.", 10)
    text(commands, 42, 604, "MAIN OBJECTIVES", 13)
    text(commands, 42, 582, "- Demonstrate Java Swing forms, menus, JTable, enums, and date selection.", 9)
    text(commands, 42, 566, "- Connect Criminal and CaseRecord through the CaseAssignment link entity.", 9)
    text(commands, 42, 550, "- Persist each record type separately using Java object serialization.", 9)
    text(commands, 42, 518, "DATA FILES", 13)
    text(commands, 42, 496, "data/criminals.dat    data/cases.dat    data/assignments.dat", 9)
    text(commands, 42, 480, "The files are created automatically. Existing .ser files are migrated when", 9)
    text(commands, 42, 464, "the matching .dat file is not present.", 9)
    text(commands, 42, 430, "ERD: CRIMINAL AND CASE ASSIGNMENT", 13)
    box(commands, 55, 238, 210, 160, "CRIMINAL", [
        "PK criminalId",
        "name, nickname, fatherName",
        "age, birthDate, gender",
        "address, occupation",
        "birthMark (legacy), mostWanted",
        "arrestDate",
    ])
    box(commands, 345, 238, 210, 160, "CASE_ASSIGNMENT", [
        "PK assignmentId",
        "FK criminalId",
        "FK caseId",
        "officerName, role",
        "assignedDate, status",
    ])
    line(commands, 265, 320, 345, 320)
    text(commands, 277, 330, "1", 8)
    text(commands, 277, 306, "0..*", 8)
    text(commands, 55, 204, "One criminal may have multiple assignment records.", 9)
    text(commands, 55, 184, "The assignment stores a foreign-key reference to one criminal and one case.", 9)


def page_two(commands):
    text(commands, 42, 754, "ENTITY RELATIONSHIP AND CLASS DIAGRAM", 18)
    text(commands, 42, 731, "The link entity resolves the many-to-many criminal/case relationship.", 10)
    text(commands, 42, 690, "CASE RECORD ENTITY", 13)
    box(commands, 201, 510, 210, 150, "CASE_RECORD", [
        "PK caseId",
        "title, crimeType",
        "description, location",
        "status, openingDate",
        "closingDate, assignedOfficer",
    ])
    line(commands, 448, 510, 448, 300)
    line(commands, 411, 585, 448, 585)
    line(commands, 411, 350, 448, 350)
    line(commands, 448, 585, 470, 585)
    line(commands, 448, 350, 470, 350)
    box(commands, 55, 255, 185, 160, "Criminal", [
        "- criminalId: String",
        "- name: String",
        "- age: int",
        "- birthDate: Date",
        "- gender: Gender",
        "- arrestDate: Date",
        "+ getters / setters",
    ])
    box(commands, 365, 255, 210, 160, "CaseAssignment", [
        "- assignmentId: String",
        "- criminalId: String",
        "- caseId: String",
        "- officerName, role",
        "- assignedDate: Date",
        "- status: AssignmentStatus",
    ])
    line(commands, 240, 335, 365, 335)
    text(commands, 250, 345, "1", 8)
    text(commands, 250, 321, "0..*", 8)
    text(commands, 450, 600, "1", 8)
    text(commands, 450, 576, "0..*", 8)
    text(commands, 450, 365, "0..*", 8)
    text(commands, 450, 341, "1", 8)
    text(commands, 55, 220, "CaseAssignment holds foreign keys to exactly one Criminal and one CaseRecord.", 9)
    text(commands, 55, 200, "Date is used for arrestDate, openingDate, closingDate, and assignedDate.", 9)


def page_three(commands):
    text(commands, 42, 754, "UI FEATURES AND RUN GUIDE", 18)
    text(commands, 42, 731, "Modern desktop layout, validation, and local persistence", 11)
    text(commands, 42, 688, "APPLICATION UI", 13)
    text(commands, 42, 666, "A navy sidebar and top header provide navigation, date, and administrator profile.", 9)
    text(commands, 42, 650, "The dashboard summarizes criminals, active cases, closed cases, and assignments.", 9)
    text(commands, 42, 634, "Three searchable JTable forms provide Save, Update, Delete, and Clear actions.", 9)
    text(commands, 42, 618, "Tables use alternating rows, column sorting, and empty/search-result states.", 9)
    text(commands, 42, 602, "Calendar popups select dates; Gender uses radio buttons and enums provide case", 9)
    text(commands, 42, 586, "crime, case status, and assignment status choices.", 9)
    text(commands, 42, 554, "VALIDATION AND SAFETY", 13)
    text(commands, 42, 532, "Required fields, unique IDs, ages, and case date order are validated.", 9)
    text(commands, 42, 516, "Delete actions require confirmation. Linked criminals/cases cannot be removed", 9)
    text(commands, 42, 500, "until their assignments are deleted.", 9)
    text(commands, 42, 468, "RUN ON WINDOWS", 13)
    text(commands, 42, 446, "Install JDK 8 or newer. In PowerShell, open the project folder and run:", 9)
    text(commands, 58, 424, ".\\compile.bat", 10)
    text(commands, 58, 406, ".\\run.bat", 10)
    text(commands, 42, 380, "Login: admin / password. The project has no third-party dependencies.", 9)
    text(commands, 42, 344, "ARCHITECTURE", 13)
    text(commands, 42, 322, "Packages: model, repository, controller, view, ui, and util.", 9)
    text(commands, 42, 306, "Full project description, ERD, and class diagram are included with the source.", 9)
    text(commands, 42, 270, "ACADEMIC DEMONSTRATION", 13)
    text(commands, 42, 248, "Use fictional data for a demo. The included login is not secure enough to protect", 9)
    text(commands, 42, 232, "confidential real-world criminal records.", 9)


page_contents = [make_page(page_one), make_page(page_two), make_page(page_three)]
objects = [b"<< /Type /Catalog /Pages 2 0 R >>", b""]
page_references = []
for index, content in enumerate(page_contents):
    page_number = 3 + index * 2
    stream_number = page_number + 1
    page_references.append(f"{page_number} 0 R")
    objects.append(
        f"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] "
        f"/Resources << /Font << /F1 {3 + len(page_contents) * 2} 0 R >> >> "
        f"/Contents {stream_number} 0 R >>".encode("ascii")
    )
    objects.append(
        b"<< /Length " + str(len(content)).encode("ascii") + b" >>\nstream\n"
        + content + b"\nendstream"
    )
objects[1] = (
    f"<< /Type /Pages /Kids [{' '.join(page_references)}] "
    f"/Count {len(page_contents)} >>".encode("ascii")
)
objects.append(b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>")

pdf = bytearray(b"%PDF-1.4\n")
offsets = [0]
for number, obj in enumerate(objects, 1):
    offsets.append(len(pdf))
    pdf.extend(f"{number} 0 obj\n".encode("ascii"))
    pdf.extend(obj)
    pdf.extend(b"\nendobj\n")

xref = len(pdf)
pdf.extend(f"xref\n0 {len(objects) + 1}\n".encode("ascii"))
pdf.extend(b"0000000000 65535 f \n")
for offset in offsets[1:]:
    pdf.extend(f"{offset:010d} 00000 n \n".encode("ascii"))
pdf.extend(
    f"trailer\n<< /Size {len(objects) + 1} /Root 1 0 R >>\n"
    f"startxref\n{xref}\n%%EOF\n".encode("ascii")
)

output = Path(__file__).with_name("SOURCE_DOCUMENT.pdf")
output.write_bytes(pdf)
print(f"Created {output} ({len(page_contents)} pages)")
