package com.demo.islamicprayer_finasal;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;
import org.json.JSONObject;
import java.io.InputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class QuranAudioManager {
    private static final String TAG = "QuranAudioManager";
    private Context context;
    private JSONObject audioMapping;
    private Map<String, String> localAudioCache;
    
    public QuranAudioManager(Context context) {
        this.context = context;
        this.localAudioCache = new HashMap<>();
        loadAudioMapping();
        buildLocalAudioCache();
    }
    
    private void loadAudioMapping() {
        try {
            AssetManager assetManager = context.getAssets();
            InputStream inputStream = assetManager.open("quran_audio/audio_mapping.json");
            int size = inputStream.available();
            byte[] buffer = new byte[size];
            inputStream.read(buffer);
            inputStream.close();
            String json = new String(buffer, "UTF-8");
            audioMapping = new JSONObject(json);
        } catch (IOException | org.json.JSONException e) {
            Log.e(TAG, "Error loading audio mapping", e);
        }
    }
    
    private void buildLocalAudioCache() {
        try {
            AssetManager assetManager = context.getAssets();
            
            // Check Surah 1 (Al-Fatiha)
            String[] surah1Files = assetManager.list("quran_audio/surah_1");
            if (surah1Files != null) {
                for (String file : surah1Files) {
                    if (file.endsWith(".mp3")) {
                        String ayahNumber = file.replace(".mp3", "");
                        localAudioCache.put(ayahNumber, "file:///android_asset/quran_audio/surah_1/" + file);
                    }
                }
            }
            
            // Check Surah 112 (Al-Ikhlas)
            String[] surah112Files = assetManager.list("quran_audio/surah_112");
            if (surah112Files != null) {
                for (String file : surah112Files) {
                    if (file.endsWith(".mp3")) {
                        String ayahNumber = file.replace(".mp3", "");
                        localAudioCache.put(ayahNumber, "file:///android_asset/quran_audio/surah_112/" + file);
                    }
                }
            }
            
            Log.d(TAG, "Local audio cache built with " + localAudioCache.size() + " files");
        } catch (IOException e) {
            Log.e(TAG, "Error building local audio cache", e);
        }
    }
    
    public String getAudioUrl(int globalAyahNumber) {
        String ayahKey = String.valueOf(globalAyahNumber);
        
        // First, check if we have it locally
        if (localAudioCache.containsKey(ayahKey)) {
            Log.d(TAG, "Using local audio for ayah " + globalAyahNumber);
            return localAudioCache.get(ayahKey);
        }
        
        // If not local, return streaming URL
        String streamingUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/" + globalAyahNumber + ".mp3";
        Log.d(TAG, "Using streaming audio for ayah " + globalAyahNumber + ": " + streamingUrl);
        return streamingUrl;
    }
    
    public boolean isAudioLocal(int globalAyahNumber) {
        return localAudioCache.containsKey(String.valueOf(globalAyahNumber));
    }
    
    public int getLocalAudioCount() {
        return localAudioCache.size();
    }
    
    public String getReciterName() {
        try {
            if (audioMapping != null && audioMapping.has("audio_config")) {
                JSONObject config = audioMapping.getJSONObject("audio_config");
                return config.optString("reciter", "Mishary Rashid Alafasy");
            }
        } catch (org.json.JSONException e) {
            Log.e(TAG, "Error getting reciter name", e);
        }
        return "Mishary Rashid Alafasy";
    }
}