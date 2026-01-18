package com.demo.islamicprayer_finasal;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.json.JSONObject;

import android.content.Context;
import android.widget.Toast;

import android.os.Handler;
import android.os.Looper;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;



   import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.demo.islamicprayer_finasal.DbHelper.AthkarDatabase;
import com.demo.islamicprayer_finasal.DatabaseHelper.DatabaseAccess;
import com.demo.islamicprayer_finasal.HijriCalender.HijriCalenderActivity;
import com.demo.islamicprayer_finasal.Model.DuaCategoryModel;
import com.demo.islamicprayer_finasal.PrayerTimeCal.PrayerTime;
import com.demo.islamicprayer_finasal.PreferenceUtil.PrayerSharedPreference;
import com.demo.islamicprayer_finasal.Service.PrayerTimeService;
import com.demo.islamicprayer_finasal.HadithSearch.HadithSearchActivity;

import java.io.PrintStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;

import android.app.AlertDialog;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.BackgroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.demo.islamicprayer_finasal.R;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;




public class MainActivity1 extends AppCompatActivity {
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    public static final int REQUEST_CODE = 1010101;

    LinearLayout AlQuran;
    LinearLayout btnAllPrayer;
    //    LinearLayout btnAthkar;
    LinearLayout btnDua;
    LinearLayout btnDua99AllahName;
    LinearLayout btnHajj;


    LinearLayout btnZakat;
    LinearLayout btnHijriCalender;
    LinearLayout dailyverses;
    LinearLayout btnHadith;
    // Removed btnNotificationSetting since we removed the button
    LinearLayout btnQiblaCompass;
    LinearLayout btnTabish;
    //    RelativeLayout btnZakat;
    Integer[] dataTime = {0, 1, 2, 3, 5, 6};
    boolean isChangeConfigClick = true;
    RelativeLayout llLoadingData;
    LinearLayout llPrayerTime;
    PrayerSharedPreference prayerSharedPreference;
    
    // Prayer Times RecyclerView
    RecyclerView rvPrayerTimes;
    PrayerTimeAdapter prayerTimeAdapter;
    ArrayList<PrayerTimeItem> prayerTimeList;
    int currentPrayerIndex = -1;
    
    // Dua Categories RecyclerView
    RecyclerView rvDuaCategories;
    DuaCategoryHorizontalAdapter duaCategoryHorizontalAdapter;
    ArrayList<DuaCategoryModel> duaCategoryList;
    
    // Others RecyclerView
    RecyclerView rvOthers;
    OthersAdapter othersAdapter;
    ArrayList<OtherActionItem> otherActionList;
    
    // Theme and Favorite buttons
    LinearLayout btnChangeTheme;
    LinearLayout btnFavorite;
    
    // Database access
    DatabaseAccess databaseAccess;

    TextView tvAfterPrayer;
    TextView tvNextPrayer;
    TextView tvTimerRemaining;
    ProgressBar circularProgress;
    Handler timerHandler = new Handler();
    TextView tvPrayerName; // not used now, kept for compatibility
    Runnable timerRunnable;
    long nextPrayerEpochMs = 0L;
    long prevPrayerEpochMs = 0L;

    public String getPrayerName(int i) {
        return i != 0 ? i != 1 ? i != 2 ? i != 3 ? i != 5 ? i != 6 ? "Unknown" : "Isha" : "Maghrib" : "Asr" : "Duhur" : "Sunrise" : "Fajr";
    }

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle bundle) {

//        downloadAllAyatOfSurah(2);
//
//        listDownloadedAyat(2);
//        showAyatPlayerPopup(2);


        getWindow().setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP, Intent.FLAG_ACTIVITY_CLEAR_TOP);
        super.onCreate(bundle);
        Window window = getWindow();
        window.addFlags(Integer.MIN_VALUE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.setStatusBarColor(Color.parseColor("#E5DDD0"));
        }
        setContentView(R.layout.activity_main1);


        //------------------//
        

        //================//




//        AdAdmob adAdmob = new AdAdmob(this);
//        adAdmob.BannerAd((RelativeLayout) findViewById(R.id.banner), this);
//        adAdmob.FullscreenAd_Counter(this);

        try {
            if (Build.VERSION.SDK_INT > 32) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 12344);
            }
        } catch (Exception e) {
        }

        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        this.prayerSharedPreference = new PrayerSharedPreference(this);
        this.btnQiblaCompass = (LinearLayout) findViewById(R.id.btnQiblaCompass);
//        this.btnDua = (LinearLayout) findViewById(R.id.btnDua);
        this.btnDua99AllahName = (LinearLayout) findViewById(R.id.btnDua99AllahName);
        this.btnTabish = (LinearLayout) findViewById(R.id.btnQuranStudy);
        this.AlQuran = (LinearLayout) findViewById(R.id.AlQuran);
        this.btnHijriCalender = (LinearLayout) findViewById(R.id.btnHijriCalender);
        this.dailyverses = (LinearLayout) findViewById(R.id.btnHijriCalener1);
        this.btnHadith = (LinearLayout) findViewById(R.id.btnHadith);
        this.btnAllPrayer = (LinearLayout) findViewById(R.id.btnAllPrayer);
//        this.btnAthkar = (LinearLayout) findViewById(R.id.btnAthkar);
        this.btnZakat = (LinearLayout) findViewById(R.id.btnZakat);
        this.btnHajj = (LinearLayout) findViewById(R.id.btnHajj);
        // Removed btnNotificationSetting since we removed the button
        this.llLoadingData = (RelativeLayout) findViewById(R.id.llLoadingData);
        this.llPrayerTime = (LinearLayout) findViewById(R.id.llPrayerTime);
        this.tvNextPrayer = (TextView) findViewById(R.id.tvNextPrayer);
        this.tvAfterPrayer = (TextView) findViewById(R.id.tvAfterPrayer);
        this.tvTimerRemaining = (TextView) findViewById(R.id.tvTimerRemaining);
        this.circularProgress = (ProgressBar) findViewById(R.id.circularProgress);
        // Ensure progress max set to 100 (we treat as percent)
        if (this.circularProgress != null) this.circularProgress.setMax(100);
        
        // Initialize RecyclerView for prayer times
        this.rvPrayerTimes = (RecyclerView) findViewById(R.id.rvPrayerTimes);
        this.prayerTimeList = new ArrayList<>();
        this.prayerTimeAdapter = new PrayerTimeAdapter(prayerTimeList);
        
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        this.rvPrayerTimes.setLayoutManager(layoutManager);
        this.rvPrayerTimes.setAdapter(prayerTimeAdapter);
        
        // Initialize Dua Categories RecyclerView
        this.rvDuaCategories = (RecyclerView) findViewById(R.id.rvDuaCategories);
        this.duaCategoryList = new ArrayList<>();
        this.duaCategoryHorizontalAdapter = new DuaCategoryHorizontalAdapter(this, duaCategoryList);
        
        LinearLayoutManager duaLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        this.rvDuaCategories.setLayoutManager(duaLayoutManager);
        this.rvDuaCategories.setAdapter(duaCategoryHorizontalAdapter);
        
        // Initialize theme and favorite buttons
        this.btnChangeTheme = (LinearLayout) findViewById(R.id.btnChangeTheme);
        this.btnFavorite = (LinearLayout) findViewById(R.id.btnFavorite);
        
        // Initialize database access
        this.databaseAccess = DatabaseAccess.getInstance(this);

        new AthkarDatabase(this).createDb();
        
        // Initialize Others RecyclerView
        this.rvOthers = (RecyclerView) findViewById(R.id.rvOthers);
        this.otherActionList = new ArrayList<>();
        this.othersAdapter = new OthersAdapter(this, otherActionList);
        
        LinearLayoutManager othersLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        this.rvOthers.setLayoutManager(othersLayoutManager);
        this.rvOthers.setAdapter(othersAdapter);
        
        // Load Dua categories
        loadDuaCategories();
        
        // Load Others actions
        loadOthersActions();
        
        // Load Others actions
        loadOthersActions();
        
        // Apply saved theme on startup
        applySavedTheme();
        
        // Set click listener for Change Theme button
        this.btnChangeTheme.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showThemeSelectionDialog();
            }
        });
        
        // Set click listener for favorite button
        this.btnFavorite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), DuaFavoriteActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        this.btnQiblaCompass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), CompassActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        // Removed old btnDua click listener since we moved its functionality to horizontal list
        this.btnDua99AllahName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), AllahNameActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        this.AlQuran.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), QuranPagesActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        this.btnHijriCalender.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), HijriCalenderActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });


        this.dailyverses.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), verses.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        this.btnTabish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), TasbihCounterActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        // Hadith search button
        if (this.btnHadith != null) {
            this.btnHadith.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity1.this.getApplicationContext(), HadithSearchActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    MainActivity1.this.startActivity(intent);
                }
            });
        }
        this.btnAllPrayer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!MainActivity1.this.tvNextPrayer.getText().toString().equals("--:-- --")) {
                    Intent intent = new Intent(MainActivity1.this.getApplicationContext(), AllPrayerActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    MainActivity1.this.startActivity(intent);
                    return;
                }
                Toast.makeText(MainActivity1.this, "Not yet prayer time", Toast.LENGTH_SHORT).show();
            }
        });
//        this.btnAthkar.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(MainActivity.this.getApplicationContext(), AthkarActivity.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                MainActivity.this.startActivity(intent);
//            }
//        });
        this.btnZakat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), ZakatActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        this.btnHajj.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), HajjJourneyActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
//
        if (!isMyServiceRunning(PrayerTimeService.class, this)) {
            Intent intent = new Intent(this, PrayerTimeService.class);
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }
        }
        if (Build.VERSION.SDK_INT >= 23) {
            if (!Settings.canDrawOverlays(this)) {
                showDialogPermission();
            } else if (ContextCompat.checkSelfPermission(getApplicationContext(), "android.permission.ACCESS_FINE_LOCATION") != 0) {
                ActivityCompat.requestPermissions(this, new String[]{"android.permission.ACCESS_FINE_LOCATION"}, 1);
            } else if (isLocationEnabled(this)) {
                if (this.prayerSharedPreference.getIsFirstTimeRunPref()) {
                    this.prayerSharedPreference.setIsFirstTimeRunPref(false);
                    this.isChangeConfigClick = true;
                    startActivity(new Intent(getApplicationContext(), PrayerTimeConfigureActivity.class));
                }
            } else {
                showDialog();
            }
        }
    }


   //--------------------//


    //-------------------//

//
    public void showDialogPermission() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(1);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.show_dialog);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        ((RelativeLayout) dialog.findViewById(R.id.btnOk)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                if (Build.VERSION.SDK_INT >= 23) {
                    MainActivity1.this.startActivityForResult(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + MainActivity1.this.getApplicationContext().getPackageName())), MainActivity1.REQUEST_CODE);
                }
            }
        });
        dialog.show();
    }

    @Override
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        Log.e("App", "OnActivity Result.");
        if (i == 1001) {
            if (isLocationEnabled(this)) {
                if (this.prayerSharedPreference.getIsFirstTimeRunPref()) {
                    this.prayerSharedPreference.setIsFirstTimeRunPref(false);
                    this.isChangeConfigClick = true;
                    startActivity(new Intent(getApplicationContext(), PrayerTimeConfigureActivity.class));
                }
            } else {
                showDialog();
            }
        }
        if (i != 1010101 || Build.VERSION.SDK_INT < 23) {
            return;
        }
        if (!Settings.canDrawOverlays(this)) {
            showDialogPermission();
        } else if (ContextCompat.checkSelfPermission(getApplicationContext(), "android.permission.ACCESS_FINE_LOCATION") != 0) {
            ActivityCompat.requestPermissions(this, new String[]{"android.permission.ACCESS_FINE_LOCATION"}, 1);
        } else if (isLocationEnabled(this)) {
            if (this.prayerSharedPreference.getIsFirstTimeRunPref()) {
                this.prayerSharedPreference.setIsFirstTimeRunPref(false);
                this.isChangeConfigClick = true;
                startActivity(new Intent(getApplicationContext(), PrayerTimeConfigureActivity.class));
            }
        } else {
            showDialog();
        }
    }

    public boolean isMyServiceRunning(Class<?> cls, Context context) {
        for (ActivityManager.RunningServiceInfo runningServiceInfo : ((ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE)).getRunningServices(Integer.MAX_VALUE)) {
            if (cls.getName().equals(runningServiceInfo.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (this.prayerSharedPreference.getIsFirstTimeRunPref() || !this.prayerSharedPreference.isPrayerLoadData()) {
            return;
        }
        this.tvNextPrayer.setText("--:-- --");
        this.tvAfterPrayer.setText("--:-- --");
        this.llLoadingData.setVisibility(View.VISIBLE);
        this.llPrayerTime.setVisibility(View.GONE);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                MainActivity1.this.isChangeConfigClick = false;
                MainActivity1.this.getPrayerData();
            }
        }, 1000L);
    }

    public void getPrayerData() {
        this.llLoadingData.setVisibility(View.GONE);
        this.llPrayerTime.setVisibility(View.VISIBLE);
        double parseDouble = Double.parseDouble(this.prayerSharedPreference.getLatitude());
        double parseDouble2 = Double.parseDouble(this.prayerSharedPreference.getLongitude());
        double timeZone = getTimeZone();
        PrayerTime prayerTime = new PrayerTime();
        prayerTime.setTimeFormat(this.prayerSharedPreference.getPrayerTimePref());
        prayerTime.setCalcMethod(this.prayerSharedPreference.getCalMethodPref());
        prayerTime.setAsrJuristic(this.prayerSharedPreference.getAsarMethodPref());
        prayerTime.setAdjustHighLats(0);
        prayerTime.setOffsets(new int[]{0, 0, 0, 0, 0, 0, 0});
        ArrayList<String> prayerTimes = prayerTime.getPrayerTimes(Calendar.getInstance(), parseDouble, parseDouble2, timeZone);
        System.out.println(prayerTimes.get(0));
        System.out.println(prayerTimes.get(1));
        System.out.println(prayerTimes.get(2));
        System.out.println(prayerTimes.get(3));
        System.out.println(prayerTimes.get(5));
        System.out.println(prayerTimes.get(6));
        
        // Populate prayer times in RecyclerView
        populatePrayerTimesRecyclerView(prayerTimes);
        
        selectUpcomingTime(prayerTimes);
    }

    public double getTimeZone() {
        return TimeZone.getDefault().getOffset(new Date().getTime()) / 3600000.0d;
    }

    private void populatePrayerTimesRecyclerView(ArrayList<String> prayerTimes) {
        prayerTimeList.clear();
        
        // Prayer names in order: Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha
        String[] prayerNames = {"Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha"};
        int[] prayerIndices = {0, 1, 2, 3, 5, 6}; // Corresponding indices in prayerTimes array
        
        // Find current prayer time
        int currentPrayerIdx = findCurrentPrayerIndex(prayerTimes);
        
        for (int i = 0; i < prayerNames.length; i++) {
            String prayerName = prayerNames[i];
            String prayerTime = prayerTimes.get(prayerIndices[i]);
            boolean isCurrent = (i == currentPrayerIdx);
            
            prayerTimeList.add(new PrayerTimeItem(prayerName, prayerTime, isCurrent));
        }
        
        prayerTimeAdapter.notifyDataSetChanged();
    }
    
    private int findCurrentPrayerIndex(ArrayList<String> prayerTimes) {
        try {
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
            Date currentTime = new Date();
            String currentTimeStr = timeFormat.format(currentTime);
            
            // Prayer indices: 0=Fajr, 1=Sunrise, 2=Dhuhr, 3=Asr, 5=Maghrib, 6=Isha
            int[] prayerIndices = {0, 1, 2, 3, 5, 6};
            
            for (int i = 0; i < prayerIndices.length - 1; i++) {
                String currentPrayerTime = prayerTimes.get(prayerIndices[i]);
                String nextPrayerTime = prayerTimes.get(prayerIndices[i + 1]);
                
                // Convert to 24-hour format if needed
                if (this.prayerSharedPreference.getPrayerTimePref() == 1) {
                    currentPrayerTime = new SimpleDateFormat("HH:mm").format(new SimpleDateFormat("hh:mm a").parse(currentPrayerTime));
                    nextPrayerTime = new SimpleDateFormat("HH:mm").format(new SimpleDateFormat("hh:mm a").parse(nextPrayerTime));
                }
                
                if (currentTimeStr.compareTo(currentPrayerTime) >= 0 && currentTimeStr.compareTo(nextPrayerTime) < 0) {
                    return i;
                }
            }
            
            // If current time is after Isha, then it's Fajr time (next day)
            String ishaTime = prayerTimes.get(6);
            if (this.prayerSharedPreference.getPrayerTimePref() == 1) {
                ishaTime = new SimpleDateFormat("HH:mm").format(new SimpleDateFormat("hh:mm a").parse(ishaTime));
            }
            
            if (currentTimeStr.compareTo(ishaTime) >= 0) {
                return 0; // Fajr
            }
            
            return -1; // No current prayer found
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    private void loadDuaCategories() {
        try {
            this.databaseAccess.open();
            this.duaCategoryList.clear();
            this.duaCategoryList.addAll(this.databaseAccess.getDuaCategory());
            this.databaseAccess.close();
            this.duaCategoryHorizontalAdapter.notifyDataSetChanged();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showThemeSelectionDialog() {
        try {
            final Dialog dialog = new Dialog(this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(true);
            dialog.setContentView(R.layout.dialog_theme_selection);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
            
            // Set dialog width and height
            dialog.getWindow().setLayout(
                (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            
            LinearLayout btnLightThemeDialog = dialog.findViewById(R.id.btnLightThemeDialog);
            LinearLayout btnDarkThemeDialog = dialog.findViewById(R.id.btnDarkThemeDialog);
            
            btnLightThemeDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialog.dismiss();
                    setTheme(false); // false for light theme
                }
            });
            
            btnDarkThemeDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialog.dismiss();
                    setTheme(true); // true for dark theme
                }
            });
            
            dialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setTheme(boolean isDarkTheme) {
        try {
            // Save theme preference
            this.prayerSharedPreference.setDarkTheme(isDarkTheme);
            
            // Switch layout based on theme
            switchLayout(isDarkTheme);
            
            Toast.makeText(this, isDarkTheme ? "Dark theme applied" : "Light theme applied", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void switchLayout(boolean isDarkTheme) {
        try {
            // Set content view based on theme
            if (isDarkTheme) {
                setContentView(R.layout.activity_main1_dark);
            } else {
                setContentView(R.layout.activity_main1);
            }
            
            // Re-initialize all views after layout switch
            initializeViews();
            
            // Re-setup click listeners
            setupClickListeners();
            
            // Re-load data
            loadData();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initializeViews() {
        // Re-initialize all views after layout switch
        this.prayerSharedPreference = new PrayerSharedPreference(this);
        this.btnQiblaCompass = (LinearLayout) findViewById(R.id.btnQiblaCompass);
     //   this.btnDua = (LinearLayout) findViewById(R.id.btnDua);
        this.btnDua99AllahName = (LinearLayout) findViewById(R.id.btnDua99AllahName);
        this.btnTabish = (LinearLayout) findViewById(R.id.btnQuranStudy);
        this.AlQuran = (LinearLayout) findViewById(R.id.AlQuran);
        this.btnHijriCalender = (LinearLayout) findViewById(R.id.btnHijriCalender);
        this.dailyverses = (LinearLayout) findViewById(R.id.btnHijriCalener1);
        this.btnHadith = (LinearLayout) findViewById(R.id.btnHadith);
        this.btnAllPrayer = (LinearLayout) findViewById(R.id.btnAllPrayer);
        this.btnZakat = (LinearLayout) findViewById(R.id.btnZakat);
        this.btnHajj = (LinearLayout) findViewById(R.id.btnHajj);
        this.llLoadingData = (RelativeLayout) findViewById(R.id.llLoadingData);
        this.llPrayerTime = (LinearLayout) findViewById(R.id.llPrayerTime);
        this.tvNextPrayer = (TextView) findViewById(R.id.tvNextPrayer);
        this.tvAfterPrayer = (TextView) findViewById(R.id.tvAfterPrayer);
        this.tvTimerRemaining = (TextView) findViewById(R.id.tvTimerRemaining);
        this.circularProgress = (ProgressBar) findViewById(R.id.circularProgress);
        
        // Ensure progress max set to 100 (we treat as percent)
        if (this.circularProgress != null) this.circularProgress.setMax(100);
        
        // Initialize RecyclerView for prayer times
        this.rvPrayerTimes = (RecyclerView) findViewById(R.id.rvPrayerTimes);
        this.prayerTimeList = new ArrayList<>();
        this.prayerTimeAdapter = new PrayerTimeAdapter(prayerTimeList);
        
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        this.rvPrayerTimes.setLayoutManager(layoutManager);
        this.rvPrayerTimes.setAdapter(prayerTimeAdapter);
        
        // Initialize Dua Categories RecyclerView
        this.rvDuaCategories = (RecyclerView) findViewById(R.id.rvDuaCategories);
        this.duaCategoryList = new ArrayList<>();
        this.duaCategoryHorizontalAdapter = new DuaCategoryHorizontalAdapter(this, duaCategoryList);
        
        LinearLayoutManager duaLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        this.rvDuaCategories.setLayoutManager(duaLayoutManager);
        this.rvDuaCategories.setAdapter(duaCategoryHorizontalAdapter);
        
        // Initialize theme and favorite buttons
        this.btnChangeTheme = (LinearLayout) findViewById(R.id.btnChangeTheme);
        this.btnFavorite = (LinearLayout) findViewById(R.id.btnFavorite);
        
        // Initialize database access
        this.databaseAccess = DatabaseAccess.getInstance(this);
    }

    private void setupClickListeners() {
        // Set click listener for Change Theme button
        this.btnChangeTheme.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showThemeSelectionDialog();
            }
        });
        
        // Set click listener for favorite button
        this.btnFavorite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), DuaFavoriteActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        
        // Set other click listeners
        this.btnQiblaCompass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), CompassActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        
        this.btnDua99AllahName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), AllahNameActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        
        this.AlQuran.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), QuranPagesActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        
        this.btnHijriCalender.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), HijriCalenderActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        
        this.btnTabish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), TasbihCounterActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });

        // Hadith search button
        if (this.btnHadith != null) {
            this.btnHadith.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(MainActivity1.this.getApplicationContext(), HadithSearchActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    MainActivity1.this.startActivity(intent);
                }
            });
        }
        
        this.btnAllPrayer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!MainActivity1.this.tvNextPrayer.getText().toString().equals("--:-- --")) {
                    Intent intent = new Intent(MainActivity1.this.getApplicationContext(), AllPrayerActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    MainActivity1.this.startActivity(intent);
                    return;
                }
                Toast.makeText(MainActivity1.this, "Not yet prayer time", Toast.LENGTH_SHORT).show();
            }
        });
        
        this.btnZakat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), ZakatActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
        
        this.btnHajj.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity1.this.getApplicationContext(), HajjJourneyActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity1.this.startActivity(intent);
            }
        });
    }

    private void loadData() {
        // Load Dua categories
        loadDuaCategories();
        
        // Load Others actions
        loadOthersActions();
        
        // Get prayer data if available
        if (this.prayerSharedPreference.getIsFirstTimeRunPref() || !this.prayerSharedPreference.isPrayerLoadData()) {
            return;
        }
        
        this.tvNextPrayer.setText("--:-- --");
        this.tvAfterPrayer.setText("--:-- --");
        this.llLoadingData.setVisibility(View.VISIBLE);
        this.llPrayerTime.setVisibility(View.GONE);
        
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                MainActivity1.this.isChangeConfigClick = false;
                MainActivity1.this.getPrayerData();
            }
        }, 1000L);
    }


    private void applySavedTheme() {
        try {
            boolean isDarkTheme = this.prayerSharedPreference.getDarkTheme();
            if (isDarkTheme) {
                // Switch to dark layout
                switchLayout(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void selectUpcomingTime(ArrayList<String> arrayList) {

        int i = 0;
        while (true) {
            Integer[] numArr = this.dataTime;
            if (i >= numArr.length) {
                return;
            }
            if (getUpcomingTime(arrayList.get(numArr[i].intValue()))) {
                // set tvNextPrayer as: "Asr 15:45" (same format you already used)
                TextView textView = this.tvNextPrayer;
                textView.setText(getPrayerName(this.dataTime[i].intValue()) + " " + arrayList.get(this.dataTime[i].intValue()));

                // Initialize center text to countdown-only format
                if (tvTimerRemaining != null) {
                    tvTimerRemaining.setText("--:--:--");
                }

                Integer[] numArr2 = this.dataTime;
                if (numArr2.length - 1 != i) {
                    if (numArr2[i].intValue() == 3) {
                        TextView textView2 = this.tvAfterPrayer;
                        textView2.setText(getPrayerName(this.dataTime[i].intValue() + 2) + " " + arrayList.get(this.dataTime[i].intValue() + 2));
                        // setup timer bounds: previous = current index (Asr), next = +2 (Maghrib)
                        setupTimerBounds(arrayList, this.dataTime[i].intValue(), this.dataTime[i].intValue() + 2);
                        return;
                    }
                    TextView textView3 = this.tvAfterPrayer;
                    textView3.setText(getPrayerName(this.dataTime[i].intValue() + 1) + " " + arrayList.get(this.dataTime[i].intValue() + 1));
                    setupTimerBounds(arrayList, this.dataTime[i].intValue(), this.dataTime[i].intValue() + 1);
                    return;
                }
                this.tvAfterPrayer.setText("Fajr: " + arrayList.get(0));
                setupTimerBounds(arrayList, this.dataTime[i].intValue(), -1);
                return;
            }
            i++;
        }
    }

    private void setupTimerBounds(ArrayList<String> times, int currentIdx, int nextIdx) {
        try {
            // Determine date for current and next times
            long now = System.currentTimeMillis();
            Calendar today = Calendar.getInstance();
            today.setTimeInMillis(now);
            // Previous prayer time: if currentIdx > 0 use currentIdx - 1 within dataTime list context
            // But we want the current displayed upcoming prayer's previous time.
            // Here we receive currentIdx= index of upcoming, so previous is one immediate earlier logical prayer among dataTime.
            int prevLogicalIdx;
            for (int k = 0; k < dataTime.length; k++) {
                if (dataTime[k] == currentIdx) {
                    prevLogicalIdx = (k == 0) ? dataTime[dataTime.length - 1] : dataTime[k - 1];
                    // compute prev time possibly yesterday if prev is after upcoming in time-of-day order
                    long prevMs = getMillisForPrayer(today, times.get(prevLogicalIdx));
                    long nextMs = getMillisForPrayer(today, times.get(currentIdx));
                    if (prevMs > nextMs) {
                        // prev is yesterday
                        Calendar y = (Calendar) today.clone();
                        y.add(Calendar.DAY_OF_YEAR, -1);
                        prevMs = getMillisForPrayer(y, times.get(prevLogicalIdx));
                    }

                    // Countdown target is the upcoming prayer itself (currentIdx)
                    long futureMs = getMillisForPrayer(today, times.get(currentIdx));
                    if (futureMs <= now) {
                        // If already passed for today (edge cases), use tomorrow's same prayer time
                        Calendar tmr2 = (Calendar) today.clone();
                        tmr2.add(Calendar.DAY_OF_YEAR, 1);
                        futureMs = getMillisForPrayer(tmr2, times.get(currentIdx));
                    }
                    this.prevPrayerEpochMs = prevMs;
                    this.nextPrayerEpochMs = futureMs;
                    startOrUpdateTimer();
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private long getMillisForPrayer(Calendar baseDay, String timeStr) {
        try {
            String pattern = (this.prayerSharedPreference.getPrayerTimePref() == 1) ? "hh:mm a" : "HH:mm";
            SimpleDateFormat fmt = new SimpleDateFormat(pattern);
            Date parsed = fmt.parse(timeStr);
            Calendar c = (Calendar) baseDay.clone();
            Calendar t = Calendar.getInstance();
            t.setTime(parsed);
            c.set(Calendar.HOUR_OF_DAY, t.get(Calendar.HOUR_OF_DAY));
            c.set(Calendar.MINUTE, t.get(Calendar.MINUTE));
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            return c.getTimeInMillis();
        } catch (Exception e) {
            e.printStackTrace();
            return baseDay.getTimeInMillis();
        }
    }

    private void startOrUpdateTimer() {
        // stop previous runnable
        if (timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                long now = System.currentTimeMillis();
                long total = nextPrayerEpochMs - prevPrayerEpochMs;
                long remaining = Math.max(0, nextPrayerEpochMs - now);
                if (total <= 0) total = 1;

                if (tvTimerRemaining != null) {
                    String countdown = formatHms(remaining); // HH:mm:ss
                    // Show countdown only inside the circle
                    tvTimerRemaining.setText(countdown);
                }

                if (circularProgress != null) {
                    // progress percent from 0..100
                    int progress = (int) ((total - remaining) * 100 / total);
                    if (progress < 0) progress = 0;
                    if (progress > 100) progress = 100;
                    circularProgress.setProgress(progress);
                }

                if (remaining <= 0) {
                    // reached next prayer → reload times
                    getPrayerData();
                } else {
                    timerHandler.postDelayed(this, 1000L);
                }
            }
        };
        // start immediately
        timerHandler.post(timerRunnable);
    }

    private String formatHms(long millis) {
        long seconds = millis / 1000;
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    public boolean getUpcomingTime(String str) {
        if (this.prayerSharedPreference.getPrayerTimePref() == 1) {
            try {
                str = new SimpleDateFormat("HH:mm").format(new SimpleDateFormat("hh:mm a").parse(str));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        try {
            Date date = new Date();
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
            simpleDateFormat.format(date);
            System.out.println(simpleDateFormat.format(date));
            if (simpleDateFormat.parse(simpleDateFormat.format(date)).after(simpleDateFormat.parse(str))) {
                PrintStream printStream = System.out;
                printStream.println("Current time is greater than " + str);
                return false;
            }
            PrintStream printStream2 = System.out;
            printStream2.println("Current time is less than " + str);
            return true;
        } catch (Exception e2) {
            e2.printStackTrace();
            return false;
        }
    }

    public void showDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(1);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.location_dialog);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        ((RelativeLayout) dialog.findViewById(R.id.btnOk)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainActivity1.this.startActivityForResult(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"), 1001);
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i != 1 || iArr.length <= 0) {
            return;
        }
        if (iArr[0] == 0) {
            if (isLocationEnabled(this)) {
                if (this.prayerSharedPreference.getIsFirstTimeRunPref()) {
                    this.prayerSharedPreference.setIsFirstTimeRunPref(false);
                    this.isChangeConfigClick = true;
                    startActivity(new Intent(getApplicationContext(), PrayerTimeConfigureActivity.class));
                    return;
                }
                return;
            }
            showDialog();
            return;
        }
        Toast.makeText(this, "Permission is denied!", Toast.LENGTH_SHORT).show();
    }

    public static boolean isLocationEnabled(Context context) {
        try {
            return Settings.Secure.getInt(context.getContentResolver(), "location_mode") != 0;
        } catch (Settings.SettingNotFoundException e) {
            e.printStackTrace();
            return false;
        }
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
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        switch (menuItem.getItemId()) {
            case 16908332:
                onBackPressed();
                return true;
//            case R.id.privacy:
//                Intent intent3 = new Intent(getApplicationContext(), Privacy_Policy_activity.class);
//                intent3.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent3);
//                return true;
//            case R.id.rate:
//                if (isOnline()) {
//                    Intent intent4 = new Intent("android.intent.action.VIEW", Uri.parse("http://play.google.com/store/apps/details?id=" + getPackageName()));
//                    intent4.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    intent4.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(intent4);
//                } else {
//                    Toast makeText = Toast.makeText(getApplicationContext(), "No Internet Connection..", Toast.LENGTH_SHORT);
//                    makeText.setGravity(17, 0, 0);
//                    makeText.show();
//                }
//                return true;
////            case R.id.share:
////                if (isOnline()) {
////                    Intent intent5 = new Intent("android.intent.action.SEND");
////                    intent5.setType("text/plain");
////                    intent5.putExtra("android.intent.extra.TEXT", "Hi! I'm using a great Islamic Dua - Quran Athan Prayer application. Check it out:http://play.google.com/store/apps/details?id=" + getPackageName());
////                    intent5.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
////                    startActivity(Intent.createChooser(intent5, "Share with Friends"));
////                } else {
////                    Toast makeText2 = Toast.makeText(getApplicationContext(), "No Internet Connection..", Toast.LENGTH_SHORT);
////                    makeText2.setGravity(17, 0, 0);
////                    makeText2.show();
////                }
////                return true;
            default:
                return super.onOptionsItemSelected(menuItem);
        }
    }

    public boolean isOnline() {
        NetworkInfo activeNetworkInfo = ((ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE)).getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnectedOrConnecting();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timerHandler != null && timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
    }

    // PrayerTimeItem class to hold prayer data
    public static class PrayerTimeItem {
        private String prayerName;
        private String prayerTime;
        private boolean isCurrent;

        public PrayerTimeItem(String prayerName, String prayerTime, boolean isCurrent) {
            this.prayerName = prayerName;
            this.prayerTime = prayerTime;
            this.isCurrent = isCurrent;
        }

        public String getPrayerName() { return prayerName; }
        public String getPrayerTime() { return prayerTime; }
        public boolean isCurrent() { return isCurrent; }
        public void setCurrent(boolean current) { isCurrent = current; }
    }

    // PrayerTimeAdapter class
    public class PrayerTimeAdapter extends RecyclerView.Adapter<PrayerTimeAdapter.PrayerTimeViewHolder> {
        private ArrayList<PrayerTimeItem> prayerList;

        public PrayerTimeAdapter(ArrayList<PrayerTimeItem> prayerList) {
            this.prayerList = prayerList;
        }

        @Override
        public PrayerTimeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            // Use dark layout if dark theme is active
            boolean isDarkTheme = MainActivity1.this.prayerSharedPreference.getDarkTheme();
            int layoutId = isDarkTheme ? R.layout.item_prayer_time_dark : R.layout.item_prayer_time;
            View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
            return new PrayerTimeViewHolder(view);
        }

        @Override
        public void onBindViewHolder(PrayerTimeViewHolder holder, int position) {
            PrayerTimeItem item = prayerList.get(position);
            holder.tvPrayerName.setText(item.getPrayerName());
            holder.tvPrayerTime.setText(item.getPrayerTime());
            
            boolean isDarkTheme = MainActivity1.this.prayerSharedPreference.getDarkTheme();
            
            // Apply theme-specific styling
            if (isDarkTheme) {
                // Dark theme colors
                if (item.isCurrent()) {
                    holder.cardPrayer.setCardBackgroundColor(Color.parseColor("#2E4A2E"));
                    holder.tvPrayerName.setTextColor(getResources().getColor(R.color.dark_primary));
                    holder.tvPrayerTime.setTextColor(getResources().getColor(R.color.dark_primary));
                    holder.viewIndicator.setVisibility(View.VISIBLE);
                } else {
                    holder.cardPrayer.setCardBackgroundColor(getResources().getColor(R.color.dark_card));
                    holder.tvPrayerName.setTextColor(getResources().getColor(R.color.dark_text_primary));
                    holder.tvPrayerTime.setTextColor(getResources().getColor(R.color.dark_primary));
                    holder.viewIndicator.setVisibility(View.GONE);
                }
            } else {
                // Light theme colors
                if (item.isCurrent()) {
                    holder.cardPrayer.setCardBackgroundColor(Color.parseColor("#E8F5E8"));
                    holder.tvPrayerName.setTextColor(Color.parseColor("#2E7D32"));
                    holder.tvPrayerTime.setTextColor(Color.parseColor("#2E7D32"));
                    holder.viewIndicator.setVisibility(View.VISIBLE);
                } else {
                    holder.cardPrayer.setCardBackgroundColor(Color.WHITE);
                    holder.tvPrayerName.setTextColor(Color.parseColor("#444f50"));
                    holder.tvPrayerTime.setTextColor(Color.parseColor("#4CAF50"));
                    holder.viewIndicator.setVisibility(View.GONE);
                }
            }
        }

        @Override
        public int getItemCount() {
            return prayerList.size();
        }

        public class PrayerTimeViewHolder extends RecyclerView.ViewHolder {
            com.google.android.material.card.MaterialCardView cardPrayer;
            TextView tvPrayerName;
            TextView tvPrayerTime;
            View viewIndicator;

            public PrayerTimeViewHolder(View itemView) {
                super(itemView);
                cardPrayer = itemView.findViewById(R.id.cardPrayer);
                tvPrayerName = itemView.findViewById(R.id.tvPrayerName);
                tvPrayerTime = itemView.findViewById(R.id.tvPrayerTime);
                viewIndicator = itemView.findViewById(R.id.viewIndicator);
            }
        }
    }

    // DuaCategoryHorizontalAdapter class
    public class DuaCategoryHorizontalAdapter extends RecyclerView.Adapter<DuaCategoryHorizontalAdapter.DuaCategoryViewHolder> {
        private Context context;
        private ArrayList<DuaCategoryModel> duaCategoryList;

        public DuaCategoryHorizontalAdapter(Context context, ArrayList<DuaCategoryModel> duaCategoryList) {
            this.context = context;
            this.duaCategoryList = duaCategoryList;
        }

        @Override
        public DuaCategoryViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            // Use dark layout if dark theme is active
            boolean isDarkTheme = MainActivity1.this.prayerSharedPreference.getDarkTheme();
            int layoutId = isDarkTheme ? R.layout.item_dua_category_horizontal_dark : R.layout.item_dua_category_horizontal;
            View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
            return new DuaCategoryViewHolder(view);
        }

        @Override
        public void onBindViewHolder(DuaCategoryViewHolder holder, int position) {
            DuaCategoryModel item = duaCategoryList.get(position);
            holder.tvCategory.setText(item.getCategoryName());
            
            // Set icon based on category
            setCategoryIcon(holder.ivCategory, item.getImageName());
            
            // Set click listener
            holder.cardDuaCategory.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(context, DuaTopicActivity.class);
                    intent.putExtra("categoryId", item.getId());
                    intent.putExtra("categoryName", item.getCategoryName());
                    intent.putExtra("categoryImage", item.getImageName());
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    context.startActivity(intent);
                }
            });
        }

        private void setCategoryIcon(ImageView imageView, String imageName) {
            try {
                if (imageName.equals("ic_all_time")) {
                    imageView.setImageResource(R.drawable.ic_all_time);
                } else if (imageName.equals("ic_mosque")) {
                    imageView.setImageResource(R.drawable.ic_mosque);
                } else if (imageName.equals("ic_ablution")) {
                    imageView.setImageResource(R.drawable.ic_ablution);
                } else if (imageName.equals("ic_prayer")) {
                    imageView.setImageResource(R.drawable.ic_prayer);
                } else if (imageName.equals("ic_after_prayer")) {
                    imageView.setImageResource(R.drawable.ic_after_prayer);
                } else if (imageName.equals("ic_people")) {
                    imageView.setImageResource(R.drawable.ic_people);
                } else if (imageName.equals("ic_children")) {
                    imageView.setImageResource(R.drawable.ic_children);
                } else if (imageName.equals("ic_trust")) {
                    imageView.setImageResource(R.drawable.ic_trust);
                } else if (imageName.equals("ic_iman_ihsan")) {
                    imageView.setImageResource(R.drawable.ic_iman_ihsan);
                } else if (imageName.equals("ic_quran_duas")) {
                    imageView.setImageResource(R.drawable.ic_quran_duas);
                } else if (imageName.equals("ic_allahs_mercy_rahmath")) {
                    imageView.setImageResource(R.drawable.ic_allahs_mercy_rahmath);
                } else if (imageName.equals("ic_sick_people")) {
                    imageView.setImageResource(R.drawable.ic_sick_people);
                } else if (imageName.equals("ic_thanking_praising_allah")) {
                    imageView.setImageResource(R.drawable.ic_thanking_praising_allah);
                } else if (imageName.equals("ic_against_shirk_satan_evil")) {
                    imageView.setImageResource(R.drawable.ic_against_shirk_satan_evil);
                } else if (imageName.equals("ic_rain")) {
                    imageView.setImageResource(R.drawable.ic_rain);
                } else if (imageName.equals("ic_travel")) {
                    imageView.setImageResource(R.drawable.ic_travel);
                } else if (imageName.equals("ic_toilet")) {
                    imageView.setImageResource(R.drawable.ic_let);
                } else if (imageName.equals("ic_sleeping")) {
                    imageView.setImageResource(R.drawable.ic_sleeping);
                } else if (imageName.equals("ic_eating")) {
                    imageView.setImageResource(R.drawable.ic_eating);
                } else if (imageName.equals("ic_garment")) {
                    imageView.setImageResource(R.drawable.ic_garment);
                } else if (imageName.equals("ic_home")) {
                    imageView.setImageResource(R.drawable.ic_home);
                } else if (imageName.equals("ic_sorrow")) {
                    imageView.setImageResource(R.drawable.ic_sorrow);
                } else if (imageName.equals("ic_loss")) {
                    imageView.setImageResource(R.drawable.ic_loss);
                } else if (imageName.equals("ic_morning_evening")) {
                    imageView.setImageResource(R.drawable.ic_morning_evening);
                } else if (imageName.equals("ic_finance_wealth")) {
                    imageView.setImageResource(R.drawable.ic_finance_wealth);
                } else if (imageName.equals("ic_knowledge")) {
                    imageView.setImageResource(R.drawable.ic_knowledge);
                } else if (imageName.equals("ic_decision")) {
                    imageView.setImageResource(R.drawable.ic_decision);
                } else if (imageName.equals("ic_ramadan")) {
                    imageView.setImageResource(R.drawable.ic_ramadan);
                } else if (imageName.equals("ic_hajj_umrah")) {
                    imageView.setImageResource(R.drawable.ic_hajj_umrah);
                } else if (imageName.equals("ic_deceased")) {
                    imageView.setImageResource(R.drawable.ic_deceased);
                } else if (imageName.equals("ic_guidance")) {
                    imageView.setImageResource(R.drawable.ic_guidance);
                } else if (imageName.equals("ic_judgement")) {
                    imageView.setImageResource(R.drawable.ic_judgement);
                } else if (imageName.equals("ic_protection")) {
                    imageView.setImageResource(R.drawable.ic_protection);
                } else if (imageName.equals("ic_rizq")) {
                    imageView.setImageResource(R.drawable.ic_rizq);
                } else if (imageName.equals("ic_forgiveness")) {
                    imageView.setImageResource(R.drawable.ic_forgiveness);
                } else if (imageName.equals("ic_abuse")) {
                    imageView.setImageResource(R.drawable.ic_abuse);
                } else {
                    imageView.setImageResource(R.drawable.ic_all_time);
                }
            } catch (Exception e) {
                e.printStackTrace();
                imageView.setImageResource(R.drawable.ic_all_time);
            }
        }

        @Override
        public int getItemCount() {
            return duaCategoryList.size();
        }

        public class DuaCategoryViewHolder extends RecyclerView.ViewHolder {
            com.google.android.material.card.MaterialCardView cardDuaCategory;
            ImageView ivCategory;
            TextView tvCategory;

            public DuaCategoryViewHolder(View itemView) {
                super(itemView);
                cardDuaCategory = itemView.findViewById(R.id.cardDuaCategory);
                ivCategory = itemView.findViewById(R.id.ivCategory);
                tvCategory = itemView.findViewById(R.id.tvCategory);
            }
        }
    }

    // OtherActionItem class to hold action data
    public static class OtherActionItem {
        private String actionName;
        private int iconResource;
        private String actionType;

        public OtherActionItem(String actionName, int iconResource, String actionType) {
            this.actionName = actionName;
            this.iconResource = iconResource;
            this.actionType = actionType;
        }

        public String getActionName() { return actionName; }
        public int getIconResource() { return iconResource; }
        public String getActionType() { return actionType; }
    }

    // OthersAdapter class
    public class OthersAdapter extends RecyclerView.Adapter<OthersAdapter.OthersViewHolder> {
        private Context context;
        private ArrayList<OtherActionItem> actionList;

        public OthersAdapter(Context context, ArrayList<OtherActionItem> actionList) {
            this.context = context;
            this.actionList = actionList;
        }

        @Override
        public OthersViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_other_action, parent, false);
            return new OthersViewHolder(view);
        }

        @Override
        public void onBindViewHolder(OthersViewHolder holder, int position) {
            OtherActionItem item = actionList.get(position);
            holder.tvActionName.setText(item.getActionName());
            holder.ivActionIcon.setImageResource(item.getIconResource());
            
            // Set click listener
            holder.cardOtherAction.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    handleActionClick(item.getActionType());
                }
            });
        }

        @Override
        public int getItemCount() {
            return actionList.size();
        }

        public class OthersViewHolder extends RecyclerView.ViewHolder {
            com.google.android.material.card.MaterialCardView cardOtherAction;
            ImageView ivActionIcon;
            TextView tvActionName;

            public OthersViewHolder(View itemView) {
                super(itemView);
                cardOtherAction = itemView.findViewById(R.id.cardOtherAction);
                ivActionIcon = itemView.findViewById(R.id.ivActionIcon);
                tvActionName = itemView.findViewById(R.id.tvActionName);
            }
        }
    }

    private void loadOthersActions() {
        try {
            this.otherActionList.clear();
            
            // Add all the actions that were previously in vertical layout
            this.otherActionList.add(new OtherActionItem("Quran", R.drawable.ic_quran, "quran"));
            this.otherActionList.add(new OtherActionItem("Tasbih", R.drawable.ic_count_tasbih, "tasbih"));
            this.otherActionList.add(new OtherActionItem("99 Names", R.drawable.ic_99_name_of_allah, "allah_names"));
            this.otherActionList.add(new OtherActionItem("Hajj", R.drawable.ic_hajj_umrah, "hajj"));
            this.otherActionList.add(new OtherActionItem("Zakat", R.drawable.ic_finance_wealth, "zakat"));
            this.otherActionList.add(new OtherActionItem("Qibla", R.drawable.ic_mosque, "qibla"));
            this.otherActionList.add(new OtherActionItem("Calendar", R.drawable.ic_mosque, "hijri_calendar"));
            this.otherActionList.add(new OtherActionItem("Verses", R.drawable.ic_mosque, "daily_verses"));
            this.otherActionList.add(new OtherActionItem("Hadith", R.drawable.ic_mosque, "hadith"));
            
            this.othersAdapter.notifyDataSetChanged();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }








    private void downloadAllAyatOfSurah(int surahNumber) {
        Toast.makeText(this, "Downloading Surah " + surahNumber, Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                // ✅ FIXED: No extra spaces in URL
                URL surahInfoUrl = new URL("https://api.alquran.cloud/v1/surah/" + surahNumber);
                HttpURLConnection conn = (HttpURLConnection) surahInfoUrl.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int totalAyat = 0;
                if (conn.getResponseCode() == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) sb.append(line);
                    reader.close();
                    conn.disconnect();

                    JSONObject json = new JSONObject(sb.toString());
                    totalAyat = json.getJSONObject("data").getInt("numberOfAyahs");
                } else {
                    throw new Exception("Surah info API returned: " + conn.getResponseCode());
                }

                File surahFolder = new File(getFilesDir(), "surah_" + surahNumber);
                surahFolder.mkdirs();

                // ✅ Show path on UI thread
                runOnUiThread(() -> {
                    String folderPath = surahFolder.getAbsolutePath();
                    Toast.makeText(this, "Saved to:\n" + folderPath, Toast.LENGTH_LONG).show();
                });

                // Download each ayah
                for (int ayah = 1; ayah <= totalAyat; ayah++) {
                    try {
                        // ✅ FIXED: No extra spaces
                        String apiUrl = "https://api.alquran.cloud/v1/ayah/" + surahNumber + ":" + ayah + "/ar.alafasy";
                        URL url = new URL(apiUrl);
                        HttpURLConnection audioConn = (HttpURLConnection) url.openConnection();
                        audioConn.setRequestMethod("GET");
                        audioConn.setConnectTimeout(6000);
                        audioConn.setReadTimeout(6000);

                        if (audioConn.getResponseCode() == 200) {
                            BufferedReader r = new BufferedReader(new InputStreamReader(audioConn.getInputStream(), StandardCharsets.UTF_8));
                            StringBuilder res = new StringBuilder();
                            String l;
                            while ((l = r.readLine()) != null) res.append(l);
                            r.close();
                            audioConn.disconnect();

                            String audioUrl = new JSONObject(res.toString())
                                    .getJSONObject("data")
                                    .optString("audio", null);

                            if (audioUrl != null && !audioUrl.isEmpty()) {
                                File outputFile = new File(surahFolder, ayah + ".mp3");
                                try (InputStream is = new URL(audioUrl).openStream();
                                     FileOutputStream fos = new FileOutputStream(outputFile)) {
                                    byte[] buffer = new byte[4096];
                                    int count;
                                    while ((count = is.read(buffer)) != -1) {
                                        fos.write(buffer, 0, count);
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                runOnUiThread(() ->
                        Toast.makeText(this, "Downloaded all " + " ayat of Surah " + surahNumber, Toast.LENGTH_SHORT).show()
                );

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }






    private void listDownloadedAyat(int surahNumber) {
        File surahFolder = new File(getFilesDir(), "surah_" + surahNumber);

        if (!surahFolder.exists()) {
            Toast.makeText(this, "No files found for Surah " + surahNumber, Toast.LENGTH_SHORT).show();
            return;
        }

        File[] files = surahFolder.listFiles();
        if (files == null || files.length == 0) {
            Toast.makeText(this, "Surah " + surahNumber + " folder is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        // Sort by ayah number (1.mp3, 2.mp3, etc.)
        Arrays.sort(files, (f1, f2) -> {
            String name1 = f1.getName().replace(".mp3", "");
            String name2 = f2.getName().replace(".mp3", "");
            try {
                return Integer.compare(Integer.parseInt(name1), Integer.parseInt(name2));
            } catch (NumberFormatException e) {
                return name1.compareTo(name2);
            }
        });

        StringBuilder list = new StringBuilder("Downloaded ayat for Surah " + surahNumber + ":\n");
        for (File file : files) {
            if (file.getName().endsWith(".mp3")) {
                list.append(file.getName()).append("\n");
            }
        }

        Toast.makeText(this, list.toString(), Toast.LENGTH_LONG).show();
    }




    private void showAyatPlayerPopup(int surahNumber) {

        Toast.makeText(this, "showAyatPlayerPopup ", Toast.LENGTH_SHORT).show();


        File surahFolder = new File(getFilesDir(), "surah_" + surahNumber);

        if (!surahFolder.exists() || !surahFolder.isDirectory()) {
            Toast.makeText(this, "No downloaded ayat for Surah " + surahNumber, Toast.LENGTH_SHORT).show();
            return;
        }

        // Get all .mp3 files and sort by ayah number
        File[] files = surahFolder.listFiles((dir, name) -> name.endsWith(".mp3"));
        if (files == null || files.length == 0) {
            Toast.makeText(this, "No audio files found in Surah " + surahNumber, Toast.LENGTH_SHORT).show();
            return;
        }

        Arrays.sort(files, (f1, f2) -> {
            String n1 = f1.getName().replace(".mp3", "");
            String n2 = f2.getName().replace(".mp3", "");
            try {
                return Integer.compare(Integer.parseInt(n1), Integer.parseInt(n2));
            } catch (Exception e) {
                return n1.compareTo(n2);
            }
        });

        List<File> ayatFiles = new ArrayList<>(Arrays.asList(files));

        // Build UI
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Surah " + surahNumber + " - Downloaded Ayat");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 32);

        TextView listText = new TextView(this);
        StringBuilder sb = new StringBuilder();
        for (File f : ayatFiles) {
            sb.append(f.getName()).append("\n");
        }
        listText.setText(sb.toString());
        layout.addView(listText);

        builder.setView(layout);

        // Play All Button
        builder.setPositiveButton("Play All", (dialog, which) -> {
            playAyatSequence(ayatFiles, 0, (AlertDialog) dialog); // Start from first ayah
        });

        builder.setNegativeButton("Close", null);
        builder.show();
    }


    private void playAyatSequence(List<File> files, int index, AlertDialog dialog) {
        if (index >= files.size()) {
            Toast.makeText(this, "Playback finished", Toast.LENGTH_SHORT).show();
            return;
        }

        File currentFile = files.get(index);
        MediaPlayer mp = new MediaPlayer();

        try {
            mp.setDataSource(currentFile.getAbsolutePath());
            mp.prepare();
            mp.start();

            // When this ayah finishes, play next
            mp.setOnCompletionListener(mp1 -> {
                mp1.release();
                playAyatSequence(files, index + 1, dialog); // Recursive call
            });

            // Optional: Show which ayah is playing
            runOnUiThread(() ->
                    Toast.makeText(this, "Playing: " + currentFile.getName(), Toast.LENGTH_SHORT).show()
            );

        } catch (Exception e) {
            e.printStackTrace();
            mp.release();
            // Skip to next on error
            playAyatSequence(files, index + 1, dialog);
        }
    }









    private void handleActionClick(String actionType) {
        Intent intent;
        switch (actionType) {
            case "quran":
                intent = new Intent(this, QuranCategoryActivity.class);
                break;
            case "tasbih":
                intent = new Intent(this, TasbihCounterActivity.class);
                break;
            case "allah_names":
                intent = new Intent(this, AllahNameActivity.class);
                break;
            case "hajj":
                intent = new Intent(this, HajjJourneyActivity.class);
                break;
            case "zakat":
                intent = new Intent(this, ZakatActivity.class);
                break;
            case "qibla":
                intent = new Intent(this, CompassActivity.class);
                break;
            case "hijri_calendar":
                intent = new Intent(this, HijriCalenderActivity.class);
                break;
            case "daily_verses":
                intent = new Intent(this, verses.class);
                break;
            case "hadith":
                intent = new Intent(this, HadithSearchActivity.class);
                break;
            default:
                return;
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }
}
