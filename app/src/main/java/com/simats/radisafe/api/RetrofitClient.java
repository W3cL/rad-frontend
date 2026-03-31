package com.simats.radisafe.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static final String BASE_URL = "https://dissociable-sportier-chuck.ngrok-free.dev/api/"; // Updated to root API
    private static RadiSafeApiService apiService;

    public static RadiSafeApiService getApiService() {
        if (apiService == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .addInterceptor(chain -> {
                        okhttp3.Request request = chain.request().newBuilder()
                                .addHeader("ngrok-skip-browser-warning", "69420")
                                .build();
                        
                        okhttp3.Response response = chain.proceed(request);
                        
                        // Check if the response is HTML and the status is NOT success
                        // This usually means ngrok error, browser warning, or a Django 404/500/Redirect
                        if (!response.isSuccessful() && 
                             response.body() != null && 
                             response.body().contentType() != null && 
                             response.body().contentType().toString().contains("text/html")) {
                            
                            String errorType = "Backend error " + response.code();
                            if (response.code() == 404) {
                                errorType += ": Resource not found. Check URL paths.";
                            } else if (response.code() == 500) {
                                errorType += ": Internal Server Error. Check Django logs.";
                            }
                            
                            throw new java.io.IOException(errorType + ". Potential ngrok tunnel issue.");
                        }
                        
                        return response;
                    })
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();

            apiService = retrofit.create(RadiSafeApiService.class);
        }
        return apiService;
    }
}
