package com.tacmed.calculator

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class MedAdapter(
    private val onClick: (Medication) -> Unit
) : RecyclerView.Adapter<MedAdapter.VH>() {

    private val items = mutableListOf<Medication>()
    private var weightKg: Double = 80.0

    fun submitList(newItems: List<Medication>, weight: Double) {
        items.clear()
        items.addAll(newItems)
        weightKg = weight
        notifyDataSetChanged()
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val card: CardView = view.findViewById(R.id.card)
        val name: TextView = view.findViewById(R.id.tvName)
        val use: TextView = view.findViewById(R.id.tvUse)
        val routeSummary: TextView = view.findViewById(R.id.tvRouteSummary)
        val meta: TextView = view.findViewById(R.id.tvMeta)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_medication, parent, false)
        return VH(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val med = items[position]
        val calculations = DoseCalculator.calculateAll(med, weightKg)

        holder.name.text = med.name
        holder.use.text = med.use
        holder.routeSummary.text = calculations.joinToString(separator = "\n") { calc ->
            "${calc.route}: ${calc.doseText} • ${calc.volumeText.removePrefix("Volume needed: ")}"
        }
        holder.meta.text = "${med.routeLabel} • ${med.contentsLabel} • ${med.concentrationLabel}"

        holder.card.setOnClickListener { onClick(med) }
    }
}
