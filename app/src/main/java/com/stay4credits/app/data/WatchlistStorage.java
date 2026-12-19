package com.stay4credits.app.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import com.stay4credits.app.BuildConfig;
import com.stay4credits.app.model.MovieStinger;
import com.stay4credits.app.model.TicketEntry;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WatchlistStorage {
    private static final String PREF_NAME = "stay4credits_prefs";
    private static final String KEY_SAVED_MOVIES = "s4c_offline_movies";
    private static final String KEY_TICKETS = "s4c_tickets";
    private static final String KEY_SPOILER_GUARD = "s4c_guard";
    private static final String KEY_THEATER_DIMMER = "s4c_dim";
    private static final String KEY_TMDB_API_KEY = "custom_tmdb_api_key";

    private final SharedPreferences prefs;

    public WatchlistStorage(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isSpoilerGuardEnabled() {
        return prefs.getBoolean(KEY_SPOILER_GUARD, true);
    }

    public void setSpoilerGuardEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SPOILER_GUARD, enabled).apply();
    }

    public boolean isTheaterDimmerEnabled() {
        return prefs.getBoolean(KEY_THEATER_DIMMER, false);
    }

    public void setTheaterDimmerEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_THEATER_DIMMER, enabled).apply();
    }

    public String getTmdbApiKey() {
        String custom = prefs.getString(KEY_TMDB_API_KEY, "").trim();
        if (!custom.isEmpty()) {
            return custom;
        }
        return BuildConfig.DEFAULT_TMDB_API_KEY != null
                ? BuildConfig.DEFAULT_TMDB_API_KEY.trim()
                : "";
    }

    public void setTmdbApiKey(String apiKey) {
        prefs.edit().putString(KEY_TMDB_API_KEY, apiKey != null ? apiKey.trim() : "").apply();
    }

    public boolean hasTmdbApiKey() {
        return !getTmdbApiKey().isEmpty();
    }

    public List<MovieStinger> getSavedMovies() {
        List<MovieStinger> list = new ArrayList<>();
        String raw = prefs.getString(KEY_SAVED_MOVIES, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                list.add(MovieStinger.fromJson(obj));
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    public boolean isSaved(String movieId, String title) {
        for (MovieStinger m : getSavedMovies()) {
            if ((!movieId.isEmpty() && m.getId().equals(movieId))
                    || m.getTitle().equalsIgnoreCase(title)) {
                return true;
            }
        }
        return false;
    }

    public void saveOrUpdateMovie(MovieStinger movie) {
        List<MovieStinger> current = getSavedMovies();
        if (movie.getSavedTimestamp().isEmpty()) {
            String stamp = new SimpleDateFormat("MMM d, yyyy", Locale.US).format(new Date());
            movie.setSavedTimestamp(stamp);
        }
        boolean updated = false;
        for (int i = 0; i < current.size(); i++) {
            MovieStinger existing = current.get(i);
            if ((!movie.getId().isEmpty() && existing.getId().equals(movie.getId()))
                    || existing.getTitle().equalsIgnoreCase(movie.getTitle())) {
                current.set(i, movie);
                updated = true;
                break;
            }
        }
        if (!updated) {
            current.add(0, movie);
        }
        persistMovies(current);
    }

    public void removeMovie(String movieId, String title) {
        List<MovieStinger> current = getSavedMovies();
        List<MovieStinger> filtered = new ArrayList<>();
        for (MovieStinger m : current) {
            boolean match = (!movieId.isEmpty() && m.getId().equals(movieId))
                    || m.getTitle().equalsIgnoreCase(title);
            if (!match) {
                filtered.add(m);
            }
        }
        persistMovies(filtered);
    }

    public List<TicketEntry> getTickets() {
        List<TicketEntry> list = new ArrayList<>();
        String raw = prefs.getString(KEY_TICKETS, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                list.add(TicketEntry.fromJson(arr.getJSONObject(i)));
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    public void addTicket(TicketEntry entry) {
        List<TicketEntry> current = getTickets();
        current.add(0, entry);
        persistTickets(current);
    }

    public void deleteTicket(String ticketId) {
        List<TicketEntry> current = getTickets();
        List<TicketEntry> filtered = new ArrayList<>();
        for (TicketEntry t : current) {
            if (!t.getId().equals(ticketId)) {
                filtered.add(t);
            }
        }
        persistTickets(filtered);
    }

    private void persistMovies(List<MovieStinger> list) {
        JSONArray arr = new JSONArray();
        for (MovieStinger m : list) {
            try {
                arr.put(m.toJson());
            } catch (Exception ignored) {
            }
        }
        prefs.edit().putString(KEY_SAVED_MOVIES, arr.toString()).apply();
    }

    private void persistTickets(List<TicketEntry> list) {
        JSONArray arr = new JSONArray();
        for (TicketEntry t : list) {
            try {
                arr.put(t.toJson());
            } catch (Exception ignored) {
            }
        }
        prefs.edit().putString(KEY_TICKETS, arr.toString()).apply();
    }

    public static String encodeBitmapToBase64(Bitmap bitmap) {
        if (bitmap == null) return "";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 78, out);
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }

    public static Bitmap decodeBase64ToBitmap(String base64) {
        if (base64 == null || base64.isEmpty()) return null;
        try {
            byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception e) {
            return null;
        }
    }
}
