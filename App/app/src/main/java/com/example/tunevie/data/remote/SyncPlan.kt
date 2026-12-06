package com.example.tunevie.data.remote

data class SyncPlan(

    val toDownload: List<LibrarySongDTO>,

    val toUpdate: List<LibrarySongDTO>,

    val toDelete: List<LocalSong>,

    val unchanged: List<LocalSong>
)
{

}