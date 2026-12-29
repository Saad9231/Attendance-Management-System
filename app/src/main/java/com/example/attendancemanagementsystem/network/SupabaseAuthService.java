package com.example.attendancemanagementsystem.network;

import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface SupabaseAuthService {

    @POST("auth/v1/token")
    Call<ResponseBody> login(
            @Query("grant_type") String grantType,
            @Body Map<String, String> body
    );

    @POST("auth/v1/signup")
    Call<ResponseBody> signup(@Body Map<String, String> body);
}
