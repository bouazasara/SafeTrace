package com.safetrace.safetraceapp.utils

import android.content.Context
import android.os.Environment
import com.safetrace.safetraceapp.data.model.JournalEntry
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DataExporter {

    fun exportJournalData(context: Context, entries: List<JournalEntry>): String {
        // Create export directory
        val exportDir = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            "SafeTrace_Export"
        )
        if (!exportDir.exists()) {
            exportDir.mkdirs()
        }

        // Create CSV file with journal data
        val timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(Date())
        val csvFile = File(exportDir, "journal_$timestamp.csv")

        csvFile.bufferedWriter().use { writer ->
            // Write header
            writer.write("Date,Time,Text,Has Photo,Has Video\n")

            // Write entries
            for (entry in entries) {
                val date = Date(entry.timestamp)
                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

                val dateStr = dateFormat.format(date)
                val timeStr = timeFormat.format(date)
                val hasPhoto = if (entry.photoPath != null) "Yes" else "No"
                val hasVideo = if (entry.videoPath != null) "Yes" else "No"
                val text = entry.text.replace("\"", "\"\"").replace("\n", " ")

                writer.write("\"$dateStr\",\"$timeStr\",\"$text\",\"$hasPhoto\",\"$hasVideo\"\n")
            }
        }

        // Copy media files
        val mediaDir = File(exportDir, "media")
        if (!mediaDir.exists()) {
            mediaDir.mkdirs()
        }

        for (entry in entries) {
            // Copy photo if exists
            if (!entry.photoPath.isNullOrEmpty()) {
                val photoFile = File(entry.photoPath)
                if (photoFile.exists()) {
                    val destFile = File(mediaDir, "photo_${entry.id}_${photoFile.name}")
                    photoFile.copyTo(destFile, overwrite = true)
                }
            }

            // Copy video if exists
            if (!entry.videoPath.isNullOrEmpty()) {
                val videoFile = File(entry.videoPath)
                if (videoFile.exists()) {
                    val destFile = File(mediaDir, "video_${entry.id}_${videoFile.name}")
                    videoFile.copyTo(destFile, overwrite = true)
                }
            }
        }

        return exportDir.absolutePath
    }

    fun getExportedDataPath(context: Context): String {
        return File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            "SafeTrace_Export"
        ).absolutePath
    }
}
