package com.smsforwarder.app.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.smsforwarder.app.R
import com.smsforwarder.app.utils.PreferenceManager

class SettingsFragment : Fragment() {

    private lateinit var prefManager: PreferenceManager
    private lateinit var textMessageFormat: TextView
    private lateinit var buttonEditFormat: MaterialButton
    private lateinit var buttonResetDefaults: MaterialButton
    private lateinit var textAppInfo: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        prefManager = PreferenceManager(requireContext())
        
        initViews(view)
        setupButtons()
        loadSettings()
    }

    private fun initViews(view: View) {
        textMessageFormat = view.findViewById(R.id.text_message_format)
        buttonEditFormat = view.findViewById(R.id.button_edit_format)
        buttonResetDefaults = view.findViewById(R.id.button_reset_defaults)
        textAppInfo = view.findViewById(R.id.text_app_info)
        
        textAppInfo.text = """
            SMS Forwarder v1.0
            
            This app automatically forwards incoming SMS messages to designated phone numbers.
            
            Features:
            • Automatic SMS forwarding
            • Multiple target numbers
            • Whitelist/Blacklist filtering
            • Keyword filtering
            • Forwarding logs
            • Custom message format
            
            Important:
            • Keep the app running in background
            • Disable battery optimization
            • Grant all required permissions
        """.trimIndent()
    }

    private fun setupButtons() {
        buttonEditFormat.setOnClickListener {
            showEditFormatDialog()
        }
        
        buttonResetDefaults.setOnClickListener {
            showResetDialog()
        }
    }

    private fun loadSettings() {
        textMessageFormat.text = prefManager.getMessageFormat()
    }

    private fun showEditFormatDialog() {
        val editText = EditText(context).apply {
            setText(prefManager.getMessageFormat())
            hint = "Enter message format"
        }
        
        AlertDialog.Builder(requireContext())
            .setTitle("Edit Message Format")
            .setMessage("Available placeholders:\n{sender} - Original sender\n{message} - Message content\n{time} - Timestamp")
            .setView(editText)
            .setPositiveButton("Save") { _, _ ->
                val format = editText.text.toString().trim()
                if (format.isNotEmpty()) {
                    prefManager.setMessageFormat(format)
                    loadSettings()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showResetDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Reset to Defaults")
            .setMessage("This will reset all settings to default values. Are you sure?")
            .setPositiveButton("Reset") { _, _ ->
                resetAllSettings()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun resetAllSettings() {
        prefManager.setMessageFormat("From: {sender}\nTime: {time}\nMessage: {message}")
        prefManager.setWhitelistEnabled(false)
        prefManager.setBlacklistEnabled(false)
        prefManager.setWhitelist(emptySet())
        prefManager.setBlacklist(emptySet())
        prefManager.setKeywords(emptySet())
        
        loadSettings()
    }
}