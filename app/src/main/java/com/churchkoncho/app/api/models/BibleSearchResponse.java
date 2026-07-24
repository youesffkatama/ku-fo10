package com.churchkoncho.app.api.models;

import java.util.List;

public class BibleSearchResponse {
    private List<Result> results;
    private int total;

    public List<Result> getResults() { return results; }
    public int getTotal() { return total; }

    public static class Result {
        private String book;
        private int chapter;
        private int verse;
        private String text;
        private float score;

        public String getBook() { return book; }
        public int getChapter() { return chapter; }
        public int getVerse() { return verse; }
        public String getText() { return text; }
        public float getScore() { return score; }
    }
}
