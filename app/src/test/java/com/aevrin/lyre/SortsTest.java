/*
 * Lyre — a vibe-coded Android music player.
 * Copyright (C) 2026 Aevrin. Licensed under the GNU GPL v3 or later; see LICENSE.
 */
package com.aevrin.lyre;


import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SortsTest {
    private static final Collator COL = Collator.getInstance(Locale.US);

    private static Song song(String title, String album, int track, int year, long sec, long added, long modified) {
        return new Song(1, title, "Artist", album, null, "Rock", null, 1, year, track, 1,
                sec * 1000, "/m/" + title, added, modified, 0);
    }

    private final Song a = song("A", "Y", 2, 1999, 200, 30, 1);
    private final Song b = song("B", "Y", 1, 0, 600, 10, 3);
    private final Song c = song("C", "X", 1, 2010, 200, 20, 2);

    private String order(int sort, boolean reversed, Map<String, Smart.Stat> stats) {
        List<Song> l = new ArrayList<>(Arrays.asList(c, b, a));
        Sorts.songs(l, sort, reversed, stats, COL);
        StringBuilder sb = new StringBuilder();
        for (Song s : l) sb.append(s.title);
        return sb.toString();
    }

    @Test
    public void lengthBothWaysKeepsTiesByTitle() {
        assertEquals("BAC", order(Sorts.LENGTH, false, null));
        assertEquals("ACB", order(Sorts.LENGTH, true, null));
    }

    @Test
    public void dates() {
        assertEquals("ACB", order(Sorts.ADDED, false, null));
        assertEquals("BCA", order(Sorts.ADDED, true, null));
        assertEquals("BCA", order(Sorts.MODIFIED, false, null));
        assertEquals("ACB", order(Sorts.MODIFIED, true, null));
    }

    @Test
    public void unknownYearIsAlwaysLast() {
        assertEquals("CAB", order(Sorts.YEAR, false, null));
        assertEquals("ACB", order(Sorts.YEAR, true, null));
    }

    @Test
    public void reversedAlbumsKeepTrackOrder() {
        assertEquals("CBA", order(Sorts.ALBUM, false, null));
        assertEquals("BAC", order(Sorts.ALBUM, true, null));
    }

    @Test
    public void playsAndLastPlayed() {
        Map<String, Smart.Stat> stats = new HashMap<>();
        Smart.Stat sb = new Smart.Stat(), sc = new Smart.Stat();
        sb.plays = 1;
        sb.lastPlayed = 500;
        sc.plays = 9;
        sc.lastPlayed = 100;
        stats.put(b.path, sb);
        stats.put(c.path, sc);
        assertEquals("CBA", order(Sorts.PLAYS, false, stats));
        assertEquals("ABC", order(Sorts.PLAYS, true, stats));
        assertEquals("BCA", order(Sorts.LAST_PLAYED, false, stats));
        // Never played counts as longest ago, as in dynamic playlists.
        assertEquals("ACB", order(Sorts.LAST_PLAYED, true, stats));
    }

    private static Library.Group group(String name, Song... songs) {
        Library.Group g = new Library.Group(name, name);
        g.songs.addAll(Arrays.asList(songs));
        return g;
    }

    private static String names(List<Library.Group> l) {
        StringBuilder sb = new StringBuilder();
        for (Library.Group g : l) sb.append(g.name);
        return sb.toString();
    }

    @Test
    public void albumsAndGroups() {
        // P: 2 songs, 400 s, newest 30. Q: 1 song, 600 s, newest 10, no year.
        List<Library.Group> l = new ArrayList<>(Arrays.asList(group("Q", b), group("P", a, c)));
        Sorts.albums(l, Sorts.AL_LENGTH, false, COL);
        assertEquals("QP", names(l));
        Sorts.albums(l, Sorts.AL_ADDED, false, COL);
        assertEquals("PQ", names(l));
        Sorts.albums(l, Sorts.AL_YEAR, true, COL);
        assertEquals("PQ", names(l));
        Sorts.groups(l, Sorts.G_SONGS, true, (x, y) -> COL.compare(x.name, y.name));
        assertEquals("QP", names(l));
        Sorts.groups(l, Sorts.G_NAME, false, (x, y) -> COL.compare(x.name, y.name));
        assertEquals("PQ", names(l));
    }

    @Test
    public void everyOrderHasAName() {
        assertEquals(Sorts.MODIFIED + 1, Sorts.SONG_NAMES.length);
        assertEquals(Sorts.AL_SONGS + 1, Sorts.ALBUM_NAMES.length);
        assertEquals(Sorts.G_ADDED + 1, Sorts.GROUP_NAMES.length);
    }
}
