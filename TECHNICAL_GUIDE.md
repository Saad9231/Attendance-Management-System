# Technical Guide & Solution Procedure: Smart Attendance Management System

**Assignment 3: Advanced UI Components, Menus, Navigation, and Backend Integration**  
*Repository URL: [https://github.com/Saad9231/Attendance-Management-System.git](https://github.com/Saad9231/Attendance-Management-System.git)*  
*Technology Stack: Android (Java + XML), Retrofit 2, Gson, Material Components, Supabase PostgreSQL*

---

## 1. Architecture & System Overview
The Smart Attendance Management System follows an architectural design pattern combining **Repository Pattern** and **MVC/MVVM principles** in Android. The system separates UI components (`Activity`, `Fragment`, `Adapter`), business logic (`Utils`, `SessionManager`), and remote data sources (`RetrofitClient`, `SupabaseApiService`).

---

## 2. Procedure of Solution (Feature Implementation Guide)

### A. Custom Adapters (`RecyclerView` & Adapters)
- **Goal**: Efficiently display lists of students, teachers, and attendance sessions using custom view holders.
- **Implementation**:
  1. Created model classes (`Student.java`, `Teacher.java`, `Attendance.java`).
  2. Designed item layouts (`item_student.xml`, `item_teacher.xml`, `item_attendance.xml`) using Material 3 `MaterialCardView`.
  3. Implemented custom adapters (`StudentAdapter`, `TeacherAdapter`, `AttendanceAdapter`) extending `RecyclerView.Adapter<ViewHolder>` to bind data and handle click listeners.

### B. Data Source Integration (Cloud & Local)
- **Cloud Database (Supabase)**:
  - Connected via Retrofit (`SupabaseApiService.java`).
  - Executes asynchronous network requests (`Call<T>`) for fetching students, classes, and subjects, parsing JSON responses automatically via Gson.
- **Local Storage (`LocalUserManager.java` & `SessionManager.java`)**:
  - Uses encrypted `SharedPreferences` to cache user sessions, roles (Admin, Teacher, Student), and provide an offline-first fallback storage mechanism.

### C. Options Menu
- **Implementation**:
  - Created [options_menu.xml](file:///D:/Extra/Attendance-Management-System/app/src/main/res/menu/options_menu.xml) containing actions: *Refresh Data*, *Settings*, *About*, and *Logout*.
  - Overrode `onCreateOptionsMenu(Menu menu)` in activities to inflate the menu and `onOptionsItemSelected(MenuItem item)` to handle user selections.

### D. Context Menu
- **Implementation**:
  - Created [context_menu.xml](file:///D:/Extra/Attendance-Management-System/app/src/main/res/menu/context_menu.xml) for item operations (*Edit Record*, *Delete Record*, *View Details*).
  - Registered RecyclerView instances using `registerForContextMenu(recyclerView)`.
  - Implemented `onCreateContextMenu` and `onContextItemSelected` to execute contextual actions.

### E. Popup Menu
- **Implementation**:
  - Created [popup_menu.xml](file:///D:/Extra/Attendance-Management-System/app/src/main/res/menu/popup_menu.xml) (*View Profile*, *Edit Info*, *Remove*).
  - Attached a `PopupMenu` anchored to list item views upon user interaction, handling selections via `PopupMenu.OnMenuItemClickListener`.

### F. Tab Navigation
- **Implementation**:
  - Added Material Design `TabLayout` in [activity_teacher_dashboard.xml](file:///D:/Extra/Attendance-Management-System/app/src/main/res/layout/activity_teacher_dashboard.xml).
  - Implemented `TabLayout.OnTabSelectedListener` to switch between Dashboard, Sessions, and Analytics sections dynamically.

### G. Navigation Drawer
- **Implementation**:
  - Wrapped root layouts in `androidx.drawerlayout.widget.DrawerLayout`.
  - Integrated `NavigationView` with [drawer_menu.xml](file:///D:/Extra/Attendance-Management-System/app/src/main/res/menu/drawer_menu.xml).
  - Handled drawer item selections to navigate between Dashboard, Attendance History, Management, Reports, Settings, and Logout.

---

## 3. How the Backend is Connected

### A. Supabase & Retrofit Integration
1. **Configuration (`SupabaseConfig.java`)**: Defines the Supabase REST API base URL (`https://your-project.supabase.co/rest/v1/`) and API key / authorization headers.
2. **API Service Interface (`SupabaseApiService.java`)**:
   - Declares Retrofit annotations (`@GET`, `@POST`, `@Path`, `@Body`) corresponding to PostgreSQL tables (`students`, `classes`, `attendance`, etc.).
3. **Client Setup (`RetrofitClient.java`)**:
   - Configures Retrofit with Gson converter and OkHttpClient interceptors to inject required API keys into HTTP headers.
4. **Asynchronous Execution**:
   - Network calls are dispatched on background threads by Retrofit and returned on the main thread via Retrofit `Callback<T>`, preventing ANR (Application Not Responding) errors.

---

## 4. Troubleshooting & Overcoming Challenges

### Challenge 1: Resource Caching & Styling Discrepancies
- **Issue**: Old color values or layout updates failing to render due to `aapt2` build caches.
- **Solution**: Execute a Clean Build (`clean app:assembleDebug`) via Gradle to wipe out stale compiled resources and regenerate bindings.

### Challenge 2: Context Menu Registration on RecyclerView Items
- **Issue**: Context menus standardly target single static views.
- **Solution**: Register the RecyclerView using `registerForContextMenu(recyclerView)` and capture item positions or tag references within adapter click handlers.

### Challenge 3: Network Latency & Offline Fallback
- **Issue**: Cloud requests failing when device has no internet connection.
- **Solution**: Implemented `LocalUserManager` with local SharedPreferences caching so local authentication and simulation modes continue working seamlessly without a live backend connection.
