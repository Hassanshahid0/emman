package com.demo.islamicprayer_finasal;

import android.Manifest;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.util.Arrays;
import java.util.List;

public class QariListActivity extends Activity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private MediaPlayer mediaPlayer;
    private DownloadManager downloadManager;
    private long currentDownloadId = -1;

    private List<String> qaris = Arrays.asList(
            "sudais",
            "alfasy",
            "alghamidi"
    );

    private final BroadcastReceiver downloadCompleteReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
            if (id == currentDownloadId) {
                DownloadManager.Query query = new DownloadManager.Query();
                query.setFilterById(id);
                Cursor cursor = downloadManager.query(query);
                if (cursor != null && cursor.moveToFirst()) {
                    int statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS);
                    if (statusIndex >= 0) {
                        int status = cursor.getInt(statusIndex);
                        if (status == DownloadManager.STATUS_SUCCESSFUL) {
                            int uriIndex = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI);
                            if (uriIndex >= 0) {
                                String uriStr = cursor.getString(uriIndex);
                                if (uriStr != null) {
                                    playAudio(Uri.parse(uriStr).getPath());
                                }
                            }
                        } else if (status == DownloadManager.STATUS_FAILED) {
                            int reasonIndex = cursor.getColumnIndex(DownloadManager.COLUMN_REASON);
                            String reason = "";
                            if (reasonIndex >= 0) {
                                reason = " (Reason: " + cursor.getInt(reasonIndex) + ")";
                            }
                            Toast.makeText(QariListActivity.this, "Download failed" + reason, Toast.LENGTH_SHORT).show();
                        }
                    }
                    cursor.close();
                }
                try {
                    unregisterReceiver(this);
                } catch (Exception ignored) {}
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qari_list);

        // Request storage permission for Android 9 and below
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
            }
        }

        downloadManager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);

        ListView listView = findViewById(R.id.listViewQaris);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, qaris);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            String qari = qaris.get(position);
            downloadAndPlay(qari, 1); // Download and play Surah 1
        });
    }

    private void downloadAndPlay(String qari, int surahNumber) {
        // ✅ FIXED: Removed extra spaces in URL
        String surah = String.format("%03d", surahNumber);
        String fileName = surah + ".mp3";
        String url = "https://github.com/octalops/MyDis/raw/main/" + qari + "/" + fileName;

        File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File file = new File(downloadDir, "MuslimGuidePro_" + qari + "_" + fileName);

        if (file.exists()) {
            playAudio(file.getAbsolutePath());
        } else {
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
            request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI | DownloadManager.Request.NETWORK_MOBILE);
            request.setTitle("Downloading " + qari + " - Surah " + surahNumber);
            request.setDescription("Saved to Downloads");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, file.getName());

            currentDownloadId = downloadManager.enqueue(request);

            // ✅ FIXED: Safe receiver registration for Android 14+
            IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(downloadCompleteReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    registerReceiver(downloadCompleteReceiver, filter,Context.RECEIVER_NOT_EXPORTED);
                }
            }

            Toast.makeText(this, "Download started...", Toast.LENGTH_SHORT).show();
        }
    }

    private void playAudio(String path) {
        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(path);
            mediaPlayer.prepare();
            mediaPlayer.start();
            Toast.makeText(this, "Playing audio...", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to play audio", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        try {
            unregisterReceiver(downloadCompleteReceiver);
        } catch (Exception ignored) {
            // Receiver may not be registered (e.g., no download started)
        }
    }
}