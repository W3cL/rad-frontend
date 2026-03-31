package com.simats.radisafe.api;

import com.simats.radisafe.api.AuthResponse;
import com.simats.radisafe.api.RegisterRequest;
import com.simats.radisafe.api.LoginRequest;
import com.simats.radisafe.api.UserResponse;
import com.simats.radisafe.api.SSOLoginRequest;
import com.simats.radisafe.api.HospitalSetupRequest;
import com.simats.radisafe.api.MessageResponse;
import com.simats.radisafe.api.ForgotPasswordRequest;
import com.simats.radisafe.api.PatientDetailsResponse;
import com.simats.radisafe.api.PatientDetailsRequest;
import com.simats.radisafe.api.MachineDetailsRequest;
import com.simats.radisafe.api.OptimizationRequest;
import com.simats.radisafe.api.OptimizationResponse;
import com.simats.radisafe.api.ApplyRecommendationRequest;
import com.simats.radisafe.api.ApplyRecommendationResponse;
import com.simats.radisafe.api.ImageUploadResponse;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface RadiSafeApiService {
    @POST("accounts/register/")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("accounts/login/")
    Call<AuthResponse> login(@Body LoginRequest request);

    @GET("accounts/profile/")
    Call<UserResponse> getProfile(@Header("Authorization") String token);

    @PATCH("accounts/profile/")
    Call<UserResponse> updateProfile(@Header("Authorization") String token, @Body UserResponse profile);
    
    @POST("accounts/sso-login/")
    Call<AuthResponse> ssoLogin(@Body SSOLoginRequest request);

    @PATCH("accounts/profile/")
    Call<UserResponse> saveHospitalSetup(@Header("Authorization") String token, @Body HospitalSetupRequest request);
    
    @POST("accounts/forgot-password/")
    Call<MessageResponse> forgotPassword(@Body ForgotPasswordRequest request);

    @POST("patients/setup/")
    Call<PatientDetailsResponse> savePatientDetails(@Header("Authorization") String token, @Body PatientDetailsRequest request);

    @POST("patients/setup-machine/")
    Call<UserResponse> saveMachineDetails(@Header("Authorization") String token, @Body MachineDetailsRequest request);

    @POST("patients/optimize/")
    Call<OptimizationResponse> optimizeDose(@Header("Authorization") String token, @Body OptimizationRequest request);

    @POST("patients/apply-recommendation/")
    Call<ApplyRecommendationResponse> applyRecommendation(@Header("Authorization") String token, @Body ApplyRecommendationRequest request);

    @POST("patients/proceed-to-scan/")
    Call<ApplyRecommendationResponse> proceedToScan(@Header("Authorization") String token, @Body ApplyRecommendationRequest request);

    @POST("patients/confirm-scan/")
    Call<ApplyRecommendationResponse> confirmScan(@Header("Authorization") String token, @Body ApplyRecommendationRequest request);

    @POST("patients/start-scan/")
    Call<ApplyRecommendationResponse> startScan(@Header("Authorization") String token, @Body ApplyRecommendationRequest request);

    @Multipart
    @POST("patients/upload-image/")
    Call<ImageUploadResponse> uploadImage(
        @Header("Authorization") String token,
        @Part("patient_id") RequestBody patientId,
        @Part("region") RequestBody region,
        @Part("kvp") RequestBody kvp,
        @Part("mas") RequestBody mas,
        @Part("pitch") RequestBody pitch,
        @Part MultipartBody.Part image
    );

    @Multipart
    @POST("../xray-module/process-xray/")
    Call<ImageUploadResponse> processXray(
        @Header("Authorization") String token,
        @Part("patient_id") RequestBody patientId,
        @Part("region") RequestBody region,
        @Part("kvp") RequestBody kvp,
        @Part("mas") RequestBody mas,
        @Part MultipartBody.Part image
    );
}
