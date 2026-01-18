package com.demo.islamicprayer_finasal.HadithSearch;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class HadithResponse {
    @SerializedName("status")
    public int status;

    @SerializedName("message")
    public String message;

    @SerializedName("hadiths")
    public HadithPage hadiths;

    public static class HadithPage {
        @SerializedName("current_page")
        public int currentPage;

        @SerializedName("data")
        public List<Hadith> data;

        @SerializedName("first_page_url")
        public String firstPageUrl;

        @SerializedName("last_page")
        public int lastPage;

        @SerializedName("next_page_url")
        public String nextPageUrl;

        @SerializedName("prev_page_url")
        public String prevPageUrl;

        @SerializedName("per_page")
        public int perPage;

        @SerializedName("total")
        public int total;
    }

    public static class Hadith {
        public int id;
        public String hadithNumber;
        @SerializedName("englishNarrator") public String englishNarrator;
        @SerializedName("hadithEnglish") public String hadithEnglish;
        @SerializedName("hadithUrdu") public String hadithUrdu;
        @SerializedName("urduNarrator") public String urduNarrator;
        @SerializedName("headingEnglish") public String headingEnglish;
        @SerializedName("headingUrdu") public String headingUrdu;
        @SerializedName("headingArabic") public String headingArabic;

        @SerializedName("book") public Book book;
        @SerializedName("chapter") public Chapter chapter;

        public static class Book {
            public int id;
            public String bookName;
            public String writerName;
            public String bookSlug;
        }

        public static class Chapter {
            public int id;
            public String chapterNumber;
            @SerializedName("chapterEnglish") public String chapterEnglish;
            public String bookSlug;
        }
    }
}


