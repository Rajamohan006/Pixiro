package com.raja.pixiro.android.utils

import android.content.Context
import android.net.Uri

class SharedPreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "MyAppPrefs"
        private const val KEY_LAST_IMAGE_URI = "last_selected_image"
    }

    /** Save image URI
     * */
    fun saveImageUri(uri: Uri) {
        prefs.edit().putString(KEY_LAST_IMAGE_URI, uri.toString()).apply()
    }

    /** Retrieve image URI
     */
    fun getImageUri(): Uri? {
        val uriString = prefs.getString(KEY_LAST_IMAGE_URI, null)
        return uriString?.let { Uri.parse(it) }
    }

    /**
     * clear image
     */
    fun clearImageUri() {
        prefs.edit().remove(KEY_LAST_IMAGE_URI).apply()
    }
}