package com.example.tunevie.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.playlists.PlaylistCollection
import com.example.tunevie.data.playlists.PlaylistConstants
import com.example.tunevie.ui.components.ArtworkImage
import com.example.tunevie.ui.components.dialogs.DeleteDialog
import com.example.tunevie.ui.components.dialogs.RenameDialog

@Composable
fun CollectionsScreen(
    collections: List<PlaylistCollection>,
    onCollectionSelected: (PlaylistCollection) -> Unit,
    onCreateCollection: (String) -> Unit,
    onRenameCollection: (Long, String) -> Unit,
    onDeleteCollection: (PlaylistCollection) -> Unit,
    onChangeArtwork: (Long, Uri) -> Unit,
    artworkError: String?,
    onArtworkErrorShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    var artworkCollectionId by rememberSaveable { mutableStateOf<Long?>(null) }
    val artworkPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val collectionId = artworkCollectionId
        artworkCollectionId = null
        if (uri != null && collectionId != null) onChangeArtwork(collectionId, uri)
    }
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(artworkError) {
        if (artworkError != null) {
            snackbarHostState.showSnackbar(artworkError)
            onArtworkErrorShown()
        }
    }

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
                    onValueChange = { collectionName = it },
                    label = { Text("Collection Name") }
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
                if (newName.isNotBlank() && newName != collection.name)
                {
                    onRenameCollection(collection.id, newName)
                }
                collectionToRename = null
            },
            onDismiss = { collectionToRename = null }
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateCollectionDialog = true })
            {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null
                )
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            modifier = modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        )
        {
            items(collections, key = { it.id })
            { collection ->
                CollectionGridItem(
                    collection = collection,
                    onClick = { onCollectionSelected(collection) },
                    onRename = { collectionToRename = it },
                    onDelete = { collectionToDelete = it },
                    onChangeArtwork = {
                        artworkCollectionId = it.id
                        artworkPicker.launch(arrayOf("image/*"))
                    }
                )
            }
        }
    }
}

@Composable
fun CollectionGridItem(
    collection: PlaylistCollection,
    onClick: () -> Unit,
    onRename: (PlaylistCollection) -> Unit,
    onDelete: (PlaylistCollection) -> Unit,
    onChangeArtwork: (PlaylistCollection) -> Unit
)
{
    var expanded by remember {
        mutableStateOf(false)
    }

    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth())
    {
        Column(modifier = Modifier.fillMaxWidth())
        {
            Box()
            {
                ArtworkImage(
                    artworkPath = collection.artworkPath,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                )

                IconButton(
                    onClick = { expanded = true },
                    modifier = Modifier.align(Alignment.TopEnd)
                )
                {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = null
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {
                        expanded = false
                    }
                )
                {
                    DropdownMenuItem(
                        text = {
                            Text("Change artwork")
                        },
                        onClick = {
                            expanded = false
                            onChangeArtwork(collection)
                        }
                    )

                    if (collection.isEditable)
                    {
                        DropdownMenuItem(
                            text = { Text("Rename") },
                            onClick = {
                                expanded = false
                                onRename(collection)
                            }
                        )
                    }

                    if (collection.isEditable && collection.id != PlaylistConstants.DEFAULT_COLLECTION_ID)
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

            Column(modifier = Modifier.padding(12.dp))
            {
                Text(
                    text = collection.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (collection.id == PlaylistConstants.DEFAULT_COLLECTION_ID)
                {
                    Text(
                        text = "Default Collection",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else
                {
                    Text(
                        text = "User Collection",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}