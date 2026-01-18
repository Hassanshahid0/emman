package com.demo.islamicprayer_finasal;

import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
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
import java.util.List;

public class QuranPagesActivity extends AppCompatActivity {

    private static final String TAG = "QuranPagesActivity";
    
    private RecyclerView rvQuranPages;
    private QuranPagesAdapter pagesAdapter;
    private List<QuranPageModel> pagesList = new ArrayList<>();
    private AppCompatTextView toolbar_text;
    private QuranDataManager dataManager;
    private QuranAudioManager audioManager;
    
    // Audio playback variables
    private MediaPlayer mediaPlayer;
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private Handler seekHandler = new Handler(Looper.getMainLooper());
    private Runnable updateSeekBarRunnable;
    
    // Audio control views
    private ImageView btnPlayPause;
    private ProgressBar playbackProgress;
    private AppCompatTextView tvPlaybackStatus;
    private SeekBar seekBar;
    private TextView tvCurrentTime, tvTotalTime;
    
    // Audio playback state
    private List<String> currentPageAyatAudios = new ArrayList<>();
    private int currentAyahIndex = 0;
    private int currentPageNumber = 1;
    private boolean isPlaying = false;
    private boolean isPreparing = false;
    private boolean isPlaybackComplete = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quran_pages);
        
        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        initializeViews();
        setupRecyclerView();
        setupAudioControls();
        
        // Initialize data manager and audio manager
        dataManager = new QuranDataManager(this);
        audioManager = new QuranAudioManager(this);
        
        // Load all pages
        loadAllPages();
        
        // Show audio info
        showAudioInfo();
    }
    
    private void initializeViews() {
        toolbar_text = findViewById(R.id.toolbar_text);
        toolbar_text.setText("Quran Pages (1-604)");
        
        rvQuranPages = findViewById(R.id.rvQuranPages);
        
        // Audio controls
        btnPlayPause = findViewById(R.id.btnPlayPause);
        playbackProgress = findViewById(R.id.playbackProgress);
        tvPlaybackStatus = findViewById(R.id.tvPlaybackStatus);
        seekBar = findViewById(R.id.seekBar);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvTotalTime = findViewById(R.id.tvTotalTime);
    }
    
    private void setupRecyclerView() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        rvQuranPages.setLayoutManager(linearLayoutManager);
        
        pagesAdapter = new QuranPagesAdapter(this);
        pagesAdapter.setPages(pagesList);
        pagesAdapter.setOnPageClickListener(new QuranPagesAdapter.OnPageClickListener() {
            @Override
            public void onPageView(QuranPageModel page) {
                showPageDetails(page);
            }
            
            @Override
            public void onPagePlay(QuranPageModel page) {
                playPageAudio(page);
            }
            
            @Override
            public void onPagePlayToggle(QuranPageModel page) {
                handlePlayPause();
            }
        });
        
        rvQuranPages.setAdapter(pagesAdapter);
    }
    
    private void setupAudioControls() {
        btnPlayPause.setOnClickListener(v -> handlePlayPause());
        setupSeekBar();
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
            public void onStartTrackingTouch(SeekBar seekBar) {
                stopSeekBarUpdate();
            }
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    startSeekBarUpdate();
                }
            }
        });
    }
    
    /**
     * Loads all Quran pages progressively to improve user experience.
     * Pages are displayed as they are loaded rather than waiting for all pages to load.
     * This provides immediate feedback and allows users to start reading while other pages load.
     */
    private void loadAllPages() {
        // Show loading message
        tvPlaybackStatus.setText(dataManager.isDataDownloaded() ? "Loading from local storage..." : "Downloading Quran pages...");
        playbackProgress.setVisibility(View.VISIBLE);
        
        // Use progressive loading for better user experience
        // The adapter initially shows loading placeholders for all 604 pages
        // As each page loads, the placeholder is replaced with actual content
        dataManager.loadPagesProgressively(new QuranDataManager.ProgressiveDataLoadListener() {
            @Override
            public void onPageLoaded(QuranPageModel page, int pageNumber, int total) {
                // Add page immediately to the list and update adapter
                pagesList.add(page);
                pagesAdapter.notifyItemChanged(pageNumber - 1); // Update the loading item to loaded item
                
                // Update status
                tvPlaybackStatus.setText("Loaded page " + pageNumber + " of " + total);
                
                // Scroll to show the newly added page (optional)
                if (pagesList.size() <= 10) { // Only auto-scroll for first few pages
                    rvQuranPages.smoothScrollToPosition(pagesList.size() - 1);
                }
            }
            
            @Override
            public void onError(String error) {
                playbackProgress.setVisibility(View.GONE);
                tvPlaybackStatus.setText("Error loading data");
                pagesAdapter.setLoadingComplete(true);
                
                Toast.makeText(QuranPagesActivity.this, 
                    "Error: " + error, Toast.LENGTH_LONG).show();
            }
            
            @Override
            public void onAllPagesLoaded(List<QuranPageModel> allPages) {
                playbackProgress.setVisibility(View.GONE);
                tvPlaybackStatus.setText("Ready to play - " + allPages.size() + " pages loaded");
                pagesAdapter.setLoadingComplete(true);
                
                Toast.makeText(QuranPagesActivity.this, 
                    "All " + allPages.size() + " pages loaded successfully!", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private QuranPageModel fetchPageData(int pageNumber) {
        try {
            String apiUrl = "http://api.alquran.cloud/v1/page/" + pageNumber + "/quran-simple";
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            
            if (conn.getResponseCode() == 200) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();
                conn.disconnect();
                
                JSONObject json = new JSONObject(sb.toString());
                JSONObject data = json.getJSONObject("data");
                JSONArray ayahs = data.getJSONArray("ayahs");
                
                QuranPageModel page = new QuranPageModel();
                page.setPageNumber(pageNumber);
                page.setAyahs(new ArrayList<>());
                
                for (int i = 0; i < ayahs.length(); i++) {
                    JSONObject ayah = ayahs.getJSONObject(i);
                    QuranAyahModel ayahModel = new QuranAyahModel();
                    ayahModel.setText(ayah.getString("text"));
                    ayahModel.setNumber(ayah.getInt("number"));
                    ayahModel.setSurahNumber(ayah.getJSONObject("surah").getInt("number"));
                    ayahModel.setNumberInSurah(ayah.getInt("numberInSurah"));
                    page.getAyahs().add(ayahModel);
                }
                
                return page;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching page " + pageNumber, e);
        }
        return null;
    }
    
    private void showPageDetails(QuranPageModel page) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Page " + page.getPageNumber());
        
        StringBuilder content = new StringBuilder();
        content.append("Total Ayahs: ").append(page.getAyahs().size()).append("\n\n");
        
        for (int i = 0; i < Math.min(3, page.getAyahs().size()); i++) {
            QuranAyahModel ayah = page.getAyahs().get(i);
            content.append("Surah ").append(ayah.getSurahNumber())
                   .append(", Ayah ").append(ayah.getNumberInSurah())
                   .append(":\n")
                   .append(ayah.getText().substring(0, Math.min(100, ayah.getText().length())))
                   .append("...\n\n");
        }
        
        if (page.getAyahs().size() > 3) {
            content.append("... and ").append(page.getAyahs().size() - 3).append(" more ayahs");
        }
        
        builder.setMessage(content.toString());
        builder.setPositiveButton("Play Audio", (dialog, which) -> playPageAudio(page));
        builder.setNegativeButton("Close", null);
        builder.show();
    }
    
    private void playPageAudio(QuranPageModel page) {
        // Stop any current playback
        stopCurrentPlayback();
        
        currentPageNumber = page.getPageNumber();
        currentPageAyatAudios.clear();
        currentAyahIndex = 0;
        isPlaybackComplete = false;
        
        // Clear previous highlights and set playing page
        clearAllHighlights();
        pagesAdapter.setPlayingPage(currentPageNumber);
        
        // Collect audio URLs for all ayahs in this page using smart audio manager
        for (QuranAyahModel ayah : page.getAyahs()) {
            String audioUrl = audioManager.getAudioUrl(ayah.getNumber());
            currentPageAyatAudios.add(audioUrl);
            
            // Log whether audio is local or streaming
            if (audioManager.isAudioLocal(ayah.getNumber())) {
                Log.d(TAG, "Using local audio for ayah " + ayah.getNumber());
            } else {
                Log.d(TAG, "Using streaming audio for ayah " + ayah.getNumber());
            }
        }
        
        if (!currentPageAyatAudios.isEmpty()) {
            btnPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);
            playbackProgress.setVisibility(View.VISIBLE);
            seekBar.setVisibility(View.GONE);
            tvPlaybackStatus.setText("Loading audio for Page " + page.getPageNumber() + "...");
            isPlaying = true;
            playNextAyah();
        } else {
            Toast.makeText(this, "No audio available for this page", Toast.LENGTH_SHORT).show();
            resetAudioState();
        }
    }
    
    private void playNextAyah() {
        if (currentAyahIndex >= currentPageAyatAudios.size()) {
            finishPlayback();
            return;
        }
        
        String audioApiUrl = currentPageAyatAudios.get(currentAyahIndex);
        
        new Thread(() -> {
            try {
                // Fetch audio URL from API
                URL url = new URL(audioApiUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                
                if (conn.getResponseCode() == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();
                    conn.disconnect();
                    
                    JSONObject json = new JSONObject(sb.toString());
                    String audioUrl = json.getJSONObject("data").optString("audio", null);
                    
                    if (audioUrl != null && !audioUrl.isEmpty()) {
                        runOnUiThread(() -> playAudioFromUrl(audioUrl));
                    } else {
                        runOnUiThread(() -> {
                            currentAyahIndex++;
                            playNextAyah();
                        });
                    }
                } else {
                    runOnUiThread(() -> {
                        currentAyahIndex++;
                        playNextAyah();
                    });
                }
            } catch (Exception e) {
                Log.e(TAG, "Error fetching audio", e);
                runOnUiThread(() -> {
                    currentAyahIndex++;
                    playNextAyah();
                });
            }
        }).start();
    }
    
    private void playAudioFromUrl(String audioUrl) {
        try {
            // Release previous MediaPlayer instance
            if (mediaPlayer != null) {
                mediaPlayer.release();
                mediaPlayer = null;
            }
            
            // Check if we should continue playing
            if (!isPlaying || isPlaybackComplete) {
                return;
            }
            
            isPreparing = true;
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(audioUrl);
            
            mediaPlayer.setOnPreparedListener(mp -> {
                if (!isPlaying || isPlaybackComplete) {
                    mp.release();
                    return;
                }
                
                isPreparing = false;
                mp.start();
                btnPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);
                tvPlaybackStatus.setText("Playing Page " + currentPageNumber + " - Ayah " + (currentAyahIndex + 1));
                seekBar.setVisibility(View.VISIBLE);
                playbackProgress.setVisibility(View.GONE);
                tvTotalTime.setText(formatTime(mp.getDuration()));
                
                // Clear previous highlights and highlight current ayah
                clearAllHighlights();
                highlightCurrentAyah();
                
                startSeekBarUpdate();
            });
            
            mediaPlayer.setOnCompletionListener(mp -> {
                if (isPlaying && !isPlaybackComplete) {
                    currentAyahIndex++;
                    playNextAyah();
                }
            });
            
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Log.e(TAG, "MediaPlayer error: " + what + ", " + extra);
                isPreparing = false;
                
                // Show error message to user
                runOnUiThread(() -> {
                    tvPlaybackStatus.setText("Audio error, skipping to next ayah...");
                });
                
                // Try next ayah after a short delay
                mainHandler.postDelayed(() -> {
                    if (isPlaying && !isPlaybackComplete) {
                        currentAyahIndex++;
                        playNextAyah();
                    }
                }, 1000);
                
                return true;
            });
            
            mediaPlayer.prepareAsync();
            
        } catch (Exception e) {
            Log.e(TAG, "Error setting up audio playback", e);
            isPreparing = false;
            
            runOnUiThread(() -> {
                tvPlaybackStatus.setText("Failed to load audio, skipping...");
            });
            
            // Try next ayah after a short delay
            mainHandler.postDelayed(() -> {
                if (isPlaying && !isPlaybackComplete) {
                    currentAyahIndex++;
                    playNextAyah();
                }
            }, 1000);
        }
    }
    
    private void handlePlayPause() {
        if (mediaPlayer != null && !isPreparing) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    isPlaying = false;
                    btnPlayPause.setImageResource(R.drawable.ic_baseline_play_arrow_24);
                    tvPlaybackStatus.setText("Paused - Page " + currentPageNumber + " - Ayah " + (currentAyahIndex + 1));
                    stopSeekBarUpdate();
                } else {
                    mediaPlayer.start();
                    isPlaying = true;
                    btnPlayPause.setImageResource(R.drawable.ic_baseline_pause_24);
                    tvPlaybackStatus.setText("Playing Page " + currentPageNumber + " - Ayah " + (currentAyahIndex + 1));
                    startSeekBarUpdate();
                }
            } catch (IllegalStateException e) {
                Log.e(TAG, "MediaPlayer in invalid state", e);
                resetAudioState();
                Toast.makeText(this, "Audio playback error. Please try again.", Toast.LENGTH_SHORT).show();
            }
        } else if (isPreparing) {
            Toast.makeText(this, "Audio is loading, please wait...", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "No audio loaded", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void finishPlayback() {
        isPlaybackComplete = true;
        isPlaying = false;
        isPreparing = false;
        
        tvPlaybackStatus.setText("Playback completed for Page " + currentPageNumber);
        btnPlayPause.setImageResource(R.drawable.ic_baseline_play_arrow_24);
        seekBar.setVisibility(View.GONE);
        playbackProgress.setVisibility(View.GONE);
        stopSeekBarUpdate();
        
        // Clear all highlights
        clearAllHighlights();
        
        // Update adapter to show play buttons instead of pause
        pagesAdapter.setPlayingPage(-1);
        
        // Reset audio state
        currentAyahIndex = 0;
        currentPageAyatAudios.clear();
        
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        
        // Hide status after 3 seconds
        new Handler().postDelayed(() -> tvPlaybackStatus.setText(""), 3000);
    }
    
    private void stopCurrentPlayback() {
        isPlaying = false;
        isPreparing = false;
        isPlaybackComplete = true;
        
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (IllegalStateException e) {
                Log.e(TAG, "Error stopping MediaPlayer", e);
            }
            mediaPlayer = null;
        }
        
        stopSeekBarUpdate();
        pagesAdapter.setPlayingPage(-1);
        clearAllHighlights();
    }
    
    private void resetAudioState() {
        isPlaying = false;
        isPreparing = false;
        isPlaybackComplete = false;
        currentAyahIndex = 0;
        currentPageAyatAudios.clear();
        
        btnPlayPause.setImageResource(R.drawable.ic_baseline_play_arrow_24);
        tvPlaybackStatus.setText("Ready");
        seekBar.setVisibility(View.GONE);
        playbackProgress.setVisibility(View.GONE);
        tvCurrentTime.setText("0:00");
        tvTotalTime.setText("0:00");
        
        stopSeekBarUpdate();
        pagesAdapter.setPlayingPage(-1);
        clearAllHighlights();
        
        if (mediaPlayer != null) {
            try {
                mediaPlayer.release();
            } catch (Exception e) {
                Log.e(TAG, "Error releasing MediaPlayer", e);
            }
            mediaPlayer = null;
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
                    int currentPosition = mediaPlayer.getCurrentPosition();
                    seekBar.setProgress(currentPosition);
                    tvCurrentTime.setText(formatTime(currentPosition));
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
    
    // Method to highlight current ayah being played
    private void highlightCurrentAyah() {
        // Use adapter method to highlight ayah, which will work even if ViewHolder is not visible
        pagesAdapter.highlightAyahInPage(currentPageNumber, currentAyahIndex);
        
        // Scroll to the current page if it's not visible
        scrollToCurrentPage();
    }
    
    private void scrollToCurrentPage() {
        // Find the position of the current page in the list
        for (int i = 0; i < pagesList.size(); i++) {
            QuranPageModel page = pagesList.get(i);
            if (page.getPageNumber() == currentPageNumber) {
                // Check if the page is currently visible
                LinearLayoutManager layoutManager = (LinearLayoutManager) rvQuranPages.getLayoutManager();
                if (layoutManager != null) {
                    int firstVisible = layoutManager.findFirstVisibleItemPosition();
                    int lastVisible = layoutManager.findLastVisibleItemPosition();
                    
                    // If current page is not visible, scroll to it
                    if (i < firstVisible || i > lastVisible) {
                        rvQuranPages.smoothScrollToPosition(i);
                    }
                }
                break;
            }
        }
    }
    
    // Method to clear all highlights
    private void clearAllHighlights() {
        if (pagesAdapter != null) {
            pagesAdapter.clearAllHighlights();
        }
    }
    
    // Method to show audio info
    private void showAudioInfo() {
        int localAudioCount = audioManager.getLocalAudioCount();
        String reciterName = audioManager.getReciterName();
        
        Toast.makeText(this, 
            "Audio Ready!\n" + 
            "Local files: " + localAudioCount + " ayahs\n" + 
            "Reciter: " + reciterName + "\n" +
            "Other ayahs will stream automatically", 
            Toast.LENGTH_LONG).show();
        
        Log.d(TAG, "Audio system initialized with " + localAudioCount + " local files");
    }
    


    @Override
    protected void onDestroy() {
        super.onDestroy();
        
        // Stop current playback and clean up
        stopCurrentPlayback();
        
        // Stop any running handlers
        if (mainHandler != null) {
            mainHandler.removeCallbacksAndMessages(null);
        }
        if (seekHandler != null) {
            seekHandler.removeCallbacksAndMessages(null);
        }
        
        // Clear all state
        currentPageAyatAudios.clear();
        pagesList.clear();
        
        if (dataManager != null) {
            dataManager.shutdown();
        }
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