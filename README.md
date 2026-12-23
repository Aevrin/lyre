# Lyre

A small, private, open-source music player for Android, in the spirit of Shuttle+.

> **Vibe-coded.** Lyre is written largely by an AI model (Claude, by Anthropic) under
> human direction, review and on-device testing. It is not the work of an experienced
> Android team. Read the code before trusting it, and expect rough edges.

- No ads, no analytics, no accounts, and **no internet permission**.
- Free software under the [GNU GPL v3 or later](LICENSE).
- Android 13+.

## Status: 0.3

### What it does

- **Library from Android's media scanner.** Lyre doesn't scan storage itself: it reads
  MediaStore, so the library is there instantly and updates when Android finds new files.
  Tabs for Songs, Albums, Artists (by album artist), Genres, Folders and Playlists, with
  search across songs, albums and artists (filter to one type with the chips). Tracks shorter or longer than a set length can be hidden. Every song in a
  search, or the whole Songs tab, can be played, queued, added to a playlist, tag-edited or
  blacklisted at once. Tap the **Lyre** title to reload.
- **Sorting** (the sort button; pick the current sort again to reverse it):
  - *Songs:* title, artist, album, date added, year, length, play count, last played, date modified.
  - *Albums:* title, artist, year, date added, total length, number of songs.
  - *Artists, genres, folders:* name, number of songs, total length, date added (newest song).
  - *Inside an artist, genre or folder:* its own order (albums or file names) or any song sort,
    remembered separately for each kind. Playlists keep their own order.
- **Blacklist you can switch off.** Hide songs, albums, artists, genres or folders (a folder
  includes its subfolders) from their ⋮ menu, or whole search results at once. *Settings →
  Blacklist → Use blacklist* turns it off and on without clearing it. *Manage blacklist* opens it
  on its own screen with search, type filters and multi-select removal.
  Blacklisted songs stay out of the library, search, Shuffle/Play all and dynamic playlists, but a
  song you put in a playlist (Favorites included) still plays there, marked "Blacklisted". From the
  blacklist screen, ⋮ adds an entry's songs to a playlist or Favorites; each entry shows how many of
  its songs are in playlists. M3U imports bring in blacklisted songs too.
- **Volume normalization**, so you don't keep reaching for the volume:
  - *Auto* (default) measures each track's loudness the way ReplayGain 2.0 does (EBU R128),
    once per file, cached. Upcoming tracks are measured in the background, or measure the
    whole library at once from Settings. ReplayGain tags are used until a track is measured.
  - *ReplayGain track / album* uses tags from your tagger, falling back to the measurement.
  - Target loudness, pre-amp and the gain for not-yet-measured tracks are adjustable.
  - *Volume for this song* (Now Playing ⋮, or the tag editor for one or many songs): an adjustment
    of ±12 dB on top of the automatic gain, for songs that measure loud because of one loud moment
    but sound quiet. Heard live while you drag; saved in Lyre, kept through tag edits and backups.
  - *Skip silence at the end of songs* (off by default; 5–30 s): the same measuring pass records
    where a song's last sound ends (about −60 dBFS); playback moves on 1 s later when the
    remaining silence is longer than the setting. Silence in the middle is never skipped, so
    hidden tracks survive. Repeat-one, the next track and the end of the queue behave as if the
    song had ended normally, and it doesn't count as a skip.
  - Gain is applied with Android's DynamicsProcessing effect plus a limiter, so boosting
    quiet tracks can't clip. Now Playing shows the gain applied to the current track.
- **Tag editor.** Title, artist, album, album artist, genre, year, track, disc, composer,
  comment and cover art, for one song or many at once (an album, artist, ...). Artist and
  album artist suggest names already in your library after two letters. Android asks
  once per save for permission to modify the files; the media scanner then re-reads them.
  Uses jaudiotagger: MP3, FLAC, Ogg Vorbis, M4A/MP4, WMA, WAV, AIFF, DSF.
- **Playlists** with drag-to-reorder, **M3U export** (one playlist, or all of them into a
  folder) with relative or absolute paths, and **M3U import**.
- **Dynamic playlists** that update themselves from rules: title, artist, album, album artist,
  genre, folder, year, length, play count, skip count, last played and date added (e.g. "added
  more than 365 days ago", "played at least 5 times", "longer than 10 minutes"). Match all or
  any rule, pick an order (random, most played, newest added, ...) and an optional limit. Start
  blank or from a preset; save one as a regular playlist or export it as M3U.
  A play counts after half a track or 4 minutes of listening; a skip is pressing Next within
  the first 30 seconds.
- **Duplicate finder** (Settings → Library → Find duplicates): *same song* (title and artist
  ignoring case, punctuation and accents, lengths within 3 seconds, so an MP3 and a FLAC of one
  track match) or *identical files* (byte-for-byte). Each copy shows its full file location,
  format, bitrate and size; the suggested keeper (lossless, then highest bitrate) is marked.
  Remove all extras at once or pick by hand; files go to Android's trash (restorable for 30
  days) and playlists switch to the copy you kept.
- **Unplayable files** are skipped automatically, with a short message (it stops after a run of
  failures). *Settings → Library → Find unplayable files* lists formats Android can't decode
  (WMA, APE, WavPack, DSD, ...), empty files and files that failed to play; *Check every file*
  also opens each one to catch damaged files. Remove them to the trash or blacklist them.
  Plays MP3, AAC/M4A, Ogg Vorbis, Opus, FLAC and WAV.
- **Queue:** play next, add to queue, drag to reorder, swipe to remove, save as a playlist.
- **Browsing from cars and Bluetooth head units** (and Android Auto): artists, albums, genres,
  playlists (with favorites and dynamic playlists), folders and songs. Picking a song plays its
  album or playlist from that song. Whether the stereo can browse depends on its Bluetooth (AVRCP)
  version; very old units only have play/pause/skip.
- Next on the last song wraps to the first (even with repeat off), and next/previous resume
  playback when paused, from every control (app, notification, widget, headset, car).
- Shuffle, repeat (also on the notification and lock screen), sleep timer (minutes or end of track), gapless playback, lock-screen,
  notification, Bluetooth and headset controls (Media3), resume where you left off.
  External equalizer apps can attach to Lyre's audio.
- **Layout:** choose which tabs show and the text size; long lists have a draggable scrollbar with a
  letter bubble; song lists start with Shuffle all / Play all; the mini player has a queue button.
- **Themes:** dark (default), black for OLED screens, light, or follow the system, with a choice of
  accent color (aquamarine, blue, teal, indigo, purple, green).
- **Equalizer:** 10 bands with presets, on the same audio effect as normalization (so it shares the
  limiter). From Now Playing or Settings.
- **Favorites:** heart on Now Playing, "Add to favorites" in menus (including for whole albums or
  search results), a Favorites list on the Playlists tab, and a "Favorite" rule for dynamic playlists.
- **Widgets:** a 4×1 and a 4×2 (with art), with previous / play-pause / next. Play resumes your last
  queue even when Lyre isn't running.
- **Backup and restore:** one JSON file with playlists, dynamic playlists, the blacklist, favorites,
  play counts, loudness measurements and settings (Settings → Backup).

### Permissions

| Permission | Why |
|---|---|
| Music and audio (`READ_MEDIA_AUDIO`) | Read the library from Android's media scanner. The one prompt. |
| Foreground service (media playback), wake lock | Keep playing with the screen off. Granted at install. |

Saving tags uses Android's per-file "Allow Lyre to modify…" dialog instead of "All files access".

## Release notes

Play's "What's new" text comes from `distribution/whatsnew/whatsnew-en-US` (500 characters
max), updated with each change.

## Building

CI (`.github/workflows/build.yml`) builds a debug APK and runs the unit tests on every push.
`play.yml` builds a signed bundle and publishes to Play testing tracks once its secrets and
variables are set (see the comments at the top of that file).

Locally: Gradle 9.5+, JDK 17+, Android SDK 36. `gradle :app:assembleDebug`.
For signed builds, copy `signing.properties.example` to `signing.properties`.

## Libraries

- [AndroidX Media3](https://github.com/androidx/media) (Apache-2.0): playback and media session.
- [AndroidX RecyclerView](https://developer.android.com/jetpack/androidx/releases/recyclerview) (Apache-2.0).
- [jaudiotagger](https://bitbucket.org/ijabz/jaudiotagger) (LGPL-2.1): reading and writing tags.
