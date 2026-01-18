package com.demo.islamicprayer_finasal.SearchVerse;

import java.util.List;

public class SearchResponse {
    public Data data;

    public static class Data {
        public List<Match> matches;
    }

    public static class Match {
        public String text;
        public int numberInSurah;
        public Surah surah;

        public static class Surah {
            public int number;
            public String name;
        }
    }
}