package com.example.tunevie.data.playlists

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class PlaylistCollection(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: CollectionType = CollectionType.User,
    val artworkPath: String? = null
)
{
    val isEditable: Boolean get() = type == CollectionType.User
}