package com.churchkoncho.app.api.models;

import java.util.List;

public class BibleBookDetailResponse {
    private String name;
    private List<Chapter> chapters;

    public String getName() { return name; }
    public List<Chapter> getChapters() { return chapters; }

    public static class Chapter {
        private int chapter;
        private List<Verse> verses;

        public int getChapter() { return chapter; }
        public List<Verse> getVerses() { return verses; }

        public static class Verse {
            private int verse;
            private String text;

            public int getVerse() { return verse; }
            public String getText() { return text; }
        }
    }
}
