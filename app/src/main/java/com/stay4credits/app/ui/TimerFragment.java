package com.stay4credits.app.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.stay4credits.app.MainActivity;
import com.stay4credits.app.R;

public class TimerFragment extends Fragment {
    private TextView tvTimerMovieTitle;
    private TextView tvTimerClock;
    private TextView tvTimerDone;
    private EditText etTimerMinutes;
    private TextView btnPreset2m;
    private TextView btnPreset5m;
    private TextView btnPreset8m;
    private TextView btnPreset10m;
    private MaterialButton btnTimerStartPause;
    private boolean updatingMinutesField = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_timer, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvTimerMovieTitle = view.findViewById(R.id.tvTimerMovieTitle);
        tvTimerClock = view.findViewById(R.id.tvTimerClock);
        tvTimerDone = view.findViewById(R.id.tvTimerDone);
        etTimerMinutes = view.findViewById(R.id.etTimerMinutes);
        btnPreset2m = view.findViewById(R.id.btnPreset2m);
        btnPreset5m = view.findViewById(R.id.btnPreset5m);
        btnPreset8m = view.findViewById(R.id.btnPreset8m);
        btnPreset10m = view.findViewById(R.id.btnPreset10m);
        btnTimerStartPause = view.findViewById(R.id.btnTimerStartPause);
        MaterialButton btnTimerReset = view.findViewById(R.id.btnTimerReset);

        bindPreset(btnPreset2m, 2);
        bindPreset(btnPreset5m, 5);
        bindPreset(btnPreset8m, 8);
        bindPreset(btnPreset10m, 10);

        etTimerMinutes.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (updatingMinutesField || !(getActivity() instanceof MainActivity)) return;
                String raw = s != null ? s.toString().trim() : "";
                if (raw.isEmpty()) return;
                try {
                    int mins = Integer.parseInt(raw);
                    if (mins >= 1 && mins <= 30) {
                        ((MainActivity) getActivity()).setTimerDurationMinutes(mins);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        });

        btnTimerStartPause.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).toggleStartPauseTimer();
            }
        });

        btnTimerReset.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).resetTimer();
            }
        });

        refreshTimerUi();
    }

    private void bindPreset(TextView pill, int minutes) {
        pill.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                etTimerMinutes.clearFocus();
                ((MainActivity) getActivity()).setTimerDurationMinutes(minutes);
            }
        });
    }

    public void refreshTimerUi() {
        if (!isAdded() || !(getActivity() instanceof MainActivity)) return;
        MainActivity host = (MainActivity) getActivity();

        String movieTitle = host.getTimerMovieTitle();
        if (movieTitle != null && !movieTitle.isEmpty()) {
            tvTimerMovieTitle.setText(movieTitle);
            tvTimerMovieTitle.setVisibility(View.VISIBLE);
        } else {
            tvTimerMovieTitle.setVisibility(View.GONE);
        }

        long remaining = host.getTimerRemainingMs();
        tvTimerClock.setText(MainActivity.formatClock(remaining));
        tvTimerDone.setVisibility(host.isTimerFinished() ? View.VISIBLE : View.GONE);

        int duration = host.getTimerDurationMinutes();
        String expected = String.valueOf(duration);
        if (!expected.equals(etTimerMinutes.getText().toString()) && !etTimerMinutes.hasFocus()) {
            updatingMinutesField = true;
            etTimerMinutes.setText(expected);
            updatingMinutesField = false;
        }

        int accent = ContextCompat.getColor(requireContext(), R.color.s4c_accent);
        int muted = ContextCompat.getColor(requireContext(), R.color.s4c_muted);
        stylePreset(btnPreset2m, duration == 2, accent, muted);
        stylePreset(btnPreset5m, duration == 5, accent, muted);
        stylePreset(btnPreset8m, duration == 8, accent, muted);
        stylePreset(btnPreset10m, duration == 10, accent, muted);

        if (host.isTimerRunning()) {
            btnTimerStartPause.setText("Pause");
        } else if (remaining > 0L && remaining < duration * 60_000L) {
            btnTimerStartPause.setText("Resume");
        } else {
            btnTimerStartPause.setText("Start");
        }
    }

    private void stylePreset(TextView pill, boolean active, int accent, int muted) {
        pill.setBackgroundResource(active ? R.drawable.bg_s4c_chip_active : R.drawable.bg_s4c_input_base);
        pill.setTextColor(active ? accent : muted);
    }
}
