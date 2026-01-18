package com.demo.islamicprayer_finasal.SearchVerse;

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

public class QuranSearchActivity extends AppCompatActivity {

    private EditText editTextKeyword;
    private Spinner spinnerEdition;
    private Button buttonSelectSurah, buttonSearch;
    private RecyclerView recyclerView;
    private VerseAdapter adapter;

    private QuranApiService apiService;
    private List<Integer> selectedSurahs = new ArrayList<>();
    private String[] editionIdentifiers = {
            "ur.ahmedali",
            "en.pickthall",
            "en.sahih",
            "en.yusufali"
    };
    private String[] editionNames = {
            "Urdu (Ahmed Ali)",
            "English (Pickthall)",
            "English (Saheeh)",
            "English (Yusuf Ali)"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quran_search);

        initViews();
        setupRecyclerView();
        setupEditionSpinner();
        setupSurahSelector();
        initApi();
        setupSearch();
    }

    private void initViews() {
        editTextKeyword = findViewById(R.id.editTextKeyword);
        spinnerEdition = findViewById(R.id.spinnerEdition);
        buttonSelectSurah = findViewById(R.id.buttonSelectSurah);
        buttonSearch = findViewById(R.id.buttonSearch);
        recyclerView = findViewById(R.id.recyclerViewResults);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupEditionSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, editionNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEdition.setAdapter(adapter);
    }

    private void setupSurahSelector() {
        buttonSelectSurah.setOnClickListener(v -> showSurahDialog());
    }

    private void showSurahDialog() {
        boolean[] checked = new boolean[114];
        for (int i = 0; i < 114; i++) {
            checked[i] = selectedSurahs.contains(i + 1);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Surahs (Optional)")
                .setMultiChoiceItems(getSurahNames(), checked, (dialog, which, isChecked) -> {
                    if (isChecked) {
                        selectedSurahs.add(which + 1);
                    } else {
                        selectedSurahs.remove(Integer.valueOf(which + 1));
                    }
                })
                .setPositiveButton("OK", (dialog, which) -> {})
                .show();
    }

    private String[] getSurahNames() {
        String[] names = new String[114];
        for (int i = 0; i < 114; i++) {
            names[i] = (i + 1) + ". Surah " + (i + 1);
        }
        return names;
    }

    private void initApi() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.alquran.cloud/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(QuranApiService.class);
    }

    private void setupSearch() {
        buttonSearch.setOnClickListener(v -> {
            String keyword = editTextKeyword.getText().toString().trim();
            if (keyword.isEmpty()) {
                Toast.makeText(this, "Enter a keyword", Toast.LENGTH_SHORT).show();
                return;
            }

            int editionIndex = spinnerEdition.getSelectedItemPosition();
            String edition = editionIdentifiers[editionIndex];

            Call<SearchResponse> call = apiService.searchQuran(keyword, edition);
            call.enqueue(new Callback<SearchResponse>() {
                @Override
                public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                        List<QuranVerse> all = new ArrayList<>();
                        for (SearchResponse.Match match : response.body().data.matches) {
                            all.add(new QuranVerse(
                                    match.text,
                                    match.surah.name,
                                    match.numberInSurah,
                                    match.surah.number
                            ));
                        }

                        List<QuranVerse> filtered;
                        if (selectedSurahs.isEmpty()) {
                            filtered = all;
                        } else {
                            filtered = new ArrayList<>();
                            for (QuranVerse verse : all) {
                                if (selectedSurahs.contains(verse.surahNumber)) {
                                    filtered.add(verse);
                                }
                            }
                        }

                        adapter = new VerseAdapter(filtered, keyword);
                        recyclerView.setAdapter(adapter);
                    } else {
                        Toast.makeText(QuranSearchActivity.this, "No results found", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<SearchResponse> call, Throwable t) {
                    Toast.makeText(QuranSearchActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void showVersePopup(QuranVerse verse, String keyword) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(verse.surahName + " (" + verse.surahNumber + ":" + verse.verseNumber + ")");

        ScrollView scroll = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(32, 24, 32, 24);

        // Arabic text
        TextView arabicTextView = new TextView(this);
        arabicTextView.setTextSize(22);
        arabicTextView.setLineSpacing(0, 1.4f);
        arabicTextView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
        arabicTextView.setText("Loading Arabic...");
        container.addView(arabicTextView);

        // Translation
        TextView translationTextView = new TextView(this);
        translationTextView.setTextSize(18);
        translationTextView.setLineSpacing(0, 1.3f);
        translationTextView.setPadding(0, 24, 0, 24);
        translationTextView.setText("Loading translation...");
        container.addView(translationTextView);

        // Audio controls
        LinearLayout audioLayout = new LinearLayout(this);
        audioLayout.setOrientation(LinearLayout.HORIZONTAL);
        audioLayout.setPadding(0, 16, 0, 0);

        ProgressBar audioLoader = new ProgressBar(this);
        audioLoader.setIndeterminate(true);
        audioLoader.setVisibility(View.GONE);

        Button playPauseBtn = new Button(this);
        playPauseBtn.setText("Play");
        playPauseBtn.setEnabled(false);

        SeekBar seekBar = new SeekBar(this);
        seekBar.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        audioLayout.addView(audioLoader);
        audioLayout.addView(playPauseBtn);
        audioLayout.addView(seekBar);
        container.addView(audioLayout);

        scroll.addView(container);
        builder.setView(scroll);
        builder.setPositiveButton("Close", (d, w) -> {});

        AlertDialog dialog = builder.create();
        dialog.show();

        // Fetch Arabic + Audio in background
        new Thread(() -> {
            String arabicText = null;
            String audioUrl = null;

            try {
                String apiUrl = "https://api.alquran.cloud/v1/ayah/" + verse.surahNumber + ":" + verse.verseNumber + "/ar.alafasy";
                URL url = new URL(apiUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                    in.close();

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONObject data = jsonResponse.getJSONObject("data");
                    arabicText = data.getString("text");
                    audioUrl = data.optString("audio", null);
                    
                    // Log the audio URL for debugging
                    System.out.println("Audio URL received: " + audioUrl);
                    
                    // Validate audio URL
                    if (audioUrl != null && !audioUrl.trim().isEmpty() && !audioUrl.equals("null")) {
                        // Ensure the URL is properly formatted
                        if (!audioUrl.startsWith("http://") && !audioUrl.startsWith("https://")) {
                            audioUrl = "https://" + audioUrl;
                        }
                    } else {
                        audioUrl = null;
                        System.out.println("No valid audio URL found in API response");
                    }
                }
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }

            final String finalArabic = arabicText;
            final String finalAudioUrl = audioUrl;
            final String finalTranslation = verse.translationText;

            runOnUiThread(() -> {
                // Set Arabic
                arabicTextView.setText(finalArabic != null ? finalArabic : "❌ Failed to load Arabic");

                // Set translation with keyword highlight
                if (finalTranslation != null) {
                    if (keyword != null && !keyword.trim().isEmpty()) {
                        SpannableStringBuilder spannable = new SpannableStringBuilder(finalTranslation);
                        String lowerText = finalTranslation.toLowerCase(Locale.ROOT);
                        String lowerKeyword = keyword.toLowerCase(Locale.ROOT);
                        int start = 0;
                        while ((start = lowerText.indexOf(lowerKeyword, start)) != -1) {
                            int end = start + keyword.length();
                            spannable.setSpan(new BackgroundColorSpan(Color.YELLOW), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                            start = end;
                        }
                        translationTextView.setText(spannable);
                    } else {
                        translationTextView.setText(finalTranslation);
                    }
                } else {
                    translationTextView.setText("❌ Translation not available");
                }

                // Setup audio if available
                if (finalAudioUrl != null && !finalAudioUrl.isEmpty()) {
                    setupAudioPlayer(dialog, finalAudioUrl, playPauseBtn, seekBar, audioLoader);
                } else {
                    // Try alternative audio source
                    tryAlternativeAudioSource(dialog, verse, playPauseBtn, seekBar, audioLoader, translationTextView);
                }
            });
        }).start();
    }

    private void tryAlternativeAudioSource(
            AlertDialog dialog,
            QuranVerse verse,
            Button playPauseBtn,
            SeekBar seekBar,
            ProgressBar audioLoader,
            TextView translationTextView) {
        
        new Thread(() -> {
            String alternativeAudioUrl = null;
            
            try {
                // Try alternative API endpoint with different reciter
                String[] alternativeReciters = {"ar.husary", "ar.minshawi", "ar.sudais"};
                
                for (String reciter : alternativeReciters) {
                    String apiUrl = "https://api.alquran.cloud/v1/ayah/" + verse.surahNumber + ":" + verse.verseNumber + "/" + reciter;
                    URL url = new URL(apiUrl);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(3000);
                    conn.setReadTimeout(3000);

                    if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                        StringBuilder response = new StringBuilder();
                        String line;
                        while ((line = in.readLine()) != null) {
                            response.append(line);
                        }
                        in.close();

                        JSONObject jsonResponse = new JSONObject(response.toString());
                        JSONObject data = jsonResponse.getJSONObject("data");
                        String audioUrl = data.optString("audio", null);
                        
                        if (audioUrl != null && !audioUrl.trim().isEmpty() && !audioUrl.equals("null")) {
                            alternativeAudioUrl = audioUrl;
                            System.out.println("Alternative audio URL found: " + alternativeAudioUrl);
                            break;
                        }
                    }
                    conn.disconnect();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            final String finalAlternativeUrl = alternativeAudioUrl;
            
            runOnUiThread(() -> {
                if (finalAlternativeUrl != null && !finalAlternativeUrl.isEmpty()) {
                    setupAudioPlayer(dialog, finalAlternativeUrl, playPauseBtn, seekBar, audioLoader);
                } else {
                    playPauseBtn.setEnabled(false);
                    audioLoader.setVisibility(View.GONE);
                    translationTextView.append("\n\n(Audio not available for this verse)");
                }
            });
        }).start();
    }

    private void setupAudioPlayer(
            AlertDialog dialog,
            String audioUrl,
            Button playPauseBtn,
            SeekBar seekBar,
            ProgressBar audioLoader) {

        MediaPlayer mediaPlayer = new MediaPlayer();
        Handler handler = new Handler();

        try {
            audioLoader.setVisibility(View.VISIBLE);
            playPauseBtn.setEnabled(false);
            
            // Set audio stream type for media playback
            mediaPlayer.setAudioStreamType(android.media.AudioManager.STREAM_MUSIC);
            
            // Convert HTTP to HTTPS if needed for security
            String secureAudioUrl = audioUrl.replace("http://", "https://");
            
            mediaPlayer.setDataSource(secureAudioUrl);
            mediaPlayer.prepareAsync();

            mediaPlayer.setOnPreparedListener(mp -> {
                seekBar.setMax(mp.getDuration());
                audioLoader.setVisibility(View.GONE);
                playPauseBtn.setEnabled(true);
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                audioLoader.setVisibility(View.GONE);
                playPauseBtn.setEnabled(false);
                String errorMsg = "Audio error: " + what + ", extra: " + extra;
                Toast.makeText(this, "Audio playback failed. Please check your internet connection.", Toast.LENGTH_LONG).show();
                System.err.println(errorMsg);
                return true;
            });

            playPauseBtn.setOnClickListener(v -> {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    playPauseBtn.setText("Play");
                } else {
                    mediaPlayer.start();
                    playPauseBtn.setText("Pause");
                    updateSeekBar(handler, seekBar, mediaPlayer);
                }
            });

            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    if (fromUser && mediaPlayer != null) {
                        mediaPlayer.seekTo(progress);
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {}
            });

            dialog.setOnDismissListener(d -> {
                if (mediaPlayer != null) {
                    if (mediaPlayer.isPlaying()) {
                        mediaPlayer.stop();
                    }
                    mediaPlayer.release();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            audioLoader.setVisibility(View.GONE);
            playPauseBtn.setEnabled(false);
            Toast.makeText(this, "Failed to load audio", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateSeekBar(Handler handler, SeekBar seekBar, MediaPlayer player) {
        if (player != null && player.isPlaying()) {
            seekBar.setProgress(player.getCurrentPosition());
            handler.postDelayed(() -> updateSeekBar(handler, seekBar, player), 500);
        }
    }

    // --- Embedded Classes ---

    public static class QuranVerse {
        public String translationText;
        public String arabicText;
        public String surahName;
        public int verseNumber;
        public int surahNumber;
        public String audioUrl;

        // Constructor used during search (only translation available)
        public QuranVerse(String translationText, String surahName, int verseNumber, int surahNumber) {
            this.translationText = translationText;
            this.surahName = surahName;
            this.verseNumber = verseNumber;
            this.surahNumber = surahNumber;
        }
    }

    private class VerseAdapter extends RecyclerView.Adapter<VerseAdapter.ViewHolder> {

        private List<QuranVerse> verses;
        private String keyword;

        public VerseAdapter(List<QuranVerse> verses, String keyword) {
            this.verses = verses;
            this.keyword = keyword.trim();
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            LinearLayout container = new LinearLayout(parent.getContext());
            container.setOrientation(LinearLayout.VERTICAL);
            container.setPadding(16, 8, 16, 8);
            container.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView verseText = new TextView(parent.getContext());
            verseText.setTextSize(18);
            verseText.setLineSpacing(0, 1.2f);
            container.addView(verseText);

            TextView surahInfo = new TextView(parent.getContext());
            surahInfo.setTextSize(14);
            surahInfo.setTextColor(Color.GRAY);
            surahInfo.setPadding(0, 4, 0, 0);
            container.addView(surahInfo);

            return new ViewHolder(container, verseText, surahInfo);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            QuranVerse verse = verses.get(position);

            String text = verse.translationText != null ? verse.translationText : "";
            if (keyword.isEmpty()) {
                holder.verseText.setText(text);
            } else {
                SpannableStringBuilder spannable = new SpannableStringBuilder(text);
                String lowerText = text.toLowerCase(Locale.ROOT);
                String lowerKeyword = keyword.toLowerCase(Locale.ROOT);
                int start = 0;
                while ((start = lowerText.indexOf(lowerKeyword, start)) != -1) {
                    int end = start + keyword.length();
                    spannable.setSpan(
                            new BackgroundColorSpan(Color.YELLOW),
                            start, end,
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    );
                    start = end;
                }
                holder.verseText.setText(spannable);
            }

            holder.surahInfo.setText(verse.surahName + " (" + verse.surahNumber + ":" + verse.verseNumber + ")");

            holder.itemView.setOnClickListener(v -> showVersePopup(verse, keyword));
        }

        @Override
        public int getItemCount() {
            return verses.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView verseText;
            TextView surahInfo;

            ViewHolder(View itemView, TextView verseText, TextView surahInfo) {
                super(itemView);
                this.verseText = verseText;
                this.surahInfo = surahInfo;
            }
        }
    }
}