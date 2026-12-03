package com.spartanbrothers.kratos

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val red = Color.rgb(190, 35, 35)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(Color.rgb(10, 10, 10))
        }

        val title = TextView(this).apply {
            text = "⚔ KRATOS"
            textSize = 34f
            setTextColor(red)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "SPARTAN BROTHERS\n(Harshraj and Ojas Pratap Singh)"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val pod = Button(this).apply {
            text = "SPARTAN WARRIOR COMMAND POD"
            setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage("com.termux")
                if (launch != null) startActivity(launch)
                else Toast.makeText(
                    this@MainActivity,
                    "Please install Termux first",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val notes = Button(this).apply {
            text = "SPARTAN NOTEPAD"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, NotesActivity::class.java))
            }
        }

        val heading = TextView(this).apply {
            text = "YOUR APPLICATIONS"
            textSize = 17f
            setTextColor(red)
            setPadding(0, 24, 0, 12)
        }

        val apps = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(pod)
        root.addView(notes)
        root.addView(heading)
        root.addView(apps)

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val installedApps = packageManager
            .queryIntentActivities(intent, 0)
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }

        for (app in installedApps) {
            val button = Button(this).apply {
                text = app.loadLabel(packageManager).toString()
                setOnClickListener {
                    val launchIntent = packageManager
                        .getLaunchIntentForPackage(app.activityInfo.packageName)
                    if (launchIntent != null) startActivity(launchIntent)
                }
            }
            apps.addView(button)
        }
    }
}
