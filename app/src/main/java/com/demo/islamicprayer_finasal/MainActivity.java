//package com.demo.islamicprayer;
//
//import static android.os.Build.VERSION_CODES.R;
//
//import android.Manifest;
//import android.annotation.SuppressLint;
//import android.app.ActivityManager;
//import android.app.Dialog;
//import android.content.Context;
//import android.content.Intent;
//import android.graphics.Color;
//import android.graphics.drawable.ColorDrawable;
//import android.net.ConnectivityManager;
//import android.net.NetworkInfo;
//import android.net.Uri;
//import android.os.Build;
//import android.os.Bundle;
//import android.os.Handler;
//import android.provider.Settings;
//import android.util.Log;
//import android.view.Menu;
//import android.view.MenuItem;
//import android.view.View;
//import android.view.Window;
//import android.widget.LinearLayout;
//import android.widget.RelativeLayout;
//import android.widget.TextView;
//import android.widget.ProgressBar;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.appcompat.widget.Toolbar;
//import androidx.core.app.ActivityCompat;
//import androidx.core.content.ContextCompat;
//
//import com.demo.islamicprayer.Appcompany.Privacy_Policy_activity;
//import com.demo.islamicprayer.DbHelper.AthkarDatabase;
//import com.demo.islamicprayer.HijriCalender.HijriCalenderActivity;
//import com.demo.islamicprayer.PrayerTimeCal.PrayerTime;
//import com.demo.islamicprayer.PreferenceUtil.PrayerSharedPreference;
//import com.demo.islamicprayer.Service.PrayerTimeService;
//
//import java.io.PrintStream;
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.Calendar;
//import java.util.Date;
//import java.util.TimeZone;
//
//public class MainActivity extends AppCompatActivity {
//    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
//    public static final int REQUEST_CODE = 1010101;
//
//    LinearLayout AlQuran;
//    LinearLayout btnAllPrayer;
//    //    LinearLayout btnAthkar;
//    LinearLayout btnDua;
//    LinearLayout btnDua99AllahName;
//    LinearLayout btnHajj;
//
//
//    LinearLayout btnZakat;
//    LinearLayout btnHijriCalender;
//    LinearLayout dailyverses;
//    RelativeLayout btnNotificationSetting;
//    LinearLayout btnQiblaCompass;
//    LinearLayout btnTabish;
//    //    RelativeLayout btnZakat;
//    Integer[] dataTime = {0, 1, 2, 3, 5, 6};
//    boolean isChangeConfigClick = true;
//    RelativeLayout llLoadingData;
//    LinearLayout llPrayerTime;
//    PrayerSharedPreference prayerSharedPreference;
//
//    TextView tvAfterPrayer;
//    TextView tvNextPrayer;
//    TextView tvTimerRemaining;
//    ProgressBar circularProgress;
//    Handler timerHandler = new Handler();
//    TextView tvPrayerName; // not used now, kept for compatibility
//    Runnable timerRunnable;
//    long nextPrayerEpochMs = 0L;
//    long prevPrayerEpochMs = 0L;
//
//    public String getPrayerName(int i) {
//        return i != 0 ? i != 1 ? i != 2 ? i != 3 ? i != 5 ? i != 6 ? "Unknown" : "Isha" : "Maghrib" : "Asr" : "Duhur" : "Sunrise" : "Fajr";
//    }
//
//    @SuppressLint("MissingInflatedId")
//    @Override
//    protected void onCreate(Bundle bundle) {
//        getWindow().setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP, Intent.FLAG_ACTIVITY_CLEAR_TOP);
//        super.onCreate(bundle);
//        Window window = getWindow();
//        window.addFlags(Integer.MIN_VALUE);
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            window.setStatusBarColor(Color.parseColor("#E5DDD0"));
//        }
//        setContentView(R.layout.activity_main);
//
////        AdAdmob adAdmob = new AdAdmob(this);
////        adAdmob.BannerAd((RelativeLayout) findViewById(R.id.banner), this);
////        adAdmob.FullscreenAd_Counter(this);
//
//        try {
//            if (Build.VERSION.SDK_INT > 32) {
//                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 12344);
//            }
//        } catch (Exception e) {
//        }
//
//        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
//        getSupportActionBar().setDisplayShowTitleEnabled(false);
//
//        this.prayerSharedPreference = new PrayerSharedPreference(this);
//        this.btnQiblaCompass = (LinearLayout) findViewById(R.id.btnQiblaCompass);
//        this.btnDua = (LinearLayout) findViewById(R.id.btnDua);
//        this.btnDua99AllahName = (LinearLayout) findViewById(R.id.btnDua99AllahName);
//        this.btnTabish = (LinearLayout) findViewById(R.id.btnTabish);
//        this.AlQuran = (LinearLayout) findViewById(R.id.AlQuran);
//        this.btnHijriCalender = (LinearLayout) findViewById(R.id.btnHijriCalender);
//        this.dailyverses = (LinearLayout) findViewById(R.id.btnHijriCalener1);
//        this.btnAllPrayer = (LinearLayout) findViewById(R.id.btnAllPrayer);
////        this.btnAthkar = (LinearLayout) findViewById(R.id.btnAthkar);
//        this.btnZakat = (LinearLayout) findViewById(R.id.btnZakat);
//        this.btnHajj = (LinearLayout) findViewById(R.id.btnHajj);
//        this.btnNotificationSetting = (RelativeLayout) findViewById(R.id.btnNotificationSetting);
//        this.llLoadingData = (RelativeLayout) findViewById(R.id.llLoadingData);
//        this.llPrayerTime = (LinearLayout) findViewById(R.id.llPrayerTime);
//        this.tvNextPrayer = (TextView) findViewById(R.id.tvNextPrayer);
//        this.tvAfterPrayer = (TextView) findViewById(R.id.tvAfterPrayer);
//        this.tvTimerRemaining = (TextView) findViewById(R.id.tvTimerRemaining);
//        this.circularProgress = (ProgressBar) findViewById(R.id.circularProgress);
//        // Ensure progress max set to 100 (we treat as percent)
//        if (this.circularProgress != null) this.circularProgress.setMax(100);
//
//        new AthkarDatabase(this).createDb();
//        this.btnQiblaCompass.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(MainActivity.this.getApplicationContext(), CompassActivity.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                MainActivity.this.startActivity(intent);
//            }
//        });
//        this.btnDua.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(MainActivity.this.getApplicationContext(), DuaCategoryActivity.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                MainActivity.this.startActivity(intent);
//            }
//        });
//        this.btnDua99AllahName.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(MainActivity.this.getApplicationContext(), AllahNameActivity.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                MainActivity.this.startActivity(intent);
//            }
//        });
//        this.AlQuran.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(MainActivity.this.getApplicationContext(), QuranCategoryActivity.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                MainActivity.this.startActivity(intent);
//            }
//        });
//        this.btnHijriCalender.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(MainActivity.this.getApplicationContext(), HijriCalenderActivity.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                MainActivity.this.startActivity(intent);
//            }
//        });
//
//
//        this.dailyverses.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(MainActivity.this.getApplicationContext(), verses.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                MainActivity.this.startActivity(intent);
//            }
//        });
//        this.btnTabish.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(MainActivity.this.getApplicationContext(), TasbihCounterActivity.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                MainActivity.this.startActivity(intent);
//            }
//        });
//        this.btnAllPrayer.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (!MainActivity.this.tvNextPrayer.getText().toString().equals("--:-- --")) {
//                    Intent intent = new Intent(MainActivity.this.getApplicationContext(), AllPrayerActivity.class);
//                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    MainActivity.this.startActivity(intent);
//                    return;
//                }
//                Toast.makeText(MainActivity.this, "Not yet prayer time", Toast.LENGTH_SHORT).show();
//            }
//        });
////        this.btnAthkar.setOnClickListener(new View.OnClickListener() {
////            @Override
////            public void onClick(View view) {
////                Intent intent = new Intent(MainActivity.this.getApplicationContext(), AthkarActivity.class);
////                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
////                MainActivity.this.startActivity(intent);
////            }
////        });
//        this.btnZakat.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(MainActivity.this.getApplicationContext(), ZakatActivity.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                MainActivity.this.startActivity(intent);
//            }
//        });
//        this.btnHajj.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(MainActivity.this.getApplicationContext(), HajjJourneyActivity.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                MainActivity.this.startActivity(intent);
//            }
//        });
////
//        if (!isMyServiceRunning(PrayerTimeService.class, this)) {
//            Intent intent = new Intent(this, PrayerTimeService.class);
//            if (Build.VERSION.SDK_INT >= 26) {
//                startForegroundService(intent);
//            } else {
//                startService(intent);
//            }
//        }
//        if (Build.VERSION.SDK_INT >= 23) {
//            if (!Settings.canDrawOverlays(this)) {
//                showDialogPermission();
//            } else if (ContextCompat.checkSelfPermission(getApplicationContext(), "android.permission.ACCESS_FINE_LOCATION") != 0) {
//                ActivityCompat.requestPermissions(this, new String[]{"android.permission.ACCESS_FINE_LOCATION"}, 1);
//            } else if (isLocationEnabled(this)) {
//                if (this.prayerSharedPreference.getIsFirstTimeRunPref()) {
//                    this.prayerSharedPreference.setIsFirstTimeRunPref(false);
//                    this.isChangeConfigClick = true;
//                    startActivity(new Intent(getApplicationContext(), PrayerTimeConfigureActivity.class));
//                }
//            } else {
//                showDialog();
//            }
//        }
//    }
//
//    public void showDialogPermission() {
//        final Dialog dialog = new Dialog(this);
//        dialog.requestWindowFeature(1);
//        dialog.setCancelable(false);
//        dialog.setContentView(R.layout.show_dialog);
//        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
//        ((RelativeLayout) dialog.findViewById(R.id.btnOk)).setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                dialog.dismiss();
//                if (Build.VERSION.SDK_INT >= 23) {
//                    MainActivity.this.startActivityForResult(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + MainActivity.this.getApplicationContext().getPackageName())), MainActivity.REQUEST_CODE);
//                }
//            }
//        });
//        dialog.show();
//    }
//
//    @Override
//    protected void onActivityResult(int i, int i2, Intent intent) {
//        super.onActivityResult(i, i2, intent);
//        Log.e("App", "OnActivity Result.");
//        if (i == 1001) {
//            if (isLocationEnabled(this)) {
//                if (this.prayerSharedPreference.getIsFirstTimeRunPref()) {
//                    this.prayerSharedPreference.setIsFirstTimeRunPref(false);
//                    this.isChangeConfigClick = true;
//                    startActivity(new Intent(getApplicationContext(), PrayerTimeConfigureActivity.class));
//                }
//            } else {
//                showDialog();
//            }
//        }
//        if (i != 1010101 || Build.VERSION.SDK_INT < 23) {
//            return;
//        }
//        if (!Settings.canDrawOverlays(this)) {
//            showDialogPermission();
//        } else if (ContextCompat.checkSelfPermission(getApplicationContext(), "android.permission.ACCESS_FINE_LOCATION") != 0) {
//            ActivityCompat.requestPermissions(this, new String[]{"android.permission.ACCESS_FINE_LOCATION"}, 1);
//        } else if (isLocationEnabled(this)) {
//            if (this.prayerSharedPreference.getIsFirstTimeRunPref()) {
//                this.prayerSharedPreference.setIsFirstTimeRunPref(false);
//                this.isChangeConfigClick = true;
//                startActivity(new Intent(getApplicationContext(), PrayerTimeConfigureActivity.class));
//            }
//        } else {
//            showDialog();
//        }
//    }
//
//    public boolean isMyServiceRunning(Class<?> cls, Context context) {
//        for (ActivityManager.RunningServiceInfo runningServiceInfo : ((ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE)).getRunningServices(Integer.MAX_VALUE)) {
//            if (cls.getName().equals(runningServiceInfo.service.getClassName())) {
//                return true;
//            }
//        }
//        return false;
//    }
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        if (this.prayerSharedPreference.getIsFirstTimeRunPref() || !this.prayerSharedPreference.isPrayerLoadData()) {
//            return;
//        }
//        this.tvNextPrayer.setText("--:-- --");
//        this.tvAfterPrayer.setText("--:-- --");
//        this.llLoadingData.setVisibility(View.VISIBLE);
//        this.llPrayerTime.setVisibility(View.GONE);
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                MainActivity.this.isChangeConfigClick = false;
//                MainActivity.this.getPrayerData();
//            }
//        }, 1000L);
//    }
//
//    public void getPrayerData() {
//        this.llLoadingData.setVisibility(View.GONE);
//        this.llPrayerTime.setVisibility(View.VISIBLE);
//        double parseDouble = Double.parseDouble(this.prayerSharedPreference.getLatitude());
//        double parseDouble2 = Double.parseDouble(this.prayerSharedPreference.getLongitude());
//        double timeZone = getTimeZone();
//        PrayerTime prayerTime = new PrayerTime();
//        prayerTime.setTimeFormat(this.prayerSharedPreference.getPrayerTimePref());
//        prayerTime.setCalcMethod(this.prayerSharedPreference.getCalMethodPref());
//        prayerTime.setAsrJuristic(this.prayerSharedPreference.getAsarMethodPref());
//        prayerTime.setAdjustHighLats(0);
//        prayerTime.setOffsets(new int[]{0, 0, 0, 0, 0, 0, 0});
//        ArrayList<String> prayerTimes = prayerTime.getPrayerTimes(Calendar.getInstance(), parseDouble, parseDouble2, timeZone);
//        System.out.println(prayerTimes.get(0));
//        System.out.println(prayerTimes.get(1));
//        System.out.println(prayerTimes.get(2));
//        System.out.println(prayerTimes.get(3));
//        System.out.println(prayerTimes.get(5));
//        System.out.println(prayerTimes.get(6));
//        selectUpcomingTime(prayerTimes);
//    }
//
//    public double getTimeZone() {
//        return TimeZone.getDefault().getOffset(new Date().getTime()) / 3600000.0d;
//    }
//
//    public void selectUpcomingTime(ArrayList<String> arrayList) {
//        int i = 0;
//        while (true) {
//            Integer[] numArr = this.dataTime;
//            if (i >= numArr.length) {
//                return;
//            }
//            if (getUpcomingTime(arrayList.get(numArr[i].intValue()))) {
//                // set tvNextPrayer as: "Asr 15:45" (same format you already used)
//                TextView textView = this.tvNextPrayer;
//                textView.setText(getPrayerName(this.dataTime[i].intValue()) + " " + arrayList.get(this.dataTime[i].intValue()));
//
//                // Initialize center text to countdown-only format
//                if (tvTimerRemaining != null) {
//                    tvTimerRemaining.setText("--:--:--");
//                }
//
//                Integer[] numArr2 = this.dataTime;
//                if (numArr2.length - 1 != i) {
//                    if (numArr2[i].intValue() == 3) {
//                        TextView textView2 = this.tvAfterPrayer;
//                        textView2.setText(getPrayerName(this.dataTime[i].intValue() + 2) + " " + arrayList.get(this.dataTime[i].intValue() + 2));
//                        // setup timer bounds: previous = current index (Asr), next = +2 (Maghrib)
//                        setupTimerBounds(arrayList, this.dataTime[i].intValue(), this.dataTime[i].intValue() + 2);
//                        return;
//                    }
//                    TextView textView3 = this.tvAfterPrayer;
//                    textView3.setText(getPrayerName(this.dataTime[i].intValue() + 1) + " " + arrayList.get(this.dataTime[i].intValue() + 1));
//                    setupTimerBounds(arrayList, this.dataTime[i].intValue(), this.dataTime[i].intValue() + 1);
//                    return;
//                }
//                this.tvAfterPrayer.setText("Fajr: " + arrayList.get(0));
//                setupTimerBounds(arrayList, this.dataTime[i].intValue(), -1);
//                return;
//            }
//            i++;
//        }
//    }
//
//    private void setupTimerBounds(ArrayList<String> times, int currentIdx, int nextIdx) {
//        try {
//            // Determine date for current and next times
//            long now = System.currentTimeMillis();
//            Calendar today = Calendar.getInstance();
//            today.setTimeInMillis(now);
//            // Previous prayer time: if currentIdx > 0 use currentIdx - 1 within dataTime list context
//            // But we want the current displayed upcoming prayer's previous time.
//            // Here we receive currentIdx= index of upcoming, so previous is one immediate earlier logical prayer among dataTime.
//            int prevLogicalIdx;
//            for (int k = 0; k < dataTime.length; k++) {
//                if (dataTime[k] == currentIdx) {
//                    prevLogicalIdx = (k == 0) ? dataTime[dataTime.length - 1] : dataTime[k - 1];
//                    // compute prev time possibly yesterday if prev is after upcoming in time-of-day order
//                    long prevMs = getMillisForPrayer(today, times.get(prevLogicalIdx));
//                    long nextMs = getMillisForPrayer(today, times.get(currentIdx));
//                    if (prevMs > nextMs) {
//                        // prev is yesterday
//                        Calendar y = (Calendar) today.clone();
//                        y.add(Calendar.DAY_OF_YEAR, -1);
//                        prevMs = getMillisForPrayer(y, times.get(prevLogicalIdx));
//                    }
//
//                    // Countdown target is the upcoming prayer itself (currentIdx)
//                    long futureMs = getMillisForPrayer(today, times.get(currentIdx));
//                    if (futureMs <= now) {
//                        // If already passed for today (edge cases), use tomorrow's same prayer time
//                        Calendar tmr2 = (Calendar) today.clone();
//                        tmr2.add(Calendar.DAY_OF_YEAR, 1);
//                        futureMs = getMillisForPrayer(tmr2, times.get(currentIdx));
//                    }
//                    this.prevPrayerEpochMs = prevMs;
//                    this.nextPrayerEpochMs = futureMs;
//                    startOrUpdateTimer();
//                    return;
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    private long getMillisForPrayer(Calendar baseDay, String timeStr) {
//        try {
//            String pattern = (this.prayerSharedPreference.getPrayerTimePref() == 1) ? "hh:mm a" : "HH:mm";
//            SimpleDateFormat fmt = new SimpleDateFormat(pattern);
//            Date parsed = fmt.parse(timeStr);
//            Calendar c = (Calendar) baseDay.clone();
//            Calendar t = Calendar.getInstance();
//            t.setTime(parsed);
//            c.set(Calendar.HOUR_OF_DAY, t.get(Calendar.HOUR_OF_DAY));
//            c.set(Calendar.MINUTE, t.get(Calendar.MINUTE));
//            c.set(Calendar.SECOND, 0);
//            c.set(Calendar.MILLISECOND, 0);
//            return c.getTimeInMillis();
//        } catch (Exception e) {
//            e.printStackTrace();
//            return baseDay.getTimeInMillis();
//        }
//    }
//
//    private void startOrUpdateTimer() {
//        // stop previous runnable
//        if (timerRunnable != null) {
//            timerHandler.removeCallbacks(timerRunnable);
//        }
//        timerRunnable = new Runnable() {
//            @Override
//            public void run() {
//                long now = System.currentTimeMillis();
//                long total = nextPrayerEpochMs - prevPrayerEpochMs;
//                long remaining = Math.max(0, nextPrayerEpochMs - now);
//                if (total <= 0) total = 1;
//
//                if (tvTimerRemaining != null) {
//                    String countdown = formatHms(remaining); // HH:mm:ss
//                    // Show countdown only inside the circle
//                    tvTimerRemaining.setText(countdown);
//                }
//
//                if (circularProgress != null) {
//                    // progress percent from 0..100
//                    int progress = (int) ((total - remaining) * 100 / total);
//                    if (progress < 0) progress = 0;
//                    if (progress > 100) progress = 100;
//                    circularProgress.setProgress(progress);
//                }
//
//                if (remaining <= 0) {
//                    // reached next prayer → reload times
//                    getPrayerData();
//                } else {
//                    timerHandler.postDelayed(this, 1000L);
//                }
//            }
//        };
//        // start immediately
//        timerHandler.post(timerRunnable);
//    }
//
//    private String formatHms(long millis) {
//        long seconds = millis / 1000;
//        long h = seconds / 3600;
//        long m = (seconds % 3600) / 60;
//        long s = seconds % 60;
//        return String.format("%02d:%02d:%02d", h, m, s);
//    }
//
//    public boolean getUpcomingTime(String str) {
//        if (this.prayerSharedPreference.getPrayerTimePref() == 1) {
//            try {
//                str = new SimpleDateFormat("HH:mm").format(new SimpleDateFormat("hh:mm a").parse(str));
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//        try {
//            Date date = new Date();
//            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
//            simpleDateFormat.format(date);
//            System.out.println(simpleDateFormat.format(date));
//            if (simpleDateFormat.parse(simpleDateFormat.format(date)).after(simpleDateFormat.parse(str))) {
//                PrintStream printStream = System.out;
//                printStream.println("Current time is greater than " + str);
//                return false;
//            }
//            PrintStream printStream2 = System.out;
//            printStream2.println("Current time is less than " + str);
//            return true;
//        } catch (Exception e2) {
//            e2.printStackTrace();
//            return false;
//        }
//    }
//
//    public void showDialog() {
//        final Dialog dialog = new Dialog(this);
//        dialog.requestWindowFeature(1);
//        dialog.setCancelable(false);
//        dialog.setContentView(R.layout.location_dialog);
//        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
//        ((RelativeLayout) dialog.findViewById(R.id.btnOk)).setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                MainActivity.this.startActivityForResult(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"), 1001);
//                dialog.dismiss();
//            }
//        });
//        dialog.show();
//    }
//
//    @Override
//    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
//        super.onRequestPermissionsResult(i, strArr, iArr);
//        if (i != 1 || iArr.length <= 0) {
//            return;
//        }
//        if (iArr[0] == 0) {
//            if (isLocationEnabled(this)) {
//                if (this.prayerSharedPreference.getIsFirstTimeRunPref()) {
//                    this.prayerSharedPreference.setIsFirstTimeRunPref(false);
//                    this.isChangeConfigClick = true;
//                    startActivity(new Intent(getApplicationContext(), PrayerTimeConfigureActivity.class));
//                    return;
//                }
//                return;
//            }
//            showDialog();
//            return;
//        }
//        Toast.makeText(this, "Permission is denied!", Toast.LENGTH_SHORT).show();
//    }
//
//    public static boolean isLocationEnabled(Context context) {
//        try {
//            return Settings.Secure.getInt(context.getContentResolver(), "location_mode") != 0;
//        } catch (Settings.SettingNotFoundException e) {
//            e.printStackTrace();
//            return false;
//        }
//    }
//
//    @Override
//    public void onBackPressed() {
//        super.onBackPressed();
//        finish();
//    }
////
////    @Override
////    public boolean onCreateOptionsMenu(Menu menu) {
////        getMenuInflater().inflate(R.menu.menu_main, menu);
////        return true;
////    }
//
////    @Override
////    public boolean onOptionsItemSelected(MenuItem menuItem) {
////        switch (menuItem.getItemId()) {
////            case 16908332:
////                onBackPressed();
////                return true;
////            case R.id.privacy:
////                Intent intent3 = new Intent(getApplicationContext(), Privacy_Policy_activity.class);
////                intent3.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
////                startActivity(intent3);
////                return true;
////            case R.id.rate:
////                if (isOnline()) {
////                    Intent intent4 = new Intent("android.intent.action.VIEW", Uri.parse("http://play.google.com/store/apps/details?id=" + getPackageName()));
////                    intent4.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
////                    intent4.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
////                    startActivity(intent4);
////                } else {
////                    Toast makeText = Toast.makeText(getApplicationContext(), "No Internet Connection..", Toast.LENGTH_SHORT);
////                    makeText.setGravity(17, 0, 0);
////                    makeText.show();
////                }
////                return true;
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
////            default:
////                return super.onOptionsItemSelected(menuItem);
////        }
////    }
//
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        if (timerHandler != null && timerRunnable != null) {
//            timerHandler.removeCallbacks(timerRunnable);
//        }
//    }
//}
