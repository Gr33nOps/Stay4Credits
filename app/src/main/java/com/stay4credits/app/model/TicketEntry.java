package com.stay4credits.app.model;

import org.json.JSONException;
import org.json.JSONObject;

public class TicketEntry {
    private final String id;
    private final String movieTitle;
    private final String dateFormatted;
    private final String photoBase64;

    public TicketEntry(String id, String movieTitle, String dateFormatted, String photoBase64) {
        this.id = id != null ? id : "";
        this.movieTitle = movieTitle != null ? movieTitle : "";
        this.dateFormatted = dateFormatted != null ? dateFormatted : "";
        this.photoBase64 = photoBase64 != null ? photoBase64 : "";
    }

    public String getId() {
        return id;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getDateFormatted() {
        return dateFormatted;
    }

    public String getPhotoBase64() {
        return photoBase64;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("movieTitle", movieTitle);
        obj.put("dateFormatted", dateFormatted);
        obj.put("photoBase64", photoBase64);
        return obj;
    }

    public static TicketEntry fromJson(JSONObject obj) {
        return new TicketEntry(
                obj.optString("id", ""),
                obj.optString("movieTitle", ""),
                obj.optString("dateFormatted", ""),
                obj.optString("photoBase64", "")
        );
    }
}
