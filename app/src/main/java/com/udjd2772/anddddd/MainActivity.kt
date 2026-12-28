package com.udjd2772.anddddd

import android.app.Activity
import android.os.Bundle
import android.content.pm.ActivityInfo
import android.view.View

class MainActivity : Activity() {
    private lateinit var game: GameView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Keep the runtime request aligned with AndroidManifest.xml.
        // GameView lays out the battlefield on a 540×960 portrait canvas.
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        game = GameView(this)
        setContentView(game)
    }
    override fun onPause() { if (::game.isInitialized) game.persist(); super.onPause() }
}
