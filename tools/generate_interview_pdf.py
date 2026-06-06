from pathlib import Path

from PIL import Image, ImageDraw, ImageFont
from reportlab.lib import colors
from reportlab.lib.enums import TA_LEFT, TA_CENTER
from reportlab.lib.pagesizes import letter
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import inch
from reportlab.platypus import (
    BaseDocTemplate,
    Frame,
    Image as RLImage,
    KeepTogether,
    ListFlowable,
    ListItem,
    PageBreak,
    PageTemplate,
    Paragraph,
    Preformatted,
    Spacer,
    Table,
    TableStyle,
)


OUT_DIR = Path("docs")
PDF_PATH = OUT_DIR / "hrms_backend_interview_guide.pdf"
DIAGRAM_PATH = OUT_DIR / "hrms_hand_drawing_diagram_reference.png"


def get_font(size=22, bold=False):
    candidates = [
        "C:/Windows/Fonts/calibrib.ttf" if bold else "C:/Windows/Fonts/calibri.ttf",
        "C:/Windows/Fonts/arialbd.ttf" if bold else "C:/Windows/Fonts/arial.ttf",
    ]
    for path in candidates:
        if Path(path).exists():
            return ImageFont.truetype(path, size)
    return ImageFont.load_default()


def draw_box(draw, xy, text, font, fill="#ffffff", outline="#1f4d78"):
    x1, y1, x2, y2 = xy
    draw.rounded_rectangle(xy, radius=10, fill=fill, outline=outline, width=3)
    lines = text.split("\n")
    line_h = font.getbbox("Ag")[3] - font.getbbox("Ag")[1] + 5
    total_h = line_h * len(lines)
    y = y1 + ((y2 - y1) - total_h) / 2
    for line in lines:
        bbox = draw.textbbox((0, 0), line, font=font)
        w = bbox[2] - bbox[0]
        draw.text((x1 + ((x2 - x1) - w) / 2, y), line, fill="#111111", font=font)
        y += line_h


def arrow(draw, start, end, color="#222222"):
    draw.line([start, end], fill=color, width=3)
    x1, y1 = start
    x2, y2 = end
    if x2 >= x1:
        pts = [(x2, y2), (x2 - 14, y2 - 8), (x2 - 14, y2 + 8)]
    else:
        pts = [(x2, y2), (x2 + 14, y2 - 8), (x2 + 14, y2 + 8)]
    draw.polygon(pts, fill=color)


def elbow_arrow(draw, points, color="#222222"):
    for index in range(len(points) - 2):
        draw.line([points[index], points[index + 1]], fill=color, width=3)
    arrow(draw, points[-2], points[-1], color)


def create_diagram():
    OUT_DIR.mkdir(exist_ok=True)
    img = Image.new("RGB", (1600, 1100), "#fbfbf8")
    draw = ImageDraw.Draw(img)
    font = get_font(26)
    small = get_font(21)
    title = get_font(34, bold=True)

    draw.text((340, 35), "Construction Worker Attendance & Overtime Backend Flow", fill="#1f4d78", font=title)

    boxes = {
        "users": (60, 150, 330, 260),
        "attendance_controller": (460, 135, 760, 275),
        "attendance_service": (900, 135, 1190, 275),
        "repos": (900, 390, 1190, 510),
        "postgres": (1280, 385, 1540, 525),
        "redis": (1280, 120, 1540, 270),
        "overtime": (460, 610, 760, 750),
        "settlement": (900, 610, 1190, 750),
        "sms": (1280, 625, 1540, 745),
        "active": (60, 390, 330, 510),
    }
    draw_box(draw, boxes["users"], "Worker / Supervisor\nPostman / Frontend", font, "#ffffff")
    draw_box(draw, boxes["attendance_controller"], "AttendanceController\n/api/attendance", font, "#eef6ff")
    draw_box(draw, boxes["attendance_service"], "AttendanceService\nBusiness Rules", font, "#eef6ff")
    draw_box(draw, boxes["repos"], "JPA Repositories\nWorker/Site/Log", font, "#ffffff")
    draw_box(draw, boxes["postgres"], "PostgreSQL\nSource of Truth", font, "#fff7e6")
    draw_box(draw, boxes["redis"], "Redis\nActive Workers\n16h TTL", font, "#fff0f0")
    draw_box(draw, boxes["overtime"], "OvertimeController\nsummary / settle", font, "#eef6ff")
    draw_box(draw, boxes["settlement"], "OvertimeService\n@Transactional", font, "#eef6ff")
    draw_box(draw, boxes["sms"], "SMS Listener\nAFTER_COMMIT", font, "#f0fff4")
    draw_box(draw, boxes["active"], "GET /active\nReads Redis Only", font, "#fff0f0")

    arrow(draw, (330, 205), (460, 205))
    draw.text((350, 170), "clock-in / clock-out", fill="#333333", font=small)
    arrow(draw, (760, 205), (900, 205))
    arrow(draw, (1045, 275), (1045, 390))
    arrow(draw, (1190, 455), (1280, 455))
    arrow(draw, (1190, 195), (1280, 195))
    draw.text((1175, 62), "after DB commit:\nstore/remove active", fill="#333333", font=small)
    elbow_arrow(draw, [(330, 455), (390, 455), (390, 325), (1410, 325), (1410, 270)])
    draw.text((430, 292), "active list request reads Redis only", fill="#333333", font=small)
    arrow(draw, (760, 680), (900, 680))
    arrow(draw, (1190, 680), (1280, 680))
    arrow(draw, (1045, 610), (1045, 510))
    draw.text((870, 560), "settlement updates DB first", fill="#333333", font=small)

    notes = [
        "1. Controller accepts HTTP requests.",
        "2. Service applies validations and business rules.",
        "3. PostgreSQL stores permanent records.",
        "4. Redis stores temporary active worker data.",
        "5. SMS runs only after successful transaction commit.",
    ]
    y = 830
    for note in notes:
        draw.text((90, y), note, fill="#111111", font=small)
        y += 42
    draw.text((90, 1030), "Copy this layout on paper for the mandatory hand-drawn diagram.", fill="#1f4d78", font=get_font(24, True))
    img.save(DIAGRAM_PATH)


def styles():
    base = getSampleStyleSheet()
    base.add(
        ParagraphStyle(
            name="TitleBlue",
            parent=base["Title"],
            fontName="Helvetica-Bold",
            fontSize=21,
            leading=25,
            textColor=colors.HexColor("#1f4d78"),
            alignment=TA_CENTER,
            spaceAfter=8,
        )
    )
    base.add(
        ParagraphStyle(
            name="Subtle",
            parent=base["BodyText"],
            fontSize=9.5,
            leading=12,
            textColor=colors.HexColor("#555555"),
            alignment=TA_CENTER,
            spaceAfter=12,
        )
    )
    base.add(
        ParagraphStyle(
            name="H1Blue",
            parent=base["Heading1"],
            fontSize=15,
            leading=18,
            textColor=colors.HexColor("#2e74b5"),
            spaceBefore=14,
            spaceAfter=7,
        )
    )
    base.add(
        ParagraphStyle(
            name="H2Blue",
            parent=base["Heading2"],
            fontSize=12,
            leading=15,
            textColor=colors.HexColor("#2e74b5"),
            spaceBefore=10,
            spaceAfter=5,
        )
    )
    base.add(
        ParagraphStyle(
            name="BodyCompact",
            parent=base["BodyText"],
            fontSize=9.5,
            leading=12.2,
            spaceAfter=5,
        )
    )
    base.add(
        ParagraphStyle(
            name="Callout",
            parent=base["BodyText"],
            fontSize=9.5,
            leading=12.5,
            leftIndent=8,
            rightIndent=8,
            spaceBefore=5,
            spaceAfter=8,
            textColor=colors.HexColor("#1f1f1f"),
        )
    )
    return base


def bullet_list(items, st):
    return ListFlowable(
        [ListItem(Paragraph(item, st["BodyCompact"]), leftIndent=12) for item in items],
        bulletType="bullet",
        start="circle",
        leftIndent=18,
    )


def numbered_list(items, st):
    return ListFlowable(
        [ListItem(Paragraph(item, st["BodyCompact"]), leftIndent=14) for item in items],
        bulletType="1",
        leftIndent=18,
    )


def table(headers, rows, col_widths):
    data = [[Paragraph(f"<b>{h}</b>", ST["BodyCompact"]) for h in headers]]
    for row in rows:
        data.append([Paragraph(str(cell), ST["BodyCompact"]) for cell in row])
    t = Table(data, colWidths=col_widths, repeatRows=1, hAlign="LEFT")
    t.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#e8eef5")),
                ("GRID", (0, 0), (-1, -1), 0.5, colors.HexColor("#c9d3df")),
                ("VALIGN", (0, 0), (-1, -1), "TOP"),
                ("LEFTPADDING", (0, 0), (-1, -1), 6),
                ("RIGHTPADDING", (0, 0), (-1, -1), 6),
                ("TOPPADDING", (0, 0), (-1, -1), 5),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
            ]
        )
    )
    return t


def code_block(text):
    return Preformatted(text, ST["CodeSmall"])


def callout(text):
    t = Table([[Paragraph(f"<b>{text}</b>", ST["Callout"])]], colWidths=[6.7 * inch])
    t.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, -1), colors.HexColor("#e8eef5")),
                ("BOX", (0, 0), (-1, -1), 0.5, colors.HexColor("#b7c7d8")),
                ("LEFTPADDING", (0, 0), (-1, -1), 8),
                ("RIGHTPADDING", (0, 0), (-1, -1), 8),
                ("TOPPADDING", (0, 0), (-1, -1), 7),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 7),
            ]
        )
    )
    return t


def page_footer(canvas, doc):
    canvas.saveState()
    canvas.setFont("Helvetica", 8)
    canvas.setFillColor(colors.HexColor("#666666"))
    canvas.drawCentredString(letter[0] / 2, 0.35 * inch, f"HRMS Backend Interview Guide | Page {doc.page}")
    canvas.restoreState()


def build_pdf():
    OUT_DIR.mkdir(exist_ok=True)
    create_diagram()

    doc = BaseDocTemplate(
        str(PDF_PATH),
        pagesize=letter,
        leftMargin=0.65 * inch,
        rightMargin=0.65 * inch,
        topMargin=0.6 * inch,
        bottomMargin=0.55 * inch,
    )
    frame = Frame(doc.leftMargin, doc.bottomMargin, doc.width, doc.height, id="normal")
    doc.addPageTemplates([PageTemplate(id="main", frames=[frame], onPage=page_footer)])

    story = []
    story.append(Paragraph("HRMS Backend Assignment Interview Guide", ST["TitleBlue"]))
    story.append(Paragraph("Construction Worker Attendance, Redis Active Tracking, Overtime, and Production Ticket Fixes", ST["Subtle"]))
    story.append(
        callout(
            "Use this as your interview preparation and demo checklist. Explain that you extended an existing Spring Boot backend, followed its controller-service-repository style, and added attendance, overtime, Redis, transactions, pagination, and production fixes."
        )
    )
    story.append(Spacer(1, 8))

    story.append(Paragraph("1. One-Minute Interview Summary", ST["H1Blue"]))
    story.append(
        Paragraph(
            "I first studied the existing Spring Boot project instead of creating a new project. The original backend had a simple Student module with entity, controller, service, repository, validation, Lombok, JPA, and PostgreSQL. I extended the same architecture into a construction worker attendance and overtime system.",
            ST["BodyCompact"],
        )
    )
    story.append(
        bullet_list(
            [
                "Added Worker, Site, AttendanceLog, and OvertimeEntry entities with relationships, indexes, and constraints.",
                "Added clock-in, clock-out, Redis active workers, attendance history, overtime summary, and settlement APIs.",
                "Used PostgreSQL as source of truth and Redis only for temporary active-worker state.",
                "Used transactions and after-commit events for settlement and SMS safety.",
                "Handled production tickets: CORS, Redis failure, pagination/N+1, SMS after commit, and HikariCP tuning.",
            ],
            ST,
        )
    )

    story.append(Paragraph("2. What I Changed", ST["H1Blue"]))
    story.append(
        table(
            ["Area", "What I Added", "Why"],
            [
                ["worker", "Worker entity, Designation enum, repository, service, controller, DTOs", "Worker profile, wage, designation, active status."],
                ["site", "Site entity, repository, service, controller, DTOs", "Construction site profile and active status."],
                ["attendance", "AttendanceLog, clock-in/out, active API, log API, events", "Daily attendance and working-hour tracking."],
                ["overtime", "OvertimeEntry, calculator, summary, settlement", "Payable overtime and payroll settlement."],
                ["redis", "ActiveWorkerRedisService and event listener", "Fast active-worker tracking with 16-hour TTL."],
                ["exception/config", "Structured errors, CORS, Redis resilience, Hikari settings", "Production-grade behavior and clean API responses."],
            ],
            [0.95 * inch, 3.25 * inch, 2.55 * inch],
        )
    )

    story.append(Paragraph("3. How To Check Everything Works", ST["H1Blue"]))
    story.append(Paragraph("Start services:", ST["H2Blue"]))
    story.append(
        code_block(
            "CREATE DATABASE hrms_db;\n\nredis-server\n\n# Or Docker Redis:\ndocker run --name hrms-redis -p 6379:6379 redis:7\n\nmvn.cmd \"-P!build-frontend\" spring-boot:run"
        )
    )
    story.append(Paragraph("Run automated backend tests:", ST["H2Blue"]))
    story.append(code_block("mvn.cmd \"-P!build-frontend\" test\n\nExpected: BUILD SUCCESS, Tests run: 3, Failures: 0"))
    story.append(Paragraph("Postman demo order:", ST["H2Blue"]))
    story.append(
        numbered_list(
            [
                "POST /api/workers to create a worker.",
                "POST /api/sites to create a construction site.",
                "POST /api/attendance/clock-in to create active attendance and Redis entry.",
                "Repeat clock-in and show 409 DUPLICATE_CLOCK_IN.",
                "GET /api/attendance/active and explain it reads Redis only.",
                "POST /api/attendance/clock-out to calculate total hours, overtime, and remove Redis entry.",
                "GET /api/attendance/log with page and size.",
                "GET /api/overtime/summary/{workerId}.",
                "POST /api/overtime/settle/{workerId} for a previous month.",
                "Stop Redis and show clock-in/out still works; active endpoint gracefully returns empty if Redis is unavailable.",
            ],
            ST,
        )
    )

    story.append(PageBreak())
    story.append(Paragraph("4. Exact Postman Payloads", ST["H1Blue"]))
    story.append(Paragraph("Create worker:", ST["H2Blue"]))
    story.append(
        code_block(
            "POST http://localhost:8080/api/workers\n{\n  \"name\": \"Ravi Kumar\",\n  \"phone\": \"9876543210\",\n  \"designation\": \"MASON\",\n  \"dailyWageRate\": 800,\n  \"active\": true\n}"
        )
    )
    story.append(Paragraph("Create site:", ST["H2Blue"]))
    story.append(
        code_block(
            "POST http://localhost:8080/api/sites\n{\n  \"siteName\": \"Metro Tower Phase 1\",\n  \"location\": \"Hyderabad\",\n  \"active\": true\n}"
        )
    )
    story.append(Paragraph("Clock in:", ST["H2Blue"]))
    story.append(code_block("POST http://localhost:8080/api/attendance/clock-in\n{\n  \"workerId\": 1,\n  \"siteId\": 1\n}"))
    story.append(Paragraph("Active workers:", ST["H2Blue"]))
    story.append(code_block("GET http://localhost:8080/api/attendance/active"))
    story.append(Paragraph("Clock out:", ST["H2Blue"]))
    story.append(code_block("POST http://localhost:8080/api/attendance/clock-out\n{\n  \"workerId\": 1\n}"))
    story.append(Paragraph("Clear overtime test using a past date:", ST["H2Blue"]))
    story.append(
        code_block(
            "POST /api/attendance/clock-in\n{\n  \"workerId\": 1,\n  \"siteId\": 1,\n  \"clockInTime\": \"2026-05-15T08:00:00\"\n}\n\nPOST /api/attendance/clock-out\n{\n  \"workerId\": 1,\n  \"clockOutTime\": \"2026-05-15T20:00:00\"\n}"
        )
    )
    story.append(
        bullet_list(
            [
                "12 hours worked - 8 standard hours = 4 overtime hours.",
                "Daily wage INR 800 means hourly base rate INR 100.",
                "First 2 OT hours: 2 * 100 * 1.5 = INR 300.",
                "Next 2 OT hours: 2 * 100 * 2 = INR 400.",
                "Expected overtime payout: INR 700.",
            ],
            ST,
        )
    )
    story.append(code_block("GET /api/attendance/log?workerId=1&from=2026-05-01&to=2026-05-31&page=0&size=10\nGET /api/overtime/summary/1?year=2026&month=5\nPOST /api/overtime/settle/1?year=2026&month=5"))

    story.append(PageBreak())
    story.append(Paragraph("5. Hand Drawing Diagram Reference", ST["H1Blue"]))
    story.append(Paragraph("Copy this diagram on paper for the mandatory hand-drawn diagram/photo submission.", ST["BodyCompact"]))
    story.append(RLImage(str(DIAGRAM_PATH), width=6.8 * inch, height=4.68 * inch))
    story.append(Spacer(1, 6))
    story.append(
        bullet_list(
            [
                "Controller accepts requests and delegates to service.",
                "Service applies validation and business rules.",
                "Repositories access PostgreSQL.",
                "PostgreSQL stores permanent records.",
                "Redis stores active worker cache only.",
                "After-commit events update Redis and trigger SMS safely.",
            ],
            ST,
        )
    )

    story.append(Paragraph("6. Part 2 Ticket Explanations", ST["H1Blue"]))
    story.append(
        table(
            ["Ticket", "Requirement", "My Implementation"],
            [
                ["LF-201 CORS", "Allow localhost:3000.", "SecurityConfig with CorsConfigurationSource and application.cors.allowed-origins."],
                ["LF-202 Redis Failure", "App works if Redis is down.", "Redis operations catch runtime failures, log warnings, use timeout, and do not block DB transactions."],
                ["LF-203 Pagination + N+1", "Avoid findAll and N+1.", "Attendance history uses Pageable and @EntityGraph(worker, site)."],
                ["LF-204 Transaction + SMS", "SMS only after commit.", "Settlement publishes event; SmsNotificationListener uses @TransactionalEventListener(AFTER_COMMIT)."],
                ["LF-205 Connection Pool", "Tune DB pool and avoid external calls inside transaction.", "Hikari settings, staging profile, Redis/SMS side effects after commit."],
            ],
            [1.35 * inch, 2.15 * inch, 3.25 * inch],
        )
    )

    story.append(PageBreak())
    story.append(Paragraph("7. Interview Definitions", ST["H1Blue"]))
    story.append(
        table(
            ["Term", "Definition", "Project Example"],
            [
                ["Controller", "Receives HTTP request and returns response.", "AttendanceController exposes clock-in/out APIs."],
                ["Service", "Business logic layer.", "AttendanceService validates active worker/site and duplicate clock-in."],
                ["Repository", "Database access abstraction.", "AttendanceLogRepository queries PostgreSQL."],
                ["Entity", "Java class mapped to database table.", "AttendanceLog maps to attendance_logs."],
                ["DTO", "Request/response object for APIs.", "ClockInRequest and AttendanceResponse."],
                ["Redis", "Fast in-memory data store.", "Stores active workers with 16-hour TTL."],
                ["TTL", "Automatic expiry time.", "Forgotten clock-out is removed from Redis after 16 hours."],
                ["Transaction", "All-or-nothing DB unit.", "Settlement marks all pending entries SETTLED together."],
                ["N+1 Problem", "Extra query per related row.", "EntityGraph fetches worker/site with logs."],
                ["Pagination", "Read data page by page.", "Attendance log supports page and size."],
                ["CORS", "Browser cross-origin permission.", "localhost:3000 frontend can call backend."],
                ["HikariCP", "Database connection pool.", "Controls max pool size and timeouts."],
            ],
            [1.25 * inch, 2.65 * inch, 2.85 * inch],
        )
    )

    story.append(Paragraph("8. Interview Q&A", ST["H1Blue"]))
    qa = [
        ("Why Redis?", "Active workers are temporary operational data. Redis is fast, supports TTL, and avoids repeatedly querying the database for a changing active list."),
        ("Why PostgreSQL still?", "PostgreSQL is the source of truth for workers, sites, attendance logs, and overtime entries. Redis is only a temporary cache."),
        ("What if Redis is down?", "Attendance still works because Redis errors are caught and logged. The active endpoint degrades gracefully."),
        ("Why @Transactional?", "Settlement must be all-or-nothing. Either all pending entries become settled, or none do."),
        ("Why @TransactionalEventListener?", "SMS should run only after DB commit. Otherwise a failed transaction could still send a wrong message."),
        ("Why Pageable?", "Attendance logs can grow large. Pagination avoids loading everything and returns metadata."),
        ("Why EntityGraph?", "It fetches worker and site with attendance logs and avoids N+1 queries."),
        ("How did you extend existing project?", "I studied the original Student module and kept the same controller-service-repository architecture, then added domain packages."),
        ("How do you prove overtime?", "Use a 12-hour shift: 4 OT hours. With INR 800 daily wage, payout is INR 700."),
    ]
    for question, answer in qa:
        story.append(KeepTogether([Paragraph(question, ST["H2Blue"]), Paragraph(answer, ST["BodyCompact"])]))

    story.append(Paragraph("9. Final Closing Statement", ST["H1Blue"]))
    story.append(
        callout(
            "This assignment shows that I can read an existing backend, extend it without rewriting, add business rules, handle production issues, and explain design decisions. I separated permanent data in PostgreSQL from temporary active state in Redis, used transactions for consistency, pagination and EntityGraph for performance, and after-commit events for safe external notifications."
        )
    )

    doc.build(story)
    print(PDF_PATH)
    print(DIAGRAM_PATH)


if __name__ == "__main__":
    ST = styles()
    ST.add(ParagraphStyle(name="CodeSmall", fontName="Courier", fontSize=8, leading=9.4, leftIndent=6, spaceAfter=8, textColor=colors.HexColor("#222222")))
    build_pdf()
