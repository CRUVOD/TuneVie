package com.example.tunevie.data.remote

sealed interface SyncState {

    data object Idle : SyncState

    data class Running(
        val current: Int,
        val total: Int,
        val status: String
    ) : SyncState

    data object Complete : SyncState

    data class Failed(
        val message: String
    ) : SyncState
}