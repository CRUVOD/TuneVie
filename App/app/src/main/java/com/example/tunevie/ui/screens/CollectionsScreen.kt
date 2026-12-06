package com.example.tunevie.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.wear.compose.material3.AlertDialog
import com.example.tunevie.data.playlists.Playlist
import com.example.tunevie.data.playlists.PlaylistCollection
import com.example.tunevie.data.playlists.PlaylistConstants
import com.example.tunevie.ui.components.dialogs.DeleteDialog
import com.example.tunevie.ui.components.dialogs.RenameDialog

@Composable
fun CollectionsScreen(
    collections: List<PlaylistCollection>,
    onCollectionSelected: (PlaylistCollection) -> Unit,
    onCreateCollection: (String) -> Unit,
    onRenameCollection: (Long, String) -> Unit,
    onDeleteCollection: (PlaylistCollection) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateCollectionDialog by remember {
        mutableStateOf(false)
    }

    var collectionName by remember {
        mutableStateOf("")
    }

    var collectionToRename by remember {
        mutableStateOf<PlaylistCollection?>(
            null
        )
    }

    var collectionToDelete by remember {
        mutableStateOf<PlaylistCollection?>(
            null)
    }

    if (showCreateCollectionDialog) {
        AlertDialog(
            onDismissRequest = {
                showCreateCollectionDialog = false
            },
            title = {
                Text("Create Collection")
            },
            text = {
                OutlinedTextField(
                    value = collectionName,
                    onValueChange = {
                        collectionName = it
                    },
                    label = {
                        Text("Collection Name")
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreateCollection(collectionName)
                        collectionName = ""
                        showCreateCollectionDialog = false
                    }
                ) {
                    Text("Create")
                }
            }
        )
    }

    collectionToRename?.let { collection ->
        RenameDialog(
            title = "Rename Collection",
            initialValue = collection.name,
            label = "Collection Name",
            onConfirm = { newName ->
                if (
                    newName.isNotBlank() &&
                    newName != collection.name
                ) {
                    onRenameCollection(collection.id, newName)
                }
                collectionToRename = null
            },
            onDismiss = {
                collectionToRename = null
            }
        )
    }

    collectionToDelete?.let { collection ->
        DeleteDialog(
            title = "Delete Collection",
            targetName = collection.name,
            onConfirm = {
                onDeleteCollection(collection)
                collectionToDelete = null
            },
            onDismiss = { collectionToDelete = null }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    showCreateCollectionDialog = true
                }
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            items(
                collections,
                key = { it.id }
            ) { collection ->
                CollectionRow(
                    collection = collection,
                    onClick = { onCollectionSelected(collection) } ,
                    onRename = { collectionToRename = it },
                    onDelete = { collectionToDelete = it },
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun CollectionRow(
    collection: PlaylistCollection,
    onClick: () -> Unit,
    onRename: (PlaylistCollection) -> Unit,
    onDelete: (PlaylistCollection) -> Unit)
{
    var expanded by remember {
        mutableStateOf(false)
    }

    ListItem(
        headlineContent = { Text(collection.name) },
        supportingContent = {
            if (collection.id == PlaylistConstants.DEFAULT_COLLECTION_ID)
            {
                Text("Default collection")
            }
        },

        trailingContent = {
            if (collection.isEditable)
            {
                Box {
                    IconButton(onClick = { expanded = true })
                    {
                        Icon(Icons.Default.MoreVert, contentDescription = null)
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false })
                    {
                        DropdownMenuItem(
                            text = { Text("Rename") },
                            onClick = {
                                expanded = false
                                onRename(collection)
                            }
                        )

                        if (collection.id != PlaylistConstants.DEFAULT_COLLECTION_ID)
                        {
                            DropdownMenuItem(
                                text = { Text("Delete") },
                                onClick = {
                                    expanded = false
                                    onDelete(collection)
                                }
                            )
                        }
                    }
                }
            }


        },

        modifier = Modifier.clickable(onClick = onClick)
    )
}