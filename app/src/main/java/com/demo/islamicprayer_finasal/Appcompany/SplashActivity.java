package com.demo.islamicprayer_finasal.Appcompany;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Process;
import android.widget.ImageView;

import com.demo.islamicprayer_finasal.MainActivity1;
import com.demo.islamicprayer_finasal.R;

public class SplashActivity extends Activity {

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP, Intent.FLAG_ACTIVITY_CLEAR_TOP);
        setContentView(R.layout.splashactivity);

        ContinueWithoutAdsProcess();
    }

    private void ContinueWithoutAdsProcess() {
        final ImageView splashLogo = findViewById(R.id.splashLogo);

        // After 3 seconds, replace logo with splash2
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (splashLogo != null) {
                    splashLogo.setImageResource(R.drawable.splash2); // ✅ Logo replaced!
                }
            }
        }, 2000L); // 3 seconds

        // After 4 seconds, navigate to MainActivity
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(getApplicationContext(), MainActivity1.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        }, 4000L); // 4 seconds
    }

    public boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = cm.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnectedOrConnecting();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        ExitApp();
    }

    public void ExitApp() {
        moveTaskToBack(true);
        finish();
        Process.killProcess(Process.myPid());
        System.exit(0);
    }
}