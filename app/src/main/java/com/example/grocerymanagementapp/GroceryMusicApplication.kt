package com.example.grocerymanagementapp

import android.app.Application
import androidx.media3.exoplayer.ExoPlayer

class GroceryMusicApplication : Application() {

    lateinit var player: ExoPlayer
        private set

    override fun onCreate() {
        super.onCreate()

        player = ExoPlayer.Builder(this).build()
    }

    fun releasePlayer() {
        player.release()
    }
}