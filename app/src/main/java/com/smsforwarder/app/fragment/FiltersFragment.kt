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
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.smsforwarder.app.R
import com.smsforwarder.app.adapter.NumberListAdapter
import com.smsforwarder.app.utils.PreferenceManager

class FiltersFragment : Fragment() {

    private lateinit var prefManager: PreferenceManager
    private lateinit var switchWhitelist: SwitchMaterial
    private lateinit var switchBlacklist: SwitchMaterial
    private lateinit var recyclerWhitelist: RecyclerView
    private lateinit var recyclerBlacklist: RecyclerView
    private lateinit var chipGroupKeywords: ChipGroup
    private lateinit var fabAddWhitelist: FloatingActionButton
    private lateinit var fabAddBlacklist: FloatingActionButton
    private lateinit var fabAddKeyword: FloatingActionButton
    
    private lateinit var whitelistAdapter: NumberListAdapter
    private lateinit var blacklistAdapter: NumberListAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_filters, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        prefManager = PreferenceManager(requireContext())
        
        initViews(view)
        setupSwitches()
        setupRecyclerViews()
        setupFabs()
        loadData()
    }

    private fun initViews(view: View) {
        switchWhitelist = view.findViewById(R.id.switch_whitelist)
        switchBlacklist = view.findViewById(R.id.switch_blacklist)
        recyclerWhitelist = view.findViewById(R.id.recycler_whitelist)
        recyclerBlacklist = view.findViewById(R.id.recycler_blacklist)
        chipGroupKeywords = view.findViewById(R.id.chip_group_keywords)
        fabAddWhitelist = view.findViewById(R.id.fab_add_whitelist)
        fabAddBlacklist = view.findViewById(R.id.fab_add_blacklist)
        fabAddKeyword = view.findViewById(R.id.fab_add_keyword)
    }

    private fun setupSwitches() {
        switchWhitelist.isChecked = prefManager.isWhitelistEnabled()
        switchWhitelist.setOnCheckedChangeListener { _, isChecked ->
            prefManager.setWhitelistEnabled(isChecked)
            updateWhitelistVisibility(isChecked)
        }
        
        switchBlacklist.isChecked = prefManager.isBlacklistEnabled()
        switchBlacklist.setOnCheckedChangeListener { _, isChecked ->
            prefManager.setBlacklistEnabled(isChecked)
            updateBlacklistVisibility(isChecked)
        }
    }

    private fun setupRecyclerViews() {
        whitelistAdapter = NumberListAdapter(
            numbers = mutableListOf(),
            onDelete = { number ->
                prefManager.removeFromWhitelist(number)
                loadWhitelist()
            }
        )
        
        blacklistAdapter = NumberListAdapter(
            numbers = mutableListOf(),
            onDelete = { number ->
                prefManager.removeFromBlacklist(number)
                loadBlacklist()
            }
        )
        
        recyclerWhitelist.layoutManager = LinearLayoutManager(context)
        recyclerWhitelist.adapter = whitelistAdapter
        
        recyclerBlacklist.layoutManager = LinearLayoutManager(context)
        recyclerBlacklist.adapter = blacklistAdapter
    }

    private fun setupFabs() {
        fabAddWhitelist.setOnClickListener {
            showAddNumberDialog("Add to Whitelist") { number ->
                prefManager.addToWhitelist(number)
                loadWhitelist()
            }
        }
        
        fabAddBlacklist.setOnClickListener {
            showAddNumberDialog("Add to Blacklist") { number ->
                prefManager.addToBlacklist(number)
                loadBlacklist()
            }
        }
        
        fabAddKeyword.setOnClickListener {
            showAddKeywordDialog()
        }
    }

    private fun showAddNumberDialog(title: String, onAdd: (String) -> Unit) {
        val editText = EditText(context).apply {
            hint = "Enter phone number"
            inputType = android.text.InputType.TYPE_CLASS_PHONE
        }
        
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setView(editText)
            .setPositiveButton("Add") { _, _ ->
                val number = editText.text.toString().trim()
                if (number.isNotEmpty()) {
                    onAdd(number)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddKeywordDialog() {
        val editText = EditText(context).apply {
            hint = "Enter keyword"
        }
        
        AlertDialog.Builder(requireContext())
            .setTitle("Add Keyword Filter")
            .setView(editText)
            .setPositiveButton("Add") { _, _ ->
                val keyword = editText.text.toString().trim()
                if (keyword.isNotEmpty()) {
                    val keywords = prefManager.getKeywords().toMutableSet()
                    keywords.add(keyword)
                    prefManager.setKeywords(keywords)
                    loadKeywords()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadData() {
        loadWhitelist()
        loadBlacklist()
        loadKeywords()
        updateWhitelistVisibility(prefManager.isWhitelistEnabled())
        updateBlacklistVisibility(prefManager.isBlacklistEnabled())
    }

    private fun loadWhitelist() {
        whitelistAdapter.updateNumbers(prefManager.getWhitelist().toList())
    }

    private fun loadBlacklist() {
        blacklistAdapter.updateNumbers(prefManager.getBlacklist().toList())
    }

    private fun loadKeywords() {
        chipGroupKeywords.removeAllViews()
        
        prefManager.getKeywords().forEach { keyword ->
            val chip = Chip(context).apply {
                text = keyword
                isCloseIconVisible = true
                setOnCloseIconClickListener {
                    val keywords = prefManager.getKeywords().toMutableSet()
                    keywords.remove(keyword)
                    prefManager.setKeywords(keywords)
                    loadKeywords()
                }
            }
            chipGroupKeywords.addView(chip)
        }
    }

    private fun updateWhitelistVisibility(enabled: Boolean) {
        val visibility = if (enabled) View.VISIBLE else View.GONE
        recyclerWhitelist.visibility = visibility
        fabAddWhitelist.visibility = visibility
    }

    private fun updateBlacklistVisibility(enabled: Boolean) {
        val visibility = if (enabled) View.VISIBLE else View.GONE
        recyclerBlacklist.visibility = visibility
        fabAddBlacklist.visibility = visibility
    }
}