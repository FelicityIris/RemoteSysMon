package dev.felicityiris.remotesysmon.widgets

import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

import java.util.Locale

class CpuUsageWidget(context: Context) : LinearLayout(context), RemoteSysMonWidget {
    private val titleText: TextView
    private val valueText: TextView

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        setPadding(32, 32, 32, 32)
        titleText = TextView(context).apply {
            text = "CPU Usage"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
        }
        valueText = TextView(context).apply {
            text = "--%"
            textSize = 36f
        }
        addView(titleText)
        addView(valueText)
    }

    override fun requiredMetrics(): Set<String> {
        return setOf("cpu.usage")
    }

    override fun onMetricUpdate(metric: String, value: Double) {
        if (metric != "cpu.usage") {
            return
        }
        valueText.text = String.format(Locale.US, "%.1f%%", value)
    }
}