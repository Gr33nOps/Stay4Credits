package com.stay4credits.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.stay4credits.app.MainActivity;
import com.stay4credits.app.R;
import com.stay4credits.app.data.WatchlistStorage;
import com.stay4credits.app.model.MovieStinger;

public class FilmDetailBottomSheet {

    public interface OnStateChangedListener {
        void onSavedStateChanged();
    }

    public static void show(
            MainActivity activity,
            MovieStinger movie,
            OnStateChangedListener listener
    ) {
        if (activity == null || movie == null) return;
        WatchlistStorage storage = new WatchlistStorage(activity);

        BottomSheetDialog dialog = new BottomSheetDialog(activity, R.style.Theme_Stay4Credits_BottomSheet);
        View sheet = LayoutInflater.from(activity).inflate(R.layout.dialog_film_detail, null, false);
        dialog.setContentView(sheet);

        TextView tvTitle = sheet.findViewById(R.id.tvDialogTitle);
        ImageView ivVerdictIcon = sheet.findViewById(R.id.ivDialogVerdictIcon);
        TextView tvVerdictText = sheet.findViewById(R.id.tvDialogVerdictText);
        ImageButton btnClose = sheet.findViewById(R.id.btnDialogClose);
        TextView tvMidValue = sheet.findViewById(R.id.tvDialogMidValue);
        TextView tvPostValue = sheet.findViewById(R.id.tvDialogPostValue);
        TextView tvSpoilerNote = sheet.findViewById(R.id.tvDialogSpoilerNote);
        MaterialButton btnSaveOffline = sheet.findViewById(R.id.btnDialogSaveOffline);
        MaterialButton btnStartTimer = sheet.findViewById(R.id.btnDialogStartTimer);

        int stayColor = ContextCompat.getColor(activity, R.color.s4c_stay);
        int stayTimeColor = ContextCompat.getColor(activity, R.color.s4c_stay_time);
        int safeColor = ContextCompat.getColor(activity, R.color.s4c_safe);
        int mutedColor = ContextCompat.getColor(activity, R.color.s4c_muted);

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

        tvMidValue.setText(movie.getMidCreditsDialogLabel());
        tvMidValue.setTextColor(movie.hasMidCredits() ? stayTimeColor : mutedColor);

        tvPostValue.setText(movie.getPostCreditsDialogLabel());
        tvPostValue.setTextColor(movie.hasPostCredits() ? stayTimeColor : mutedColor);

        // Exact Spoiler Guard behavior + lazy on-demand Wikipedia enrichment only when guard is OFF
        boolean guardEnabled = activity.isSpoilerGuardEnabled();
        if (!guardEnabled && movie.shouldStay()) {
            String currentNote = movie.getSpoilerDetails();
            if (!currentNote.isEmpty()) {
                tvSpoilerNote.setText(currentNote);
                tvSpoilerNote.setVisibility(View.VISIBLE);
            }
            if (currentNote.isEmpty() || currentNote.startsWith("TMDB tags confirm")) {
                new com.stay4credits.app.data.MovieCreditsApiClient(activity)
                        .fetchSpoilerNoteOnDemand(movie, note -> {
                            if (dialog.isShowing() && note != null && !note.isEmpty()) {
                                tvSpoilerNote.setText(note);
                                tvSpoilerNote.setVisibility(View.VISIBLE);
                            }
                        });
            }
        } else {
            tvSpoilerNote.setVisibility(View.GONE);
        }

        updateSaveButton(activity, btnSaveOffline, storage.isSaved(movie.getId(), movie.getTitle()));
        btnSaveOffline.setOnClickListener(v -> {
            boolean currentlySaved = storage.isSaved(movie.getId(), movie.getTitle());
            if (currentlySaved) {
                storage.removeMovie(movie.getId(), movie.getTitle());
            } else {
                storage.saveOrUpdateMovie(movie);
            }
            updateSaveButton(activity, btnSaveOffline, !currentlySaved);
            if (listener != null) {
                listener.onSavedStateChanged();
            }
        });

        if (movie.shouldStay()) {
            btnStartTimer.setVisibility(View.VISIBLE);
            btnStartTimer.setOnClickListener(v -> {
                dialog.dismiss();
                activity.startTimerForMovie(movie.getTitle(), movie.getSuggestedTimerMinutes());
            });
        } else {
            btnStartTimer.setVisibility(View.GONE);
        }

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private static void updateSaveButton(Context ctx, MaterialButton button, boolean isSaved) {
        if (isSaved) {
            button.setText("Saved offline");
            button.setIconResource(R.drawable.ic_s4c_check);
        } else {
            button.setText("Save offline");
            button.setIconResource(R.drawable.ic_s4c_download);
        }
    }
}
