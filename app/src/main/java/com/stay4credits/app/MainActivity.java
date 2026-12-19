package com.stay4credits.app;

import android.graphics.Typeface;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.tabs.TabLayout;
import com.stay4credits.app.data.WatchlistStorage;
import com.stay4credits.app.ui.SavedFragment;
import com.stay4credits.app.ui.SearchFragment;
import com.stay4credits.app.ui.TicketsFragment;
import com.stay4credits.app.ui.TimerFragment;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final String KEY_SELECTED_TAB = "selected_tab_index";

    private static final int[] TAB_ICONS = new int[]{
            R.drawable.ic_s4c_compass,
            R.drawable.ic_s4c_clock,
            R.drawable.ic_s4c_download,
            R.drawable.ic_s4c_ticket
    };
    private static final int[] TAB_LABELS = new int[]{
            R.string.tab_explore,
            R.string.tab_timer,
            R.string.tab_saved,
            R.string.tab_tickets
    };

    private WatchlistStorage storage;
    private TabLayout mainTabLayout;
    private ImageButton btnSpoilerGuard;
    private ImageButton btnTheaterDimmer;
    private View theaterDimmerOverlay;

    private int currentTabIndex = 0;
    private boolean spoilerGuardEnabled = true;
    private boolean theaterDimmerActive = false;

    // App-wide live credits countdown timer state (mirrors Figma shared timer + nav countdown)
    private CountDownTimer activeTimer;
    private String timerMovieTitle = "";
    private int timerDurationMinutes = 8;
    private long timerRemainingMs = 8 * 60_000L;
    private boolean timerRunning = false;
    private boolean timerFinished = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        storage = new WatchlistStorage(this);
        spoilerGuardEnabled = storage.isSpoilerGuardEnabled();
        theaterDimmerActive = storage.isTheaterDimmerEnabled();

        MaterialToolbar toolbar = findViewById(R.id.topToolbar);
        setSupportActionBar(toolbar);
        toolbar.setOnClickListener(v -> navigateToExploreAndReset());

        btnSpoilerGuard = findViewById(R.id.btnSpoilerGuard);
        btnTheaterDimmer = findViewById(R.id.btnTheaterDimmer);
        theaterDimmerOverlay = findViewById(R.id.theaterDimmerOverlay);

        btnSpoilerGuard.setOnClickListener(v -> {
            spoilerGuardEnabled = !spoilerGuardEnabled;
            storage.setSpoilerGuardEnabled(spoilerGuardEnabled);
            applyHeaderToggleStyles();
            Toast.makeText(this,
                    spoilerGuardEnabled ? "Spoiler Guard ON" : "Spoiler Guard OFF (scene notes visible)",
                    Toast.LENGTH_SHORT).show();
        });

        btnTheaterDimmer.setOnClickListener(v -> {
            theaterDimmerActive = !theaterDimmerActive;
            storage.setTheaterDimmerEnabled(theaterDimmerActive);
            applyHeaderToggleStyles();
            applyTheaterDimmer();
        });

        mainTabLayout = findViewById(R.id.mainTabLayout);
        mainTabLayout.setTabMode(TabLayout.MODE_FIXED);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < TAB_LABELS.length; i++) {
            TabLayout.Tab tab = mainTabLayout.newTab();
            View custom = inflater.inflate(R.layout.item_bottom_tab, mainTabLayout, false);
            ImageView iv = custom.findViewById(R.id.ivTabIcon);
            TextView tv = custom.findViewById(R.id.tvTabLabel);
            iv.setImageResource(TAB_ICONS[i]);
            tv.setText(TAB_LABELS[i]);
            tab.setCustomView(custom);
            mainTabLayout.addTab(tab);
        }

        if (savedInstanceState != null) {
            currentTabIndex = savedInstanceState.getInt(KEY_SELECTED_TAB, 0);
        }

        mainTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int pos = tab.getPosition();
                currentTabIndex = pos;
                updateBottomTabStyles();
                switchToTab(pos);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        applyHeaderToggleStyles();
        applyTheaterDimmer();

        TabLayout.Tab initialTab = mainTabLayout.getTabAt(currentTabIndex);
        if (initialTab != null) {
            initialTab.select();
        }
        updateBottomTabStyles();
        if (savedInstanceState == null) {
            switchToTab(currentTabIndex);
        }
    }

    public boolean isSpoilerGuardEnabled() {
        return spoilerGuardEnabled;
    }

    public void navigateToTab(int tabIndex) {
        TabLayout.Tab tab = mainTabLayout.getTabAt(tabIndex);
        if (tab != null) {
            tab.select();
        }
    }

    public void navigateToExploreAndReset() {
        if (currentTabIndex != 0) {
            navigateToTab(0);
        } else {
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
            if (current instanceof SearchFragment) {
                ((SearchFragment) current).resetSearchAndFilter();
            }
        }
    }

    private void switchToTab(int position) {
        Fragment target;
        if (position == 1) {
            target = new TimerFragment();
        } else if (position == 2) {
            target = new SavedFragment();
        } else if (position == 3) {
            target = new TicketsFragment();
        } else {
            target = new SearchFragment();
        }
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragmentContainer, target);
        transaction.commit();
    }

    private void applyHeaderToggleStyles() {
        int safeColor = ContextCompat.getColor(this, R.color.s4c_safe);
        int accentColor = ContextCompat.getColor(this, R.color.s4c_accent);
        int mutedColor = ContextCompat.getColor(this, R.color.s4c_muted);

        btnSpoilerGuard.setColorFilter(spoilerGuardEnabled ? safeColor : mutedColor);
        btnTheaterDimmer.setColorFilter(theaterDimmerActive ? accentColor : mutedColor);
    }

    private void applyTheaterDimmer() {
        theaterDimmerOverlay.setVisibility(theaterDimmerActive ? View.VISIBLE : View.GONE);
        WindowManager.LayoutParams params = getWindow().getAttributes();
        params.screenBrightness = theaterDimmerActive
                ? 0.08f
                : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        getWindow().setAttributes(params);
    }

    private void updateBottomTabStyles() {
        int accentColor = ContextCompat.getColor(this, R.color.s4c_accent);
        int mutedColor = ContextCompat.getColor(this, R.color.s4c_muted);

        for (int i = 0; i < mainTabLayout.getTabCount(); i++) {
            TabLayout.Tab tab = mainTabLayout.getTabAt(i);
            if (tab == null || tab.getCustomView() == null) continue;
            ImageView iv = tab.getCustomView().findViewById(R.id.ivTabIcon);
            TextView tv = tab.getCustomView().findViewById(R.id.tvTabLabel);
            boolean selected = (i == currentTabIndex);
            int color = selected ? accentColor : mutedColor;
            iv.setColorFilter(color);
            tv.setTextColor(color);
            tv.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
        }
        updateTimerNavLabel();
    }

    private void updateTimerNavLabel() {
        TabLayout.Tab timerTab = mainTabLayout.getTabAt(1);
        if (timerTab == null || timerTab.getCustomView() == null) return;
        TextView tv = timerTab.getCustomView().findViewById(R.id.tvTabLabel);
        if (timerRunning) {
            tv.setText(formatClock(timerRemainingMs));
        } else {
            tv.setText(R.string.tab_timer);
        }
    }

    // ---- Shared Countdown Timer Controls ----

    public void startTimerForMovie(String movieTitle, int minutes) {
        cancelTimerInternal();
        timerMovieTitle = movieTitle != null ? movieTitle : "";
        timerDurationMinutes = Math.max(1, Math.min(30, minutes));
        timerRemainingMs = timerDurationMinutes * 60_000L;
        timerFinished = false;
        startTimerInternal();
        navigateToTab(1);
    }

    public void setTimerDurationMinutes(int minutes) {
        int clamped = Math.max(1, Math.min(30, minutes));
        if (clamped == timerDurationMinutes && !timerRunning) return;
        cancelTimerInternal();
        timerDurationMinutes = clamped;
        timerRemainingMs = clamped * 60_000L;
        timerFinished = false;
        updateTimerNavLabel();
        notifyTimerFragment();
    }

    public void toggleStartPauseTimer() {
        if (timerRunning) {
            cancelTimerInternal();
            updateTimerNavLabel();
            notifyTimerFragment();
        } else {
            if (timerRemainingMs <= 0L) {
                timerRemainingMs = timerDurationMinutes * 60_000L;
            }
            timerFinished = false;
            startTimerInternal();
        }
    }

    public void resetTimer() {
        cancelTimerInternal();
        timerRemainingMs = timerDurationMinutes * 60_000L;
        timerFinished = false;
        updateTimerNavLabel();
        notifyTimerFragment();
    }

    private void startTimerInternal() {
        timerRunning = true;
        updateTimerNavLabel();
        notifyTimerFragment();
        activeTimer = new CountDownTimer(timerRemainingMs, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                timerRemainingMs = millisUntilFinished;
                updateTimerNavLabel();
                notifyTimerFragment();
            }

            @Override
            public void onFinish() {
                timerRemainingMs = 0L;
                timerRunning = false;
                timerFinished = true;
                updateTimerNavLabel();
                notifyTimerFragment();
                Toast.makeText(MainActivity.this, "Stay4Credits: Time's up!", Toast.LENGTH_LONG).show();
            }
        }.start();
    }

    private void cancelTimerInternal() {
        if (activeTimer != null) {
            activeTimer.cancel();
            activeTimer = null;
        }
        timerRunning = false;
    }

    private void notifyTimerFragment() {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (current instanceof TimerFragment) {
            ((TimerFragment) current).refreshTimerUi();
        }
    }

    public String getTimerMovieTitle() {
        return timerMovieTitle;
    }

    public int getTimerDurationMinutes() {
        return timerDurationMinutes;
    }

    public long getTimerRemainingMs() {
        return timerRemainingMs;
    }

    public boolean isTimerRunning() {
        return timerRunning;
    }

    public boolean isTimerFinished() {
        return timerFinished;
    }

    public static String formatClock(long ms) {
        long totalSeconds = (ms + 999L) / 1000L;
        long mins = totalSeconds / 60L;
        long secs = totalSeconds % 60L;
        return String.format(Locale.US, "%02d:%02d", mins, secs);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB, currentTabIndex);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelTimerInternal();
    }
}
