package com.stay4credits.app.data;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.view.View;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PosterImageLoader {
    private static final PosterImageLoader INSTANCE = new PosterImageLoader();
    private static final int TARGET_POSTER_PX = 180;

    private final LruCache<String, Bitmap> memoryCache;
    private final Set<String> inFlightUrls = ConcurrentHashMap.newKeySet();
    private final ExecutorService executor = Executors.newFixedThreadPool(4);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private PosterImageLoader() {
        int maxMemoryKb = (int) (Runtime.getRuntime().maxMemory() / 1024);
        int cacheSizeKb = Math.max(4096, Math.min(16384, maxMemoryKb / 10));
        memoryCache = new LruCache<String, Bitmap>(cacheSizeKb) {
            @Override
            protected int sizeOf(String key, Bitmap value) {
                return value.getByteCount() / 1024;
            }
        };
    }

    public static PosterImageLoader getInstance() {
        return INSTANCE;
    }

    public void load(String urlString, ImageView targetView, View fallbackView) {
        targetView.setTag(urlString);
        if (urlString == null || urlString.isEmpty()) {
            targetView.setImageDrawable(null);
            if (fallbackView != null) fallbackView.setVisibility(View.VISIBLE);
            return;
        }
        Bitmap cached = memoryCache.get(urlString);
        if (cached != null) {
            targetView.setImageBitmap(cached);
            if (fallbackView != null) fallbackView.setVisibility(View.GONE);
            return;
        }
        targetView.setImageDrawable(null);
        if (fallbackView != null) fallbackView.setVisibility(View.VISIBLE);

        if (!inFlightUrls.add(urlString)) {
            // Already downloading; poll cache briefly once finished
            mainHandler.postDelayed(() -> {
                if (urlString.equals(targetView.getTag())) {
                    Bitmap ready = memoryCache.get(urlString);
                    if (ready != null) {
                        targetView.setImageBitmap(ready);
                        if (fallbackView != null) fallbackView.setVisibility(View.GONE);
                    }
                }
            }, 600);
            return;
        }

        executor.execute(() -> {
            try {
                Bitmap downloaded = fetchSampledBitmap(urlString);
                if (downloaded != null) {
                    memoryCache.put(urlString, downloaded);
                    mainHandler.post(() -> {
                        if (urlString.equals(targetView.getTag())) {
                            targetView.setImageBitmap(downloaded);
                            if (fallbackView != null) fallbackView.setVisibility(View.GONE);
                        }
                    });
                }
            } finally {
                inFlightUrls.remove(urlString);
            }
        });
    }

    private Bitmap fetchSampledBitmap(String urlString) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(4500);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "Stay4Credits/1.0");
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return null;
            }
            byte[] data;
            try (InputStream is = conn.getInputStream();
                 ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
                byte[] chunk = new byte[8192];
                int read;
                while ((read = is.read(chunk)) != -1) {
                    buffer.write(chunk, 0, read);
                }
                data = buffer.toByteArray();
            }

            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, bounds);

            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while (maxDim / (sample * 2) >= TARGET_POSTER_PX) {
                sample *= 2;
            }

            BitmapFactory.Options decodeOpts = new BitmapFactory.Options();
            decodeOpts.inSampleSize = sample;
            decodeOpts.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeByteArray(data, 0, data.length, decodeOpts);
        } catch (Exception ignored) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
