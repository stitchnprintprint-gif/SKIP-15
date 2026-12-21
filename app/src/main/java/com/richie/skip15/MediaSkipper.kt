package com.richie.skip15

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock

/** Finds whatever is playing (Spotify, podcasts, YouTube Music...) and moves it by a number of ms. */
object MediaSkipper {

    private fun pickController(ctx: Context): MediaController? {
        val msm = ctx.getSystemService(MediaSessionManager::class.java) ?: return null
        val sessions = try {
            msm.getActiveSessions(ComponentName(ctx, SkipListenerService::class.java))
        } catch (e: SecurityException) {
            return null // notification access not granted yet
        }
        return sessions.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?: sessions.firstOrNull()
    }

    /** Returns null on success, or a short message saying what went wrong. */
    fun skip(ctx: Context, deltaMs: Long): String? {
        val controller = pickController(ctx) ?: return "Nothing is playing"
        val state = controller.playbackState ?: return "Nothing is playing"

        if (state.actions and PlaybackState.ACTION_SEEK_TO == 0L) {
            return "This app doesn't allow seeking"
        }

        // The reported position is from the last update, so work out where it is right now.
        var position = state.position
        if (state.state == PlaybackState.STATE_PLAYING && state.lastPositionUpdateTime > 0) {
            val elapsed = SystemClock.elapsedRealtime() - state.lastPositionUpdateTime
            position += (elapsed * state.playbackSpeed).toLong()
        }

        var target = (position + deltaMs).coerceAtLeast(0L)
        val duration = controller.metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
        if (duration > 0) target = target.coerceAtMost(duration - 1000L)

        controller.transportControls.seekTo(target)
        return null
    }
}
