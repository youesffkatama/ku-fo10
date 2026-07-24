package com.churchkoncho.app.api.models;

import java.util.List;

public class BibleBookResponse {
    private List<BibleBook> books;

    public List<BibleBook> getBooks() { return books; }

    public static class BibleBook {
        private String name;
        private String testament;
        private int chapters;

        public String getName() { return name; }
        public String getTestament() { return testament; }
        public int getChapters() { return chapters; }
    }
}
