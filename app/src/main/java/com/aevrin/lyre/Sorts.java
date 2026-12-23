/*
 * Lyre — a vibe-coded Android music player.
 * Copyright (C) 2026 Aevrin. Licensed under the GNU GPL v3 or later; see LICENSE.
 */
package com.aevrin.lyre;


import java.text.Collator;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToLongFunction;

/**
 * Every order the library can be shown in. Reversing flips only the field being
 * sorted by: ties stay in title order either way.
 *
 * The numbers are saved in settings and backups, so add new ones at the end.
 */
final class Sorts {
    private Sorts() { }

    // Songs
    static final int TITLE = 0, ARTIST = 1, ALBUM = 2, ADDED = 3, YEAR = 4, LENGTH = 5, PLAYS = 6,
            LAST_PLAYED = 7, MODIFIED = 8;
    // Albums
    static final int AL_TITLE = 0, AL_ARTIST = 1, AL_YEAR = 2, AL_ADDED = 3, AL_LENGTH = 4, AL_SONGS = 5;
    // Artists, genres and folders
    static final int G_NAME = 0, G_SONGS = 1, G_LENGTH = 2, G_ADDED = 3;

    // {name, natural direction, reversed direction}, indexed by the numbers above.
    static final String[][] SONG_NAMES = {{"Title", "A→Z", "Z→A"}, {"Artist", "A→Z", "Z→A"},
            {"Album", "A→Z", "Z→A"}, {"Date added", "newest first", "oldest first"},
            {"Year", "newest first", "oldest first"}, {"Length", "longest first", "shortest first"},
            {"Play count", "most first", "least first"}, {"Last played", "most recent first", "longest ago first"},
            {"Date modified", "newest first", "oldest first"}};
    static final String[][] ALBUM_NAMES = {{"Title", "A→Z", "Z→A"}, {"Artist", "A→Z", "Z→A"},
            {"Year", "newest first", "oldest first"}, {"Date added", "newest first", "oldest first"},
            {"Length", "longest first", "shortest first"}, {"Number of songs", "most first", "fewest first"}};
    static final String[][] GROUP_NAMES = {{"Name", "A→Z", "Z→A"}, {"Number of songs", "most first", "fewest first"},
            {"Length", "longest first", "shortest first"}, {"Date added", "newest first", "oldest first"}};

    /** True if songs(...) needs play statistics for this order. */
    static boolean needsStats(int sort) { return sort == PLAYS || sort == LAST_PLAYED; }

    /** stats (by path) may be null unless needsStats(sort). */
    static void songs(List<Song> list, int sort, boolean reversed, Map<String, Smart.Stat> stats, Collator col) {
        Comparator<Song> title = (a, b) -> col.compare(a.title, b.title);
        switch (sort) {
            case ARTIST:
                list.sort(Sorts.<Song>flip((a, b) -> col.compare(a.artist, b.artist), reversed).thenComparing(title));
                break;
            case ALBUM:
                // Tracks stay in album order even when the albums run Z→A.
                list.sort(Sorts.<Song>flip((a, b) -> col.compare(a.album, b.album), reversed)
                        .thenComparingInt(s -> s.disc).thenComparingInt(s -> s.track).thenComparing(title));
                break;
            case ADDED: byNumber(list, s -> s.dateAdded, reversed, title); break;
            case YEAR: byYear(list, s -> s.year, reversed, title); break;
            case LENGTH: byNumber(list, s -> s.duration, reversed, title); break;
            case PLAYS: byNumber(list, s -> plays(stats, s), reversed, title); break;
            case LAST_PLAYED: byNumber(list, s -> lastPlayed(stats, s), reversed, title); break;
            case MODIFIED: byNumber(list, s -> s.dateModified, reversed, title); break;
            default: list.sort(flip(title, reversed)); break;
        }
    }

    static void albums(List<Library.Group> list, int sort, boolean reversed, Collator col) {
        Comparator<Library.Group> title = (a, b) -> col.compare(a.name, b.name);
        switch (sort) {
            case AL_ARTIST:
                list.sort(Sorts.<Library.Group>flip((a, b) -> col.compare(a.sub, b.sub), reversed).thenComparing(title));
                break;
            case AL_YEAR: byYear(list, g -> g.first() == null ? 0 : g.first().year, reversed, title); break;
            case AL_ADDED: byNumber(list, Sorts::added, reversed, title); break;
            case AL_LENGTH: byNumber(list, Library.Group::duration, reversed, title); break;
            case AL_SONGS: byNumber(list, g -> g.songs.size(), reversed, title); break;
            default: list.sort(flip(title, reversed)); break;
        }
    }

    /** Artists, genres and folders; name is how that tab compares names (folders use the path). */
    static void groups(List<Library.Group> list, int sort, boolean reversed, Comparator<Library.Group> name) {
        switch (sort) {
            case G_SONGS: byNumber(list, g -> g.songs.size(), reversed, name); break;
            case G_LENGTH: byNumber(list, Library.Group::duration, reversed, name); break;
            case G_ADDED: byNumber(list, Sorts::added, reversed, name); break;
            default: list.sort(flip(name, reversed)); break;
        }
    }

    /** When the newest song in a group was added (seconds). */
    static long added(Library.Group g) {
        long max = 0;
        for (Song s : g.songs) max = Math.max(max, s.dateAdded);
        return max;
    }

    static int plays(Map<String, Smart.Stat> stats, Song s) {
        Smart.Stat t = stats == null ? null : stats.get(s.path);
        return t == null ? 0 : t.plays;
    }

    /** ms, 0 = never. */
    static long lastPlayed(Map<String, Smart.Stat> stats, Song s) {
        Smart.Stat t = stats == null ? null : stats.get(s.path);
        return t == null ? 0 : t.lastPlayed;
    }

    // ---------------------------------------------------------------- scrollbar bubble (about 4 characters)

    static String minutes(long ms) {
        return ms < 60_000 ? ms / 1000 + "s" : ms / 60_000 + "m";
    }

    static String year(long ms) {
        if (ms <= 0) return "–";
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(ms);
        return String.valueOf(c.get(Calendar.YEAR));
    }

    // ---------------------------------------------------------------- helpers

    private static <T> Comparator<T> flip(Comparator<T> c, boolean reversed) {
        return reversed ? Collections.reverseOrder(c) : c;
    }

    /** Largest first, or smallest first when reversed. Each key is worked out once, not per comparison. */
    private static <T> void byNumber(List<T> list, ToLongFunction<T> key, boolean reversed, Comparator<T> tie) {
        Map<T, Long> keys = new IdentityHashMap<>();
        for (T t : list) keys.put(t, key.applyAsLong(t));
        Comparator<T> up = (a, b) -> Long.compare(keys.get(a), keys.get(b));
        list.sort(flip(up, !reversed).thenComparing(tie));
    }

    /** By year, with unknown years (0) last in both directions. */
    private static <T> void byYear(List<T> list, ToLongFunction<T> year, boolean reversed, Comparator<T> tie) {
        byNumber(list, t -> {
            long y = year.applyAsLong(t);
            return y > 0 ? y : reversed ? Long.MAX_VALUE : Long.MIN_VALUE;
        }, reversed, tie);
    }
}
