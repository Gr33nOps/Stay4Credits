package com.stay4credits.app.ui;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.stay4credits.app.MainActivity;
import com.stay4credits.app.R;
import com.stay4credits.app.data.MovieCreditsApiClient;
import com.stay4credits.app.data.PosterImageLoader;
import com.stay4credits.app.model.MovieStinger;

import java.util.ArrayList;
import java.util.List;

/**
 * 1-to-1 Figma Explore screen:
 * - 48dp rounded search bar ("Search movies") with live TMDB + Wikipedia search & clear button
 * - Expandable Filter chips ("All", "Stay", "Safe to leave")
 * - Clean movie rows (40x56 poster, title, Safe to leave / Stay for credits verdict, chevron)
 * - Tap any movie to open the exact Figma FilmDialog bottom sheet
 */
public class SearchFragment extends Fragment {
    private static final int FILTER_ALL = 0;
    private static final int FILTER_STAY = 1;
    private static final int FILTER_SAFE = 2;

    private MovieCreditsApiClient apiClient;

    private EditText etMovieQuery;
    private ImageButton btnClearSearch;
    private TextView tvResultsHeader;
    private ImageButton btnToggleFilters;
    private LinearLayout filterChipsRow;
    private TextView chipFilterAll;
    private TextView chipFilterStay;
    private TextView chipFilterSafe;
    private View loadingRow;
    private LinearLayout resultsContainer;

    private final List<MovieStinger> currentRawResults = new ArrayList<>();
    private int activeFilter = FILTER_ALL;
    private boolean filtersExpanded = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        apiClient = new MovieCreditsApiClient(requireContext());

        etMovieQuery = view.findViewById(R.id.etMovieQuery);
        ImageButton btnSearchTrigger = view.findViewById(R.id.btnSearchTrigger);
        btnClearSearch = view.findViewById(R.id.btnClearSearch);
        btnSearchTrigger.setOnClickListener(v -> triggerMovieSearch());
        tvResultsHeader = view.findViewById(R.id.tvResultsHeader);
        btnToggleFilters = view.findViewById(R.id.btnToggleFilters);
        filterChipsRow = view.findViewById(R.id.filterChipsRow);
        chipFilterAll = view.findViewById(R.id.chipFilterAll);
        chipFilterStay = view.findViewById(R.id.chipFilterStay);
        chipFilterSafe = view.findViewById(R.id.chipFilterSafe);
        loadingRow = view.findViewById(R.id.loadingRow);
        resultsContainer = view.findViewById(R.id.resultsContainer);

        etMovieQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean hasText = s != null && s.length() > 0;
                btnClearSearch.setVisibility(hasText ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        etMovieQuery.setOnEditorActionListener((TextView v, int actionId, KeyEvent event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN)) {
                triggerMovieSearch();
                return true;
            }
            return false;
        });

        btnClearSearch.setOnClickListener(v -> {
            etMovieQuery.setText("");
            hideKeyboard();
            loadInitialFeatured();
        });

        btnToggleFilters.setOnClickListener(v -> {
            filtersExpanded = !filtersExpanded;
            filterChipsRow.setVisibility(filtersExpanded ? View.VISIBLE : View.GONE);
        });

        chipFilterAll.setOnClickListener(v -> selectFilter(FILTER_ALL));
        chipFilterStay.setOnClickListener(v -> selectFilter(FILTER_STAY));
        chipFilterSafe.setOnClickListener(v -> selectFilter(FILTER_SAFE));

        updateFilterChipStyles();
        loadInitialFeatured();
    }

    public void resetSearchAndFilter() {
        if (!isAdded()) return;
        etMovieQuery.setText("");
        activeFilter = FILTER_ALL;
        filtersExpanded = false;
        filterChipsRow.setVisibility(View.GONE);
        updateFilterChipStyles();
        loadInitialFeatured();
    }

    private void selectFilter(int filter) {
        activeFilter = filter;
        updateFilterChipStyles();
        renderResultsList();
    }

    private void updateFilterChipStyles() {
        if (!isAdded()) return;
        int accent = ContextCompat.getColor(requireContext(), R.color.s4c_accent);
        int muted = ContextCompat.getColor(requireContext(), R.color.s4c_muted);

        styleChip(chipFilterAll, activeFilter == FILTER_ALL, accent, muted);
        styleChip(chipFilterStay, activeFilter == FILTER_STAY, accent, muted);
        styleChip(chipFilterSafe, activeFilter == FILTER_SAFE, accent, muted);
        btnToggleFilters.setColorFilter(activeFilter != FILTER_ALL ? accent : muted);
    }

    private void styleChip(TextView chip, boolean active, int accent, int muted) {
        chip.setBackgroundResource(active ? R.drawable.bg_s4c_chip_active : R.drawable.bg_s4c_chip_inactive);
        chip.setTextColor(active ? accent : muted);
    }

    private void loadInitialFeatured() {
        loadingRow.setVisibility(View.VISIBLE);
        apiClient.loadFeaturedMovies(new MovieCreditsApiClient.SearchCallback() {
            @Override
            public void onSuccess(List<MovieStinger> results, String activeSourceLabel) {
                if (!isAdded()) return;
                loadingRow.setVisibility(View.GONE);
                currentRawResults.clear();
                currentRawResults.addAll(results);
                tvResultsHeader.setText("Now playing");
                renderResultsList();
            }

            @Override
            public void onError(String message, List<MovieStinger> fallbackResults) {
                if (!isAdded()) return;
                loadingRow.setVisibility(View.GONE);
                currentRawResults.clear();
                currentRawResults.addAll(fallbackResults);
                tvResultsHeader.setText("Featured films");
                renderResultsList();
            }
        });
    }

    private void triggerMovieSearch() {
        hideKeyboard();
        String query = etMovieQuery.getText() != null ? etMovieQuery.getText().toString().trim() : "";
        if (query.isEmpty()) {
            loadInitialFeatured();
            return;
        }
        loadingRow.setVisibility(View.VISIBLE);
        apiClient.searchMovies(query, new MovieCreditsApiClient.SearchCallback() {
            @Override
            public void onSuccess(List<MovieStinger> results, String activeSourceLabel) {
                if (!isAdded()) return;
                loadingRow.setVisibility(View.GONE);
                currentRawResults.clear();
                currentRawResults.addAll(results);
                tvResultsHeader.setText("Results for \"" + query + "\"");
                renderResultsList();
            }

            @Override
            public void onError(String message, List<MovieStinger> fallbackResults) {
                if (!isAdded()) return;
                loadingRow.setVisibility(View.GONE);
                currentRawResults.clear();
                currentRawResults.addAll(fallbackResults);
                tvResultsHeader.setText("Results for \"" + query + "\"");
                renderResultsList();
            }
        });
    }

    private void renderResultsList() {
        if (!isAdded()) return;
        resultsContainer.removeAllViews();

        List<MovieStinger> filtered = new ArrayList<>();
        for (MovieStinger m : currentRawResults) {
            if (activeFilter == FILTER_STAY && !m.shouldStay()) continue;
            if (activeFilter == FILTER_SAFE && m.shouldStay()) continue;
            filtered.add(m);
        }

        if (filtered.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText("No matches.");
            empty.setGravity(android.view.Gravity.CENTER);
            empty.setTextColor(ContextCompat.getColor(requireContext(), R.color.s4c_muted));
            empty.setTextSize(14.5f);
            empty.setPadding(16, 48, 16, 48);
            resultsContainer.addView(empty);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int stayColor = ContextCompat.getColor(requireContext(), R.color.s4c_stay);
        int safeColor = ContextCompat.getColor(requireContext(), R.color.s4c_safe);

        for (int i = 0; i < filtered.size(); i++) {
            MovieStinger movie = filtered.get(i);
            View row = inflater.inflate(R.layout.item_movie_card, resultsContainer, false);
            View rootClick = row.findViewById(R.id.movieRowRoot);
            ImageView ivPoster = row.findViewById(R.id.ivItemPoster);
            View ivFallback = row.findViewById(R.id.ivItemPosterFallback);
            TextView tvTitle = row.findViewById(R.id.tvItemTitle);
            ImageView ivVerdictIcon = row.findViewById(R.id.ivItemVerdictIcon);
            TextView tvVerdictText = row.findViewById(R.id.tvItemVerdictText);
            View divider = row.findViewById(R.id.rowDivider);

            tvTitle.setText(movie.getTitle());
            if (movie.shouldStay()) {
                ivVerdictIcon.setImageResource(R.drawable.ic_s4c_clock);
                ivVerdictIcon.setColorFilter(stayColor);
                tvVerdictText.setText("Stay for credits");
                tvVerdictText.setTextColor(stayColor);
            } else {
                ivVerdictIcon.setImageResource(R.drawable.ic_s4c_check);
                ivVerdictIcon.setColorFilter(safeColor);
                tvVerdictText.setText("Safe to leave");
                tvVerdictText.setTextColor(safeColor);
            }

            PosterImageLoader.getInstance().load(movie.getPosterUrl(), ivPoster, ivFallback);

            if (i == filtered.size() - 1) {
                divider.setVisibility(View.INVISIBLE);
            }

            rootClick.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    FilmDetailBottomSheet.show((MainActivity) getActivity(), movie, null);
                }
            });

            resultsContainer.addView(row);
        }
    }

    private void hideKeyboard() {
        if (!isAdded()) return;
        View focused = requireActivity().getCurrentFocus();
        if (focused != null) {
            InputMethodManager imm = (InputMethodManager) requireContext()
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
            }
        }
    }
}
