//package com.demo.islamicprayer.Service;
//
//import android.content.Context;
//import android.widget.Toast;
//
//import com.google.gson.annotations.SerializedName;
//
//import retrofit2.Call;
//import retrofit2.Callback;
//import retrofit2.Response;
//import retrofit2.Retrofit;
//import retrofit2.converter.gson.GsonConverterFactory;
//import retrofit2.http.GET;
//import retrofit2.http.Query;
//
//public class prayer_times_apis {
//
//    // Model classes for JSON parsing (nested inside for single file)
//    public static class PrayerResponse {
//        private Data data;
//
//        public Data getData() { return data; }
//    }
//
//    public static class Data {
//        private Timings timings;
//
//        public Timings getTimings() { return timings; }
//    }
//
//    public static class Timings {
//        @SerializedName("Fajr")     private String fajr;
//        @SerializedName("Sunrise")  private String sunrise;
//        @SerializedName("Dhuhr")    private String dhuhr;
//        @SerializedName("Asr")      private String asr;
//        @SerializedName("Maghrib")  private String maghrib;
//        @SerializedName("Isha")     private String isha;
//
//        // Getters
//        public String getFajr()      { return fajr; }
//        public String getSunrise()   { return sunrise; }
//        public String getDhuhr()     { return dhuhr; }
//        public String getAsr()       { return asr; }
//        public String getMaghrib()   { return maghrib; }
//        public String getIsha()      { return isha; }
//    }
//
//    // API Interface (defined inside to keep in one file)
//    public interface ApiService {
//        @GET("v1/timings")
//        Call<PrayerResponse> getPrayerTimes(
//                @Query("latitude") double latitude,
//                @Query("longitude") double longitude,
//                @Query("method") int method  // e.g., 11 = Pakistan
//        );
//    }
//
//    // Context for Toast
//    private Context context;
//
//    // Variables to store prayer times
//    private String fajrTime, dhuhrTime, asrTime, maghribTime, ishaTime;
//
//    // Constructor
//    public prayer_times_apis(Context context) {
//        this.context = context;
//    }
//
//    // Main method to fetch prayer times
//    public void fetchPrayerTimes(double latitude, double longitude) {
//        // Base URL for Aladhan API
//        String baseUrl = "https://api.aladhan.com/";
//
//        // Build Retrofit
//        Retrofit retrofit = new Retrofit.Builder()
//                .baseUrl(baseUrl)
//                .addConverterFactory(GsonConverterFactory.create())
//                .build();
//
//        // Create API service
//        ApiService service = retrofit.create(ApiService.class);
//
//        // Make API call
//        Call<PrayerResponse> call = service.getPrayerTimes(latitude, longitude, 11); // 11 = Islamic Society of Pakistan
//
////        call.enqueue(new Callback<PrayerResponse>() {
////            @Override
////            public void onResponse(Call<PrayerResponse> call, Response<PrayerResponse> response) {
////                if (response.isSuccessful() && response.body() != null) {
////                    Timings timings = response.body().getData().getTimings();
////
////                    // Store in variables
////                    fajrTime = timings.getFajr();
////                    dhuhrTime = timings.getDhuhr();
////                    asrTime = timings.getAsr();
////                    maghribTime = timings.getMaghrib();
////                    ishaTime = timings.getIsha();
////
////                    // Prepare toast message
////                    String message = "Prayer Times:\n\n" +
////                            "Fajr: " + fajrTime + "\n" +
////                            "Dhuhr: " + dhuhrTime + "\n" +
////                            "Asr: " + asrTime + "\n" +
////                            "Maghrib: " + maghribTime + "\n" +
////                            "Isha: " + ishaTime;
////
////                    // Show in Toast
////                    Toast.makeText(context, message, Toast.LENGTH_LONG).show();
////
////                } else {
////                    Toast.makeText(context, "Failed to fetch prayer times. Error: " + response.message(), Toast.LENGTH_SHORT).show();
////                }
////            }
//
//
//        call.enqueue(new Callback<PrayerResponse>() {
//            @Override
//            public void onResponse(Call<PrayerResponse> call, Response<PrayerResponse> response) {
//                if (response.isSuccessful() && response.body() != null) {
//                    Timings timings = response.body().getData().getTimings();
//
//                    // Store in variables
//                    fajrTime = timings.getFajr();
//                    dhuhrTime = timings.getDhuhr();
//                    asrTime = timings.getAsr();
//                    maghribTime = timings.getMaghrib();
//                    ishaTime = timings.getIsha();
//
//                    // ✅ THIS IS WHERE THE TOAST IS SHOWN ON SUCCESS
//                    String message = "Prayer Times:\n\n" +
//                            "Fajr: " + fajrTime + "\n" +
//                            "Dhuhr: " + dhuhrTime + "\n" +
//                            "Asr: " + asrTime + "\n" +
//                            "Maghrib: " + maghribTime + "\n" +
//                            "Isha: " + ishaTime;
//
//                    // 🔥 Toast.makeText(...) — This displays the message!
//                    Toast.makeText(context, message, Toast.LENGTH_LONG).show();
//
//                } else {
//                    // ✅ THIS IS WHERE THE TOAST IS SHOWN ON ERROR (e.g., 404, 500)
//                    Toast.makeText(context, "Failed to fetch prayer times. Error: " + response.message(), Toast.LENGTH_SHORT).show();
//                }
//            }
//
//            @Override
//            public void onFailure(Call<PrayerResponse> call, Throwable t) {
//                // ✅ THIS IS WHERE THE TOAST IS SHOWN IF NETWORK FAILS
//                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
//            }
//        });
//
//
//    }
//}


// prayer_times_apis.java
package com.demo.islamicprayer_finasal.Service;

import android.content.Context;

import com.google.gson.annotations.SerializedName;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

public class prayer_times_apis {

    // --- Model Classes ---
    public static class PrayerResponse {
        private Data data;

        public Data getData() { return data; }
    }

    public static class Data {
        private Timings timings;

        public Timings getTimings() { return timings; }
    }

    public static class Timings {
        @SerializedName("Fajr")     private String fajr;
        @SerializedName("Sunrise")  private String sunrise;
        @SerializedName("Dhuhr")    private String dhuhr;
        @SerializedName("Asr")      private String asr;
        @SerializedName("Maghrib")  private String maghrib;
        @SerializedName("Isha")     private String isha;

        // Getters
        public String getFajr()      { return fajr; }
        public String getSunrise()   { return sunrise; }
        public String getDhuhr()     { return dhuhr; }
        public String getAsr()       { return asr; }
        public String getMaghrib()   { return maghrib; }
        public String getIsha()      { return isha; }
    }

    // --- API Interface ---
    public interface ApiService {
        @GET("v1/timings")
        Call<PrayerResponse> getPrayerTimes(
                @Query("latitude") double latitude,
                @Query("longitude") double longitude,
                @Query("method") int method,
                @Query("school") int school,
                @Query("timezonestring") String timezonestring
        );
    }

    // --- Callback Interface to return data ---
    public interface PrayerTimesCallback {
        void onSuccess(Timings timings);
        void onError(String message);

        void onDestroy();
    }

    public prayer_times_apis(Context context) {
    }

    // Modified method: now takes a callback
    public void fetchPrayerTimes(double latitude, double longitude, PrayerTimesCallback callback) {
        String baseUrl = "https://api.aladhan.com/"; // ✅ No extra spaces

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();


        ApiService service = retrofit.create(ApiService.class);
        // method=1 (Karachi), school=2 (Hanafi), timezone set to Lahore
        Call<PrayerResponse> call = service.getPrayerTimes(latitude, longitude, 1, 2, "Asia/Karachi");

        call.enqueue(new Callback<PrayerResponse>() {
            @Override
            public void onResponse(Call<PrayerResponse> call, Response<PrayerResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Timings timings = response.body().getData().getTimings();

                    // ✅ Success: return data via callback
                    if (callback != null) {
                        callback.onSuccess(timings);
                    }
                } else {
                    // ❌ Error from server
                    String errorMsg = response.message();
                    if (callback != null) {
                        callback.onError("Failed: " + errorMsg);
                    }
                }
            }

            @Override
            public void onFailure(Call<PrayerResponse> call, Throwable t) {
                // ❌ Network or parsing error
                if (callback != null) {
                    callback.onError("Error: " + t.getMessage());
                }
            }
        });
    }
}