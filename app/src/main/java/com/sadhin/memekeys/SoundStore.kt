package com.sadhin.memekeys

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.net.Uri

/** Per-letter sounds: user-assigned meme sound, or a default musical note. */
object SoundStore {
    private var player: MediaPlayer? = null
    private var tone: ToneGenerator? = null

    fun uriFor(context: Context, letter: String): String? =
        context.getSharedPreferences("memekeys", Context.MODE_PRIVATE)
            .getString("sound_$letter", null)

    fun setUri(context: Context, letter: String, uri: String?) {
        val prefs = context.getSharedPreferences("memekeys", Context.MODE_PRIVATE).edit()
        if (uri == null) prefs.remove("sound_$letter") else prefs.putString("sound_$letter", uri)
        prefs.apply()
    }

    fun play(context: Context, letter: String) {
        try {
            val uri = uriFor(context, letter.uppercase())
            if (uri != null) {
                player?.release()
                player = MediaPlayer().apply {
                    setDataSource(context, Uri.parse(uri))
                    prepare()
                    start()
                }
                return
            }
        } catch (_: Exception) {}
        // Default: a different musical tone per letter.
        try {
            if (tone == null) tone = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
            val index = (letter.uppercase().firstOrNull()?.code ?: 65) - 65
            val tones = intArrayOf(
                ToneGenerator.TONE_DTMF_1, ToneGenerator.TONE_DTMF_2, ToneGenerator.TONE_DTMF_3,
                ToneGenerator.TONE_DTMF_4, ToneGenerator.TONE_DTMF_5, ToneGenerator.TONE_DTMF_6,
                ToneGenerator.TONE_DTMF_7, ToneGenerator.TONE_DTMF_8, ToneGenerator.TONE_DTMF_9,
                ToneGenerator.TONE_DTMF_0, ToneGenerator.TONE_DTMF_S, ToneGenerator.TONE_DTMF_P,
                ToneGenerator.TONE_PROP_BEEP, ToneGenerator.TONE_PROP_BEEP2, ToneGenerator.TONE_PROP_ACK,
                ToneGenerator.TONE_PROP_NACK, ToneGenerator.TONE_PROP_PROMPT
            )
            tone?.startTone(tones[((index % tones.size) + tones.size) % tones.size], 140)
        } catch (_: Exception) {}
    }
}
