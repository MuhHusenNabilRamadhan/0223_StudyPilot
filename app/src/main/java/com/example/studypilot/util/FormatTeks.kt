package com.example.studypilot.util

import java.util.Locale

object FormatTeks {

    fun formatFileSize(bytes: Long): String {

        if (bytes <= 0L) {
            return "0 B"
        }

        val kb = 1024.0
        val mb = kb * 1024.0

        return when {
            bytes >= mb -> String.format(
                Locale.US,
                "%.2f MB",
                bytes / mb
            )

            bytes >= kb -> String.format(
                Locale.US,
                "%.1f KB",
                bytes / kb
            )

            else -> "$bytes B"
        }
    }

    fun formatDurationSeconds(seconds: Int): String {

        val safe = seconds.coerceAtLeast(0)

        val minutes = safe / 60
        val remainingSeconds = safe % 60

        return String.format(
            Locale.US,
            "%02d:%02d",
            minutes,
            remainingSeconds
        )
    }
}
