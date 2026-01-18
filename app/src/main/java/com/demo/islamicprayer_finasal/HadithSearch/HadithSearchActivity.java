package com.demo.islamicprayer_finasal.HadithSearch;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.BackgroundColorSpan;
import android.text.style.ClickableSpan;
import android.view.View;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.demo.islamicprayer_finasal.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import okhttp3.OkHttpClient;
import java.util.concurrent.TimeUnit;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class


HadithSearchActivity extends AppCompatActivity {

    private static final String BASE_URL = "https://hadithapi.com/";
    private static final String API_KEY = "$2y$10$IdVh8Yljr9MDVarUUTnGJOvFroQBK90s302XHNv9wnDjuy8TYPivu";

    private EditText editTextKeyword;
    private Button buttonSearch;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView emptyView;

    private HadithApiService apiService;
    private HadithAdapter adapter;
    private int currentPage = 1;
    private boolean isLoading = false;
    private String lastQuery = null;

    private String readJsonFromAsset(String fileName) {
        String json = null;
        try {
            InputStream is = getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hadith_search);

        editTextKeyword = findViewById(R.id.editTextKeyword);
        buttonSearch = findViewById(R.id.buttonSearch);
        recyclerView = findViewById(R.id.recyclerViewResults);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HadithAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        initApi();
        setupSearch();
        setupPagination();
    }

    private void initApi() {
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .retryOnConnectionFailure(true)
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
        apiService = retrofit.create(HadithApiService.class);
    }

    private void setupSearch() {
        buttonSearch.setOnClickListener(v -> {
            String keyword = editTextKeyword.getText().toString().trim();
            if (TextUtils.isEmpty(keyword)) {
                Toast.makeText(this, "Enter a keyword", Toast.LENGTH_SHORT).show();
                return;
            }
            lastQuery = keyword;
            currentPage = 1;
            adapter.items.clear();
            adapter.notifyDataSetChanged();
            fetchHadiths(keyword, currentPage, true);
        });
    }

    private void setupPagination() {
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                if (dy <= 0) return;
                LinearLayoutManager lm = (LinearLayoutManager) recyclerView.getLayoutManager();
                int total = lm.getItemCount();
                int lastVisible = lm.findLastVisibleItemPosition();
                if (!isLoading && lastVisible >= total - 4 && lastQuery != null) {
                    fetchHadiths(lastQuery, currentPage + 1, false);
                }
            }
        });
    }

    private void fetchHadiths(String keyword, int page, boolean showSpinner) {
        isLoading = true;
        if (showSpinner) {
            progressBar.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }

        // Read from local JSON file instead of API call
        String jsonString = readJsonFromAsset("hadith_api_response.json"); // Assuming the file is in the assets folder
        if (jsonString != null) {
            try {
                Gson gson = new Gson();
                HadithResponse response = gson.fromJson(jsonString, HadithResponse.class);
                if (response != null && response.hadiths != null) {
                    List<HadithResponse.Hadith> data = response.hadiths.data;
                    if (page == 1 && (data == null || data.isEmpty())) {
                        emptyView.setVisibility(View.VISIBLE);
                        emptyView.setText("No results found");
                    }
                    if (data != null) {
                        int start = adapter.items.size();
                        adapter.items.addAll(data);
                        adapter.notifyItemRangeInserted(start, data.size());
                        currentPage = page;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error parsing local JSON", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Local JSON file not found or empty", Toast.LENGTH_SHORT).show();
        }

        isLoading = false;
        progressBar.setVisibility(View.GONE);
    }

    private void fetchHadithsRaw(String keyword, int page) {
        Call<String> raw = apiService.getHadithsRaw(API_KEY, keyword, page, 25);
        raw.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                isLoading = false;
                progressBar.setVisibility(View.GONE);
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(HadithSearchActivity.this, "Failed to load", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    com.google.gson.JsonParser parser = new com.google.gson.JsonParser();
                    com.google.gson.JsonElement root = parser.parse(response.body());
                    if (root.isJsonObject()) {
                        com.google.gson.JsonObject obj = root.getAsJsonObject();
                        com.google.gson.JsonObject hadiths = obj.getAsJsonObject("hadiths");
                        if (hadiths != null) {
                            com.google.gson.JsonArray dataArr = hadiths.getAsJsonArray("data");
                            if (dataArr != null) {
                                int start = adapter.items.size();
                                for (int i = 0; i < dataArr.size(); i++) {
                                    com.google.gson.JsonObject hObj = dataArr.get(i).getAsJsonObject();
                                    HadithResponse.Hadith h = new HadithResponse.Hadith();
                                    h.id = hObj.has("id") ? hObj.get("id").getAsInt() : 0;
                                    h.hadithNumber = hObj.has("hadithNumber") ? safeString(hObj.get("hadithNumber")) : null;
                                    h.englishNarrator = hObj.has("englishNarrator") ? safeString(hObj.get("englishNarrator")) : null;
                                    h.hadithEnglish = hObj.has("hadithEnglish") ? safeString(hObj.get("hadithEnglish")) : null;
                                    h.hadithUrdu = hObj.has("hadithUrdu") ? safeString(hObj.get("hadithUrdu")) : null;
                                    if (hObj.has("book") && hObj.get("book").isJsonObject()) {
                                        HadithResponse.Hadith.Book book = new HadithResponse.Hadith.Book();
                                        com.google.gson.JsonObject b = hObj.getAsJsonObject("book");
                                        book.id = b.has("id") ? b.get("id").getAsInt() : 0;
                                        book.bookName = b.has("bookName") ? safeString(b.get("bookName")) : null;
                                        book.writerName = b.has("writerName") ? safeString(b.get("writerName")) : null;
                                        book.bookSlug = b.has("bookSlug") ? safeString(b.get("bookSlug")) : null;
                                        h.book = book;
                                    }
                                    if (hObj.has("chapter") && hObj.get("chapter").isJsonObject()) {
                                        HadithResponse.Hadith.Chapter ch = new HadithResponse.Hadith.Chapter();
                                        com.google.gson.JsonObject c = hObj.getAsJsonObject("chapter");
                                        ch.id = c.has("id") ? c.get("id").getAsInt() : 0;
                                        ch.chapterNumber = c.has("chapterNumber") ? safeString(c.get("chapterNumber")) : null;
                                        ch.chapterEnglish = c.has("chapterEnglish") ? safeString(c.get("chapterEnglish")) : null;
                                        ch.bookSlug = c.has("bookSlug") ? safeString(c.get("bookSlug")) : null;
                                        h.chapter = ch;
                                    }
                                    adapter.items.add(h);
                                }
                                if (start == 0 && adapter.items.isEmpty()) {
                                    emptyView.setVisibility(View.VISIBLE);
                                    emptyView.setText("No results found");
                                }
                                adapter.notifyItemRangeInserted(start, adapter.items.size() - start);
                                currentPage = page;
                            }
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    Toast.makeText(HadithSearchActivity.this, "Parse error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                isLoading = false;
                progressBar.setVisibility(View.GONE);
                Toast.makeText(HadithSearchActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String safeString(com.google.gson.JsonElement el) {
        try {
            if (el == null || el.isJsonNull()) return null;
            if (el.isJsonPrimitive()) return el.getAsString();
            return el.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private void showHadithDialog(HadithResponse.Hadith hadith, String keyword) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        String title = (hadith.book != null ? hadith.book.bookName : "Hadith") +
                (hadith.chapter != null ? (" - " + hadith.chapter.chapterEnglish) : "");
        builder.setTitle(title);

        ScrollView scroll = new ScrollView(this);
        TextView content = new TextView(this);
        content.setTextSize(18);
        content.setLineSpacing(0, 1.3f);
        content.setPadding(32, 24, 32, 24);

        String english = hadith.hadithEnglish != null ? hadith.hadithEnglish : "";
        if (!TextUtils.isEmpty(keyword)) {
            SpannableStringBuilder spannable = new SpannableStringBuilder(english);
            String lowerText = english.toLowerCase(Locale.ROOT);
            String lowerKeyword = keyword.toLowerCase(Locale.ROOT);
            int start = 0;
            while ((start = lowerText.indexOf(lowerKeyword, start)) != -1) {
                int end = start + keyword.length();
                spannable.setSpan(new BackgroundColorSpan(Color.YELLOW), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                start = end;
            }
            content.setText(spannable);
        } else {
            content.setText(english);
        }

        Button playPause = new Button(this);
        playPause.setText("Play");

        TextToSpeech tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
//                tts.setLanguage(Locale.ENGLISH);
                playPause.setEnabled(true);
            } else {
                playPause.setEnabled(false);
                Toast.makeText(this, "TTS not available", Toast.LENGTH_SHORT).show();
            }
        });

        playPause.setOnClickListener(v -> {
            if (tts.isSpeaking()) {
                tts.stop();
                playPause.setText("Play");
            } else {
                tts.speak(english, TextToSpeech.QUEUE_FLUSH, null, "hadith_tts");
                playPause.setText("Pause");
            }
        });

        // Container for dialog
        ScrollView container = new ScrollView(this);
        container.addView(content);

        builder.setView(container);
        builder.setPositiveButton("Close", (d, w) -> {});
        builder.setNegativeButton("Play/Pause", (d, w) -> {});

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(di -> {
            // Replace negative button with our TTS button
            Button neg = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            neg.setOnClickListener(v -> playPause.performClick());
        });
        dialog.setOnDismissListener(d -> {
            if (tts != null) {
                tts.stop();
                tts.shutdown();
            }
        });
        dialog.show();
    }

    private class HadithAdapter extends RecyclerView.Adapter<HadithAdapter.ViewHolder> {
        List<HadithResponse.Hadith> items;

        HadithAdapter(List<HadithResponse.Hadith> items) {
            this.items = items;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hadith, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            HadithResponse.Hadith h = items.get(position);
            String text = h.hadithEnglish != null ? h.hadithEnglish : "";
            String keyword = lastQuery != null ? lastQuery : "";
            if (TextUtils.isEmpty(keyword)) {
                holder.textHadith.setText(text);
                holder.textHadith.setMovementMethod(null);
            } else {
                SpannableStringBuilder spannable = new SpannableStringBuilder(text);
                String lowerText = text.toLowerCase(Locale.ROOT);
                String lowerKeyword = keyword.toLowerCase(Locale.ROOT);
                int start = 0;
                while ((start = lowerText.indexOf(lowerKeyword, start)) != -1) {
                    int end = start + keyword.length();
                    int s = start;
                    int e = end;
                    spannable.setSpan(new BackgroundColorSpan(Color.YELLOW), s, e, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    spannable.setSpan(new ClickableSpan() {
                        @Override
                        public void onClick(View widget) {
                            // Open full hadith when highlighted word clicked
                            showHadithDialog(h, keyword);
                        }
                    }, s, e, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    start = end;
                }
                holder.textHadith.setText(spannable);
                holder.textHadith.setMovementMethod(LinkMovementMethod.getInstance());
            }

            String meta = "#" + (h.hadithNumber != null ? h.hadithNumber : String.valueOf(h.id)) +
                    (h.book != null ? (" • " + h.book.bookName) : "") +
                    (h.chapter != null ? (" • " + h.chapter.chapterEnglish) : "");
            holder.textMeta.setText(meta);

            holder.itemView.setOnClickListener(v -> showHadithDialog(h, lastQuery));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView textHadith;
            TextView textMeta;

            ViewHolder(View itemView) {
                super(itemView);
                textHadith = itemView.findViewById(R.id.textHadith);
                textMeta = itemView.findViewById(R.id.textMeta);
            }
        }
    }
}


