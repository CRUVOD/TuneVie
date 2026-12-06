package com.example.tunevie.service

import com.example.tunevie.data.remote.LibraryResponseDTO
import com.example.tunevie.data.remote.SongSummary
import com.example.tunevie.data.remote.SyncManifestDTO
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Streaming

interface MusicApi {

    @GET("/api/songs")
    suspend fun getSongs(): List<SongSummary>

    @GET("api/library")
    suspend fun getLibrary(): LibraryResponseDTO

    @Streaming
    @GET("/api/songs/{id}/download")
    suspend fun downloadSong(
        @Path("id")
        songId: String
    ): Response<ResponseBody>
}