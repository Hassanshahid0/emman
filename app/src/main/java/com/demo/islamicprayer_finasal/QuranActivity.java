////package com.demo.islamicprayer_finasal;
////
////import android.media.MediaPlayer;
////import android.os.Bundle;
////import android.os.Handler;
////import android.os.Looper;
////import android.view.Menu;
////import android.view.MenuItem;
////import android.view.View;
////import android.widget.ImageView;
////import android.widget.ProgressBar;
////import android.widget.SeekBar;
////import android.widget.TextView;
////import android.widget.Toast;
////
////import androidx.appcompat.app.AppCompatActivity;
////import androidx.appcompat.widget.AppCompatTextView;
////import androidx.recyclerview.widget.DefaultItemAnimator;
////import androidx.recyclerview.widget.LinearLayoutManager;
////import androidx.recyclerview.widget.RecyclerView;
////
////import com.demo.islamicprayer_finasal.Adapter.QuranAdapter;
////import com.demo.islamicprayer_finasal.DatabaseHelper.DatabaseAccess;
////import com.demo.islamicprayer_finasal.Model.AlQuranDataModel;
////import com.demo.islamicprayer_finasal.OnItemClickListener.OnItemClickListener;
////
////import org.json.JSONObject;
////
////import java.io.BufferedReader;
////import java.io.File;
////import java.io.FileOutputStream;
////import java.io.IOException;
////import java.io.InputStream;
////import java.io.InputStreamReader;
////import java.net.HttpURLConnection;
////import java.net.URL;
////import java.nio.charset.StandardCharsets;
////import java.util.ArrayList;
////import java.util.Arrays;
////import java.util.List;
////
////import okhttp3.Call;
////import okhttp3.Callback;
////import okhttp3.OkHttpClient;
////import okhttp3.Request;
////import okhttp3.Response;
////
////public class QuranActivity extends AppCompatActivity implements OnItemClickListener {
////
////    private static final String QARI_PREFS = "qari_prefs";
////    private static final String KEY_SELECTED_QARI = "selected_qari";
////    private static final String DEFAULT_QARI = "sudais";
////
////    private DatabaseAccess databaseAccess;
////    private int id;
////    private QuranAdapter quranAdapter;
////    private RecyclerView rvQuranData;
////    private AppCompatTextView toolbar_text;
////    private List<AlQuranDataModel> alQuranDataModelList = new ArrayList<>();
////    private String quranName = "";
////    private MediaPlayer mediaPlayer;
////    private OkHttpClient httpClient;
////    private Handler mainHandler = new Handler(Looper.getMainLooper());
////
////    // Playback UI
////    private ImageView btnPlayPause, btnRew10, btnFwd10;
////    private ProgressBar playbackProgress;
////    private AppCompatTextView tvPlaybackStatus;
////    private SeekBar seekBar;
////    private TextView tvCurrentTime, tvTotalTime;
////
////    private Handler seekHandler = new Handler(Looper.getMainLooper());
////    private Runnable updateSeekBarRunnable;
////
////    @Override
////    public void OnClick(View view, int i) {
////        // Not used
////    }
////
////    @Override
////    protected void onCreate(Bundle savedInstanceState) {
////        super.onCreate(savedInstanceState);
////        setContentView(R.layout.activity_quran);
////
////
////
////
////        setSupportActionBar(findViewById(R.id.toolbar));
////        if (getSupportActionBar() != null) {
////            getSupportActionBar().setDisplayShowTitleEnabled(false);
////            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
////        }
////
////        httpClient = new OkHttpClient();
////
////        id = getIntent().getIntExtra("quranId", 1);
////
////        Toast.makeText(this, "Quran ID: " + id, Toast.LENGTH_SHORT).show();
////
////        quranName = getIntent().getStringExtra("quranName");
////
////        toolbar_text = findViewById(R.id.toolbar_text);
////        toolbar_text.setText(quranName);
////
////        rvQuranData = findViewById(R.id.rvQuranData);
////        databaseAccess = DatabaseAccess.getInstance(this);
////        databaseAccess.open();
////        alQuranDataModelList = databaseAccess.getAlQuranData(id);
////        databaseAccess.close();
////
////        rvQuranData.setLayoutManager(new LinearLayoutManager(this));
////        rvQuranData.setItemAnimator(new DefaultItemAnimator());
////        quranAdapter = new QuranAdapter(this, alQuranDataModelList, this, 0);
////        rvQuranData.setAdapter(quranAdapter);
////
////        // Initialize playback controls
//////        btnRew10 = findViewById(R.id.btnRew10);
////        btnPlayPause = findViewById(R.id.btnPlayPause);
//////        btnFwd10 = findViewById(R.id.btnFwd10);
////        playbackProgress = findViewById(R.id.playbackProgress);
////        tvPlaybackStatus = findViewById(R.id.tvPlaybackStatus);
////        seekBar = findViewById(R.id.seekBar);
////        tvCurrentTime = findViewById(R.id.tvCurrentTime);
////        tvTotalTime = findViewById(R.id.tvTotalTime);
////
////        btnPlayPause.setOnClickListener(v -> handlePlayPause());
////        if (btnRew10 != null) btnRew10.setOnClickListener(v -> seekAudio(-10000));
////        if (btnFwd10 != null) btnFwd10.setOnClickListener(v -> seekAudio(10000));
////
////        setupSeekBar();
////
////
////
////
////
////        downloadAllAyatOfSurah(id);
////
////        listDownloadedAyat(id);
////
////    }
////
////    private void setupSeekBar() {
////        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
////            @Override
////            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
////                if (fromUser && mediaPlayer != null) {
////                    mediaPlayer.seekTo(progress);
////                    tvCurrentTime.setText(formatTime(progress));
////                }
////            }
////
////            @Override
////            public void onStartTrackingTouch(SeekBar seekBar) {
////                stopSeekBarUpdate();
////            }
////
////            @Override
////            public void onStopTrackingTouch(SeekBar seekBar) {
////                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
////                    startSeekBarUpdate();
////                }
////            }
////        });
////    }
////
////
////
////
////    private void downloadAllAyatOfSurah(int surahNumber) {
////        Toast.makeText(this, "Downloading Surah " + surahNumber, Toast.LENGTH_SHORT).show();
////
////        new Thread(() -> {
////            try {
////                // ✅ FIXED: No extra spaces in URL
////                URL surahInfoUrl = new URL("https://api.alquran.cloud/v1/surah/" + surahNumber);
////                HttpURLConnection conn = (HttpURLConnection) surahInfoUrl.openConnection();
////                conn.setRequestMethod("GET");
////                conn.setConnectTimeout(5000);
////                conn.setReadTimeout(5000);
////
////                int totalAyat = 0;
////                if (conn.getResponseCode() == 200) {
////                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
////                    StringBuilder sb = new StringBuilder();
////                    String line;
////                    while ((line = reader.readLine()) != null) sb.append(line);
////                    reader.close();
////                    conn.disconnect();
////
////                    JSONObject json = new JSONObject(sb.toString());
////                    totalAyat = json.getJSONObject("data").getInt("numberOfAyahs");
////                } else {
////                    throw new Exception("Surah info API returned: " + conn.getResponseCode());
////                }
////
////                File surahFolder = new File(getFilesDir(), "surah_" + surahNumber);
////                surahFolder.mkdirs();
////
////                // ✅ Show path on UI thread
////                runOnUiThread(() -> {
////                    String folderPath = surahFolder.getAbsolutePath();
////                    Toast.makeText(this, "Saved to:\n" + folderPath, Toast.LENGTH_LONG).show();
////                });
////
////                // Download each ayah
////                for (int ayah = 1; ayah <= totalAyat; ayah++) {
////                    try {
////                        // ✅ FIXED: No extra spaces
////                        String apiUrl = "https://api.alquran.cloud/v1/ayah/" + surahNumber + ":" + ayah + "/ar.alafasy";
////                        URL url = new URL(apiUrl);
////                        HttpURLConnection audioConn = (HttpURLConnection) url.openConnection();
////                        audioConn.setRequestMethod("GET");
////                        audioConn.setConnectTimeout(6000);
////                        audioConn.setReadTimeout(6000);
////
////                        if (audioConn.getResponseCode() == 200) {
////                            BufferedReader r = new BufferedReader(new InputStreamReader(audioConn.getInputStream(), StandardCharsets.UTF_8));
////                            StringBuilder res = new StringBuilder();
////                            String l;
////                            while ((l = r.readLine()) != null) res.append(l);
////                            r.close();
////                            audioConn.disconnect();
////
////                            String audioUrl = new JSONObject(res.toString())
////                                    .getJSONObject("data")
////                                    .optString("audio", null);
////
////                            if (audioUrl != null && !audioUrl.isEmpty()) {
////                                File outputFile = new File(surahFolder, ayah + ".mp3");
////                                try (InputStream is = new URL(audioUrl).openStream();
////                                     FileOutputStream fos = new FileOutputStream(outputFile)) {
////                                    byte[] buffer = new byte[4096];
////                                    int count;
////                                    while ((count = is.read(buffer)) != -1) {
////                                        fos.write(buffer, 0, count);
////                                    }
////                                }
////                            }
////                        }
////                    } catch (Exception e) {
////                        e.printStackTrace();
////                    }
////                }
////
////                runOnUiThread(() ->
////                        Toast.makeText(this, "Downloaded all " + " ayat of Surah " + surahNumber, Toast.LENGTH_SHORT).show()
////                );
////
////            } catch (Exception e) {
////                e.printStackTrace();
////                runOnUiThread(() ->
////                        Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
////                );
////            }
////        }).start();
////    }
////
////
////
////
////
////    private void listDownloadedAyat(int surahNumber) {
////        File surahFolder = new File(getFilesDir(), "surah_" + surahNumber);
////
////        if (!surahFolder.exists()) {
////            Toast.makeText(this, "No files found for Surah " + surahNumber, Toast.LENGTH_SHORT).show();
////            return;
////        }
////
////        File[] files = surahFolder.listFiles();
////        if (files == null || files.length == 0) {
////            Toast.makeText(this, "Surah " + surahNumber + " folder is empty", Toast.LENGTH_SHORT).show();
////            return;
////        }
////
////        // Sort by ayah number (1.mp3, 2.mp3, etc.)
////        Arrays.sort(files, (f1, f2) -> {
////            String name1 = f1.getName().replace(".mp3", "");
////            String name2 = f2.getName().replace(".mp3", "");
////            try {
////                return Integer.compare(Integer.parseInt(name1), Integer.parseInt(name2));
////            } catch (NumberFormatException e) {
////                return name1.compareTo(name2);
////            }
////        });
////
////        StringBuilder list = new StringBuilder("Downloaded ayat for Surah " + surahNumber + ":\n");
////        for (File file : files) {
////            if (file.getName().endsWith(".mp3")) {
////                list.append(file.getName()).append("\n");
////            }
////        }
////
////        Toast.makeText(this, list.toString(), Toast.LENGTH_LONG).show();
////    }
////
////
////    private void handlePlayPause() {
////        String surah = String.format("%03d", id);
////        File audioFile = getAudioFile(surah);
////
////        if (!audioFile.exists()) {
////            // Download first
////            tvPlaybackStatus.setText("Downloading Surah " + id + "...");
////            playbackProgress.setVisibility(View.VISIBLE);
////            playbackProgress.setProgress(0);
////            seekBar.setVisibility(View.GONE);
////            downloadAndPlay(audioFile);
////            return;
////        }
////
////        if (mediaPlayer == null) {
////            prepareMediaPlayer(audioFile);
////        }
////
////        if (mediaPlayer.isPlaying()) {
////            mediaPlayer.pause();
////            btnPlayPause.setImageResource(R.drawable.ic_let);
////            stopSeekBarUpdate();
////        } else {
////            mediaPlayer.start();
////            btnPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);
////            tvPlaybackStatus.setText("");
////            playbackProgress.setVisibility(View.GONE);
////            seekBar.setVisibility(View.VISIBLE);
////            tvTotalTime.setText(formatTime(mediaPlayer.getDuration()));
////            startSeekBarUpdate();
////        }
////    }
////
////    private void downloadAndPlay(File file) {
////        String surah = String.format("%03d", id);
////        String qari = getSelectedQari();
////        String url = "https://github.com/octalops/MyDis/raw/main/" + qari + "/" + surah + ".mp3";
////
////        Request request = new Request.Builder().url(url).build();
////        httpClient.newCall(request).enqueue(new Callback() {
////            @Override
////            public void onFailure(Call call, IOException e) {
////                showError("Download failed");
////                hideProgress();
////            }
////
////            @Override
////            public void onResponse(Call call, Response response) throws IOException {
////                if (!response.isSuccessful()) {
////                    showError("Audio not available");
////                    response.close();
////                    hideProgress();
////                    return;
////                }
////
////                try (InputStream is = response.body().byteStream();
////                     FileOutputStream fos = new FileOutputStream(file)) {
////
////                    long total = response.body().contentLength();
////                    long downloaded = 0;
////                    byte[] buffer = new byte[4096];
////                    int bytesRead;
////
////                    while ((bytesRead = is.read(buffer)) != -1) {
////                        fos.write(buffer, 0, bytesRead);
////                        downloaded += bytesRead;
////
////                        final int progress = total > 0 ? (int) ((downloaded * 100) / total) : 0;
////                        mainHandler.post(() -> playbackProgress.setProgress(progress));
////                    }
////
////                    mainHandler.post(() -> {
////                        hideProgress();
////                        prepareMediaPlayer(file);
////                        mediaPlayer.start();
////                        btnPlayPause.setImageResource(R.drawable.ic_pause);
////                        tvPlaybackStatus.setText("");
////                        seekBar.setVisibility(View.VISIBLE);
////                        tvTotalTime.setText(formatTime(mediaPlayer.getDuration()));
////                        startSeekBarUpdate();
////                    });
////
////                } catch (IOException e) {
////                    showError("Save failed");
////                    hideProgress();
////                } finally {
////                    response.close();
////                }
////            }
////        });
////    }
////
////    private void prepareMediaPlayer(File file) {
////        try {
////            if (mediaPlayer != null) {
////                mediaPlayer.release();
////            }
////            mediaPlayer = new MediaPlayer();
////            mediaPlayer.setDataSource(file.getAbsolutePath());
////            mediaPlayer.prepare();
////        } catch (Exception e) {
////            showError("Cannot load audio");
////        }
////    }
////
////    private void seekAudio(int offsetMs) {
////        if (mediaPlayer != null) {
////            int newPos = mediaPlayer.getCurrentPosition() + offsetMs;
////            int duration = mediaPlayer.getDuration();
////            newPos = Math.max(0, Math.min(newPos, duration));
////            mediaPlayer.seekTo(newPos);
////        }
////    }
////
////    private File getAudioFile(String surah) {
////        String qari = getSelectedQari();
////        File dir = new File(getFilesDir(), "recitations/" + qari);
////        if (!dir.exists()) dir.mkdirs();
////        return new File(dir, surah + ".mp3");
////    }
////
////    private String getSelectedQari() {
////        return getSharedPreferences(QARI_PREFS, MODE_PRIVATE).getString(KEY_SELECTED_QARI, DEFAULT_QARI);
////    }
////
////    private void startSeekBarUpdate() {
////        stopSeekBarUpdate();
////
////        if (mediaPlayer == null) return;
////
////        seekBar.setMax(mediaPlayer.getDuration());
////
////        updateSeekBarRunnable = new Runnable() {
////            @Override
////            public void run() {
////                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
////                    int currentPosition = mediaPlayer.getCurrentPosition();
////                    seekBar.setProgress(currentPosition);
////                    tvCurrentTime.setText(formatTime(currentPosition));
////                    seekHandler.postDelayed(this, 1000);
////                }
////            }
////        };
////
////        seekHandler.post(updateSeekBarRunnable);
////    }
////
////    private void stopSeekBarUpdate() {
////        if (updateSeekBarRunnable != null) {
////            seekHandler.removeCallbacks(updateSeekBarRunnable);
////            updateSeekBarRunnable = null;
////        }
////    }
////
////    private String formatTime(int milliseconds) {
////        int seconds = milliseconds / 1000;
////        int minutes = seconds / 60;
////        seconds = seconds % 60;
////        return String.format("%d:%02d", minutes, seconds);
////    }
////
////    private void showError(String msg) {
////        mainHandler.post(() -> Toast.makeText(QuranActivity.this, msg, Toast.LENGTH_SHORT).show());
////    }
////
////    private void hideProgress() {
////        mainHandler.post(() -> playbackProgress.setVisibility(View.GONE));
////    }
////
////    @Override
////    protected void onDestroy() {
////        super.onDestroy();
////        stopSeekBarUpdate();
////        if (mediaPlayer != null) {
////            mediaPlayer.release();
////            mediaPlayer = null;
////        }
////    }
////
////    @Override
////    public void onBackPressed() {
////        super.onBackPressed();
////        finish();
////    }
////
////    @Override
////    public boolean onCreateOptionsMenu(Menu menu) {
////        getMenuInflater().inflate(R.menu.menu_main, menu);
////        return true;
////    }
////
////    @Override
////    public boolean onOptionsItemSelected(MenuItem item) {
////        if (item.getItemId() == android.R.id.home) {
////            onBackPressed();
////            return true;
////        }
////        return super.onOptionsItemSelected(item);
////    }
////}
//
//
//
//
//package com.demo.islamicprayer_finasal;
//
//import android.media.MediaPlayer;
//import android.os.Bundle;
//import android.os.Handler;
//import android.os.Looper;
//import android.view.MenuItem;
//import android.view.View;
//import android.widget.ImageView;
//import android.widget.ProgressBar;
//import android.widget.SeekBar;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.appcompat.widget.AppCompatTextView;
//import androidx.recyclerview.widget.DefaultItemAnimator;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.demo.islamicprayer_finasal.Adapter.QuranAdapter;
//import com.demo.islamicprayer_finasal.DatabaseHelper.DatabaseAccess;
//import com.demo.islamicprayer_finasal.Model.AlQuranDataModel;
//import com.demo.islamicprayer_finasal.OnItemClickListener.OnItemClickListener;
//
//import org.json.JSONObject;
//
//import java.io.BufferedReader;
//import java.io.File;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.net.HttpURLConnection;
//import java.net.URL;
//import java.nio.charset.StandardCharsets;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//public class QuranActivity extends AppCompatActivity implements OnItemClickListener {
//
//    private DatabaseAccess databaseAccess;
//    private int id;
//    private QuranAdapter quranAdapter;
//    private RecyclerView rvQuranData;
//    private AppCompatTextView toolbar_text;
//    private List<AlQuranDataModel> alQuranDataModelList = new ArrayList<>();
//
//    private MediaPlayer mediaPlayer;
//    private Handler mainHandler = new Handler(Looper.getMainLooper());
//    private Handler seekHandler = new Handler(Looper.getMainLooper());
//    private Runnable updateSeekBarRunnable;
//
//    // Playback UI
//    private ImageView btnPlayPause;
//    private ProgressBar playbackProgress;
//    private AppCompatTextView tvPlaybackStatus;
//    private SeekBar seekBar;
//    private TextView tvCurrentTime, tvTotalTime;
//
//    // For sequential playback
//    private List<File> currentSurahAyatFiles = new ArrayList<>();
//    private int currentAyahIndex = 0;
//
//    @Override
//    public void OnClick(View view, int i) {
//        // Not used
//    }
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_quran);
//
//        setSupportActionBar(findViewById(R.id.toolbar));
//        if (getSupportActionBar() != null) {
//            getSupportActionBar().setDisplayShowTitleEnabled(false);
//            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
//        }
//
//        id = getIntent().getIntExtra("quranId", 1);
//        String quranName = getIntent().getStringExtra("quranName");
//
//        toolbar_text = findViewById(R.id.toolbar_text);
//        toolbar_text.setText(quranName);
//
//        rvQuranData = findViewById(R.id.rvQuranData);
//        databaseAccess = DatabaseAccess.getInstance(this);
//        databaseAccess.open();
//        alQuranDataModelList = databaseAccess.getAlQuranData(id);
//        databaseAccess.close();
//
//        rvQuranData.setLayoutManager(new LinearLayoutManager(this));
//        rvQuranData.setItemAnimator(new DefaultItemAnimator());
//        quranAdapter = new QuranAdapter(this, alQuranDataModelList, this, 0);
//        rvQuranData.setAdapter(quranAdapter);
//
//        // Initialize playback controls
//        btnPlayPause = findViewById(R.id.btnPlayPause);
//        playbackProgress = findViewById(R.id.playbackProgress);
//        tvPlaybackStatus = findViewById(R.id.tvPlaybackStatus);
//        seekBar = findViewById(R.id.seekBar);
//        tvCurrentTime = findViewById(R.id.tvCurrentTime);
//        tvTotalTime = findViewById(R.id.tvTotalTime);
//
//        btnPlayPause.setOnClickListener(v -> handlePlayPause());
//        setupSeekBar();
//
//        // Pre-download Surah audio (only once, for demo)
//        downloadAllAyatOfSurah(id);
//        listDownloadedAyat(id);
//    }
//
//    private void setupSeekBar() {
//        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
//            @Override
//            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
//                if (fromUser && mediaPlayer != null) {
//                    mediaPlayer.seekTo(progress);
//                    tvCurrentTime.setText(formatTime(progress));
//                }
//            }
//
//            @Override
//            public void onStartTrackingTouch(SeekBar s) {
//                stopSeekBarUpdate();
//            }
//
//            @Override
//            public void onStopTrackingTouch(SeekBar s) {
//                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
//                    startSeekBarUpdate();
//                }
//            }
//        });
//    }
//
//    private void handlePlayPause() {
//        File surahFolder = new File(getFilesDir(), "surah_" + id);
//
//        if (!surahFolder.exists() || !surahFolder.isDirectory()) {
//            Toast.makeText(this, "Audio not downloaded for this Surah", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        File[] files = surahFolder.listFiles((dir, name) -> name.endsWith(".mp3"));
//        if (files == null || files.length == 0) {
//            Toast.makeText(this, "No ayah audio files found", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        Arrays.sort(files, (f1, f2) -> {
//            String n1 = f1.getName().replace(".mp3", "");
//            String n2 = f2.getName().replace(".mp3", "");
//            try {
//                return Integer.compare(Integer.parseInt(n1), Integer.parseInt(n2));
//            } catch (NumberFormatException e) {
//                return n1.compareTo(n2);
//            }
//        });
//
//        currentSurahAyatFiles = new ArrayList<>(Arrays.asList(files));
//
//        if (mediaPlayer == null || !mediaPlayer.isPlaying()) {
//            // Start playback from current index (or 0 if fresh)
//            if (mediaPlayer == null) {
//                currentAyahIndex = 0;
//            }
//            playAyah(currentAyahIndex);
//        } else {
//            // Pause
//            mediaPlayer.pause();
//            btnPlayPause.setImageResource(R.drawable.ic_let);
//            stopSeekBarUpdate();
//        }
//    }
//
//    private void playAyah(int index) {
//        if (index >= currentSurahAyatFiles.size()) {
//            // All ayat finished
//            finishPlayback();
//            return;
//        }
//
//        File file = currentSurahAyatFiles.get(index);
//        try {
//            if (mediaPlayer != null) {
//                mediaPlayer.release();
//            }
//            mediaPlayer = new MediaPlayer();
//            mediaPlayer.setDataSource(file.getAbsolutePath());
//            mediaPlayer.prepare();
//            mediaPlayer.setOnCompletionListener(mp -> {
//                currentAyahIndex++;
//                playAyah(currentAyahIndex);
//            });
//
//            mediaPlayer.start();
//            btnPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);
//            tvPlaybackStatus.setText("Playing Ayah " + (index + 1));
//            playbackProgress.setVisibility(View.GONE);
//            seekBar.setVisibility(View.VISIBLE);
//            tvTotalTime.setText(formatTime(mediaPlayer.getDuration()));
//            startSeekBarUpdate();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            Toast.makeText(this, "Failed to play Ayah " + (index + 1), Toast.LENGTH_SHORT).show();
//            finishPlayback();
//        }
//    }
//
//    private void finishPlayback() {
//        resetPlayer();
//        tvPlaybackStatus.setText("Finished");
//        btnPlayPause.setImageResource(R.drawable.ic_let);
//    }
//
//    private void resetPlayer() {
//        stopSeekBarUpdate();
//        if (mediaPlayer != null) {
//            mediaPlayer.release();
//            mediaPlayer = null;
//        }
//        currentAyahIndex = 0;
//        currentSurahAyatFiles.clear();
//    }
//
//    private void startSeekBarUpdate() {
//        stopSeekBarUpdate();
//        if (mediaPlayer == null) return;
//
//        seekBar.setMax(mediaPlayer.getDuration());
//        updateSeekBarRunnable = new Runnable() {
//            @Override
//            public void run() {
//                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
//                    int pos = mediaPlayer.getCurrentPosition();
//                    seekBar.setProgress(pos);
//                    tvCurrentTime.setText(formatTime(pos));
//                    seekHandler.postDelayed(this, 1000);
//                }
//            }
//        };
//        seekHandler.post(updateSeekBarRunnable);
//    }
//
//    private void stopSeekBarUpdate() {
//        if (updateSeekBarRunnable != null) {
//            seekHandler.removeCallbacks(updateSeekBarRunnable);
//            updateSeekBarRunnable = null;
//        }
//    }
//
//    private String formatTime(int milliseconds) {
//        int seconds = milliseconds / 1000;
//        int minutes = seconds / 60;
//        seconds = seconds % 60;
//        return String.format("%d:%02d", minutes, seconds);
//    }
//
//    // ======================
//    // DOWNLOAD LOGIC (KEEP FOR FIRST-TIME SETUP)
//    // ======================
//
//    private void downloadAllAyatOfSurah(int surahNumber) {
//        new Thread(() -> {
//            try {
//                // Fetch number of ayat
//                URL surahInfoUrl = new URL("https://api.alquran.cloud/v1/surah/" + surahNumber);
//                HttpURLConnection conn = (HttpURLConnection) surahInfoUrl.openConnection();
//                conn.setRequestMethod("GET");
//                conn.setConnectTimeout(5000);
//                conn.setReadTimeout(5000);
//
//                int totalAyat = 0;
//                if (conn.getResponseCode() == 200) {
//                    BufferedReader reader = new BufferedReader(
//                            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)
//                    );
//                    StringBuilder sb = new StringBuilder();
//                    String line;
//                    while ((line = reader.readLine()) != null) sb.append(line);
//                    reader.close();
//                    conn.disconnect();
//
//                    JSONObject json = new JSONObject(sb.toString());
//                    totalAyat = json.getJSONObject("data").getInt("numberOfAyahs");
//                } else {
//                    throw new Exception("Surah info failed: " + conn.getResponseCode());
//                }
//
//                File surahFolder = new File(getFilesDir(), "surah_" + surahNumber);
//                surahFolder.mkdirs();
//
//                // Download each ayah
//                for (int ayah = 1; ayah <= totalAyat; ayah++) {
//                    try {
//                        String apiUrl = "https://api.alquran.cloud/v1/ayah/" + surahNumber + ":" + ayah + "/ar.alafasy";
//                        URL url = new URL(apiUrl);
//                        HttpURLConnection audioConn = (HttpURLConnection) url.openConnection();
//                        audioConn.setRequestMethod("GET");
//                        audioConn.setConnectTimeout(6000);
//                        audioConn.setReadTimeout(6000);
//
//                        if (audioConn.getResponseCode() == 200) {
//                            BufferedReader r = new BufferedReader(
//                                    new InputStreamReader(audioConn.getInputStream(), StandardCharsets.UTF_8)
//                            );
//                            StringBuilder res = new StringBuilder();
//                            String l;
//                            while ((l = r.readLine()) != null) res.append(l);
//                            r.close();
//                            audioConn.disconnect();
//
//                            String audioUrl = new JSONObject(res.toString())
//                                    .getJSONObject("data")
//                                    .optString("audio", null);
//
//                            if (audioUrl != null && !audioUrl.isEmpty()) {
//                                File outputFile = new File(surahFolder, ayah + ".mp3");
//                                try (InputStream is = new URL(audioUrl).openStream();
//                                     FileOutputStream fos = new FileOutputStream(outputFile)) {
//                                    byte[] buffer = new byte[4096];
//                                    int count;
//                                    while ((count = is.read(buffer)) != -1) {
//                                        fos.write(buffer, 0, count);
//                                    }
//                                }
//                            }
//                        }
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                }
//
//                runOnUiThread(() ->
//                        Toast.makeText(this, "Downloaded all ayat of Surah " + surahNumber, Toast.LENGTH_SHORT).show()
//                );
//
//            } catch (Exception e) {
//                e.printStackTrace();
//                runOnUiThread(() ->
//                        Toast.makeText(this, "❌ Download error: " + e.getMessage(), Toast.LENGTH_LONG).show()
//                );
//            }
//        }).start();
//    }
//
//    private void listDownloadedAyat(int surahNumber) {
//        File surahFolder = new File(getFilesDir(), "surah_" + surahNumber);
//        if (!surahFolder.exists()) return;
//
//        File[] files = surahFolder.listFiles();
//        if (files == null || files.length == 0) return;
//
//        Arrays.sort(files, (f1, f2) -> {
//            String n1 = f1.getName().replace(".mp3", "");
//            String n2 = f2.getName().replace(".mp3", "");
//            try {
//                return Integer.compare(Integer.parseInt(n1), Integer.parseInt(n2));
//            } catch (NumberFormatException e) {
//                return n1.compareTo(n2);
//            }
//        });
//
//        StringBuilder list = new StringBuilder("Downloaded: ");
//        for (File f : files) {
//            if (f.getName().endsWith(".mp3")) {
//                list.append(f.getName()).append(" ");
//            }
//        }
//        Toast.makeText(this, list.toString(), Toast.LENGTH_SHORT).show();
//    }
//
//    // ======================
//    // LIFECYCLE & NAVIGATION
//    // ======================
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        resetPlayer();
//    }
//
//    @Override
//    public void onBackPressed() {
//        super.onBackPressed();
//        finish();
//    }
//
//    @Override
//    public boolean onOptionsItemSelected(MenuItem item) {
//        if (item.getItemId() == android.R.id.home) {
//            onBackPressed();
//            return true;
//        }
//        return super.onOptionsItemSelected(item);
//    }
//}



package com.demo.islamicprayer_finasal;

import android.app.AlertDialog;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.demo.islamicprayer_finasal.Adapter.QuranAdapter;
import com.demo.islamicprayer_finasal.DatabaseHelper.DatabaseAccess;
import com.demo.islamicprayer_finasal.Model.AlQuranDataModel;
import com.demo.islamicprayer_finasal.OnItemClickListener.OnItemClickListener;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QuranActivity extends AppCompatActivity implements OnItemClickListener {

    private DatabaseAccess databaseAccess;
    private int id;
    private QuranAdapter quranAdapter;
    private RecyclerView rvQuranData;
    private AppCompatTextView toolbar_text;
    private List<AlQuranDataModel> alQuranDataModelList = new ArrayList<>();

    private MediaPlayer mediaPlayer;
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private Handler seekHandler = new Handler(Looper.getMainLooper());
    private Runnable updateSeekBarRunnable;

    // Playback UI
    private ImageView btnPlayPause;
    private ImageView btnNextAyah;
    private ImageView btnPrevAyah;
    private ProgressBar playbackProgress;
    private AppCompatTextView tvPlaybackStatus;
    private SeekBar seekBar;
    private TextView tvCurrentTime, tvTotalTime;
    private TextView btnSpeed;

    // Sequential playback
    private List<File> currentSurahAyatFiles = new ArrayList<>();
    private int currentAyahIndex = 0;
    private float currentSpeed = 1.0f;

    // Download management
    private AlertDialog downloadDialog;
    private volatile boolean isDownloadCancelled = false;
    private Thread downloadThread;

    @Override
    public void OnClick(View view, int position) {
        // Optional: Play single ayah on item click (not implemented here)
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quran);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        id = getIntent().getIntExtra("quranId", 1);
        String quranName = getIntent().getStringExtra("quranName");

        toolbar_text = findViewById(R.id.toolbar_text);
        toolbar_text.setText(quranName);

        rvQuranData = findViewById(R.id.rvQuranData);
        databaseAccess = DatabaseAccess.getInstance(this);
        databaseAccess.open();
        alQuranDataModelList = databaseAccess.getAlQuranData(id);
        databaseAccess.close();

        rvQuranData.setLayoutManager(new LinearLayoutManager(this));
        rvQuranData.setItemAnimator(new DefaultItemAnimator());
        quranAdapter = new QuranAdapter(this, alQuranDataModelList, this, 0);
        rvQuranData.setAdapter(quranAdapter);

        // Playback controls
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnNextAyah = findViewById(R.id.btnNextAyah);
        btnPrevAyah = findViewById(R.id.btnPrevAyah);
        playbackProgress = findViewById(R.id.playbackProgress);
        tvPlaybackStatus = findViewById(R.id.tvPlaybackStatus);
        seekBar = findViewById(R.id.seekBar);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvTotalTime = findViewById(R.id.tvTotalTime);
        btnSpeed = findViewById(R.id.btnSpeed);

        btnPlayPause.setOnClickListener(v -> handlePlayPause());
        if (btnNextAyah != null) btnNextAyah.setOnClickListener(v -> playNextAyah());
        if (btnPrevAyah != null) btnPrevAyah.setOnClickListener(v -> playPreviousAyah());
        if (btnSpeed != null) btnSpeed.setOnClickListener(v -> showSpeedMenu());
        setupSeekBar();

        // Start download if not already present
        File surahFolder = new File(getFilesDir(), "surah_" + id);
        if (!surahFolder.exists() || isEmpty(surahFolder)) {
            downloadAllAyatOfSurah(id);
        } else {
            listDownloadedAyat(id);
        }
    }

    private boolean isEmpty(File folder) {
        File[] files = folder.listFiles();
        return files == null || files.length == 0;
    }

    private void setupSeekBar() {
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                    tvCurrentTime.setText(formatTime(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar s) {
                stopSeekBarUpdate();
            }

            @Override
            public void onStopTrackingTouch(SeekBar s) {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    startSeekBarUpdate();
                }
            }
        });
    }

    private void handlePlayPause() {
        File surahFolder = new File(getFilesDir(), "surah_" + id);
        if (!surahFolder.exists() || isEmpty(surahFolder)) {
            Toast.makeText(this, "Audio not downloaded. Starting download...", Toast.LENGTH_SHORT).show();
            downloadAllAyatOfSurah(id);
            return;
        }

        File[] files = surahFolder.listFiles((dir, name) -> name.endsWith(".mp3"));
        if (files == null || files.length == 0) {
            Toast.makeText(this, "No audio files found", Toast.LENGTH_SHORT).show();
            return;
        }

        Arrays.sort(files, (f1, f2) -> {
            String n1 = f1.getName().replace(".mp3", "");
            String n2 = f2.getName().replace(".mp3", "");
            try {
                return Integer.compare(Integer.parseInt(n1), Integer.parseInt(n2));
            } catch (NumberFormatException e) {
                return n1.compareTo(n2);
            }
        });

        currentSurahAyatFiles = new ArrayList<>(Arrays.asList(files));

        if (mediaPlayer == null || !mediaPlayer.isPlaying()) {
            if (mediaPlayer == null) currentAyahIndex = 0;
            playAyah(currentAyahIndex);
        } else {
            mediaPlayer.pause();
            btnPlayPause.setImageResource(R.drawable.ic_let);
            stopSeekBarUpdate();

            // Clear highlighting when playback is paused
            if (quranAdapter != null) {
                quranAdapter.clearHighlight();
            }
        }
    }

    private void playAyah(int index) {
        if (index >= currentSurahAyatFiles.size()) {
            finishPlayback();
            return;
        }

        File file = currentSurahAyatFiles.get(index);
        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(file.getAbsolutePath());
            mediaPlayer.prepare();
            mediaPlayer.setOnCompletionListener(mp -> {
                currentAyahIndex++;
                playAyah(currentAyahIndex);
            });

            mediaPlayer.start();
            applyPlaybackSpeed();
            btnPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);
            tvPlaybackStatus.setText("Playing Ayah " + (index + 1));
            playbackProgress.setVisibility(View.GONE);
            seekBar.setVisibility(View.VISIBLE);
            tvTotalTime.setText(formatTime(mediaPlayer.getDuration()));
            startSeekBarUpdate();

            // Highlight and scroll to the currently playing ayah
            highlightAndScrollToPlayingAyah(index);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error playing Ayah " + (index + 1), Toast.LENGTH_SHORT).show();
            finishPlayback();
        }
    }

    private void playNextAyah() {
        // Ensure list is ready
        if (currentSurahAyatFiles == null || currentSurahAyatFiles.isEmpty()) {
            handlePlayPause();
            return;
        }
        if (currentAyahIndex < currentSurahAyatFiles.size() - 1) {
            currentAyahIndex++;
            playAyah(currentAyahIndex);
        } else {
            Toast.makeText(this, "Already at the last ayah", Toast.LENGTH_SHORT).show();
        }
    }

    private void playPreviousAyah() {
        if (currentSurahAyatFiles == null || currentSurahAyatFiles.isEmpty()) {
            handlePlayPause();
            return;
        }
        if (currentAyahIndex > 0) {
            currentAyahIndex--;
            playAyah(currentAyahIndex);
        } else {
            Toast.makeText(this, "Already at the first ayah", Toast.LENGTH_SHORT).show();
        }
    }

    private void showSpeedMenu() {
        if (btnSpeed == null) return;
        PopupMenu popup = new PopupMenu(this, btnSpeed);
        popup.getMenu().add("1x");
        popup.getMenu().add("1.25x");
        popup.getMenu().add("1.5x");
        popup.setOnMenuItemClickListener(item -> {
            String title = item.getTitle().toString();
            float speed = 1.0f;
            if ("1.25x".equals(title)) speed = 1.25f;
            else if ("1.5x".equals(title)) speed = 1.5f;
            else speed = 1.0f;
            currentSpeed = speed;
            if (btnSpeed != null) btnSpeed.setText(title);
            applyPlaybackSpeed();
            return true;
        });
        popup.show();
    }

    private void applyPlaybackSpeed() {
        if (mediaPlayer == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 23) {
                PlaybackParams params = mediaPlayer.getPlaybackParams() != null ? mediaPlayer.getPlaybackParams() : new PlaybackParams();
                params.setSpeed(currentSpeed);
                mediaPlayer.setPlaybackParams(params);
            } else if (currentSpeed != 1.0f) {
                Toast.makeText(this, "Speed control not supported on this device", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("QuranActivity", "Failed to set speed: " + e.getMessage());
        }
    }

    /**
     * Highlights the currently playing ayah and scrolls it to the top of the RecyclerView
     * @param ayahIndex The index of the currently playing ayah (0-based)
     */
    private void highlightAndScrollToPlayingAyah(int ayahIndex) {
        android.util.Log.d("QuranActivity", "highlightAndScrollToPlayingAyah called with ayahIndex: " + ayahIndex);

        if (quranAdapter == null || alQuranDataModelList == null || ayahIndex < 0) {
            android.util.Log.w("QuranActivity", "Cannot highlight: quranAdapter=" + (quranAdapter != null) +
                    ", alQuranDataModelList=" + (alQuranDataModelList != null) + ", ayahIndex=" + ayahIndex);
            return;
        }

        // Direct approach: use the ayahIndex as the position in the RecyclerView
        // The ayahIndex corresponds to the file number (1.mp3, 2.mp3, etc.)
        // and should match the position in the alQuranDataModelList
        if (ayahIndex < alQuranDataModelList.size()) {
            android.util.Log.d("QuranActivity", "Highlighting ayah at position: " + ayahIndex);
            
            // Use the new direct position-based highlighting method
            quranAdapter.highlightPlayingAyahByPosition(ayahIndex);

            // Scroll to the highlighted position
            android.util.Log.d("QuranActivity", "Scrolling to position: " + ayahIndex);
            rvQuranData.smoothScrollToPosition(ayahIndex);

            // For more precise positioning, use scrollToPositionWithOffset
            if (rvQuranData.getLayoutManager() instanceof LinearLayoutManager) {
                LinearLayoutManager layoutManager = (LinearLayoutManager) rvQuranData.getLayoutManager();
                layoutManager.scrollToPositionWithOffset(ayahIndex, 0);
            }
        } else {
            android.util.Log.w("QuranActivity", "Ayah index " + ayahIndex + " is out of bounds for list size " + alQuranDataModelList.size());
        }
    }

    private void finishPlayback() {
        resetPlayer();
        tvPlaybackStatus.setText("Finished");
        btnPlayPause.setImageResource(R.drawable.ic_let);

        // Clear highlighting when playback finishes
        if (quranAdapter != null) {
            quranAdapter.clearHighlight();
        }
    }

    private void resetPlayer() {
        stopSeekBarUpdate();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        currentAyahIndex = 0;
        currentSurahAyatFiles.clear();

        // Clear highlighting when player is reset
        if (quranAdapter != null) {
            quranAdapter.clearHighlight();
        }
    }

    private void startSeekBarUpdate() {
        stopSeekBarUpdate();
        if (mediaPlayer == null) return;

        seekBar.setMax(mediaPlayer.getDuration());
        updateSeekBarRunnable = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    int pos = mediaPlayer.getCurrentPosition();
                    seekBar.setProgress(pos);
                    tvCurrentTime.setText(formatTime(pos));
                    seekHandler.postDelayed(this, 1000);
                }
            }
        };
        seekHandler.post(updateSeekBarRunnable);
    }

    private void stopSeekBarUpdate() {
        if (updateSeekBarRunnable != null) {
            seekHandler.removeCallbacks(updateSeekBarRunnable);
            updateSeekBarRunnable = null;
        }
    }

    private String formatTime(int milliseconds) {
        int seconds = milliseconds / 1000;
        int minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    // ======================
    // DOWNLOAD LOGIC (PRODUCTION-GRADE)
    // ======================

    private void downloadAllAyatOfSurah(int surahNumber) {
        if (downloadThread != null && downloadThread.isAlive()) {
            Toast.makeText(this, "Download already in progress", Toast.LENGTH_SHORT).show();
            return;
        }

        isDownloadCancelled = false;

        ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setIndeterminate(false);
        progressBar.setMax(100);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Downloading Surah " + surahNumber)
                .setMessage("Checking existing files...")
                .setView(progressBar)
                .setCancelable(false)
                .setNegativeButton("Cancel", (dialog, which) -> {
                    isDownloadCancelled = true;
                    if (downloadThread != null) {
                        downloadThread.interrupt();
                    }
                    cleanupCancelledDownload(surahNumber);
                });

        downloadDialog = builder.create();
        downloadDialog.show();

        downloadThread = new Thread(() -> {
            try {
                int totalAyat = fetchTotalAyat(surahNumber);
                if (totalAyat <= 0 || isDownloadCancelled) {
                    dismissDialog();
                    return;
                }

                File surahFolder = new File(getFilesDir(), "surah_" + surahNumber);
                surahFolder.mkdirs();

                // Check which files are already downloaded and valid
                List<Integer> missingAyat = getMissingAyat(surahFolder, totalAyat);
                
                if (missingAyat.isEmpty()) {
                    runOnUiThread(() -> {
                        dismissDialog();
                        Toast.makeText(QuranActivity.this, "All files already downloaded!", Toast.LENGTH_SHORT).show();
                        listDownloadedAyat(surahNumber);
                    });
                    return;
                }

                runOnUiThread(() -> {
                    if (downloadDialog != null && downloadDialog.isShowing()) {
                        ((AlertDialog) downloadDialog).setMessage("Downloading " + missingAyat.size() + " remaining files...");
                    }
                });

                int downloadedCount = 0;
                for (int ayah : missingAyat) {
                    if (isDownloadCancelled) {
                        cleanupCancelledDownload(surahNumber);
                        break;
                    }

                    downloadSingleAyah(surahNumber, ayah, surahFolder);
                    downloadedCount++;

                    final int progress = (int) (((double) downloadedCount / missingAyat.size()) * 100);
                    runOnUiThread(() -> {
                        if (downloadDialog != null && downloadDialog.isShowing()) {
                            progressBar.setProgress(progress);
                        }
                    });

                    // Be kind to the API
                    try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                }

                runOnUiThread(() -> {
                    dismissDialog();
                    if (!isDownloadCancelled) {
                        Toast.makeText(QuranActivity.this, "Download completed!", Toast.LENGTH_SHORT).show();
                        listDownloadedAyat(surahNumber);
                    } else {
                        Toast.makeText(QuranActivity.this, "Download cancelled", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    dismissDialog();
                    Toast.makeText(QuranActivity.this, "Download failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });

        downloadThread.start();
    }

    private void dismissDialog() {
        if (downloadDialog != null && downloadDialog.isShowing()) {
            downloadDialog.dismiss();
            downloadDialog = null;
        }
    }

    private List<Integer> getMissingAyat(File surahFolder, int totalAyat) {
        List<Integer> missingAyat = new ArrayList<>();
        
        for (int ayah = 1; ayah <= totalAyat; ayah++) {
            File ayahFile = new File(surahFolder, "ayah_" + ayah + ".mp3");
            
            // Check if file exists and has valid size (not empty or corrupted)
            if (!ayahFile.exists() || ayahFile.length() < 1024) { // Less than 1KB is likely corrupted
                missingAyat.add(ayah);
            }
        }
        
        return missingAyat;
    }

    private void cleanupCancelledDownload(int surahNumber) {
        try {
            File surahFolder = new File(getFilesDir(), "surah_" + surahNumber);
            if (surahFolder.exists()) {
                File[] files = surahFolder.listFiles();
                if (files != null) {
                    for (File file : files) {
                        // Remove incomplete files (less than 1KB)
                        if (file.length() < 1024) {
                            boolean deleted = file.delete();
                            Log.d("QuranActivity", "Cleaned up incomplete file: " + file.getName() + ", deleted: " + deleted);
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e("QuranActivity", "Error during cleanup: " + e.getMessage());
        }
    }

    private int fetchTotalAyat(int surahNumber) throws Exception {
        URL url = new URL("https://api.alquran.cloud/v1/surah/" + surahNumber);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        if (conn.getResponseCode() == 200) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                JSONObject json = new JSONObject(sb.toString());
                return json.getJSONObject("data").getInt("numberOfAyahs");
            }
        } else {
            throw new Exception("HTTP " + conn.getResponseCode());
        }
    }

    private void downloadSingleAyah(int surah, int ayah, File folder) {
        if (isDownloadCancelled) return;

        try {
            String apiUrl = "https://api.alquran.cloud/v1/ayah/" + surah + ":" + ayah + "/ar.alafasy";
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(10000);

            if (conn.getResponseCode() == 200) {
                try (BufferedReader r = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder res = new StringBuilder();
                    String line;
                    while ((line = r.readLine()) != null) res.append(line);
                    String audioUrl = new JSONObject(res.toString())
                            .getJSONObject("data")
                            .optString("audio", null);

                    if (audioUrl != null && !audioUrl.isEmpty()) {
                        File outputFile = new File(folder, ayah + ".mp3");
                        try (InputStream is = new URL(audioUrl).openStream();
                             FileOutputStream fos = new FileOutputStream(outputFile)) {

                            byte[] buffer = new byte[4096];
                            int count;
                            while ((count = is.read(buffer)) != -1) {
                                if (isDownloadCancelled) {
                                    fos.close();
                                    outputFile.delete();
                                    return;
                                }
                                fos.write(buffer, 0, count);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Log but don't crash — continue to next ayah
            e.printStackTrace();
        }
    }

    private void listDownloadedAyat(int surahNumber) {
        File surahFolder = new File(getFilesDir(), "surah_" + surahNumber);
        if (!surahFolder.exists()) return;

        File[] files = surahFolder.listFiles();
        if (files == null || files.length == 0) return;

        Arrays.sort(files, (f1, f2) -> {
            String n1 = f1.getName().replace(".mp3", "");
            String n2 = f2.getName().replace(".mp3", "");
            try {
                return Integer.compare(Integer.parseInt(n1), Integer.parseInt(n2));
            } catch (NumberFormatException e) {
                return n1.compareTo(n2);
            }
        });

        StringBuilder list = new StringBuilder("Downloaded: ");
        for (File f : files) {
            if (f.getName().endsWith(".mp3")) {
                list.append(f.getName()).append(" ");
            }
        }
        Toast.makeText(this, list.toString(), Toast.LENGTH_SHORT).show();
    }

    /**
     * Test method to manually trigger highlighting for debugging
     * This method highlights the first few ayahs to test the highlighting functionality
     */
    public void testHighlighting() {
        if (quranAdapter != null && alQuranDataModelList != null && alQuranDataModelList.size() > 0) {
            // Test highlighting the first ayah using the new position-based method
            quranAdapter.highlightPlayingAyahByPosition(0);

            // Scroll to the highlighted position after a short delay
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (rvQuranData != null) {
                    rvQuranData.smoothScrollToPosition(0);
                }
            }, 300);

            Toast.makeText(this, "Test highlighting applied to first ayah", Toast.LENGTH_SHORT).show();
            android.util.Log.d("QuranActivity", "Test highlighting triggered");
        } else {
            Toast.makeText(this, "No data available for highlighting test", Toast.LENGTH_SHORT).show();
        }
    }

    // ======================
    // LIFECYCLE
    // ======================

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isDownloadCancelled = true;
        if (downloadThread != null) {
            downloadThread.interrupt();
        }
        dismissDialog();
        resetPlayer();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}