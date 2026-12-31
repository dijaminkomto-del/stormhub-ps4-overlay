package com.stormhub.ps4

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class OverlayControllerService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    private lateinit var statusText: TextView

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForegroundServiceNotification()
        showOverlay()
    }

    private fun startForegroundServiceNotification() {
        val channelId = "stormhub_overlay_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "StormHub PS4 Overlay",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification: Notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
                .setContentTitle("StormHub PS4 Overlay Aktif")
                .setContentText("Kontroler virtual sedang tampil di layar")
                .setSmallIcon(android.R.drawable.ic_menu_game)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("StormHub PS4 Overlay Aktif")
                .setContentText("Kontroler virtual sedang tampil di layar")
                .setSmallIcon(android.R.drawable.ic_menu_game)
                .build()
        }

        startForeground(101, notification)
    }

    private fun showOverlay() {
        if (overlayView != null) return

        val alpha = ControllerPrefs.getAlpha(this)
        val scale = ControllerPrefs.getScale(this)
        val preset = ControllerPrefs.getPreset(this)

        val root = FrameLayout(this).apply {
            setPadding(dp(12), dp(12), dp(12), dp(12))
            this.alpha = alpha
        }

        // Indikator atas (preset + tombol tutup)
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = pillBackground(Color.argb(180, 18, 22, 32))
            setPadding(dp(12), dp(6), dp(8), dp(6))
        }

        statusText = TextView(this).apply {
            text = "$preset • Siap"
            setTextColor(Color.WHITE)
            textSize = 12f
        }

        val closeBtn = Button(this).apply {
            text = "Tutup"
            textSize = 11f
            setTextColor(Color.WHITE)
            background = pillBackground(Color.argb(210, 170, 45, 55))
            setOnClickListener { stopSelf() }
        }

        topBar.addView(statusText)
        topBar.addView(closeBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(34)).apply {
            leftMargin = dp(8)
        })

        val topParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        }
        root.addView(topBar, topParams)

        // Analog kiri
        val stickSize = (dp(128) * scale).toInt()
        val leftStick = AnalogStickView(this).apply {
            onMove = { x, y ->
                val active = kotlin.math.hypot(x, y) > 0.15f
                statusText.text = if (active) {
                    "$preset • Stick: ${"%.1f".format(x)}, ${"%.1f".format(y)}"
                } else {
                    "$preset • Siap"
                }
            }
        }
        val leftParams = FrameLayout.LayoutParams(stickSize, stickSize).apply {
            gravity = Gravity.BOTTOM or Gravity.START
            bottomMargin = dp(16)
            leftMargin = dp(12)
        }
        root.addView(leftStick, leftParams)

        // Tombol L1 / R1 di atas kanan
        val shoulderRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        shoulderRow.addView(makeActionButton("L1", Color.argb(210, 60, 72, 92), scale))
        shoulderRow.addView(makeActionButton("R1", Color.argb(210, 60, 72, 92), scale).apply {
            leftMargin = dp(8)
        })
        val shoulderParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            bottomMargin = (dp(168) * scale).toInt()
            rightMargin = dp(16)
        }
        root.addView(shoulderRow, shoulderParams)

        // Kluster tombol PS4 (□, △, ○, ✕)
        val faceGrid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val rowTop = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        rowTop.addView(makeActionButton("△", Color.argb(220, 42, 148, 112), scale))

        val rowMid = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        rowMid.addView(makeActionButton("□", Color.argb(220, 198, 92, 168), scale))
        rowMid.addView(makeActionButton("○", Color.argb(220, 205, 68, 78), scale).apply {
            leftMargin = (dp(36) * scale).toInt()
        })

        val rowBot = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        rowBot.addView(makeActionButton("✕", Color.argb(220, 74, 126, 214), scale))

        faceGrid.addView(rowTop)
        faceGrid.addView(rowMid)
        faceGrid.addView(rowBot)

        val faceParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            bottomMargin = dp(16)
            rightMargin = dp(12)
        }
        root.addView(faceGrid, faceParams)

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        overlayView = root
        windowManager.addView(root, params)
    }

    private fun makeActionButton(label: String, color: Int, scale: Float): Button {
        val size = (dp(54) * scale).toInt()
        return Button(this).apply {
            text = label
            textSize = 15f
            setTextColor(Color.WHITE)
            background = circleBackground(color)
            layoutParams = LinearLayout.LayoutParams(size, size)
            setOnClickListener {
                val preset = ControllerPrefs.getPreset(this@OverlayControllerService)
                statusText.text = "$preset • Tekan $label"
            }
        }
    }

    private fun circleBackground(color: Int) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
        setStroke(dp(2), Color.argb(180, 255, 255, 255))
    }

    private fun pillBackground(color: Int) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(20).toFloat()
        setColor(color)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        overlayView?.let {
            windowManager.removeView(it)
            overlayView = null
        }
        super.onDestroy()
    }
}
