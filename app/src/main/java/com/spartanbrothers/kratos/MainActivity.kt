package com.spartanbrothers.kratos

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

class MainActivity : Activity() {

    private val red = Color.rgb(195, 35, 35)
    private val black = Color.rgb(9, 9, 9)
    private val white = Color.WHITE
    private var startY = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = black
        window.navigationBarColor = black
        showHome()
    }

    private fun panel(color: Int, radius: Float, stroke: Int = red): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
            setStroke(2, stroke)
        }
    }

    private fun label(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun openPackage(pkg: String) {
        try {
            val intent = packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) startActivity(intent)
            else Toast.makeText(this, "App not installed", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to open app", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showHome() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(14, 12, 14, 10)
            setBackgroundColor(black)
        }

        page.addView(
            label("Ω  KRATOS OS", 27f, white, true),
            LinearLayout.LayoutParams(-1, 48)
        )

        page.addView(
            label("SPARTAN BROTHERS", 13f, red, true),
            LinearLayout.LayoutParams(-1, 28)
        )

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(75, 13, 13),
                    Color.rgb(25, 12, 12),
                    black
                )
            ).apply { cornerRadius = 30f }
        }

        hero.addView(label("Ω", 100f, red, true))
        hero.addView(label("THE SPARTAN WARRIOR", 23f, white, true))
        hero.addView(label("BUILT FOR WARRIORS", 13f, Color.LTGRAY))

        hero.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startY = event.y
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (startY - event.y > 65) showDrawer()
                    true
                }
                else -> true
            }
        }

        page.addView(
            hero,
            LinearLayout.LayoutParams(-1, 0, 1f).apply {
                setMargins(0, 12, 0, 12)
            }
        )

        val search = EditText(this).apply {
            hint = "Search apps..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(white)
            textSize = 16f
            singleLine = true
            background = panel(Color.rgb(25, 25, 25), 35f)
            setPadding(18, 0, 18, 0)
            setOnFocusChangeListener { _, focused ->
                if (focused) showDrawer()
            }
        }

        page.addView(search, LinearLayout.LayoutParams(-1, 48))

        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        addShortcut(dock, "⌁", "Termux") {
            openPackage("com.termux")
        }

        addShortcut(dock, "▤", "Notes") {
            startActivity(Intent(this, NotesActivity::class.java))
        }

        addShortcut(dock, "◎", "Browser") {
            openPackage("com.android.chrome")
        }

        addShortcut(dock, "▣", "Files") {
            openPackage("com.google.android.documentsui")
        }

        page.addView(
            dock,
            LinearLayout.LayoutParams(-1, 75)
        )

        page.addView(
            label("▲  SWIPE UP FOR APPLICATIONS", 11f, Color.GRAY),
            LinearLayout.LayoutParams(-1, 25)
        )

        setContentView(page)
    }

    private fun addShortcut(
        dock: LinearLayout,
        symbol: String,
        name: String,
        action: () -> Unit
    ) {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setOnClickListener { action() }
        }

        val icon = label(symbol, 27f, red, true)
        icon.background = panel(Color.rgb(25, 25, 25), 60f)

        item.addView(icon, LinearLayout.LayoutParams(44, 44))
        item.addView(label(name, 12f, white))

        dock.addView(item, LinearLayout.LayoutParams(0, -1, 1f))
    }

    private fun getApps(): List<ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)

        return packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy {
                it.loadLabel(packageManager).toString().lowercase()
            }
    }

    private fun showDrawer() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 14, 12, 10)
            setBackgroundColor(black)
        }

        page.addView(
            label("YOUR APPLICATIONS", 23f, white, true),
            LinearLayout.LayoutParams(-1, 42)
        )

        page.addView(
            label("SPARTAN APP DRAWER", 12f, red, true),
            LinearLayout.LayoutParams(-1, 27)
        )

        val search = EditText(this).apply {
            hint = "Search applications..."
            setHintTextColor(Color.GRAY)
            setTextColor(white)
            textSize = 16f
            singleLine = true
            background = panel(Color.rgb(28, 28, 28), 30f)
            setPadding(16, 0, 16, 0)
        }

        page.addView(search, LinearLayout.LayoutParams(-1, 48))

        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = false
        }

        scroll.addView(grid)
        page.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val apps = getApps()

        fun populate(query: String) {
            grid.removeAllViews()

            val filtered = apps.filter {
                it.loadLabel(packageManager).toString()
                    .contains(query, ignoreCase = true)
            }

            filtered.forEach { app ->
                val item = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(3, 12, 3, 12)
                    setOnClickListener {
                        val launch = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_LAUNCHER)
                            component = android.content.ComponentName(
                                app.activityInfo.packageName,
                                app.activityInfo.name
                            )
                        }
                        startActivity(launch)
                    }
                }

                val icon = ImageView(this).apply {
                    setImageDrawable(app.loadIcon(packageManager))
                    background = panel(Color.rgb(30, 25, 25), 60f)
                    setPadding(9, 9, 9, 9)
                }

                item.addView(icon, LinearLayout.LayoutParams(54, 54))

                item.addView(
                    label(
                        app.loadLabel(packageManager).toString(),
                        11f,
                        white
                    ),
                    LinearLayout.LayoutParams(-1, 38)
                )

                grid.addView(
                    item,
                    GridLayout.LayoutParams().apply {
                        width = 0
                        height = ViewGroup.LayoutParams.WRAP_CONTENT
                        columnSpec = GridLayout.spec(
                            GridLayout.UNDEFINED, 1f
                        )
                    }
                )
            }
        }

        populate("")

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                populate(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        val back = Button(this).apply {
            text = "BACK TO HOME"
            setTextColor(white)
            setBackgroundColor(Color.rgb(35, 35, 35))
            setOnClickListener { showHome() }
        }

        page.addView(back, LinearLayout.LayoutParams(-1, 48))

        setContentView(page)
    }

    override fun onBackPressed() {
        showHome()
    }
}
