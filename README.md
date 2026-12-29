# Attendance-Management-System
**Smart Attendance Management System (Assignment 3 - Extended Implementation)**

_Technology: Android (Java + XML) | Backend: Supabase | Architecture: MVVM / Repository Pattern_

---

## 📋 Assignment 3: Feature Implementation Overview

In accordance with Assignment 3 requirements, the Android application has been significantly extended with advanced UI components, data source integration, comprehensive navigation systems, and interactive menus.

### 1. Adapters (RecyclerView & Custom Adapters)
- **`StudentAdapter`**: Custom RecyclerView adapter for displaying and filtering student rosters with avatars, roll numbers, classes, and attendance status.
- **`TeacherAdapter`**: Custom adapter for managing faculty and teacher records.
- **`AttendanceAdapter`**: Custom adapter for displaying live attendance logs and session history.

### 2. Data Source Integration
- **Cloud Database (Supabase / Retrofit)**: Connected via `SupabaseApiService` and `RetrofitClient` for retrieving and persisting classes, students, subjects, and attendance sessions.
- **Local Storage & Session Management (`LocalUserManager` & `SessionManager`)**: Uses encrypted SharedPreferences and local state mapping to manage user authentication, roles (Admin, Teacher, Student), and offline-first fallback capability.

### 3. Interactive Menus
- **Options Menu**: Application-level menu in action bars allowing users to **Refresh Data**, access **Settings**, view **About Attendance Pro**, and **Logout**.
- **Context Menu**: Long-press context menu on student and teacher management items providing item-specific actions (**Edit Record**, **Delete Record**, **View Details**).
- **Popup Menu**: Anchor-based overflow popup menu attached to individual list items for quick individual actions (**View Profile**, **Edit Info**, **Remove**).

### 4. Advanced Navigation Components
- **Navigation Drawer (`DrawerLayout` & `NavigationView`)**: Implemented across primary dashboard activities, allowing users to effortlessly navigate between Dashboard, Attendance History, Student Management, Reports & Analytics, and Logout.
- **Tab Navigation (`TabLayout`)**: Integrated tabbed interfaces to switch between different application sections and filtering views.

---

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

# 4. Assignment 3 Submission Guidelines & Verification Guide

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
