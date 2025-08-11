package com.smsforwarder.app.utils

import android.content.Context
import android.content.SharedPreferences

class PreferenceManager(context: Context) {
    
    companion object {
        private const val PREF_NAME = "sms_forwarder_prefs"
        private const val KEY_FORWARDING_ENABLED = "forwarding_enabled"
        private const val KEY_TARGET_NUMBERS = "target_numbers"
        private const val KEY_WHITELIST_ENABLED = "whitelist_enabled"
        private const val KEY_BLACKLIST_ENABLED = "blacklist_enabled"
        private const val KEY_WHITELIST = "whitelist"
        private const val KEY_BLACKLIST = "blacklist"
        private const val KEY_KEYWORDS = "keywords"
        private const val KEY_MESSAGE_FORMAT = "message_format"
        private const val DEFAULT_MESSAGE_FORMAT = "From: {sender}\nTime: {time}\nMessage: {message}"
    }
    
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    
    fun isForwardingEnabled(): Boolean {
        return prefs.getBoolean(KEY_FORWARDING_ENABLED, false)
    }
    
    fun setForwardingEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_FORWARDING_ENABLED, enabled).apply()
    }
    
    fun getTargetNumbers(): Set<String> {
        return prefs.getStringSet(KEY_TARGET_NUMBERS, emptySet()) ?: emptySet()
    }
    
    fun setTargetNumbers(numbers: Set<String>) {
        prefs.edit().putStringSet(KEY_TARGET_NUMBERS, numbers).apply()
    }
    
    fun addTargetNumber(number: String) {
        val numbers = getTargetNumbers().toMutableSet()
        numbers.add(number)
        setTargetNumbers(numbers)
    }
    
    fun removeTargetNumber(number: String) {
        val numbers = getTargetNumbers().toMutableSet()
        numbers.remove(number)
        setTargetNumbers(numbers)
    }
    
    fun isWhitelistEnabled(): Boolean {
        return prefs.getBoolean(KEY_WHITELIST_ENABLED, false)
    }
    
    fun setWhitelistEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WHITELIST_ENABLED, enabled).apply()
    }
    
    fun isBlacklistEnabled(): Boolean {
        return prefs.getBoolean(KEY_BLACKLIST_ENABLED, false)
    }
    
    fun setBlacklistEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BLACKLIST_ENABLED, enabled).apply()
    }
    
    fun getWhitelist(): Set<String> {
        return prefs.getStringSet(KEY_WHITELIST, emptySet()) ?: emptySet()
    }
    
    fun setWhitelist(numbers: Set<String>) {
        prefs.edit().putStringSet(KEY_WHITELIST, numbers).apply()
    }
    
    fun addToWhitelist(number: String) {
        val whitelist = getWhitelist().toMutableSet()
        whitelist.add(number)
        setWhitelist(whitelist)
    }
    
    fun removeFromWhitelist(number: String) {
        val whitelist = getWhitelist().toMutableSet()
        whitelist.remove(number)
        setWhitelist(whitelist)
    }
    
    fun getBlacklist(): Set<String> {
        return prefs.getStringSet(KEY_BLACKLIST, emptySet()) ?: emptySet()
    }
    
    fun setBlacklist(numbers: Set<String>) {
        prefs.edit().putStringSet(KEY_BLACKLIST, numbers).apply()
    }
    
    fun addToBlacklist(number: String) {
        val blacklist = getBlacklist().toMutableSet()
        blacklist.add(number)
        setBlacklist(blacklist)
    }
    
    fun removeFromBlacklist(number: String) {
        val blacklist = getBlacklist().toMutableSet()
        blacklist.remove(number)
        setBlacklist(blacklist)
    }
    
    fun getKeywords(): Set<String> {
        return prefs.getStringSet(KEY_KEYWORDS, emptySet()) ?: emptySet()
    }
    
    fun setKeywords(keywords: Set<String>) {
        prefs.edit().putStringSet(KEY_KEYWORDS, keywords).apply()
    }
    
    fun getMessageFormat(): String {
        return prefs.getString(KEY_MESSAGE_FORMAT, DEFAULT_MESSAGE_FORMAT) ?: DEFAULT_MESSAGE_FORMAT
    }
    
    fun setMessageFormat(format: String) {
        prefs.edit().putString(KEY_MESSAGE_FORMAT, format).apply()
    }
}