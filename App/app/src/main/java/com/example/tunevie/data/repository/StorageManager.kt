package com.example.tunevie.data.repository

import android.content.Context
import java.io.File

class StorageManager(private val context: Context)
{
    fun getMusicDirectory(): File {
        val directory =
            File(
                context.filesDir,
                "music"
            )

        if (!directory.exists()) {
            directory.mkdirs()
        }

        return directory
    }
}