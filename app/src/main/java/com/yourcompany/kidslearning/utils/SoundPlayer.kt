package com.yourcompany.kidslearning.utils

import android.content.Context
import android.media.MediaPlayer
import android.util.Log

class SoundPlayer(private val context: Context) {
    
    private var mediaPlayer: MediaPlayer? = null

    fun playSound(soundFileName: String) {
        try {
            // Release previous player if exists
            mediaPlayer?.release()
            
            // Get resource ID
            val resourceId = context.resources.getIdentifier(
                soundFileName, 
                "raw", 
                context.packageName
            )
            
            if (resourceId != 0) {
                mediaPlayer = MediaPlayer.create(context, resourceId)
                mediaPlayer?.setOnCompletionListener { mp ->
                    mp.release()
                }
                mediaPlayer?.start()
            } else {
                Log.w("SoundPlayer", "Sound file not found: $soundFileName")
            }
        } catch (e: Exception) {
            Log.e("SoundPlayer", "Error playing sound: ${e.message}")
        }
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
    }
}