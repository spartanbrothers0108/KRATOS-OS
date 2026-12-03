package com.spartanbrothers.kratos

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.widget.*

class NotesActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 30, 20, 20)
            setBackgroundColor(Color.rgb(12, 12, 12))
        }

        val title = TextView(this).apply {
            text = "SPARTAN NOTEPAD"
            textSize = 25f
            setTextColor(Color.RED)
        }

        val editor = EditText(this).apply {
            hint = "Write your commands here..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            minLines = 12
            gravity = android.view.Gravity.TOP
        }

        val save = Button(this).apply {
            text = "SAVE NOTES"
            setOnClickListener {
                openFileOutput("spartan_notes.txt", MODE_PRIVATE).use {
                    it.write(editor.text.toString().toByteArray())
                }
                Toast.makeText(
                    this@NotesActivity,
                    "Notes saved successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        editor.setText(
            runCatching {
                openFileInput("spartan_notes.txt").bufferedReader().use { it.readText() }
            }.getOrDefault("")
        )

        layout.addView(title)
        layout.addView(editor, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))
        layout.addView(save)

        setContentView(layout)
    }
}
