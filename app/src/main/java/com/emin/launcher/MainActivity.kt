package com.emin.launcher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

class MainActivity : Activity() {

    private lateinit var grid: GridLayout
    private lateinit var search: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(245, 246, 250)
        window.navigationBarColor = Color.rgb(245, 246, 250)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 35, 20, 20)
            setBackgroundColor(Color.rgb(245, 246, 250))
        }

        val title = TextView(this).apply {
            text = "Emin Launcher"
            textSize = 28f
            setTextColor(Color.rgb(25, 30, 45))
            gravity = Gravity.CENTER_VERTICAL
        }

        val subtitle = TextView(this).apply {
            text = "Tətbiqlər"
            textSize = 14f
            setTextColor(Color.GRAY)
            setPadding(0, 8, 0, 20)
        }

        search = EditText(this).apply {
            hint = "Tətbiq axtar..."
            singleLine = true
            textSize = 16f
            setPadding(18, 8, 18, 8)
            setBackgroundColor(Color.WHITE)
        }

        grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = true
        }

        val scroll = ScrollView(this).apply {
            addView(grid)
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(search, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 55
        ))
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
        showApps("")

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                showApps(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun showApps(query: String) {
        grid.removeAllViews()

        val apps = packageManager.getInstalledApplications(0)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }
            .filter {
                packageManager.getApplicationLabel(it).toString()
                    .contains(query, ignoreCase = true)
            }

        for (app in apps) {
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(4, 12, 4, 12)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    packageManager.getLaunchIntentForPackage(app.packageName)?.let {
                        startActivity(it)
                    }
                }
            }

            val icon = ImageView(this).apply {
                setImageDrawable(packageManager.getApplicationIcon(app))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            tile.addView(icon, LinearLayout.LayoutParams(52, 52))

            val label = TextView(this).apply {
                text = packageManager.getApplicationLabel(app)
                textSize = 11f
                gravity = Gravity.CENTER
                maxLines = 2
                setTextColor(Color.rgb(35, 40, 55))
                setPadding(0, 6, 0, 0)
            }

            tile.addView(label, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ))

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            }

            grid.addView(tile, params)
        }
    }
}
