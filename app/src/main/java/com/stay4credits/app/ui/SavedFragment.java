package com.stay4credits.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.stay4credits.app.MainActivity;
import com.stay4credits.app.R;
import com.stay4credits.app.data.PosterImageLoader;
import com.stay4credits.app.data.WatchlistStorage;
import com.stay4credits.app.model.MovieStinger;

import java.util.List;

/**
 * 1-to-1 Figma Saved screen listing offline-cached films.
 */
public class SavedFragment extends Fragment {
    private WatchlistStorage storage;
    private View savedEmptyState;
    private LinearLayout savedListContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_saved, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        storage = new WatchlistStorage(requireContext());
        savedEmptyState = view.findViewById(R.id.savedEmptyState);
        savedListContainer = view.findViewById(R.id.savedListContainer);

        MaterialButton btnExploreFilms = view.findViewById(R.id.btnExploreFilms);
        btnExploreFilms.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(0);
            }
        });

        renderSavedMovies();
    }

    private void renderSavedMovies() {
        if (!isAdded()) return;
        savedListContainer.removeAllViews();
        List<MovieStinger> saved = storage.getSavedMovies();

        if (saved.isEmpty()) {
            savedEmptyState.setVisibility(View.VISIBLE);
            savedListContainer.setVisibility(View.GONE);
            return;
        }
        savedEmptyState.setVisibility(View.GONE);
        savedListContainer.setVisibility(View.VISIBLE);

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int stayColor = ContextCompat.getColor(requireContext(), R.color.s4c_stay);
        int safeColor = ContextCompat.getColor(requireContext(), R.color.s4c_safe);

        for (int i = 0; i < saved.size(); i++) {
            MovieStinger movie = saved.get(i);
            View row = inflater.inflate(R.layout.item_movie_card, savedListContainer, false);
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

            if (i == saved.size() - 1) {
                divider.setVisibility(View.INVISIBLE);
            }

            rootClick.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    FilmDetailBottomSheet.show(
                            (MainActivity) getActivity(),
                            movie,
                            this::renderSavedMovies
                    );
                }
            });

            savedListContainer.addView(row);
        }
    }
}
