package com.stay4credits.app.data;

import android.content.Context;

import com.stay4credits.app.model.MovieStinger;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VerifiedCatalog {
    private static List<MovieStinger> cachedCatalog;

    public static synchronized List<MovieStinger> getAll(Context context) {
        if (cachedCatalog != null) {
            return new ArrayList<>(cachedCatalog);
        }
        List<MovieStinger> result = new ArrayList<>();
        try (InputStream is = context.getAssets().open("verified_movies.json");
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            JSONArray arr = new JSONArray(sb.toString());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                result.add(MovieStinger.fromJson(obj));
            }
        } catch (Exception ignored) {
        }
        cachedCatalog = result;
        return new ArrayList<>(cachedCatalog);
    }

    public static List<MovieStinger> searchLocal(Context context, String query) {
        List<MovieStinger> all = getAll(context);
        if (query == null || query.trim().isEmpty()) {
            return all;
        }
        String normalized = normalize(query);
        List<MovieStinger> matches = new ArrayList<>();
        for (MovieStinger movie : all) {
            String titleNorm = normalize(movie.getTitle());
            if (titleNorm.contains(normalized) || normalized.contains(titleNorm)) {
                matches.add(movie);
            }
        }
        return matches;
    }

    public static MovieStinger findExactMatch(Context context, String title, String releaseYear) {
        if (title == null) return null;
        String target = normalize(title);
        for (MovieStinger movie : getAll(context)) {
            if (normalize(movie.getTitle()).equals(target)) {
                if (releaseYear == null || releaseYear.isEmpty()
                        || movie.getReleaseYear().isEmpty()
                        || movie.getReleaseYear().equals(releaseYear)) {
                    return movie;
                }
            }
        }
        return null;
    }

    private static String normalize(String text) {
        return text.toLowerCase(Locale.US)
                .replaceAll("[^a-z0-9 ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
