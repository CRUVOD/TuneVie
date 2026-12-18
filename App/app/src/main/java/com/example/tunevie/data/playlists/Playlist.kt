package com.example.tunevie.data.playlists

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    indices = [
        Index("collectionId")
    ],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistCollection::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Playlist(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val collectionId: Long,
    val name: String,
    val type: PlaylistType = PlaylistType.User,
    val builtInType: BuiltInPlaylistType? = null
)
{
    val isEditable: Boolean get() = type == PlaylistType.User

    val isSortable: Boolean get() = !((builtInType == BuiltInPlaylistType.MostPlayed) || (builtInType == BuiltInPlaylistType.RecentlyPlayed)|| (builtInType == BuiltInPlaylistType.RecentlyAdded))
}