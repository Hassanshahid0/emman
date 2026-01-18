package com.demo.islamicprayer_finasal;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuranDataManager {
    private static final String TAG = "QuranDataManager";
    private static final String PREFS_NAME = "QuranData";
    private static final String KEY_DATA_DOWNLOADED = "data_downloaded";
    private static final String QURAN_FOLDER = "quran_pages";
    
    private Context context;
    private SharedPreferences prefs;
    private ExecutorService executor;
    
    public interface DataLoadListener {
        void onDataLoaded(List<QuranPageModel> pages);
        void onError(String error);
        void onProgress(int current, int total);
    }
    
    public interface ProgressiveDataLoadListener {
        void onPageLoaded(QuranPageModel page, int pageNumber, int total);
        void onError(String error);
        void onAllPagesLoaded(List<QuranPageModel> allPages);
    }
    
    public QuranDataManager(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.executor = Executors.newSingleThreadExecutor();
    }
    
    public boolean isDataDownloaded() {
        return prefs.getBoolean(KEY_DATA_DOWNLOADED, false);
    }
    
    public void loadAllPages(DataLoadListener listener) {
        if (isDataDownloaded()) {
            loadFromLocal(listener);
        } else {
            downloadAndSaveAllPages(listener);
        }
    }
    
    public void loadPagesProgressively(ProgressiveDataLoadListener listener) {
        if (isDataDownloaded()) {
            loadFromLocalProgressively(listener);
        } else {
            downloadAndSavePagesProgressively(listener);
        }
    }
    
    private void loadFromLocal(DataLoadListener listener) {
        executor.execute(() -> {
            try {
                List<QuranPageModel> pages = new ArrayList<>();
                File quranDir = new File(context.getFilesDir(), QURAN_FOLDER);
                
                for (int i = 1; i <= 604; i++) {
                    File pageFile = new File(quranDir, "page_" + i + ".json");
                    if (pageFile.exists()) {
                        String jsonContent = readFileContent(pageFile);
                        QuranPageModel page = parsePageFromJson(jsonContent, i);
                        if (page != null) {
                            pages.add(page);
                        }
                    }
                    
                    // Update progress
                    final int current = i;
                    if (listener != null) {
                        ((android.app.Activity) context).runOnUiThread(() -> 
                            listener.onProgress(current, 604));
                    }
                }
                
                if (listener != null) {
                    ((android.app.Activity) context).runOnUiThread(() -> 
                        listener.onDataLoaded(pages));
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Error loading from local storage", e);
                if (listener != null) {
                    ((android.app.Activity) context).runOnUiThread(() -> 
                        listener.onError("Error loading local data: " + e.getMessage()));
                }
            }
        });
    }
    
    private void downloadAndSaveAllPages(DataLoadListener listener) {
        executor.execute(() -> {
            try {
                File quranDir = new File(context.getFilesDir(), QURAN_FOLDER);
                if (!quranDir.exists()) {
                    quranDir.mkdirs();
                }
                
                List<QuranPageModel> pages = new ArrayList<>();
                
                for (int i = 1; i <= 604; i++) {
                    try {
                        // Download page data
                        String apiUrl = "http://api.alquran.cloud/v1/page/" + i + "/quran-simple";
                        String jsonResponse = downloadFromUrl(apiUrl);
                        
                        if (jsonResponse != null) {
                            // Save to local file
                            File pageFile = new File(quranDir, "page_" + i + ".json");
                            saveToFile(pageFile, jsonResponse);
                            
                            // Parse and add to list
                            QuranPageModel page = parsePageFromJson(jsonResponse, i);
                            if (page != null) {
                                pages.add(page);
                            }
                        }
                        
                        // Update progress
                        final int current = i;
                        if (listener != null) {
                            ((android.app.Activity) context).runOnUiThread(() -> 
                                listener.onProgress(current, 604));
                        }
                        
                        // Small delay to avoid overwhelming the API
                        Thread.sleep(100);
                        
                    } catch (Exception e) {
                        Log.e(TAG, "Error downloading page " + i, e);
                    }
                }
                
                // Mark as downloaded
                prefs.edit().putBoolean(KEY_DATA_DOWNLOADED, true).apply();
                
                if (listener != null) {
                    ((android.app.Activity) context).runOnUiThread(() -> 
                        listener.onDataLoaded(pages));
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Error downloading all pages", e);
                if (listener != null) {
                    ((android.app.Activity) context).runOnUiThread(() -> 
                        listener.onError("Error downloading data: " + e.getMessage()));
                }
            }
        });
    }
    
    private String downloadFromUrl(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        
        try {
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                InputStream inputStream = connection.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                StringBuilder response = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                
                reader.close();
                return response.toString();
            }
        } finally {
            connection.disconnect();
        }
        
        return null;
    }
    
    private void saveToFile(File file, String content) throws IOException {
        FileOutputStream fos = new FileOutputStream(file);
        fos.write(content.getBytes(StandardCharsets.UTF_8));
        fos.close();
    }
    
    private String readFileContent(File file) throws IOException {
        FileInputStream fis = new FileInputStream(file);
        BufferedReader reader = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8));
        StringBuilder content = new StringBuilder();
        String line;
        
        while ((line = reader.readLine()) != null) {
            content.append(line);
        }
        
        reader.close();
        return content.toString();
    }
    
    private QuranPageModel parsePageFromJson(String jsonString, int pageNumber) {
        try {
            JSONObject jsonObject = new JSONObject(jsonString);
            JSONObject data = jsonObject.getJSONObject("data");
            JSONArray ayahs = data.getJSONArray("ayahs");
            
            List<QuranAyahModel> ayahList = new ArrayList<>();
            
            for (int i = 0; i < ayahs.length(); i++) {
                JSONObject ayahJson = ayahs.getJSONObject(i);
                
                String text = ayahJson.getString("text");
                int ayahNumber = ayahJson.getInt("numberInSurah");
                int surahNumber = ayahJson.getJSONObject("surah").getInt("number");
                int ayahInQuran = ayahJson.getInt("number");
                
                QuranAyahModel ayah = new QuranAyahModel(text, ayahNumber, surahNumber, ayahInQuran);
                ayahList.add(ayah);
            }
            
            return new QuranPageModel(pageNumber, ayahList);
            
        } catch (Exception e) {
            Log.e(TAG, "Error parsing JSON for page " + pageNumber, e);
            return null;
        }
    }
    
    public void clearLocalData() {
        executor.execute(() -> {
            try {
                File quranDir = new File(context.getFilesDir(), QURAN_FOLDER);
                if (quranDir.exists()) {
                    File[] files = quranDir.listFiles();
                    if (files != null) {
                        for (File file : files) {
                            file.delete();
                        }
                    }
                    quranDir.delete();
                }
                prefs.edit().putBoolean(KEY_DATA_DOWNLOADED, false).apply();
            } catch (Exception e) {
                Log.e(TAG, "Error clearing local data", e);
            }
        });
    }
    
    public void shutdown() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
    
    private void loadFromLocalProgressively(ProgressiveDataLoadListener listener) {
        executor.execute(() -> {
            try {
                List<QuranPageModel> allPages = new ArrayList<>();
                File quranDir = new File(context.getFilesDir(), QURAN_FOLDER);
                
                for (int i = 1; i <= 604; i++) {
                    File pageFile = new File(quranDir, "page_" + i + ".json");
                    if (pageFile.exists()) {
                        String jsonContent = readFileContent(pageFile);
                        QuranPageModel page = parsePageFromJson(jsonContent, i);
                        if (page != null) {
                            allPages.add(page);
                            
                            // Notify immediately when each page is loaded
                            final int pageNumber = i;
                            final QuranPageModel loadedPage = page;
                            if (listener != null) {
                                ((android.app.Activity) context).runOnUiThread(() -> 
                                    listener.onPageLoaded(loadedPage, pageNumber, 604));
                            }
                        }
                    }
                    
                    // Small delay to make loading visible and avoid overwhelming UI
                    Thread.sleep(50);
                }
                
                // Notify when all pages are loaded
                if (listener != null) {
                    ((android.app.Activity) context).runOnUiThread(() -> 
                        listener.onAllPagesLoaded(allPages));
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Error loading from local storage progressively", e);
                if (listener != null) {
                    ((android.app.Activity) context).runOnUiThread(() -> 
                        listener.onError("Error loading local data: " + e.getMessage()));
                }
            }
        });
    }
    
    private void downloadAndSavePagesProgressively(ProgressiveDataLoadListener listener) {
        executor.execute(() -> {
            try {
                File quranDir = new File(context.getFilesDir(), QURAN_FOLDER);
                if (!quranDir.exists()) {
                    quranDir.mkdirs();
                }
                
                List<QuranPageModel> allPages = new ArrayList<>();
                
                for (int i = 1; i <= 604; i++) {
                    try {
                        // Download page data
                        String apiUrl = "http://api.alquran.cloud/v1/page/" + i + "/quran-simple";
                        String jsonResponse = downloadFromUrl(apiUrl);
                        
                        if (jsonResponse != null) {
                            // Save to local file
                            File pageFile = new File(quranDir, "page_" + i + ".json");
                            saveToFile(pageFile, jsonResponse);
                            
                            // Parse and add to list
                            QuranPageModel page = parsePageFromJson(jsonResponse, i);
                            if (page != null) {
                                allPages.add(page);
                                
                                // Notify immediately when each page is loaded
                                final int pageNumber = i;
                                final QuranPageModel loadedPage = page;
                                if (listener != null) {
                                    ((android.app.Activity) context).runOnUiThread(() -> 
                                        listener.onPageLoaded(loadedPage, pageNumber, 604));
                                }
                            }
                        }
                        
                        // Small delay to avoid overwhelming the API
                        Thread.sleep(100);
                        
                    } catch (Exception e) {
                        Log.e(TAG, "Error downloading page " + i, e);
                    }
                }
                
                // Mark as downloaded
                prefs.edit().putBoolean(KEY_DATA_DOWNLOADED, true).apply();
                
                // Notify when all pages are loaded
                if (listener != null) {
                    ((android.app.Activity) context).runOnUiThread(() -> 
                        listener.onAllPagesLoaded(allPages));
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Error downloading all pages progressively", e);
                if (listener != null) {
                    ((android.app.Activity) context).runOnUiThread(() -> 
                        listener.onError("Error downloading data: " + e.getMessage()));
                }
            }
        });
    }
}