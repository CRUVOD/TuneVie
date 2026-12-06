package com.example.tunevie.data.playlists

import androidx.room.Embedded
import androidx.room.Relation

data class CollectionWithPlaylists(

    @Embedded
    val collection: PlaylistCollection,

    @Relation(
        parentColumn = "id",
        entityColumn = "collectionId"
    )
    val playlists: List<Playlist>
)