
# 1. Introduction

The Smart Attendance Management System is an Android-based attendance solution designed for teachers, students, and administrators. The teacher starts an attendance session and generates a temporary dynamic QR code. Students scan the QR code, verify their identity, and submit attendance. Supabase provides authentication and backend database storage.

# 2. Purpose & Scope

- Teacher/Admin/Student Android application developed using Java and XML.
- Supabase PostgreSQL database and authentication integration.
- Dynamic, time-limited QR attendance sessions.
- Comprehensive student, teacher, class, and subject management.
- Robust menu systems (Options, Context, Popup) and navigation (Drawer, Tabs).

# 3. User Roles & Navigation Flow

- **Admin**: Manages teachers, students, classes, subjects, and system-level records.
- **Teacher**: Creates attendance sessions, generates QR codes, monitors live attendance, and views reports.
- **Student**: Scans active QR codes, verifies identity, and marks presence.

---

### Repository & Code Structure
- **GitHub Repository**: [Saad9231/Attendance-Management-System](https://github.com/Saad9231/Attendance-Management-System.git)
- **Language**: Java
- **UI Toolkit**: XML Layouts & Material Design Components

### Implementation Check-list
- [x] Custom Adapters (`StudentAdapter`, `TeacherAdapter`, `AttendanceAdapter`)
- [x] Data Source Integration (Supabase Cloud API & Local UserManager)
- [x] Options Menu (`options_menu.xml` + `onCreateOptionsMenu`)
- [x] Context Menu (`context_menu.xml` + `registerForContextMenu`)
- [x] Popup Menu (`popup_menu.xml` + `PopupMenu`)
- [x] Tab Navigation (`TabLayout` integration)
- [x] Navigation Drawer (`DrawerLayout` & `NavigationView`)
- [x] Comprehensive documentation (`README.md`)
