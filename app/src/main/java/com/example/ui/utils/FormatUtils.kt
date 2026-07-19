package com.example.ui.utils

import java.text.SimpleDateFormat
import java.util.*

object FormatUtils {
    /**
     * Converts raw bytes to a human-readable storage description.
     */
    fun formatSize(sizeInBytes: Long): String {
        if (sizeInBytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(sizeInBytes.toDouble()) / Math.log10(1024.0)).toInt()
        val index = digitGroups.coerceIn(0, units.size - 1)
        return String.format(Locale.US, "%.2f %s", sizeInBytes / Math.pow(1024.0, index.toDouble()), units[index])
    }

    /**
     * Converts calendar epoch time to a user-friendly timestamp.
     */
    fun formatTimestamp(timestamp: Long): String {
        if (timestamp <= 0) return "Never"
        val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
