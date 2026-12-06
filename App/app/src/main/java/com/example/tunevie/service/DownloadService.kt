package com.example.tunevie.service

import com.example.tunevie.data.repository.StorageManager
import java.io.File

class DownloadService(
    private val apiProvider: ApiProvider,
    private val storageManager: StorageManager
)
{
    suspend fun downloadSong(songId: String): File
    {
        val response = apiProvider.api().downloadSong(songId)

        if (!response.isSuccessful) {
            throw RuntimeException(
                "Download failed"
            )
        }

        val outputFile =
            File(
                storageManager.getMusicDirectory(),
                "$songId.mp3"
            )

        // Write stream
        response.body()!!.byteStream().use { input -> outputFile.outputStream().use { output -> input.copyTo(output) } }

        return outputFile
    }
}
