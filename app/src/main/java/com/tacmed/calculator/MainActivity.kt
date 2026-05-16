package com.tacmed.calculator

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var etWeight: EditText
    private lateinit var etSearch: EditText
    private lateinit var rvMeds: RecyclerView
    private lateinit var adapter: MedAdapter

    private var selectedCategory: MedCategory? = null
    private var weightKg: Double = 80.0
    private var searchText: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etWeight = findViewById(R.id.etWeight)
        etSearch = findViewById(R.id.etSearch)
        rvMeds = findViewById(R.id.rvMeds)

        adapter = MedAdapter { med ->
            val intent = Intent(this, MedDetailActivity::class.java)
            intent.putExtra("MED_NAME", med.name)
            intent.putExtra("WEIGHT", weightKg)
            startActivity(intent)
        }

        rvMeds.layoutManager = LinearLayoutManager(this)
        rvMeds.adapter = adapter

        setupButtons()
        setupInputs()
        refreshList()
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnAll).setOnClickListener {
            selectedCategory = null
            refreshList()
        }

        findViewById<Button>(R.id.btnPain).setOnClickListener {
            selectedCategory = MedCategory.PAIN
            refreshList()
        }

        findViewById<Button>(R.id.btnCardiac).setOnClickListener {
            selectedCategory = MedCategory.CARDIAC
            refreshList()
        }

        findViewById<Button>(R.id.btnHemorrhage).setOnClickListener {
            selectedCategory = MedCategory.HEMORRHAGE
            refreshList()
        }

        findViewById<Button>(R.id.btnOther).setOnClickListener {
            selectedCategory = MedCategory.OTHER
            refreshList()
        }
    }

    private fun setupInputs() {
        etWeight.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                weightKg = s?.toString()?.toDoubleOrNull() ?: 80.0
                refreshList()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchText = s?.toString()?.trim()?.lowercase() ?: ""
                refreshList()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun refreshList() {
        val filtered = MedicationRepository.all.filter { med ->
            val matchesCategory = selectedCategory == null || med.category == selectedCategory
            val matchesSearch = searchText.isBlank()
                    || med.name.lowercase().contains(searchText)
                    || med.use.lowercase().contains(searchText)
                    || med.routeLabel.lowercase().contains(searchText)
                    || med.concentrationLabel.lowercase().contains(searchText)

            matchesCategory && matchesSearch
        }

        adapter.submitList(filtered, weightKg)
    }
}
