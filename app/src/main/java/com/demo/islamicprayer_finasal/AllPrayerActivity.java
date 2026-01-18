package com.demo.islamicprayer_finasal;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.github.msarhan.ummalqura.calendar.UmmalquraCalendar;
import com.demo.islamicprayer_finasal.Appcompany.Privacy_Policy_activity;
import com.demo.islamicprayer_finasal.PrayerTimeCal.PrayerTime;
import com.demo.islamicprayer_finasal.PreferenceUtil.PrayerSharedPreference;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

public class AllPrayerActivity extends AppCompatActivity {

    // UI Views
    private TextView tvCurrentLocation, tvENDate, tvISEnDate, tvISARDate;
    private TextView tvFajr, tvSunrise, tvDurur, tvAsr, tvMaghrib, tvIsha;
    private TextView tvTimeLeftFajr, tvTimeLeftDurur, tvTimeLeftAsr, tvTimeLeftMaghrib, tvTimeLeftIsha;
    private ImageView ivFajr, ivSunrise, ivDurur, ivAsr, ivMaghrib, ivIsha;
    private LinearLayout llFajr, llDuhur, llAsr, llMaghrib, llIsha, llBg, btnPrayerSetting;

    // Shared Preferences
    private PrayerSharedPreference prayerSharedPreference;

    // Prayer indices
    private Integer[] dataTime = {0, 1, 2, 3, 5, 6};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_prayer);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Initialize SharedPreferences
        prayerSharedPreference = new PrayerSharedPreference(this);

        // Bind UI Views
        tvCurrentLocation = findViewById(R.id.tvCurrentLocation);
        tvENDate = findViewById(R.id.tvENDate);
        tvISEnDate = findViewById(R.id.tvISEnDate);
        tvISARDate = findViewById(R.id.tvISARDate);
        tvFajr = findViewById(R.id.tvFajr);
        tvSunrise = findViewById(R.id.tvSunrise);
        tvDurur = findViewById(R.id.tvDurur);
        tvAsr = findViewById(R.id.tvAsr);
        tvMaghrib = findViewById(R.id.tvMaghrib);
        tvIsha = findViewById(R.id.tvIsha);
        tvTimeLeftFajr = findViewById(R.id.tvTimeLeftFajr);
        tvTimeLeftDurur = findViewById(R.id.tvTimeLeftDurur);
        tvTimeLeftAsr = findViewById(R.id.tvTimeLeftAsr);
        tvTimeLeftMaghrib = findViewById(R.id.tvTimeLeftMaghrib);
        tvTimeLeftIsha = findViewById(R.id.tvTimeLeftIsha);

        ivFajr = findViewById(R.id.ivFajr);
        ivSunrise = findViewById(R.id.ivSunrise);
        ivDurur = findViewById(R.id.ivDurur);
        ivAsr = findViewById(R.id.ivAsr);
        ivMaghrib = findViewById(R.id.ivMaghrib);
        ivIsha = findViewById(R.id.ivIsha);

        llFajr = findViewById(R.id.llFajr);
        llDuhur = findViewById(R.id.llDuhur);
        llAsr = findViewById(R.id.llAsr);
        llMaghrib = findViewById(R.id.llMaghrib);
        llIsha = findViewById(R.id.llIsha);
        llBg = findViewById(R.id.llBg);
        btnPrayerSetting = findViewById(R.id.btnPrayerSetting);

        // Set current location and date
        tvCurrentLocation.setText(prayerSharedPreference.getLocation());
        tvENDate.setText(currentDate());

        UmmalquraCalendar ummalquraCalendar = new UmmalquraCalendar();
        tvISEnDate.setText(ummalquraCalendar.get(1) + " - " +
                ummalquraCalendar.getDisplayName(2, 2, Locale.ENGLISH) + " - " + ummalquraCalendar.get(5));
        tvISARDate.setText(ummalquraCalendar.get(1) + " - " +
                ummalquraCalendar.getDisplayName(2, 2, new Locale("ar")) + " - " + ummalquraCalendar.get(5));

        // Set sound icons
        updateSoundIcons();

        // Set click listeners for sound toggles
        setSoundClickListeners();

        // Open settings
        btnPrayerSetting.setOnClickListener(v ->
                startActivity(new Intent(this, PrayerTimeConfigureActivity.class)));

        // Fetch prayer times
        getPrayerData();
    }

    private void updateSoundIcons() {
        ivFajr.setImageResource(prayerSharedPreference.getFajrRing() ? R.drawable.ic_sound_on : R.drawable.ic_sound_off);
        ivSunrise.setImageResource(prayerSharedPreference.getSunriseRing() ? R.drawable.ic_sound_on : R.drawable.ic_sound_off);
        ivDurur.setImageResource(prayerSharedPreference.getDururRing() ? R.drawable.ic_sound_on : R.drawable.ic_sound_off);
        ivAsr.setImageResource(prayerSharedPreference.getAsrRing() ? R.drawable.ic_sound_on : R.drawable.ic_sound_off);
        ivMaghrib.setImageResource(prayerSharedPreference.getMaghribRing() ? R.drawable.ic_sound_on : R.drawable.ic_sound_off);
        ivIsha.setImageResource(prayerSharedPreference.getIshaRing() ? R.drawable.ic_sound_on : R.drawable.ic_sound_off);
    }

    private void setSoundClickListeners() {
        ivFajr.setOnClickListener(v -> {
            boolean newState = !prayerSharedPreference.getFajrRing();
            prayerSharedPreference.setFajrRing(newState);
            ivFajr.setImageResource(newState ? R.drawable.ic_sound_on : R.drawable.ic_sound_off);
        });

        ivSunrise.setOnClickListener(v -> {
            boolean newState = !prayerSharedPreference.getSunriseRing();
            prayerSharedPreference.setSunriseRing(newState);
            ivSunrise.setImageResource(newState ? R.drawable.ic_sound_on : R.drawable.ic_sound_off);
        });

        ivDurur.setOnClickListener(v -> {
            boolean newState = !prayerSharedPreference.getDururRing();
            prayerSharedPreference.setDururRing(newState);
            ivDurur.setImageResource(newState ? R.drawable.ic_sound_on : R.drawable.ic_sound_off);
        });

        ivAsr.setOnClickListener(v -> {
            boolean newState = !prayerSharedPreference.getAsrRing();
            prayerSharedPreference.setAsrRing(newState);
            ivAsr.setImageResource(newState ? R.drawable.ic_sound_on : R.drawable.ic_sound_off);
        });

        ivMaghrib.setOnClickListener(v -> {
            boolean newState = !prayerSharedPreference.getMaghribRing();
            prayerSharedPreference.setMaghribRing(newState);
            ivMaghrib.setImageResource(newState ? R.drawable.ic_sound_on : R.drawable.ic_sound_off);
        });

        ivIsha.setOnClickListener(v -> {
            boolean newState = !prayerSharedPreference.getIshaRing();
            prayerSharedPreference.setIshaRing(newState);
            ivIsha.setImageResource(newState ? R.drawable.ic_sound_on : R.drawable.ic_sound_off);
        });
    }

    private String currentDate() {
        return new SimpleDateFormat("dd-MMMM-yyyy", Locale.getDefault()).format(new Date());
    }

    public void getPrayerData() {
        double lat = 0.0;
        double lng = 0.0;
        try {
            String latString = prayerSharedPreference.getLatitude();
            String lngString = prayerSharedPreference.getLongitude();

            if (!latString.isEmpty()) {
                lat = Double.parseDouble(latString);
            }
            if (!lngString.isEmpty()) {
                lng = Double.parseDouble(lngString);
            }
        } catch (NumberFormatException e) {
            // Log the error for debugging, but don't set default coordinates here
            Log.e("PrayerData", "Error parsing latitude or longitude: " + e.getMessage());
        }

        if (lat == 0.0 || lng == 0.0) {
            Toast.makeText(this, "Please set your location in settings.", Toast.LENGTH_LONG).show();
            return; // Prevent API call with invalid coordinates
        }

        if (isOnline()) {
            fetchPrayerTimesFromApi(lat, lng);
        } else {
            calculatePrayerTimesLocally(lat, lng);
        }
    }

    private void fetchPrayerTimesFromApi(double lat, double lng) {
        // ✅ Fixed: No extra spaces
        String baseUrl = "https://api.aladhan.com/";

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService service = retrofit.create(ApiService.class);
        Call<PrayerResponse> call = service.getPrayerTimes(lat, lng, 11); // 11 = Pakistan

        call.enqueue(new Callback<PrayerResponse>() {
            @Override
            public void onResponse(@NonNull Call<PrayerResponse> call, Response<PrayerResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    PrayerResponse.Timings timings = response.body().getData().getTimings();

                    tvFajr.setText(timings.getFajr());
                    tvSunrise.setText(timings.getSunrise());
                    tvDurur.setText(timings.getDhuhr());
                    tvAsr.setText(timings.getAsr());
                    tvMaghrib.setText(timings.getMaghrib());
                    tvIsha.setText(timings.getIsha());

                    updateBackground();

                    ArrayList<String> times = new ArrayList<>();
                    times.add(timings.getFajr());
                    times.add(timings.getSunrise());
                    times.add(timings.getDhuhr());
                    times.add(timings.getAsr());
                    times.add("");
                    times.add(timings.getMaghrib());
                    times.add(timings.getIsha());

                    selectUpcomingTime(times);

                } else {
                    // Log API error details
                    Log.e("API_CALL", "API failed with code: " + response.code() + " and message: " + response.message());
                    if (response.errorBody() != null) {
                        try {
                            Log.e("API_CALL", "Error Body: " + response.errorBody().string());
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(AllPrayerActivity.this, "API failed", Toast.LENGTH_SHORT).show();
                    calculatePrayerTimesLocally(lat, lng);
                }
            }

            @Override
            public void onFailure(@NonNull Call<PrayerResponse> call, Throwable t) {
                // Log network error details
                Log.e("API_CALL", "Network Error: " + t.getMessage(), t);
                Toast.makeText(AllPrayerActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                calculatePrayerTimesLocally(lat, lng);
            }
        });
    }

    private void calculatePrayerTimesLocally(double lat, double lng) {
        double timeZone = getTimeZone();
        PrayerTime prayerTime = new PrayerTime();
        prayerTime.setTimeFormat(prayerSharedPreference.getPrayerTimePref());
        prayerTime.setCalcMethod(prayerSharedPreference.getCalMethodPref());
        prayerTime.setAsrJuristic(prayerSharedPreference.getAsarMethodPref());
        prayerTime.setAdjustHighLats(0);
        prayerTime.setOffsets(new int[]{0, 0, 0, 0, 0, 0, 0});

        ArrayList<String> prayerTimes = prayerTime.getPrayerTimes(Calendar.getInstance(), lat, lng, timeZone);

        tvFajr.setText(prayerTimes.get(0));
        tvSunrise.setText(prayerTimes.get(1));
        tvDurur.setText(prayerTimes.get(2));
        tvAsr.setText(prayerTimes.get(3));
        tvMaghrib.setText(prayerTimes.get(5));
        tvIsha.setText(prayerTimes.get(6));

        updateBackground();
        selectUpcomingTime(prayerTimes);
    }

    private void updateBackground() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        llBg.setBackgroundResource((hour < 6 || hour > 18) ? R.drawable.bg_img_night : R.drawable.bg_img_day);
    }

    public void selectUpcomingTime(ArrayList<String> arrayList) {
        String nextPrayer = null;
        String nextTime = null;

        for (Integer index : dataTime) {
            if (getUpcomingTime(arrayList.get(index))) {
                nextPrayer = getPrayerName(index);
                nextTime = arrayList.get(index);
                break;
            }
        }

        llFajr.setBackgroundColor(Color.TRANSPARENT);
        llDuhur.setBackgroundColor(Color.TRANSPARENT);
        llAsr.setBackgroundColor(Color.TRANSPARENT);
        llMaghrib.setBackgroundColor(Color.TRANSPARENT);
        llIsha.setBackgroundColor(Color.TRANSPARENT);

        tvTimeLeftFajr.setVisibility(View.GONE);
        tvTimeLeftDurur.setVisibility(View.GONE);
        tvTimeLeftAsr.setVisibility(View.GONE);
        tvTimeLeftMaghrib.setVisibility(View.GONE);
        tvTimeLeftIsha.setVisibility(View.GONE);

        if (nextPrayer == null) return;

        String timeLeft = "Upnext " + getTimeLeft(nextTime);
        switch (nextPrayer) {
            case "Fajr":
                llFajr.setBackgroundColor(Color.parseColor("#F6F4F5"));
                tvTimeLeftFajr.setText(timeLeft);
                tvTimeLeftFajr.setVisibility(View.VISIBLE);
                break;
            case "Duhur":
                llDuhur.setBackgroundColor(Color.parseColor("#F6F4F5"));
                tvTimeLeftDurur.setText(timeLeft);
                tvTimeLeftDurur.setVisibility(View.VISIBLE);
                break;
            case "Asr":
                llAsr.setBackgroundColor(Color.parseColor("#F6F4F5"));
                tvTimeLeftAsr.setText(timeLeft);
                tvTimeLeftAsr.setVisibility(View.VISIBLE);
                break;
            case "Maghrib":
                llMaghrib.setBackgroundColor(Color.parseColor("#F6F4F5"));
                tvTimeLeftMaghrib.setText(timeLeft);
                tvTimeLeftMaghrib.setVisibility(View.VISIBLE);
                break;
            case "Isha":
                llIsha.setBackgroundColor(Color.parseColor("#F6F4F5"));
                tvTimeLeftIsha.setText(timeLeft);
                tvTimeLeftIsha.setVisibility(View.VISIBLE);
                break;
        }
    }

    public static String getTimeLeft(String timeStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            Date now = new Date();
            Date target = sdf.parse(timeStr);
            if (target != null && target.after(now)) {
                long diff = (target.getTime() - now.getTime()) / 1000;
                long h = diff / 3600;
                long m = (diff % 3600) / 60;
                return String.format(Locale.getDefault(), "%02d:%02d", h, m);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "00:00";
    }

    public boolean getUpcomingTime(String timeStr) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            String formattedTime = outputFormat.format(Objects.requireNonNull(inputFormat.parse(timeStr)));

            Date now = Calendar.getInstance().getTime();
            Date prayerTime = outputFormat.parse(formattedTime);
            Date currentTime = outputFormat.parse(outputFormat.format(now));

            assert currentTime != null;
            return currentTime.before(prayerTime);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ Fixed: Traditional switch for Java 11
    public String getPrayerName(int i) {
        switch (i) {
            case 0: return "Fajr";
            case 1: return "Sunrise";
            case 2: return "Duhur";
            case 3: return "Asr";
            case 5: return "Maghrib";
            case 6: return "Isha";
            default: return "Unknown";
        }
    }

    public double getTimeZone() {
        return TimeZone.getDefault().getOffset(new Date().getTime()) / 3600000.0;
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvCurrentLocation.setText(prayerSharedPreference.getLocation());
        getPrayerData();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (id == R.id.privacy) {
            startActivity(new Intent(this, Privacy_Policy_activity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
            return true;
        } else if (id == R.id.rate) {
            if (isOnline()) {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("http://play.google.com/store/apps/details?id=" + getPackageName())));
            } else {
                Toast.makeText(this, "No Internet", Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.share) {
            if (isOnline()) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TEXT,
                        "Check out this Islamic app: https://play.google.com/store/apps/details?id=" + getPackageName());
                startActivity(Intent.createChooser(intent, "Share"));
            } else {
                Toast.makeText(this, "No Internet", Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public boolean isOnline() {
        NetworkInfo info = ((ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE)).getActiveNetworkInfo();
        return info != null && info.isConnectedOrConnecting();
    }

    // ✅ CORRECTLY NESTED MODELS
    public interface ApiService {
        @GET("v1/timings")
        Call<PrayerResponse> getPrayerTimes(
                @Query("latitude") double latitude,
                @Query("longitude") double longitude,
                @Query("method") int method
        );
    }

    public static class PrayerResponse {
        private Data data;

        public Data getData() {
            return data;
        }

        public static class Data {
            private Timings timings;

            public Timings getTimings() {
                return timings;
            }
        }

        public static class Timings {
            private String Fajr;
            private String Sunrise;
            private String Dhuhr;
            private String Asr;
            private String Maghrib;
            private String Isha;

            public String getFajr() { return Fajr; }
            public String getSunrise() { return Sunrise; }
            public String getDhuhr() { return Dhuhr; }
            public String getAsr() { return Asr; }
            public String getMaghrib() { return Maghrib; }
            public String getIsha() { return Isha; }
        }
    }
}