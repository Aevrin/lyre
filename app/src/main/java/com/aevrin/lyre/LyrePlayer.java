/*
 * Lyre — a vibe-coded Android music player.
 * Copyright (C) 2026 Aevrin. Licensed under the GNU GPL v3 or later; see LICENSE.
 */
package com.aevrin.lyre;


import androidx.annotation.NonNull;
import androidx.media3.common.C;
import androidx.media3.common.ForwardingPlayer;
import androidx.media3.common.Player;
import androidx.media3.common.Timeline;

/**
 * The player the media session (and so the app, notification, lock screen, widget,
 * headset and car) talks to. Two changes from the plain player:
 * <ul>
 *   <li>Next on the last song goes back to the first, even with repeat off.</li>
 *   <li>Next and previous start playback if it was paused.</li>
 * </ul>
 */
final class LyrePlayer extends ForwardingPlayer {

    LyrePlayer(Player player) { super(player); }

    @NonNull
    @Override
    public Commands getAvailableCommands() {
        Commands c = super.getAvailableCommands();
        if (getMediaItemCount() == 0) return c;
        // Next is always possible with a queue: on the last song it wraps to the first.
        return c.buildUpon().add(COMMAND_SEEK_TO_NEXT).add(COMMAND_SEEK_TO_NEXT_MEDIA_ITEM).build();
    }

    @Override
    public boolean isCommandAvailable(int command) {
        if ((command == COMMAND_SEEK_TO_NEXT || command == COMMAND_SEEK_TO_NEXT_MEDIA_ITEM) && getMediaItemCount() > 0) {
            return true;
        }
        return super.isCommandAvailable(command);
    }

    @Override
    public void seekToNext() { next(); }

    @Override
    public void seekToNextMediaItem() { next(); }

    @Override
    public void seekToPrevious() {
        super.seekToPrevious();
        playIfPaused();
    }

    @Override
    public void seekToPreviousMediaItem() {
        super.seekToPreviousMediaItem();
        playIfPaused();
    }

    private void next() {
        if (getMediaItemCount() == 0) return;
        if (super.hasNextMediaItem()) {
            super.seekToNextMediaItem();
        } else {
            // Last song (repeat off): start over from the first song in play order.
            Timeline t = getCurrentTimeline();
            int first = t.isEmpty() ? 0 : t.getFirstWindowIndex(getShuffleModeEnabled());
            super.seekTo(first == C.INDEX_UNSET ? 0 : first, 0);
        }
        playIfPaused();
    }

    private void playIfPaused() {
        if (getPlaybackState() == STATE_IDLE) prepare();
        if (!getPlayWhenReady()) play();
    }
}
