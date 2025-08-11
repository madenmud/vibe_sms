package com.smsforwarder.app.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.smsforwarder.app.R
import com.smsforwarder.app.adapter.NumberListAdapter
import com.smsforwarder.app.utils.PreferenceManager

class TargetNumbersFragment : Fragment() {

    private lateinit var prefManager: PreferenceManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NumberListAdapter
    private lateinit var fabAdd: FloatingActionButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_target_numbers, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        prefManager = PreferenceManager(requireContext())
        
        recyclerView = view.findViewById(R.id.recycler_view_target_numbers)
        fabAdd = view.findViewById(R.id.fab_add_target)
        
        setupRecyclerView()
        setupFab()
    }

    private fun setupRecyclerView() {
        adapter = NumberListAdapter(
            numbers = prefManager.getTargetNumbers().toMutableList(),
            onDelete = { number ->
                prefManager.removeTargetNumber(number)
                loadNumbers()
            }
        )
        
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter
    }

    private fun setupFab() {
        fabAdd.setOnClickListener {
            showAddNumberDialog()
        }
    }

    private fun showAddNumberDialog() {
        val editText = EditText(context).apply {
            hint = "Enter phone number"
            inputType = android.text.InputType.TYPE_CLASS_PHONE
        }
        
        AlertDialog.Builder(requireContext())
            .setTitle("Add Target Number")
            .setView(editText)
            .setPositiveButton("Add") { _, _ ->
                val number = editText.text.toString().trim()
                if (number.isNotEmpty()) {
                    prefManager.addTargetNumber(number)
                    loadNumbers()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadNumbers() {
        adapter.updateNumbers(prefManager.getTargetNumbers().toList())
    }

    override fun onResume() {
        super.onResume()
        loadNumbers()
    }
}