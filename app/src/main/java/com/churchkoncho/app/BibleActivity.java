package com.churchkoncho.app;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.churchkoncho.app.api.RetrofitClient;
import com.churchkoncho.app.api.models.BibleBookDetailResponse;
import com.churchkoncho.app.api.models.BibleBookResponse;
import com.churchkoncho.app.api.models.BibleSearchResponse;
import com.churchkoncho.app.databinding.ActivityBibleBinding;
import com.churchkoncho.app.util.NetworkUtils;
import java.util.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BibleActivity extends AppCompatActivity {
    private ActivityBibleBinding binding;
    private List<BibleBookDetailResponse.Chapter> chapters;
    private int currentChapterIndex = 0;
    private Call<BibleBookResponse> booksCall;
    private Call<BibleBookDetailResponse> detailCall;
    private Call<BibleSearchResponse> searchCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ChurchKonchoApp.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityBibleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.rvBooks.setLayoutManager(new LinearLayoutManager(this));
        binding.rvVerses.setLayoutManager(new LinearLayoutManager(this));

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnBackToBooks.setOnClickListener(v -> {
            binding.layoutBooks.setVisibility(View.VISIBLE);
            binding.layoutReading.setVisibility(View.GONE);
            chapters = null;
        });
        binding.btnSearch.setOnClickListener(v -> searchBible());

        binding.etSearch.setOnEditorActionListener((v, id, event) -> {
            if (id == EditorInfo.IME_ACTION_SEARCH) {
                searchBible();
                return true;
            }
            return false;
        });

        binding.btnPrevChapter.setOnClickListener(v -> prevChapter());
        binding.btnNextChapter.setOnClickListener(v -> nextChapter());

        binding.spinnerChapter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (chapters != null && position != currentChapterIndex && position < chapters.size()) {
                    currentChapterIndex = position;
                    showCurrentChapter();
                    binding.rvVerses.scrollToPosition(0);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        loadBooks();
    }

    @Override
    protected void onDestroy() {
        if (booksCall != null) booksCall.cancel();
        if (detailCall != null) detailCall.cancel();
        if (searchCall != null) searchCall.cancel();
        super.onDestroy();
    }

    private void loadBooks() {
        if (!NetworkUtils.isOnline(this)) {
            Toast.makeText(this, getString(R.string.error_network), Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.layoutBooks.setVisibility(View.VISIBLE);
        binding.layoutReading.setVisibility(View.GONE);

        booksCall = RetrofitClient.getApi(this).bibleBooks();
        booksCall.enqueue(new Callback<BibleBookResponse>() {
            @Override
            public void onResponse(Call<BibleBookResponse> call, Response<BibleBookResponse> response) {
                if (isFinishing()) return;
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().getBooks() != null) {
                    List<BibleBookResponse.BibleBook> books = response.body().getBooks();
                    List<String> bookNames = new ArrayList<>();
                    for (BibleBookResponse.BibleBook b : books) {
                        bookNames.add(b.getName());
                    }
                    binding.rvBooks.setAdapter(new BibleBookAdapter(bookNames, name -> loadBookDetail(name)));
                }
            }

            @Override
            public void onFailure(Call<BibleBookResponse> call, Throwable t) {
                if (isFinishing()) return;
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(BibleActivity.this, R.string.error_bible_load, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadBookDetail(String bookName) {
        if (!NetworkUtils.isOnline(this)) {
            Toast.makeText(this, getString(R.string.error_network), Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        detailCall = RetrofitClient.getApi(this).bibleBookDetail(bookName);
        detailCall.enqueue(new Callback<BibleBookDetailResponse>() {
            @Override
            public void onResponse(Call<BibleBookDetailResponse> call, Response<BibleBookDetailResponse> response) {
                if (isFinishing()) return;
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    BibleBookDetailResponse book = response.body();
                    chapters = book.getChapters();
                    currentChapterIndex = 0;
                    binding.layoutBooks.setVisibility(View.GONE);
                    binding.layoutReading.setVisibility(View.VISIBLE);
                    setupChapterSpinner();
                    showCurrentChapter();
                }
            }

            @Override
            public void onFailure(Call<BibleBookDetailResponse> call, Throwable t) {
                if (isFinishing()) return;
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(BibleActivity.this, R.string.error_book_load, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupChapterSpinner() {
        if (chapters == null) return;
        List<String> chapterNames = new ArrayList<>();
        for (BibleBookDetailResponse.Chapter ch : chapters) {
            chapterNames.add(getString(R.string.chapter_label, ch.getChapter()));
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, chapterNames);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerChapter.setAdapter(spinnerAdapter);
        binding.spinnerChapter.setSelection(currentChapterIndex);
    }

    private void showCurrentChapter() {
        if (chapters == null || chapters.isEmpty()) return;
        BibleBookDetailResponse.Chapter ch = chapters.get(currentChapterIndex);

        List<String> verses = new ArrayList<>();
        if (ch.getVerses() != null) {
            for (BibleBookDetailResponse.Chapter.Verse v : ch.getVerses()) {
                verses.add(v.getVerse() + ".  " + v.getText());
            }
        }
        binding.rvVerses.setAdapter(new SimpleTextAdapter(verses));

        if (binding.spinnerChapter.getSelectedItemPosition() != currentChapterIndex) {
            binding.spinnerChapter.setSelection(currentChapterIndex);
        }

        binding.btnPrevChapter.setVisibility(
                currentChapterIndex > 0 ? View.VISIBLE : View.INVISIBLE);
        binding.btnNextChapter.setVisibility(
                currentChapterIndex < chapters.size() - 1 ? View.VISIBLE : View.INVISIBLE);
    }

    private void prevChapter() {
        if (chapters != null && currentChapterIndex > 0) {
            currentChapterIndex--;
            showCurrentChapter();
            binding.rvVerses.scrollToPosition(0);
        }
    }

    private void nextChapter() {
        if (chapters != null && currentChapterIndex < chapters.size() - 1) {
            currentChapterIndex++;
            showCurrentChapter();
            binding.rvVerses.scrollToPosition(0);
        }
    }

    private void searchBible() {
        String query = binding.etSearch.getText().toString().trim();
        if (query.isEmpty()) return;
        if (!NetworkUtils.isOnline(this)) {
            Toast.makeText(this, getString(R.string.error_network), Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);

        Map<String, String> body = new HashMap<>();
        body.put("query", query);

        searchCall = RetrofitClient.getApi(this).bibleSearch(body);
        searchCall.enqueue(new Callback<BibleSearchResponse>() {
            @Override
            public void onResponse(Call<BibleSearchResponse> call, Response<BibleSearchResponse> response) {
                if (isFinishing()) return;
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().getResults() != null) {
                    List<String> results = new ArrayList<>();
                    for (BibleSearchResponse.Result r : response.body().getResults()) {
                        results.add(r.getBook() + " " + r.getChapter() + ":" + r.getVerse() + "\n" + r.getText());
                    }
                    if (results.isEmpty()) {
                        results.add(getString(R.string.no_results, query));
                    }
                    binding.layoutBooks.setVisibility(View.GONE);
                    binding.layoutReading.setVisibility(View.VISIBLE);
                    binding.spinnerChapter.setVisibility(View.GONE);
                    binding.btnPrevChapter.setVisibility(View.INVISIBLE);
                    binding.btnNextChapter.setVisibility(View.INVISIBLE);
                    chapters = null;
                    binding.rvVerses.setAdapter(new SimpleTextAdapter(results));
                }
            }

            @Override
            public void onFailure(Call<BibleSearchResponse> call, Throwable t) {
                if (isFinishing()) return;
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(BibleActivity.this, R.string.error_search, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    interface OnBookClickListener {
        void onClick(String bookName);
    }

    static class BibleBookAdapter extends RecyclerView.Adapter<BibleBookAdapter.ViewHolder> {
        private final List<String> books;
        private final OnBookClickListener listener;

        BibleBookAdapter(List<String> books, OnBookClickListener listener) {
            this.books = books;
            this.listener = listener;
        }

        @Override
        public ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_1, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            TextView tv = holder.itemView.findViewById(android.R.id.text1);
            tv.setText(books.get(position));
            tv.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_primary));
            tv.setTextSize(16);
            tv.setPadding(24, 16, 24, 16);
            holder.itemView.setOnClickListener(v -> listener.onClick(books.get(position)));
        }

        @Override
        public int getItemCount() { return books.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ViewHolder(View itemView) { super(itemView); }
        }
    }

    static class SimpleTextAdapter extends RecyclerView.Adapter<SimpleTextAdapter.ViewHolder> {
        private final List<String> items;

        SimpleTextAdapter(List<String> items) { this.items = items; }

        @Override
        public ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            TextView tv = new TextView(parent.getContext());
            tv.setPadding(24, 12, 24, 12);
            tv.setTextSize(15);
            tv.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.text_primary));
            tv.setLayoutParams(new android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT));
            return new ViewHolder(tv);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            ((TextView) holder.itemView).setText(items.get(position));
        }

        @Override
        public int getItemCount() { return items.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ViewHolder(View itemView) { super(itemView); }
        }
    }
}
