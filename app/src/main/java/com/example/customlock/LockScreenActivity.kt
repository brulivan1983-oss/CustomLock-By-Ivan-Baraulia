package com.example.customlock

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import java.io.File

class LockScreenActivity : AppCompatActivity() {

    companion object {
        var isLocked = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isLocked = true

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_FULLSCREEN
        )

        val prefs = getSharedPreferences("lock_prefs", Context.MODE_PRIVATE)
        val savedPin = prefs.getString("user_pin", "1234") ?: "1234"

        val root = RelativeLayout(this).apply { setBackgroundColor(Color.BLACK) }

        val bg = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            layoutParams = RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.MATCH_PARENT
            )
            val wpFile = File(filesDir, "custom_wallpaper.jpg")
            if (wpFile.exists()) setImageBitmap(BitmapFactory.decodeFile(wpFile.absolutePath))
        }
        root.addView(bg)

        val authorTag = TextView(this).apply {
            text = "By Иван Барауля"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#00E676"))
            setShadowLayer(6f, 2f, 2f, Color.BLACK)
            setPadding(0, 48, 32, 0)
            layoutParams = RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                addRule(RelativeLayout.ALIGN_PARENT_TOP)
                addRule(RelativeLayout.ALIGN_PARENT_END)
            }
        }
        root.addView(authorTag)

        val clock = TextClock(this).apply {
            format24Hour = "HH:mm"
            textSize = prefs.getFloat("clock_size", 72f)
            setTextColor(prefs.getInt("clock_color", Color.WHITE))
            typeface = MainActivity.getFontByIndex(prefs.getInt("clock_font", 0))
            x = prefs.getFloat("clock_x", 150f)
            y = prefs.getFloat("clock_y", 250f)
        }
        root.addView(clock)

        val unlockBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 64)
            setBackgroundColor(Color.parseColor("#99000000"))
            layoutParams = RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
            ).apply { addRule(RelativeLayout.ALIGN_PARENT_BOTTOM) }
        }

        val pinField = EditText(this).apply {
            hint = "Введите PIN-код"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
        }
        unlockBox.addView(pinField)

        val unlockBtn = Button(this).apply {
            text = "Разблокировать по PIN"
            setOnClickListener {
                if (pinField.text.toString() == savedPin) {
                    unlockDevice()
                } else {
                    Toast.makeText(this@LockScreenActivity, "Неверный PIN", Toast.LENGTH_SHORT).show()
                }
            }
        }
        unlockBox.addView(unlockBtn)

        val bioBtn = Button(this).apply {
            text = "Отпечаток пальца / Лицо"
            setOnClickListener { showBiometricPrompt() }
        }
        unlockBox.addView(bioBtn)

        root.addView(unlockBox)
        setContentView(root)

        showBiometricPrompt()
    }

    private fun unlockDevice() {
        isLocked = false
        finish()
    }

    private fun showBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    unlockDevice()
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Разблокировка")
            .setSubtitle("Приложите палец или посмотрите на экран")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
            .setNegativeButtonText("Использовать PIN-код")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {}

    override fun onDestroy() {
        isLocked = false
        super.onDestroy()
    }
}