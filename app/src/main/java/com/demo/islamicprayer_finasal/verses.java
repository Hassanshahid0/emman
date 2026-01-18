package com.demo.islamicprayer_finasal;

import android.content.Intent;
//import android.graphics.Calendar;
import android.os.Bundle;
import android.view.View;


import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.demo.islamicprayer_finasal.PreferenceUtil.PrayerSharedPreference;
import com.github.msarhan.ummalqura.calendar.UmmalquraCalendar;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;

public class verses extends AppCompatActivity {

    private LinearLayout llBg;
    private TextView tvCurrentLocation, tvENDate, tvISEnDate, tvISARDate;
    private TextView tvAyahArabic, tvAyahMeta;
    private ImageButton btnShareVerse;
//    private ImageView imgVerseCard;

    private PrayerSharedPreference prayerSharedPreference;
    private String ayahArabic = "";
    private String ayahMeta = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verses);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        prayerSharedPreference = new PrayerSharedPreference(this);

        llBg = findViewById(R.id.llBg);
        tvCurrentLocation = findViewById(R.id.tvCurrentLocation);
        tvENDate = findViewById(R.id.tvENDate);
        tvISEnDate = findViewById(R.id.tvISEnDate);
        tvISARDate = findViewById(R.id.tvISARDate);
        tvAyahArabic = findViewById(R.id.tvAyahArabic);
        tvAyahMeta = findViewById(R.id.tvAyahMeta);
        btnShareVerse = findViewById(R.id.btnShareVerse);
//      imgVerseCard = findViewById(R.id.imgVerseCard);

        bindHeader();
        fetchRandomAyah();

        btnShareVerse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareAyah();
            }
        });
    }

    private void bindHeader() {
        try {
            tvCurrentLocation.setText(prayerSharedPreference.getLocation());
        } catch (Exception e) {
            tvCurrentLocation.setText("");
        }

        java.util.Calendar g = java.util.Calendar.getInstance();
        java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("dd-MMMM-yyyy", Locale.getDefault());
        tvENDate.setText(fmt.format(g.getTime()));

        UmmalquraCalendar umm = new UmmalquraCalendar();
        String hijriEn = umm.get(1) + " - " + umm.getDisplayName(2, 2, Locale.ENGLISH) + " - " + umm.get(5);
        String hijriAr = umm.get(1) + " - " + umm.getDisplayName(2, 2, new Locale("ar")) + " - " + umm.get(5);
        tvISEnDate.setText(hijriEn);
        tvISARDate.setText(hijriAr);

        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        llBg.setBackgroundResource((hour < 6 || hour > 18) ? R.drawable.bg_img_night : R.drawable.bg_img_day);
//        imgVerseCard.setImageResource((hour < 6 || hour > 18) ? R.drawable.bg_img_night : R.drawable.bg_img_day);
    }

    private void fetchRandomAyah() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.quranhub.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        QuranHubApi api = retrofit.create(QuranHubApi.class);
        api.randomAyah().enqueue(new Callback<QuranResponse>() {
            @Override
            public void onResponse(@NonNull Call<QuranResponse> call, @NonNull Response<QuranResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    ayahArabic = response.body().data.text == null ? "" : response.body().data.text;
                    String surahName = (response.body().data.surah != null) ? response.body().data.surah.englishName : "";
                    Integer numInSurah = (response.body().data.numberInSurah);
                    ayahMeta = (surahName == null ? "" : surahName) + (numInSurah != null ? " [" + numInSurah + "]" : "");
                    tvAyahArabic.setText(ayahArabic);
                    tvAyahMeta.setText(ayahMeta);
                } else {
                    Toast.makeText(verses.this, "Failed to load verse", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<QuranResponse> call, @NonNull Throwable t) {
                Toast.makeText(verses.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void shareAyah() {
        String shareText = ayahArabic;
        if (ayahMeta != null && !ayahMeta.isEmpty()) {
            shareText += "\n" + ayahMeta;
        }
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(intent, "Share Ayah"));
    }

    interface QuranHubApi {
        @GET("v1/ayah/random")
        Call<QuranResponse> randomAyah();
    }

    // Minimal models matching api.quranhub.com
    static class QuranResponse {
        Data data;

        static class Data {
            Integer number;
            String text;
            Surah surah;
            Integer numberInSurah;
        }

        static class Surah {
            Integer number;
            String name;
            String englishName;
            String englishNameTranslation;
        }
    }
}