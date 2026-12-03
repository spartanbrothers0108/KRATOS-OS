package com.spartanbrothers.kratos

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class NotesActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 24, 18, 18)
            setBackgroundColor(Color.rgb(12, 12, 12))
        }

        val title = TextView(this).apply {
            text = "⚔ SPARTAN COMMAND LIBRARY"
            textSize = 23f
            setTextColor(Color.RED)
        }

        val guide = """
KRATOS OS - COMMAND GUIDE
SPARTAN BROTHERS

========== TERMUX BASICS ==========

Update packages:
pkg update && pkg upgrade -y

Install Git:
pkg install git -y

Install Python:
pkg install python -y

Install C++:
pkg install clang -y

Install Java:
pkg install openjdk-17 -y

Install Node.js:
pkg install nodejs -y

Install Nano:
pkg install nano -y

========== PYTHON ==========

Check version:
python --version

Create file:
nano hello.py

Run Python:
python hello.py

Install package:
pip install PACKAGE_NAME

========== C / C++ ==========

Create file:
nano main.cpp

Compile:
clang++ main.cpp -o main

Run:
./main

========== JAVA ==========

Check Java:
java -version

Create:
nano Main.java

Run:
java Main.java

========== JAVASCRIPT ==========

Create:
nano app.js

Run:
node app.js

========== GIT & GITHUB ==========

Check Git:
git --version

Initialize:
git init

Add files:
git add .

Commit:
git commit -m "Update project"

Push:
git push

Pull:
git pull

Clone:
git clone REPOSITORY_URL

========== KRATOS PROJECT ==========

Open project:
cd ~/KRATOS-OS

List files:
ls -la

Build APK:
gradle assembleDebug

========== NOTES ==========

Write your own commands below.
Always check commands before running.
Use authorized development environments only.
""".trimIndent()

        val editor = EditText(this).apply {
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            textSize = 13f
            gravity = Gravity.TOP
            setPadding(12, 12, 12, 12)
            setText(
                getSharedPreferences("notes", MODE_PRIVATE)
                    .getString("content", guide)
            )
            setBackgroundColor(Color.rgb(25, 25, 25))
            minLines = 20
        }

        val save = Button(this).apply {
            text = "SAVE COMMANDS"
            setOnClickListener {
                getSharedPreferences("notes", MODE_PRIVATE)
                    .edit()
                    .putString("content", editor.text.toString())
                    .apply()

                Toast.makeText(
                    this@NotesActivity,
                    "Commands saved!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        root.addView(title)
        root.addView(editor, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(save)

        setContentView(root)
    }
}
