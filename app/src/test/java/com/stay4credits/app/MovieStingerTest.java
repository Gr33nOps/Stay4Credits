package com.stay4credits.app;

import com.stay4credits.app.model.MovieStinger;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MovieStingerTest {

    @Test
    public void verdictWhenBothMidAndPostCreditsExist() {
        MovieStinger movie = new MovieStinger(
                "1", "Deadpool & Wolverine", "2024", 128, "Action",
                "Overview", "", true, true, true, "Spoilers", "TMDB", "", ""
        );
        assertTrue(movie.shouldStay());
        assertEquals(2, movie.getExtraSceneCount());
        assertEquals("STAY FOR ALL CREDITS", movie.getVerdictBadgeText());
        assertEquals("2024 • 2h 8m • Action", movie.getFormattedMeta());
    }

    @Test
    public void verdictWhenOnlyMidCreditsExists() {
        MovieStinger movie = new MovieStinger(
                "2", "Moana 2", "2024", 100, "Animation",
                "Overview", "", true, false, true, "Mid scene", "TMDB", "", ""
        );
        assertTrue(movie.shouldStay());
        assertEquals(1, movie.getExtraSceneCount());
        assertEquals("STAY FOR MID-CREDITS", movie.getVerdictBadgeText());
    }

    @Test
    public void verdictWhenOnlyPostCreditsExists() {
        MovieStinger movie = new MovieStinger(
                "3", "John Wick: Chapter 4", "2023", 169, "Action",
                "Overview", "", false, true, true, "Post scene", "TMDB", "", ""
        );
        assertTrue(movie.shouldStay());
        assertEquals(1, movie.getExtraSceneCount());
        assertEquals("STAY TO THE VERY END", movie.getVerdictBadgeText());
    }

    @Test
    public void verdictWhenNoExtraScenesExist() {
        MovieStinger movie = new MovieStinger(
                "4", "Dune: Part Two", "2024", 166, "Sci-Fi",
                "Overview", "", false, false, true, "None", "TMDB", "", ""
        );
        assertFalse(movie.shouldStay());
        assertEquals(0, movie.getExtraSceneCount());
        assertEquals("SAFE TO LEAVE CINEMA", movie.getVerdictBadgeText());
    }
}

