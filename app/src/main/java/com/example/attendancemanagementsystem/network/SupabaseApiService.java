package com.example.attendancemanagementsystem.network;

import com.example.attendancemanagementsystem.models.Attendance;
import com.example.attendancemanagementsystem.models.AttendanceSession;
import com.example.attendancemanagementsystem.models.ClassModel;
import com.example.attendancemanagementsystem.models.Student;
import com.example.attendancemanagementsystem.models.Subject;
import com.example.attendancemanagementsystem.models.User;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface SupabaseApiService {

    @GET("rest/v1/users")
    Call<List<User>> getUser(@Query("email") String email);

    @GET("rest/v1/classes")
    Call<List<ClassModel>> getClasses();

    @GET("rest/v1/subjects")
    Call<List<Subject>> getSubjects(@Query("class_id") String classId);

    @POST("rest/v1/attendance_sessions")
    Call<Void> createSession(@Body AttendanceSession session);

    @GET("rest/v1/attendance_sessions")
    Call<List<AttendanceSession>> getSessionByToken(@Query("qr_token") String qrToken);

    @PATCH("rest/v1/attendance_sessions")
    Call<Void> updateSessionStatus(@Query("id") String id, @Body Map<String, String> status);

    @POST("rest/v1/attendance")
    Call<Void> markAttendance(@Body Attendance attendance);

    @GET("rest/v1/attendance")
    Call<List<Attendance>> getAttendanceForSession(@Query("session_id") String sessionId);

    @GET("rest/v1/students")
    Call<List<Student>> getStudentByIdentifier(@Query("roll_number") String rollNumber);

    @GET("rest/v1/students")
    Call<List<Student>> getAllStudents();

    @POST("rest/v1/students")
    Call<Void> addStudent(@Body Student student);

    @PATCH("rest/v1/students")
    Call<Void> updateStudent(@Query("id") String id, @Body Map<String, Object> updates);

    @GET("rest/v1/teachers")
    Call<List<Map<String, Object>>> getAllTeachers();

    @GET("rest/v1/attendance")
    Call<List<Attendance>> getAttendanceByStudent(@Query("student_id") String studentId);

    @GET("rest/v1/attendance")
    Call<List<Attendance>> getAttendanceBySession(@Query("session_id") String sessionId);
}
