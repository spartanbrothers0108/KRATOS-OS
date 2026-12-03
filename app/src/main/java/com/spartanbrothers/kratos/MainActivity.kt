package com.spartanbrothers.kratos

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.widget.*

class MainActivity : Activity() {

    private val red = Color.rgb(190, 35, 35)
    private val black = Color.rgb(12, 12, 12)
    private lateinit var root: LinearLayout
    private lateinit var content: FrameLayout

    private fun panel(color: Int, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
            setStroke(2, red)
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int
    ) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = black
        window.navigationBarColor = black

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(black)
        }

        content = FrameLayout(this)
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        setContentView(root)
        showHome()
    }

    private fun openPackage(pkg: String) {
        val intent = packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) startActivity(intent)
        else Toast.makeText(this, "App is not installed", Toast.LENGTH_SHORT).show()
    }

    private fun shortcut(label: String, symbol: String, action: () -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(5, 10, 5, 10)
        }

        val icon = text(symbol, 27f, Color.WHITE).apply {
            background = panel(Color.rgb(35, 25, 25), 28f)
        }

        box.addView(icon, LinearLayout.LayoutParams(58, 58))
        box.addView(text(label, 12f, Color.WHITE))

        box.setOnClickListener { action() }
        dock.addView(box, LinearLayout.LayoutParams(0, -2, 1f))
    }

    private lateinit var dock: LinearLayout

    private fun showHome() {
        content.removeAllViews()

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 24, 18, 12)
            gravity = Gravity.CENTER_HORIZONTAL
        }

        page.addView(text("⚔ KRATOS OS ⚔", 27f, Color.WHITE))
        page.addView(text("SPARTAN BROTHERS", 12f, red))

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(65, 12, 12),
                    Color.rgb(20, 20, 20),
                    Color.BLACK
                )
            ).apply { cornerRadius = 28f }
        }

        hero.addView(text("Ω", 75f, red))
        hero.addView(text("THE SPARTAN WARRIOR", 18f, Color.WHITE))
        hero.addView(text("BUILT FOR WARRIORS", 12f, Color.LTGRAY))

        page.addView(hero, LinearLayout.LayoutParams(-1, 0, 1f))

        val search = EditText(this).apply {
            hint = "Search apps..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            background = panel(Color.rgb(28, 28, 28), 35f)
            setPadding(18, 8, 18, 8)
        }

        page.addView(search, LinearLayout.LayoutParams(-1, 52).apply {
            topMargin = 15
            bottomMargin = 12
        })

        val quick = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        dock = quick
        shortcut("Termux", ">_",) { openPackage("com.termux") }
        shortcut("Notes", "▤") {
            startActivity(Intent(this, NotesActivity::class.java))
        }
        shortcut("Browser", "◎") {
            openPackage("com.android.chrome")
        }
        shortcut("Files", "▣") {
            openPackage("com.google.android.documentsui")
        }

        page.addView(quick)

        val arrow = TextView(this).apply {
            text = "⌃"
            textSize = 38f
            setTextColor(red)
            gravity = Gravity.CENTER
            setOnClickListener { showDrawer() }
        }

        page.addView(arrow, LinearLayout.LayoutParams(-1, 58))
        page.addView(text("SWIPE UP FOR APPLICATIONS", 10f, Color.LTGRAY))

        content.addView(page)

        var startY = 0f
        page.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startY = event.y
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (startY - event.y > 80) showDrawer()
                    true
                }
                else -> true
            }
        }
    }

    private fun showDrawer() {
        content.removeAllViews()

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(15, 20, 15, 10)
            setBackgroundColor(black)
        }

        page.addView(text("YOUR APPLICATIONS", 23f, Color.WHITE))
        page.addView(text("SPARTAN APP DRAWER", 11f, red))

        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply {
            columnCount = 4
            setPadding(0, 18, 0, 10)
        }

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val apps = packageManager.queryIntentActivities(intent, 0)
            .sortedBy {
                it.loadLabel(packageManager).toString().lowercase()
            }

        for (app in apps) {
            val pkg = app.activityInfo.packageName

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(3, 12, 3, 12)
            }

            val icon = ImageView(this).apply {
                setImageDrawable(app.loadIcon(packageManager))
                setPadding(11, 11, 11, 11)
                background = panel(Color.rgb(35, 23, 23), 28f)
            }

            item.addView(icon, LinearLayout.LayoutParams(58, 58))
            item.addView(
                text(
                    app.loadLabel(packageManager).toString(),
                    11f,
                    Color.WHITE
                )
            )

            item.setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage(pkg)
                if (launch != null) startActivity(launch)
            }

            grid.addView(item, GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            })
        }

        scroll.addView(grid)
        page.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val back = Button(this).apply {
            text = "BACK TO HOME"
            setOnClickListener { showHome() }
        }

        page.addView(back)
        content.addView(page)
    }

    override fun onBackPressed() {
        showHome()
    }
}
