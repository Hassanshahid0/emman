package com.demo.islamicprayer_finasal.SearchVerse;

public class QuranVerse {
    public String text;
    public String surahName;
    public int ayahNumber;
    public int surahNumber;

    public QuranVerse(String text, String surahName, int ayahNumber, int surahNumber) {
        this.text = text;
        this.surahName = surahName;
        this.ayahNumber = ayahNumber;
        this.surahNumber = surahNumber;
    }
}