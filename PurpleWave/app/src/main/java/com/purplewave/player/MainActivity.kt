package com.purplewave.player

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform

class MainActivity : AppCompatActivity() {
    private var controller: MediaController? = null
    private lateinit var title: TextView
    private lateinit var subtitle: TextView
    private lateinit var playButton: Button

    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            val name = it.lastPathSegment?.substringAfterLast('/') ?: "Аудиофайл"
            title.text = name
            subtitle.text = "Локальный аудиофайл"
            controller?.setMediaItem(MediaItem.fromUri(it))
            controller?.prepare()
            controller?.play()
            playButton.text = "Ⅱ"
            updatePythonPlaylist(name)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        title = findViewById(R.id.songTitle)
        subtitle = findViewById(R.id.songSubtitle)
        playButton = findViewById(R.id.playButton)

        if (!Python.isStarted()) Python.start(AndroidPlatform(this))
        findViewById<Button>(R.id.chooseButton).setOnClickListener {
            picker.launch(arrayOf("audio/*"))
        }
        playButton.setOnClickListener {
            val player = controller ?: return@setOnClickListener
            if (player.isPlaying) {
                player.pause()
                playButton.text = "▶"
            } else {
                player.play()
                playButton.text = "Ⅱ"
            }
        }

        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        future.addListener({ controller = future.get() }, MoreExecutors.directExecutor())
    }

    private fun updatePythonPlaylist(trackName: String) {
        try {
            val module = Python.getInstance().getModule("playlist")
            module.callAttr("remember_track", trackName)
            findViewById<TextView>(R.id.statusText).text = "Добавлено в историю • Python engine активен"
        } catch (_: Exception) {
            findViewById<TextView>(R.id.statusText).text = "Воспроизведение запущено"
        }
    }

    override fun onDestroy() {
        controller?.release()
        controller = null
        super.onDestroy()
    }
}
