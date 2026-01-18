package com.demo.islamicprayer_finasal;

import java.util.List;

public class QuranPageModel {
    private int pageNumber;
    private List<QuranAyahModel> ayahs;
    
    public QuranPageModel() {
    }
    
    public QuranPageModel(int pageNumber, List<QuranAyahModel> ayahs) {
        this.pageNumber = pageNumber;
        this.ayahs = ayahs;
    }
    
    public int getPageNumber() {
        return pageNumber;
    }
    
    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
    }
    
    public List<QuranAyahModel> getAyahs() {
        return ayahs;
    }
    
    public void setAyahs(List<QuranAyahModel> ayahs) {
        this.ayahs = ayahs;
    }
    
    public int getTotalAyahs() {
        return ayahs != null ? ayahs.size() : 0;
    }
    
    public String getFirstAyahText() {
        if (ayahs != null && !ayahs.isEmpty()) {
            String text = ayahs.get(0).getText();
            return text.length() > 100 ? text.substring(0, 100) + "..." : text;
        }
        return "";
    }
    
    public String getSurahInfo() {
        if (ayahs != null && !ayahs.isEmpty()) {
            QuranAyahModel firstAyah = ayahs.get(0);
            QuranAyahModel lastAyah = ayahs.get(ayahs.size() - 1);
            
            if (firstAyah.getSurahNumber() == lastAyah.getSurahNumber()) {
                return "Surah " + firstAyah.getSurahNumber();
            } else {
                return "Surah " + firstAyah.getSurahNumber() + " - " + lastAyah.getSurahNumber();
            }
        }
        return "";
    }
}