RelativeLayout.LayoutParams.WRAP_CONTENT
            ).apply { addRule(RelativeLayout.ALIGN_PARENT_BOTTOM) }
        }

        val wpBtn = Button(this).apply {
            text = "Выбрать обои из галереи"
            setOnClickListener { pickImageLauncher.launch("image/*") }
        }
        controls.addView(wpBtn)

        val fontRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val fontNames = listOf("Обычный", "Жирный", "Тонкий", "Моно", "С засечками")
        fontNames.forEachIndexed { index, name ->
            val btn = Button(this).apply {
                text = name
                textSize = 11f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener {
                    previewClock.typeface = getFontByIndex(index)
                    prefs.edit().putInt("clock_font", index).apply()
                }
            }
            fontRow.addView(btn)
        }
        controls.addView(fontRow)

        val colorRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val colors = listOf(Color.WHITE, Color.CYAN, Color.YELLOW, Color.parseColor("#FF6B6B"), Color.parseColor("#6BCB77"))
        colors.forEach { color ->
            val btn = Button(this).apply {
                text = "●"
                setBackgroundColor(color)
                setTextColor(Color.BLACK)
                layoutParams = LinearLayout.LayoutParams(0, 90, 1f)
                setOnClickListener {
                    previewClock.setTextColor(color)
                    prefs.edit().putInt("clock_color", color).apply()
                }
            }
            colorRow.addView(btn)
        }
        controls.addView(colorRow)

        val sizeSeek = SeekBar(this).apply {
            max = 120
            progress = (prefs.getFloat("clock_size", 72f) - 24f).toInt()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    val size = (progress + 24).toFloat()
                    previewClock.textSize = size
                    prefs.edit().putFloat("clock_size", size).apply()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        controls.addView(sizeSeek)

        val pinInput = EditText(this).apply {
            hint = "PIN-код (например, 1234)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setText(prefs.getString("user_pin", "1234"))
        }
        controls.addView(pinInput)

        val startBtn = Button(this).apply {
            text = "Включить экран блокировки"
            setOnClickListener {
                prefs.edit().putString("user_pin", pinInput.text.toString()).apply()
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else {
                    ContextCompat.startForegroundService(this@MainActivity, Intent(this@MainActivity, LockService::class.java))
                    Toast.makeText(this@MainActivity, "Блокировка включена! Проверьте спецвозможности.", Toast.LENGTH_LONG).show()
                }
            }
        }
        controls.addView(startBtn)

        val accBtn = Button(this).apply {
            text = "Защита кнопки «Домой» (Спецвозможности)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        controls.addView(accBtn)

        root.addView(controls)
        setContentView(root)
    }

    companion object {
        fun getFontByIndex(index: Int): Typeface = when (index) {
            1 -> Typeface.create("sans-serif", Typeface.BOLD)
            2 -> Typeface.create("sans-serif-light", Typeface.NORMAL)
            3 -> Typeface.MONOSPACE
            4 -> Typeface.SERIF
            else -> Typeface.DEFAULT
        }
    }
}