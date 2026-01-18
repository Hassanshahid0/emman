package com.demo.islamicprayer_finasal;

public class QuranAyahModel {
    private String text;
    private int number;
    private int surahNumber;
    private int numberInSurah;
    
    public QuranAyahModel() {
    }
    
    public QuranAyahModel(String text, int number, int surahNumber, int numberInSurah) {
        this.text = text;
        this.number = number;
        this.surahNumber = surahNumber;
        this.numberInSurah = numberInSurah;
    }
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    public int getNumber() {
        return number;
    }
    
    public void setNumber(int number) {
        this.number = number;
    }
    
    public int getSurahNumber() {
        return surahNumber;
    }
    
    public void setSurahNumber(int surahNumber) {
        this.surahNumber = surahNumber;
    }
    
    public int getNumberInSurah() {
        return numberInSurah;
    }
    
    public void setNumberInSurah(int numberInSurah) {
        this.numberInSurah = numberInSurah;
    }
    
    public String getAyahReference() {
        return surahNumber + ":" + numberInSurah;
    }
}