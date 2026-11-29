import os
import sys
from reportlab.lib.pagesizes import letter
from reportlab.lib import colors
from reportlab.lib.units import inch
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak, KeepTogether, Preformatted
)
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.pdfgen import canvas

class NumberedCanvas(canvas.Canvas):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self._saved_page_states = []

    def showPage(self):
        self._saved_page_states.append(dict(self.__dict__))
        self._startPage()

    def save(self):
        num_pages = len(self._saved_page_states)
        for state in self._saved_page_states:
            self.__dict__.update(state)
            self.draw_page_decorations(num_pages)
            super().showPage()
        super().save()

    def draw_page_decorations(self, page_count):
        if self._pageNumber == 1:
            # Skip cover page
            return
        
        self.saveState()
        self.setFont("Helvetica", 8)
        self.setFillColor(colors.HexColor("#64748B"))

        # Header
        self.drawString(54, letter[1] - 36, "CampusERP — Mini College ERP System (Java Swing + PostgreSQL)")
        self.drawRightString(letter[0] - 54, letter[1] - 36, "Academic Submission Report")
        self.setStrokeColor(colors.HexColor("#CBD5E1"))
        self.setLineWidth(0.5)
        self.line(54, letter[1] - 42, letter[0] - 54, letter[1] - 42)

        # Footer
        self.line(54, 46, letter[0] - 54, 46)
        self.drawString(54, 32, "Confidential — For Academic Evaluation (CS2001)")
        page_str = f"Page {self._pageNumber} of {page_count}"
        self.drawRightString(letter[0] - 54, 32, page_str)
        self.restoreState()

def build_pdf(output_path, java_source_path, sql_source_path):
    doc = SimpleDocTemplate(
        output_path,
        pagesize=letter,
        leftMargin=54,
        rightMargin=54,
        topMargin=54,
        bottomMargin=54
    )

    styles = getSampleStyleSheet()

    # Custom styles
    title_style = ParagraphStyle(
        'CoverTitle',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=28,
        leading=34,
        textColor=colors.HexColor('#0F172A'),
        alignment=1
    )

    subtitle_style = ParagraphStyle(
        'CoverSubtitle',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=14,
        leading=18,
        textColor=colors.HexColor('#2563EB'),
        alignment=1
    )

    h1_style = ParagraphStyle(
        'Heading1_Custom',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=18,
        leading=22,
        textColor=colors.HexColor('#0F172A'),
        spaceBefore=14,
        spaceAfter=8,
        keepWithNext=True
    )

    h2_style = ParagraphStyle(
        'Heading2_Custom',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=13,
        leading=16,
        textColor=colors.HexColor('#1E293B'),
        spaceBefore=10,
        spaceAfter=6,
        keepWithNext=True
    )

    body_style = ParagraphStyle(
        'Body_Custom',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=9.5,
        leading=14,
        textColor=colors.HexColor('#334155'),
        spaceAfter=6
    )

    bullet_style = ParagraphStyle(
        'Bullet_Custom',
        parent=body_style,
        leftIndent=14,
        firstLineIndent=-10,
        spaceAfter=4
    )

    code_style = ParagraphStyle(
        'Code_Style',
        parent=styles['Normal'],
        fontName='Courier',
        fontSize=7.2,
        leading=9.2,
        textColor=colors.HexColor('#0F172A')
    )

    story = []

    # ==========================================
    # COVER PAGE
    # ==========================================
    story.append(Spacer(1, 40))
    # Badge
    badge_data = [[Paragraph("<font color='#2563EB'><b>ACADEMIC LAB PROJECT REPORT • CS2001</b></font>", ParagraphStyle('B', alignment=1, fontSize=10, fontName='Helvetica-Bold'))]]
    badge_table = Table(badge_data, colWidths=[320])
    badge_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), colors.HexColor('#EFF6FF')),
        ('BOX', (0,0), (-1,-1), 1, colors.HexColor('#BFDBFE')),
        ('ALIGN', (0,0), (-1,-1), 'CENTER'),
        ('TOPPADDING', (0,0), (-1,-1), 6),
        ('BOTTOMPADDING', (0,0), (-1,-1), 6),
    ]))
    story.append(badge_table)
    story.append(Spacer(1, 24))

    story.append(Paragraph("CampusERP", title_style))
    story.append(Spacer(1, 6))
    story.append(Paragraph("Mini College ERP System (Unified Single-File Architecture)", subtitle_style))
    story.append(Spacer(1, 12))
    story.append(Paragraph("A desktop-based enterprise college management application integrating Java Swing GUI, JDBC, and PostgreSQL 19 relational database.", ParagraphStyle('D', parent=body_style, alignment=1, fontSize=11, leading=16, textColor=colors.HexColor('#64748B'))))
    story.append(Spacer(1, 35))

    # Meta Info Card
    meta_data = [
        [Paragraph("<b>Course:</b>", body_style), Paragraph("Object-Oriented Programming using Java (CS2001)", body_style)],
        [Paragraph("<b>Student / Author:</b>", body_style), Paragraph("Atul Kumar Singh (GitHub: <b>Atul97655</b>)", body_style)],
        [Paragraph("<b>Repository:</b>", body_style), Paragraph("<font color='#2563EB'><u>https://github.com/Atul97655/Java-Project</u></font>", body_style)],
        [Paragraph("<b>Technology Stack:</b>", body_style), Paragraph("Java SE 24 • Java Swing • JDBC API • PostgreSQL 19", body_style)],
        [Paragraph("<b>Deliverable Architecture:</b>", body_style), Paragraph("Unified Single-File Edition (<code>src/CampusERP.java</code>)", body_style)],
        [Paragraph("<b>Database Name:</b>", body_style), Paragraph("<code>campus_erp</code> (Port: 5432, Host: localhost)", body_style)],
        [Paragraph("<b>Submission Date:</b>", body_style), Paragraph("November 30, 2026", body_style)]
    ]
    meta_table = Table(meta_data, colWidths=[150, 330])
    meta_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), colors.HexColor('#F8FAFC')),
        ('BOX', (0,0), (-1,-1), 1, colors.HexColor('#CBD5E1')),
        ('INNERGRID', (0,0), (-1,-1), 0.5, colors.HexColor('#E2E8F0')),
        ('TOPPADDING', (0,0), (-1,-1), 8),
        ('BOTTOMPADDING', (0,0), (-1,-1), 8),
        ('LEFTPADDING', (0,0), (-1,-1), 12),
        ('RIGHTPADDING', (0,0), (-1,-1), 12),
    ]))
    story.append(meta_table)

    story.append(Spacer(1, 40))
    eval_note = Paragraph("<i>Submitted in partial fulfillment of the continuous laboratory evaluation and end-semester project assessment. Includes full project documentation, relational schema, and complete verbatim source code.</i>", ParagraphStyle('E', parent=body_style, alignment=1, fontSize=9, textColor=colors.HexColor('#94A3B8')))
    story.append(eval_note)

    story.append(PageBreak())

    # ==========================================
    # SECTION 1: SYSTEM OVERVIEW & ARCHITECTURE
    # ==========================================
    story.append(Paragraph("1. System Overview & Architecture", h1_style))
    story.append(Paragraph(
        "<b>CampusERP</b> is a modern, cohesive desktop application engineered to streamline academic administration. "
        "It provides unified management across student enrollments, daily attendance recording, examination grade compilation, "
        "and semester fee ledger tracking.",
        body_style
    ))
    story.append(Spacer(1, 6))

    story.append(Paragraph("Key Architectural Modules:", h2_style))
    modules = [
        "<b>Administrator Authentication & Session Config:</b> Secure credential verification with dynamic PostgreSQL host, port, database, user, and password injection.",
        "<b>Executive Dashboard:</b> Real-time SQL aggregation cards tracking total students, overall attendance rate, tuition collection, and pending dues.",
        "<b>Student Directory & Enrollment:</b> Full CRUD lifecycle management (Add, View, Live Search, Update, Delete with relational integrity protections).",
        "<b>Daily Attendance Register:</b> Date-specific attendance marking (Present/Absent), attendance logs, and automatic percentage computation with exam-eligibility thresholds.",
        "<b>Examinations & Grade Reports:</b> Subject mark entry (0–100), GPA/grade mapping (A+, A, B, C, D, F), and formatted academic transcript generation.",
        "<b>Accounts & Fee Counter:</b> Semester tuition scheduling, overpayment prevention logic, and official fee payment receipt issuance."
    ]
    for m in modules:
        story.append(Paragraph(f"• {m}", bullet_style))

    story.append(Spacer(1, 10))
    story.append(Paragraph("2. Mapping with OOPS using Java (CS2001) Syllabus", h1_style))

    syl_data = [
        [Paragraph("<b>Module</b>", body_style), Paragraph("<b>Core Java Concepts</b>", body_style), Paragraph("<b>Implementation in CampusERP</b>", body_style)],
        [Paragraph("<b>Module 1 (CO1)</b>", body_style), Paragraph("Classes, Objects, Encapsulation, Methods, Constructors", body_style), Paragraph("<code>Student</code> model class with private fields, accessors, mutators, and constructors.", body_style)],
        [Paragraph("<b>Module 2 (CO2)</b>", body_style), Paragraph("Inheritance, Interfaces, Polymorphism, Method Overriding", body_style), Paragraph("<code>ERPFrame extends JFrame</code>, panels <code>extends JPanel</code>, <code>implements ActionListener</code>, <code>toString()</code> overriding.", body_style)],
        [Paragraph("<b>Module 3 (CO3)</b>", body_style), Paragraph("Exception Handling, Robust Resource Cleanup", body_style), Paragraph("Checked exceptions (<code>SQLException</code>), runtime validation (<code>NumberFormatException</code>), <code>finally</code> blocks for JDBC resource safety.", body_style)],
        [Paragraph("<b>Module 4 (CO4)</b>", body_style), Paragraph("Collections Framework, String Manipulation", body_style), Paragraph("<code>ArrayList&lt;Student&gt;</code>, <code>ArrayList&lt;String&gt;</code>, <code>DefaultListModel</code>, and high-performance <code>StringBuilder</code> report formatters.", body_style)],
        [Paragraph("<b>Module 5 (CO5)</b>", body_style), Paragraph("GUI Development (Swing) & Database Connectivity (JDBC)", body_style), Paragraph("Swing Event Dispatch Thread, <code>CardLayout</code>, <code>BorderLayout</code>, <code>PreparedStatement</code>, <code>ResultSet</code>, and PostgreSQL JDBC Driver.", body_style)]
    ]
    syl_table = Table(syl_data, colWidths=[90, 180, 230])
    syl_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor('#E2E8F0')),
        ('BOX', (0,0), (-1,-1), 1, colors.HexColor('#CBD5E1')),
        ('INNERGRID', (0,0), (-1,-1), 0.5, colors.HexColor('#E2E8F0')),
        ('TOPPADDING', (0,0), (-1,-1), 5),
        ('BOTTOMPADDING', (0,0), (-1,-1), 5),
        ('LEFTPADDING', (0,0), (-1,-1), 6),
        ('RIGHTPADDING', (0,0), (-1,-1), 6),
    ]))
    story.append(syl_table)

    story.append(Spacer(1, 12))
    story.append(Paragraph("3. Relational Database Design (`campus_erp`)", h1_style))
    story.append(Paragraph(
        "The relational schema enforces strict referential integrity using PostgreSQL foreign keys with <code>ON DELETE RESTRICT</code>. "
        "This guarantees that historical academic records cannot be orphaned or accidentally deleted.",
        body_style
    ))

    tables_info = [
        "<b>students:</b> <code>student_id (PK, SERIAL)</code>, <code>roll_number (UNIQUE, VARCHAR)</code>, <code>name</code>, <code>department</code>, <code>semester (CHECK 1-8)</code>",
        "<b>attendance:</b> <code>attendance_id (PK, SERIAL)</code>, <code>student_id (FK)</code>, <code>attendance_date (DATE)</code>, <code>status (CHECK 'Present'/'Absent')</code>, <code>UNIQUE(student_id, date)</code>",
        "<b>results:</b> <code>result_id (PK, SERIAL)</code>, <code>student_id (FK)</code>, <code>semester (CHECK 1-8)</code>, <code>subject</code>, <code>marks (CHECK 0-100)</code>, <code>UNIQUE(student_id, semester, subject)</code>",
        "<b>fees:</b> <code>fee_id (PK, SERIAL)</code>, <code>student_id (FK)</code>, <code>semester (CHECK 1-8)</code>, <code>total_fee (>=0)</code>, <code>paid_amount (0 &lt;= paid &lt;= total)</code>, <code>UNIQUE(student_id, semester)</code>"
    ]
    for t in tables_info:
        story.append(Paragraph(f"• {t}", bullet_style))

    story.append(PageBreak())

    # ==========================================
    # SECTION 2: DATABASE SETUP SCRIPT (SQL)
    # ==========================================
    story.append(Paragraph("4. PostgreSQL Setup Script (`database_setup.sql`)", h1_style))
    story.append(Paragraph("The following SQL script initializes the schema, tables, check constraints, foreign keys, and seed records:", body_style))
    story.append(Spacer(1, 4))

    if os.path.exists(sql_source_path):
        with open(sql_source_path, 'r', encoding='utf-8') as f:
            sql_code = f.read()
        
        sql_lines = sql_code.splitlines()
        chunk_size = 50
        for i in range(0, len(sql_lines), chunk_size):
            chunk = sql_lines[i:i+chunk_size]
            formatted_sql = "\n".join([f"{i+j+1:3d} |  {line}" for j, line in enumerate(chunk)])
            sql_box = Preformatted(formatted_sql, code_style)
            sql_table = Table([[sql_box]], colWidths=[490])
            sql_table.setStyle(TableStyle([
                ('BACKGROUND', (0,0), (-1,-1), colors.HexColor('#F8FAFC')),
                ('BOX', (0,0), (-1,-1), 0.5, colors.HexColor('#CBD5E1')),
                ('TOPPADDING', (0,0), (-1,-1), 4),
                ('BOTTOMPADDING', (0,0), (-1,-1), 4),
                ('LEFTPADDING', (0,0), (-1,-1), 6),
                ('RIGHTPADDING', (0,0), (-1,-1), 6),
            ]))
            story.append(sql_table)
            story.append(Spacer(1, 4))

    story.append(PageBreak())

    # ==========================================
    # SECTION 3: COMPLETE SOURCE CODE (CampusERP.java)
    # ==========================================
    story.append(Paragraph("5. Complete Unified Source Code (`src/CampusERP.java`)", h1_style))
    story.append(Paragraph(
        "Below is the complete, verbatim source code for the unified single-file application. "
        "It includes all classes, GUI components, and PostgreSQL JDBC database queries compiled without any external frameworks.",
        body_style
    ))
    story.append(Spacer(1, 6))

    if os.path.exists(java_source_path):
        with open(java_source_path, 'r', encoding='utf-8') as f:
            java_code = f.read()

        lines = java_code.splitlines()
        chunk_size = 50
        for i in range(0, len(lines), chunk_size):
            chunk = lines[i:i+chunk_size]
            formatted_chunk = "\n".join([f"{i+j+1:4d} |  {line}" for j, line in enumerate(chunk)])
            
            p_chunk = Preformatted(formatted_chunk, code_style)
            tbl = Table([[p_chunk]], colWidths=[490])
            tbl.setStyle(TableStyle([
                ('BACKGROUND', (0,0), (-1,-1), colors.HexColor('#F8FAFC')),
                ('BOX', (0,0), (-1,-1), 0.5, colors.HexColor('#CBD5E1')),
                ('TOPPADDING', (0,0), (-1,-1), 4),
                ('BOTTOMPADDING', (0,0), (-1,-1), 4),
                ('LEFTPADDING', (0,0), (-1,-1), 6),
                ('RIGHTPADDING', (0,0), (-1,-1), 6),
            ]))
            story.append(tbl)
            story.append(Spacer(1, 4))

    # Build PDF with custom canvas for page numbers and running headers
    doc.build(story, canvasmaker=NumberedCanvas)
    print(f"PDF successfully built: {output_path}")

if __name__ == '__main__':
    base_dir = r"C:\Users\ATUL\.gemini\antigravity\scratch\Java-Project"
    java_file = os.path.join(base_dir, "src", "CampusERP.java")
    sql_file = os.path.join(base_dir, "database_setup.sql")
    out_pdf = os.path.join(base_dir, "CampusERP_Project_Submission.pdf")

    build_pdf(out_pdf, java_file, sql_file)
