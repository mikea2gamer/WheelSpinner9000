package com.example.wheelspinner

import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var WheelView: WheelView
    private val items = mutableListOf<String>()

    private lateinit var soundPool: SoundPool

    private var clickSound = 0
    private var tickSound = 0
    private var winnerSound = 0

    private val handler = Handler(Looper.getMainLooper())
    private var isSpinning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

    // sound (pleaseworkpleaseworkpleaseworkpleaseworkpleasework)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(audioAttributes)
            .build()

        clickSound = soundPool.load(this, R.raw.click, 1)
        tickSound = soundPool.load(this, R.raw.tick, 1)
        winnerSound = soundPool.load(this, R.raw.winner, 1)

        // the ui

        val resultText = findViewById<TextView>(R.id.resultText)
        val clearButton = findViewById<Button>(R.id.clearButton)

        WheelView = findViewById(R.id.wheelView)

        val input = findViewById<EditText>(R.id.inputText)
        val addButton = findViewById<Button>(R.id.addButton)
        val spinButton = findViewById<Button>(R.id.spinButton)

        // doohickey

        clearButton.setOnClickListener {

            soundPool.play(
                clickSound,
                1f, 1f,
                1, 0, 1f
            )

            items.clear()
            WheelView.setItems(items)
            resultText.text = ""
        }

        // thingamajig

        addButton.setOnClickListener {

            soundPool.play(
                clickSound,
                1f, 1f,
                1, 0, 1f
            )

            val text = input.text.toString()

            if (text.isNotEmpty()) {
                items.add(text)
                WheelView.setItems(items)
                input.text.clear()
            }
        }

        // watchamacallit

        spinButton.setOnClickListener {

            soundPool.play(
                clickSound,
                1f, 1f,
                1, 0, 1f
            )

            if (items.size >= 2) {

                startTicking()

                WheelView.spin { selectedIndex ->

                    isSpinning = false

                    val selectedName = items[selectedIndex]

                    resultText.text = selectedName

                    soundPool.play(
                        winnerSound,
                        1f, 1f,
                        1, 0, 1f
                    )

                    items.removeAt(selectedIndex)
                    WheelView.setItems(items)
                }
            }
        }
    }

    private fun startTicking() {

        isSpinning = true

        val delays = listOf(
            50L, 50L, 50L, 50L, 50L,
            70L, 70L, 70L,
            100L, 100L,
            150L, 150L,
            250L,
            400L,
            600L,
            800L,
            1000L
        )

        var totalDelay = 0L

        for (delay in delays) {

            totalDelay += delay

            handler.postDelayed({

                if (isSpinning) {

                    soundPool.play(
                        tickSound,
                        1f, 1f,
                        1, 0, 1f
                    )
                }

            }, totalDelay)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPool.release()
    }
}