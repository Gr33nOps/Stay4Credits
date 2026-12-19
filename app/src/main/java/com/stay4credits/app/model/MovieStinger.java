package com.stay4credits.app.model;

import org.json.JSONException;
import org.json.JSONObject;

public class MovieStinger {
    private final String id;
    private final String title;
    private final String releaseYear;
    private final int runtimeMinutes;
    private final String genres;
    private final String overview;
    private final String posterUrl;
    private final boolean hasMidCredits;
    private final boolean hasPostCredits;
    private final boolean verdictVerified;
    private final String spoilerDetails;
    private final String dataSource;
    private String ticketPhotoBase64;
    private String savedTimestamp;

    public MovieStinger(
            String id,
            String title,
            String releaseYear,
            int runtimeMinutes,
            String genres,
            String overview,
            String posterUrl,
            boolean hasMidCredits,
            boolean hasPostCredits,
            boolean verdictVerified,
            String spoilerDetails,
            String dataSource,
            String ticketPhotoBase64,
            String savedTimestamp
    ) {
        this.id = id != null ? id : "";
        this.title = title != null ? title : "Unknown Movie";
        this.releaseYear = releaseYear != null ? releaseYear : "";
        this.runtimeMinutes = Math.max(0, runtimeMinutes);
        this.genres = genres != null ? genres : "";
        this.overview = overview != null ? overview : "";
        this.posterUrl = posterUrl != null ? posterUrl : "";
        this.hasMidCredits = hasMidCredits;
        this.hasPostCredits = hasPostCredits;
        this.verdictVerified = verdictVerified;
        this.spoilerDetails = spoilerDetails != null ? spoilerDetails : "";
        this.dataSource = dataSource != null ? dataSource : "Live Movie API";
        this.ticketPhotoBase64 = ticketPhotoBase64 != null ? ticketPhotoBase64 : "";
        this.savedTimestamp = savedTimestamp != null ? savedTimestamp : "";
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getReleaseYear() {
        return releaseYear;
    }

    public int getRuntimeMinutes() {
        return runtimeMinutes;
    }

    public String getGenres() {
        return genres;
    }

    public String getOverview() {
        return overview;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public boolean hasMidCredits() {
        return hasMidCredits;
    }

    public boolean hasPostCredits() {
        return hasPostCredits;
    }

    public boolean isVerdictVerified() {
        return verdictVerified;
    }

    public String getSpoilerDetails() {
        return spoilerDetails;
    }

    public String getDataSource() {
        return dataSource;
    }

    public String getTicketPhotoBase64() {
        return ticketPhotoBase64;
    }

    public void setTicketPhotoBase64(String ticketPhotoBase64) {
        this.ticketPhotoBase64 = ticketPhotoBase64 != null ? ticketPhotoBase64 : "";
    }

    public String getSavedTimestamp() {
        return savedTimestamp;
    }

    public void setSavedTimestamp(String savedTimestamp) {
        this.savedTimestamp = savedTimestamp != null ? savedTimestamp : "";
    }

    public boolean shouldStay() {
        return hasMidCredits || hasPostCredits;
    }

    public int getExtraSceneCount() {
        return (hasMidCredits ? 1 : 0) + (hasPostCredits ? 1 : 0);
    }

    public String getVerdictBadgeText() {
        if (hasMidCredits && hasPostCredits) {
            return "STAY FOR ALL CREDITS";
        } else if (hasPostCredits) {
            return "STAY TO THE VERY END";
        } else if (hasMidCredits) {
            return "STAY FOR MID-CREDITS";
        } else {
            return "SAFE TO LEAVE CINEMA";
        }
    }

    public String getShortChipText() {
        if (hasMidCredits && hasPostCredits) {
            return "STAY (Mid + Post)";
        } else if (hasPostCredits) {
            return "STAY (Post-Credits)";
        } else if (hasMidCredits) {
            return "STAY (Mid-Credits)";
        } else {
            return "LEAVE (No Extras)";
        }
    }

    public String getSpoilerFreeAdvice() {
        if (hasMidCredits && hasPostCredits) {
            return "Stay in your seat until the lights come up! There is BOTH a mid-credits scene (~2–3 min in) and a final post-credits scene at the very end.";
        } else if (hasPostCredits) {
            return "Stay until the very end of the credits roll! There is no mid-credits scene, so relax until the final post-credits stinger.";
        } else if (hasMidCredits) {
            return "Wait ~2–3 minutes for the mid-credits scene! Once it finishes, there is nothing after the full crawl — you can beat the crowd out.";
        } else {
            return "No mid-credits or post-credits scenes! As soon as the main credits start rolling, you are completely safe to leave the cinema.";
        }
    }

    public String getWaitTimeSummary() {
        if (hasMidCredits && hasPostCredits) {
            return "2 extra scenes • Wait ~6–8 min (full credits)";
        } else if (hasPostCredits) {
            return "1 post-credits scene • Wait ~6–8 min (full credits)";
        } else if (hasMidCredits) {
            return "1 mid-credits scene • Wait ~2–3 min only";
        } else {
            return "0 extra scenes • 0 min wait — exit right away";
        }
    }

    public String getMidCreditsDialogLabel() {
        return hasMidCredits ? "Yes · ~2 min in" : "No scene";
    }

    public String getPostCreditsDialogLabel() {
        return hasPostCredits ? "Yes · ~8 min in" : "No scene";
    }

    public int getSuggestedTimerMinutes() {
        if (hasPostCredits) return 8;
        if (hasMidCredits) return 2;
        return 8;
    }

    public String getFormattedMeta() {
        StringBuilder sb = new StringBuilder();
        if (!releaseYear.isEmpty()) {
            sb.append(releaseYear);
        }
        if (runtimeMinutes > 0) {
            if (sb.length() > 0) sb.append(" • ");
            int hrs = runtimeMinutes / 60;
            int mins = runtimeMinutes % 60;
            if (hrs > 0) {
                sb.append(hrs).append("h ").append(mins).append("m");
            } else {
                sb.append(mins).append("m");
            }
        }
        if (!genres.isEmpty()) {
            if (sb.length() > 0) sb.append(" • ");
            sb.append(genres);
        }
        return sb.toString();
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("title", title);
        obj.put("releaseYear", releaseYear);
        obj.put("runtimeMinutes", runtimeMinutes);
        obj.put("genres", genres);
        obj.put("overview", overview);
        obj.put("posterUrl", posterUrl);
        obj.put("hasMidCredits", hasMidCredits);
        obj.put("hasPostCredits", hasPostCredits);
        obj.put("verdictVerified", verdictVerified);
        obj.put("spoilerDetails", spoilerDetails);
        obj.put("dataSource", dataSource);
        obj.put("ticketPhotoBase64", ticketPhotoBase64);
        obj.put("savedTimestamp", savedTimestamp);
        return obj;
    }

    public static MovieStinger fromJson(JSONObject obj) {
        return new MovieStinger(
                obj.optString("id", ""),
                obj.optString("title", "Unknown Movie"),
                obj.optString("releaseYear", ""),
                obj.optInt("runtimeMinutes", 0),
                obj.optString("genres", ""),
                obj.optString("overview", ""),
                obj.optString("posterUrl", ""),
                obj.optBoolean("hasMidCredits", false),
                obj.optBoolean("hasPostCredits", false),
                obj.optBoolean("verdictVerified", true),
                obj.optString("spoilerDetails", ""),
                obj.optString("dataSource", "Verified Catalog"),
                obj.optString("ticketPhotoBase64", ""),
                obj.optString("savedTimestamp", "")
        );
    }
}
