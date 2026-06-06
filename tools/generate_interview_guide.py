from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor


OUT = "docs/hrms_backend_interview_guide.docx"


def set_cell_shading(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:fill"), fill)
    tc_pr.append(shd)


def set_cell_margins(cell, top=80, start=120, bottom=80, end=120):
    tc = cell._tc
    tc_pr = tc.get_or_add_tcPr()
    tc_mar = tc_pr.first_child_found_in("w:tcMar")
    if tc_mar is None:
        tc_mar = OxmlElement("w:tcMar")
        tc_pr.append(tc_mar)
    for m, v in [("top", top), ("start", start), ("bottom", bottom), ("end", end)]:
        node = tc_mar.find(qn(f"w:{m}"))
        if node is None:
            node = OxmlElement(f"w:{m}")
            tc_mar.append(node)
        node.set(qn("w:w"), str(v))
        node.set(qn("w:type"), "dxa")


def set_repeat_table_header(row):
    tr_pr = row._tr.get_or_add_trPr()
    tbl_header = OxmlElement("w:tblHeader")
    tbl_header.set(qn("w:val"), "true")
    tr_pr.append(tbl_header)


def set_table_width(table, width_dxa=9360):
    tbl = table._tbl
    tbl_pr = tbl.tblPr
    tbl_w = tbl_pr.find(qn("w:tblW"))
    if tbl_w is None:
        tbl_w = OxmlElement("w:tblW")
        tbl_pr.append(tbl_w)
    tbl_w.set(qn("w:w"), str(width_dxa))
    tbl_w.set(qn("w:type"), "dxa")
    tbl_ind = OxmlElement("w:tblInd")
    tbl_ind.set(qn("w:w"), "120")
    tbl_ind.set(qn("w:type"), "dxa")
    tbl_pr.append(tbl_ind)


def set_cell_width(cell, width_dxa):
    tc_pr = cell._tc.get_or_add_tcPr()
    tc_w = tc_pr.first_child_found_in("w:tcW")
    if tc_w is None:
        tc_w = OxmlElement("w:tcW")
        tc_pr.append(tc_w)
    tc_w.set(qn("w:w"), str(width_dxa))
    tc_w.set(qn("w:type"), "dxa")


def style_document(doc):
    section = doc.sections[0]
    section.top_margin = Inches(0.75)
    section.bottom_margin = Inches(0.75)
    section.left_margin = Inches(0.85)
    section.right_margin = Inches(0.85)

    styles = doc.styles
    normal = styles["Normal"]
    normal.font.name = "Calibri"
    normal.font.size = Pt(10.5)
    normal.paragraph_format.space_after = Pt(5)
    normal.paragraph_format.line_spacing = 1.15

    title = styles["Title"]
    title.font.name = "Calibri"
    title.font.size = Pt(22)
    title.font.color.rgb = RGBColor(31, 77, 120)
    title.font.bold = True
    title.paragraph_format.space_after = Pt(4)

    subtitle = styles["Subtitle"]
    subtitle.font.name = "Calibri"
    subtitle.font.size = Pt(11)
    subtitle.font.color.rgb = RGBColor(80, 80, 80)
    subtitle.paragraph_format.space_after = Pt(12)

    for style_name, size, color, before, after in [
        ("Heading 1", 16, RGBColor(46, 116, 181), 16, 8),
        ("Heading 2", 13, RGBColor(46, 116, 181), 12, 6),
        ("Heading 3", 12, RGBColor(31, 77, 120), 8, 4),
    ]:
        style = styles[style_name]
        style.font.name = "Calibri"
        style.font.size = Pt(size)
        style.font.color.rgb = color
        style.font.bold = True
        style.paragraph_format.space_before = Pt(before)
        style.paragraph_format.space_after = Pt(after)

    code = styles.add_style("CodeBlock", 1)
    code.font.name = "Courier New"
    code.font.size = Pt(8.5)
    code.paragraph_format.space_before = Pt(4)
    code.paragraph_format.space_after = Pt(6)
    code.paragraph_format.line_spacing = 1.0


def add_title(doc):
    p = doc.add_paragraph(style="Title")
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.add_run("HRMS Backend Assignment Interview Guide")
    p = doc.add_paragraph(style="Subtitle")
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.add_run("Construction Worker Attendance, Redis Active Tracking, Overtime, and Production Ticket Fixes")
    add_callout(
        doc,
        "Use this PDF for two things: first, to check that every backend feature works; second, to explain your design decisions in an interview. Keep the explanations honest: you extended an existing Spring Boot backend, preserved its controller-service-repository style, and added professional backend features around attendance, overtime, Redis, transactions, pagination, and production fixes.",
    )


def add_callout(doc, text):
    table = doc.add_table(rows=1, cols=1)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    set_table_width(table)
    cell = table.cell(0, 0)
    set_cell_shading(cell, "E8EEF5")
    set_cell_margins(cell, 120, 160, 120, 160)
    p = cell.paragraphs[0]
    run = p.add_run(text)
    run.font.size = Pt(10.5)
    run.font.bold = True
    doc.add_paragraph()


def add_bullets(doc, items):
    for item in items:
        p = doc.add_paragraph(style="List Bullet")
        p.paragraph_format.left_indent = Inches(0.25)
        p.paragraph_format.space_after = Pt(3)
        p.add_run(item)


def add_numbers(doc, items):
    for item in items:
        p = doc.add_paragraph(style="List Number")
        p.paragraph_format.left_indent = Inches(0.25)
        p.paragraph_format.space_after = Pt(3)
        p.add_run(item)


def add_code(doc, text):
    p = doc.add_paragraph(style="CodeBlock")
    p.add_run(text)


def add_table(doc, headers, rows, widths=None):
    table = doc.add_table(rows=1, cols=len(headers))
    table.style = "Table Grid"
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    set_table_width(table)
    hdr = table.rows[0]
    set_repeat_table_header(hdr)
    for i, text in enumerate(headers):
        cell = hdr.cells[i]
        set_cell_shading(cell, "E8EEF5")
        set_cell_margins(cell)
        cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
        if widths:
            set_cell_width(cell, widths[i])
        run = cell.paragraphs[0].add_run(text)
        run.bold = True
        run.font.size = Pt(9.5)
    for row in rows:
        cells = table.add_row().cells
        for i, text in enumerate(row):
            cell = cells[i]
            set_cell_margins(cell)
            cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
            if widths:
                set_cell_width(cell, widths[i])
            p = cell.paragraphs[0]
            p.paragraph_format.space_after = Pt(2)
            run = p.add_run(text)
            run.font.size = Pt(9)
    doc.add_paragraph()
    return table


def build_document():
    doc = Document()
    style_document(doc)
    add_title(doc)

    doc.add_heading("1. Your One-Minute Interview Summary", level=1)
    doc.add_paragraph(
        "I started by reading the existing Spring Boot backend instead of creating a new project. The original project had a simple Student module using Controller, Service, Repository, Entity, Lombok, JPA, PostgreSQL, and validation. I extended that same architecture into a construction worker attendance and overtime system."
    )
    add_bullets(
        doc,
        [
            "I added Worker, Site, AttendanceLog, and OvertimeEntry entities with proper relationships, indexes, and constraints.",
            "I added clock-in, clock-out, active attendance from Redis, attendance history with pagination, overtime summary, and settlement APIs.",
            "I used Redis only for active worker tracking with a 16-hour TTL, while PostgreSQL remains the source of truth.",
            "I used transactions for clock-out and settlement so database changes are consistent.",
            "I handled production tickets: CORS, Redis failure tolerance, pagination and N+1 prevention, SMS after commit, and HikariCP tuning.",
        ],
    )

    doc.add_heading("2. What Changed In The Codebase", level=1)
    add_table(
        doc,
        ["Area", "What I Added", "Why It Matters"],
        [
            ["worker", "Worker entity, Designation enum, repository, service, controller, request/response DTOs", "Stores construction worker profile and wage data."],
            ["site", "Site entity, repository, service, controller, request/response DTOs", "Stores construction site details and active status."],
            ["attendance", "AttendanceLog entity, clock-in/out APIs, active API, log API, pagination response, events", "Manages daily attendance and working hours."],
            ["overtime", "OvertimeEntry entity, SettlementStatus enum, calculator, summary API, settlement API", "Calculates payable overtime and settlement."],
            ["redis", "ActiveWorkerRedisService, Redis response DTO, after-commit listener", "Tracks active workers with TTL and graceful Redis failure handling."],
            ["exception", "GlobalExceptionHandler and structured API exceptions", "Returns clean JSON errors with 400, 404, and 409."],
            ["config", "CORS config, Redis cache error handler, staging profile, Hikari tuning", "Covers the production debugging tickets."],
            ["tests", "OvertimeCalculatorTest plus context test", "Verifies core overtime rules and Spring context startup."],
        ],
        widths=[1700, 4300, 3860],
    )

    doc.add_heading("3. How To Check The Backend Works", level=1)
    doc.add_heading("3.1 Start Required Services", level=2)
    add_numbers(
        doc,
        [
            "Start PostgreSQL and make sure the database hrms_db exists.",
            "Start Redis on port 6379. If Redis is not installed, use Docker Redis if Docker is available.",
            "Start the Spring Boot app from the project root.",
        ],
    )
    add_code(
        doc,
        "CREATE DATABASE hrms_db;\n\nredis-server\n\n# Or with Docker:\ndocker run --name hrms-redis -p 6379:6379 redis:7\n\nmvn.cmd \"-P!build-frontend\" spring-boot:run"
    )
    doc.add_paragraph("Backend URL:")
    add_code(doc, "http://localhost:8080")

    doc.add_heading("3.2 Run Automated Backend Verification", level=2)
    add_code(doc, "mvn.cmd \"-P!build-frontend\" test")
    doc.add_paragraph("Expected result:")
    add_code(doc, "BUILD SUCCESS\nTests run: 3, Failures: 0, Errors: 0")

    doc.add_heading("3.3 Postman Demo Order", level=2)
    add_table(
        doc,
        ["Step", "API", "What To Prove"],
        [
            ["1", "POST /api/workers", "Worker creation works and stores daily wage/designation."],
            ["2", "POST /api/sites", "Site creation works and active site can be used for attendance."],
            ["3", "POST /api/attendance/clock-in", "Creates active attendance and writes active worker to Redis."],
            ["4", "POST /api/attendance/clock-in again", "Duplicate clock-in returns 409 with DUPLICATE_CLOCK_IN."],
            ["5", "GET /api/attendance/active", "Reads active workers from Redis only."],
            ["6", "POST /api/attendance/clock-out", "Calculates total hours, overtime, creates overtime entry, removes Redis active entry."],
            ["7", "GET /api/attendance/log", "Returns paginated attendance history with worker/site loaded efficiently."],
            ["8", "GET /api/overtime/summary/{workerId}", "Shows overtime total, amount, status, and date breakdown."],
            ["9", "POST /api/overtime/settle/{workerId}", "Settles previous month pending overtime transactionally."],
            ["10", "Stop Redis and repeat clock-in/out", "App still works even when Redis is down."],
        ],
        widths=[700, 3100, 6260],
    )

    doc.add_heading("3.4 Exact Payloads For Postman", level=2)
    doc.add_paragraph("Create worker:")
    add_code(
        doc,
        "POST http://localhost:8080/api/workers\nContent-Type: application/json\n\n{\n  \"name\": \"Ravi Kumar\",\n  \"phone\": \"9876543210\",\n  \"designation\": \"MASON\",\n  \"dailyWageRate\": 800,\n  \"active\": true\n}"
    )
    doc.add_paragraph("Create site:")
    add_code(
        doc,
        "POST http://localhost:8080/api/sites\nContent-Type: application/json\n\n{\n  \"siteName\": \"Metro Tower Phase 1\",\n  \"location\": \"Hyderabad\",\n  \"active\": true\n}"
    )
    doc.add_paragraph("Clock in. For normal demo, omit clockInTime and use server time:")
    add_code(
        doc,
        "POST http://localhost:8080/api/attendance/clock-in\nContent-Type: application/json\n\n{\n  \"workerId\": 1,\n  \"siteId\": 1\n}"
    )
    doc.add_paragraph("Check active workers from Redis:")
    add_code(doc, "GET http://localhost:8080/api/attendance/active")
    doc.add_paragraph("Duplicate clock-in should return 409:")
    add_code(
        doc,
        "{\n  \"error\": \"DUPLICATE_CLOCK_IN\",\n  \"message\": \"Worker already clocked in\",\n  \"timestamp\": \"...\"\n}"
    )
    doc.add_paragraph("Clock out normally:")
    add_code(
        doc,
        "POST http://localhost:8080/api/attendance/clock-out\nContent-Type: application/json\n\n{\n  \"workerId\": 1\n}"
    )
    doc.add_paragraph("To test overtime clearly, use a past date. On 2026-06-06, this example is safe because 2026-05-15 is in the past and is not the current month:")
    add_code(
        doc,
        "POST /api/attendance/clock-in\n{\n  \"workerId\": 1,\n  \"siteId\": 1,\n  \"clockInTime\": \"2026-05-15T08:00:00\"\n}\n\nPOST /api/attendance/clock-out\n{\n  \"workerId\": 1,\n  \"clockOutTime\": \"2026-05-15T20:00:00\"\n}"
    )
    doc.add_paragraph("Expected overtime for 12 hours worked:")
    add_bullets(
        doc,
        [
            "Total hours: 12",
            "Standard shift: 8",
            "Overtime: 4",
            "Daily wage: INR 800, hourly base rate: INR 100",
            "First 2 OT hours: 2 * 100 * 1.5 = INR 300",
            "Next 2 OT hours: 2 * 100 * 2 = INR 400",
            "Total overtime amount: INR 700",
        ],
    )
    doc.add_paragraph("Attendance history:")
    add_code(doc, "GET http://localhost:8080/api/attendance/log?workerId=1&from=2026-05-01&to=2026-05-31&page=0&size=10")
    doc.add_paragraph("Overtime summary:")
    add_code(doc, "GET http://localhost:8080/api/overtime/summary/1?month=2026-05")
    doc.add_paragraph("Settle previous month:")
    add_code(doc, "POST http://localhost:8080/api/overtime/settle/1?month=2026-05")

    doc.add_heading("4. Hand Drawing Diagram To Explain", level=1)
    doc.add_paragraph("Draw this on paper. Keep the arrows simple and explain from left to right.")
    add_code(
        doc,
        "+-------------------+        +----------------------+        +---------------------+\n"
        "| Worker/Supervisor | -----> | AttendanceController | -----> | AttendanceService   |\n"
        "+-------------------+  POST  +----------------------+        +----------+----------+\n"
        "       clock-in/out                                           |          |\n"
        "                                                              |          |\n"
        "                                                              v          v\n"
        "                                                    +----------------+  +------------------+\n"
        "                                                    | JPA Repository |  | OvertimeService  |\n"
        "                                                    +-------+--------+  +--------+---------+\n"
        "                                                            |                    |\n"
        "                                                            v                    v\n"
        "                                                    +---------------+   +------------------+\n"
        "                                                    | PostgreSQL    |   | OvertimeEntry    |\n"
        "                                                    | attendance DB |   | settlement DB    |\n"
        "                                                    +---------------+   +------------------+\n"
        "\n"
        "After DB commit:\n"
        "  Clock-in event  -> Redis stores active worker with 16 hour TTL\n"
        "  Clock-out event -> Redis removes active worker\n"
        "  Settlement event -> SMS listener runs only after successful commit\n"
        "\n"
        "+-------------------+        +----------------------+        +------------------+\n"
        "| Payroll Operator  | -----> | OvertimeController   | -----> | OvertimeService  |\n"
        "+-------------------+        +----------------------+        +------------------+\n"
        "\n"
        "+-------------------+        +----------------------+        +------------------+\n"
        "| Frontend / Admin  | -----> | GET /attendance/active| ----> | Redis only       |\n"
        "+-------------------+        +----------------------+        +------------------+"
    )
    doc.add_paragraph("Diagram explanation script:")
    add_bullets(
        doc,
        [
            "The controller accepts HTTP requests and validates request bodies.",
            "The service contains business rules like active worker validation, duplicate clock-in, overtime calculation, and settlement rules.",
            "Repositories isolate database access using Spring Data JPA.",
            "PostgreSQL stores permanent data: workers, sites, attendance logs, and overtime entries.",
            "Redis stores only temporary active-worker data, because active status changes often and should expire if clock-out is forgotten.",
            "After-commit events avoid external side effects before the database transaction succeeds.",
        ],
    )

    doc.add_heading("5. Interview Explanation: Approach And Plan", level=1)
    add_numbers(
        doc,
        [
            "First I studied the existing codebase: packages, Student entity, controller, service, repository, validation, and exception pattern.",
            "Then I designed new domain packages instead of mixing everything into the old Student module.",
            "Next I created entities and repositories because database schema is the foundation for backend features.",
            "Then I implemented services and controllers for attendance and overtime.",
            "After that I added Redis active-worker tracking and after-commit events.",
            "Finally I added production-ticket fixes, README documentation, and tests.",
        ],
    )
    doc.add_paragraph("Interview wording:")
    doc.add_paragraph(
        "My approach was to extend the existing architecture, not rewrite it. I kept the controller-service-repository pattern because it was already used in the project. I added domain packages so each business area has clear responsibility. I put validation and business decisions in services because controllers should not contain business logic."
    )

    doc.add_heading("6. Part 2 Ticket Explanations", level=1)
    add_table(
        doc,
        ["Ticket", "What Was Required", "How I Solved It"],
        [
            ["LF-201 CORS", "Frontend localhost:3000 must call backend.", "Added SecurityConfig with CorsConfigurationSource and application.cors.allowed-origins property."],
            ["LF-202 Redis Failure", "App should work if Redis is down.", "Redis service catches runtime failures, cache error handler logs errors, timeout is configured. PostgreSQL transaction is not blocked by Redis."],
            ["LF-203 Pagination + N+1", "Do not use findAll for history; avoid N+1 queries.", "Attendance log API uses Pageable and @EntityGraph(attributePaths = {worker, site})."],
            ["LF-204 Transaction + SMS", "SMS only after successful DB commit.", "Settlement publishes event inside transaction; SmsNotificationListener uses @TransactionalEventListener(AFTER_COMMIT)."],
            ["LF-205 Connection Pool", "Tune database connections and avoid external calls inside transactions.", "Added HikariCP settings, staging profile, and moved Redis/SMS side effects after commit."],
        ],
        widths=[1700, 3300, 5060],
    )

    doc.add_heading("7. Definitions With Real-World Examples", level=1)
    definition_rows = [
        ["Controller", "Receives HTTP requests and returns HTTP responses.", "AttendanceController exposes /api/attendance/clock-in and /clock-out."],
        ["Service", "Contains business logic and coordinates repositories.", "AttendanceService validates worker/site, duplicate clock-in, and hours calculation."],
        ["Repository", "Database access abstraction using Spring Data JPA.", "WorkerRepository and AttendanceLogRepository query PostgreSQL."],
        ["Entity", "Java class mapped to a database table.", "AttendanceLog maps to attendance_logs table."],
        ["DTO", "Request/response object used for API data.", "ClockInRequest accepts workerId and siteId; AttendanceResponse returns clean API data."],
        ["Redis caching", "Fast in-memory storage for temporary data.", "Active workers are stored in Redis because they change often and need quick lookup."],
        ["TTL", "Time to live; data expires automatically.", "Active worker Redis entries expire after 16 hours if clock-out is forgotten."],
        ["Cache invalidation", "Removing stale cache data when source data changes.", "When a worker profile updates, active Redis data for that worker is removed."],
        ["Transaction", "A group of DB operations that succeed or fail together.", "Settlement changes all pending overtime entries to SETTLED in one transaction."],
        ["N+1 query problem", "One query loads parent rows, then extra queries load related rows one by one.", "Attendance history avoids this by using @EntityGraph for worker and site."],
        ["Pagination", "Return data page by page instead of loading everything.", "GET /api/attendance/log supports page and size."],
        ["CORS", "Browser rule controlling which frontend origins can call backend APIs.", "localhost:3000 is allowed for React frontend development."],
        ["HikariCP", "Database connection pool used by Spring Boot.", "Pool settings control max connections, idle connections, and timeouts."],
        ["@TransactionalEventListener", "Runs listener after transaction phase like AFTER_COMMIT.", "SMS event is handled only after overtime settlement is committed."],
    ]
    add_table(doc, ["Term", "Definition", "Project Example"], definition_rows, widths=[1800, 3500, 4760])

    doc.add_heading("8. Important APIs And Expected Behavior", level=1)
    add_table(
        doc,
        ["API", "Input", "Expected Behavior"],
        [
            ["POST /api/workers", "name, phone, designation, dailyWageRate, active", "Creates worker. Duplicate phone returns conflict."],
            ["POST /api/sites", "siteName, location, active", "Creates construction site."],
            ["POST /api/attendance/clock-in", "workerId, siteId, optional clockInTime", "Validates worker/site, creates attendance log, stores Redis active worker after commit."],
            ["POST /api/attendance/clock-out", "workerId, optional clockOutTime", "Finds active attendance, calculates hours/overtime, creates overtime entry, removes Redis active worker."],
            ["GET /api/attendance/active", "none", "Reads active workers from Redis only."],
            ["GET /api/attendance/log", "workerId, from, to, page, size", "Returns paginated attendance history with metadata."],
            ["GET /api/overtime/summary/{workerId}", "year, month", "Returns total overtime, amount, status, breakdown by date."],
            ["POST /api/overtime/settle/{workerId}", "year, month", "Settles previous month pending overtime and publishes SMS event after commit."],
        ],
        widths=[2700, 3100, 4160],
    )

    doc.add_heading("9. Core Business Rules", level=1)
    add_bullets(
        doc,
        [
            "Worker must exist and be active before clock-in.",
            "Site must exist and be active before clock-in.",
            "A worker cannot clock in twice without clocking out.",
            "Future attendance timestamps are rejected.",
            "Clock-out time must be after clock-in time.",
            "Standard shift is 8 hours.",
            "First 2 overtime hours are paid at 1.5x hourly rate.",
            "Remaining overtime hours are paid at 2x hourly rate.",
            "Monthly payable overtime cap is 60 hours.",
            "Current month cannot be settled.",
            "Already-settled overtime cannot be settled again.",
        ],
    )

    doc.add_heading("10. Interview Q&A", level=1)
    qa = [
        ["Why did you use Redis?", "Redis is fast and good for temporary active-state data. Active workers change frequently and should expire automatically if clock-out is missed. PostgreSQL still stores permanent attendance history."],
        ["Why not read active workers from database?", "The assignment specifically required GET /active to come from Redis. Also active state is operational and temporary, while attendance logs are historical source-of-truth data."],
        ["What happens if Redis is down?", "Clock-in and clock-out still complete because Redis operations are caught and logged. The active endpoint returns an empty list instead of breaking the whole backend."],
        ["Why use @Transactional?", "Settlement must be all-or-nothing. If one overtime entry fails to update, none should be marked settled. Clock-out also changes attendance and creates overtime together."],
        ["Why use @TransactionalEventListener?", "SMS is an external side effect. If SMS is sent before the DB commits and the transaction later fails, the worker may receive a wrong payment message. AFTER_COMMIT prevents that."],
        ["Why use Pageable?", "Attendance history can grow very large. Pageable avoids loading all rows and gives metadata like page, size, totalElements, and totalPages."],
        ["Why use EntityGraph?", "AttendanceLog has Worker and Site relations. EntityGraph fetches them with the log page and avoids N+1 queries."],
        ["How did you preserve existing architecture?", "I kept REST controllers, services, repositories, Lombok entities, and JPA style. I added new packages instead of rewriting the original student module."],
        ["What is the source of truth?", "PostgreSQL is the source of truth for workers, sites, attendance logs, and overtime entries. Redis is only a temporary active-worker cache."],
        ["How do you prove overtime works?", "Run a 12-hour attendance example: 8 standard hours, 4 overtime hours, first 2 at 1.5x and next 2 at 2x. With INR 800 daily wage, payout is INR 700."],
    ]
    for question, answer in qa:
        doc.add_heading(question, level=3)
        doc.add_paragraph(answer)

    doc.add_heading("11. How To Present The Demo To Interviewers", level=1)
    add_numbers(
        doc,
        [
            "Open the project and show that it is the existing Spring Boot backend, not a newly generated project.",
            "Show the original student package to prove you studied the existing structure.",
            "Show new packages: worker, site, attendance, overtime, redis, exception, config.",
            "Run mvn.cmd \"-P!build-frontend\" test and show BUILD SUCCESS.",
            "Start PostgreSQL, Redis, and Spring Boot.",
            "Use Postman to create a worker and site.",
            "Clock in the worker and show GET /api/attendance/active returning Redis data.",
            "Try duplicate clock-in and show structured 409 error.",
            "Clock out using a past 12-hour shift and show overtime calculation.",
            "Open overtime summary and settlement APIs.",
            "Stop Redis and explain that the backend still works because Redis is not the source of truth.",
        ],
    )

    doc.add_heading("12. Files To Show In Interview", level=1)
    add_table(
        doc,
        ["Purpose", "File"],
        [
            ["Entities/schema", "src/main/java/com/example/demo/worker/Worker.java, site/Site.java, attendance/AttendanceLog.java, overtime/OvertimeEntry.java"],
            ["Attendance APIs", "src/main/java/com/example/demo/attendance/AttendanceController.java and AttendanceService.java"],
            ["Overtime logic", "src/main/java/com/example/demo/overtime/OvertimeCalculator.java and OvertimeService.java"],
            ["Redis active workers", "src/main/java/com/example/demo/redis/ActiveWorkerRedisService.java"],
            ["Error handling", "src/main/java/com/example/demo/exception/GlobalExceptionHandler.java"],
            ["Production config", "src/main/java/com/example/demo/config/SecurityConfig.java and RedisConfig.java"],
            ["Settings", "src/main/resources/application.properties and application-staging.properties"],
            ["Tests", "src/test/java/com/example/demo/overtime/OvertimeCalculatorTest.java"],
        ],
        widths=[2600, 7460],
    )

    doc.add_heading("13. Troubleshooting Checklist", level=1)
    add_table(
        doc,
        ["Problem", "Check"],
        [
            ["App cannot connect to DB", "Verify PostgreSQL is running, database name is hrms_db, and username/password match application.properties."],
            ["Redis active API empty", "Make sure Redis is running and clock-in completed. If Redis is down, empty list is expected graceful behavior."],
            ["Future time error", "Do not use a clockInTime or clockOutTime later than the current system time."],
            ["Settlement blocked", "Current month cannot be settled. Use a previous month, such as May 2026 for testing on 2026-06-06."],
            ["Duplicate worker phone", "Use a new phone number or update the existing worker."],
            ["Git commit issue", "This folder was not detected as a Git repository. Open the actual cloned repo or run git init before committing."],
        ],
        widths=[2600, 7460],
    )

    doc.add_heading("14. Final Interview Closing Statement", level=1)
    add_callout(
        doc,
        "This assignment demonstrates that I can read an existing backend, understand its architecture, extend it without rewriting, add business rules, handle production issues, and explain design decisions clearly. I separated permanent data in PostgreSQL from temporary active state in Redis, used transactions for consistency, pagination and EntityGraph for performance, and after-commit events for safe external notifications."
    )

    section = doc.sections[0]
    footer = section.footer.paragraphs[0]
    footer.alignment = WD_ALIGN_PARAGRAPH.CENTER
    footer.add_run("HRMS Backend Interview Guide")

    doc.save(OUT)


if __name__ == "__main__":
    build_document()
    print(OUT)
