package com.tacmed.calculator

import android.graphics.Typeface
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MedDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_med_detail)

        val medName = intent.getStringExtra("MED_NAME") ?: return
        val weight = intent.getDoubleExtra("WEIGHT", 80.0)

        val med = MedicationRepository.all.find { it.name == medName } ?: return

        findViewById<TextView>(R.id.tvName).text = med.name
        findViewById<TextView>(R.id.tvUse).text = med.use

        val routeContainer = findViewById<LinearLayout>(R.id.routeContainer)
        routeContainer.removeAllViews()

        DoseCalculator.calculateAll(med, weight).forEach { calc ->
            routeContainer.addView(makeRouteBlock(calc))
        }

        findViewById<TextView>(R.id.tvInfo).text =
            "Patient weight: ${DoseCalculator.fmt(weight)} kg\n" +
            "Routes: ${med.routeLabel}\n" +
            "Contents: ${med.contentsLabel}\n" +
            "Concentration: ${med.concentrationLabel}\n" +
            "Onset: ${med.onset}\n" +
            "Peak: ${med.peak}\n" +
            "Duration: ${med.duration}"

        findViewById<TextView>(R.id.tvWarning).text = "⚠ ${med.warning}"
    }

    private fun makeRouteBlock(calc: CalculatedDose): LinearLayout {
        val block = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setBackgroundResource(R.drawable.bg_card)
        }

        block.addView(makeText("${calc.route} Route", 20f, R.color.text_primary, true))
        block.addView(makeText("Dose: ${calc.doseText}", 18f, R.color.accent_green, true))
        block.addView(makeText(calc.volumeText, 16f, R.color.text_primary, false))
        block.addView(makeText(calc.vialsText, 15f, R.color.accent_amber, false))
        block.addView(makeText(calc.remainingText, 15f, R.color.accent_blue, false))

        calc.note?.let {
            block.addView(makeText("Note: $it", 14f, R.color.text_secondary, false))
        }

        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, dp(12))
        block.layoutParams = params

        return block
    }

    private fun makeText(text: String, sizeSp: Float, colorRes: Int, bold: Boolean): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = sizeSp
            setTextColor(getColor(colorRes))
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(3), 0, dp(3))
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
