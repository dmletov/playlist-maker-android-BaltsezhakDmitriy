package com.example.playlistmaker.ui.trackdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.ui.playlist.PlaylistsViewModel
import com.example.playlistmaker.ui.trackdetail.TrackDetailsState
import com.example.playlistmaker.ui.trackdetail.TrackDetailsViewModel
import com.example.playlistmaker.ui.theme.YPBlack
import com.example.playlistmaker.ui.theme.YPTextGray
import com.example.playlistmaker.ui.theme.YSDisplay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackDetailsScreen(
    viewModel: TrackDetailsViewModel,
    playlistsViewModel: PlaylistsViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val playlists by playlistsViewModel.playlists.collectAsState(initial = emptyList())

    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .height(56.dp)
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (val currentState = state) {
                is TrackDetailsState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.Blue)
                    }
                }
                is TrackDetailsState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Ошибка загрузки: ${currentState.message}",
                            color = Color.Red,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is TrackDetailsState.Content -> {
                    val track = currentState.track
                    val isFavorite = currentState.isFavorite

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 26.dp)
                    ) {
                        AsyncImage(
                            model = track.image.replaceAfterLast('/', "512x512bb.jpg"),
                            contentDescription = null,
                            placeholder = painterResource(R.drawable.ic_placeholder),
                            error = painterResource(R.drawable.ic_placeholder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = track.trackName,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = YSDisplay,
                            color = YPBlack,
                            lineHeight = 26.sp,
                            textAlign = TextAlign.Start,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = track.artistName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = YSDisplay,
                            color = Color.Black,
                            textAlign = TextAlign.Start,
                            maxLines = 1,
                            lineHeight = 16.sp,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(54.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { showBottomSheet = true },
                                modifier = Modifier
                                    .size(51.dp)
                                    .background(color = Color(0xFFE6E8EB).copy(alpha = 0.5f), shape = CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = stringResource(R.string.add_to_playlist),
                                    tint = Color.Black
                                )
                            }
                            IconButton(
                                onClick = { viewModel.toggleFavorite(track) },
                                modifier = Modifier
                                    .size(51.dp)
                                    .background(color = Color(0xFFE6E8EB).copy(alpha = 0.5f), shape = CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFavorite) Color(0xFFFF5252) else Color.Black
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        TrackInfoItem(stringResource(R.string.duration), track.trackTime)

                        if (track.album.isNotEmpty()) {
                            TrackInfoItem(stringResource(R.string.album), track.album)
                        }
                        if (track.year.isNotEmpty()) {
                            TrackInfoItem(stringResource(R.string.year), track.year)
                        }
                        if (track.genre.isNotEmpty()) {
                            TrackInfoItem(stringResource(R.string.genre), track.genre)
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = stringResource(id = R.string.add_to_playlist),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                            .padding(bottom = 8.dp)
                    )
                    val currentTrack = (state as? TrackDetailsState.Content)?.track
                    val availablePlaylists = if (currentTrack != null) {
                        playlists.filter { playlist ->
                            val isTrackInPlaylist = playlist.tracks.any { it.id == currentTrack.id }
                            !isTrackInPlaylist
                        }
                    } else {
                        emptyList()
                    }
                    LazyColumn(modifier = Modifier.fillMaxHeight(0.7f)) {
                        items(availablePlaylists) { playlist ->
                            PlaylistSelectionItem(
                                playlist = playlist,
                                onSelect = { selectedPlaylist ->
                                    if (currentTrack != null) {
                                        playlistsViewModel.addTrackToPlaylist(
                                            track = currentTrack,
                                            playlist = selectedPlaylist
                                        )
                                    }
                                    showBottomSheet = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrackInfoItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = YPTextGray,
            fontSize = 13.sp,
            fontFamily = YSDisplay,
            lineHeight = 15.sp,
        )
        Text(
            text = value,
            color = YPBlack,
            fontSize = 13.sp,
            fontFamily = YSDisplay,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 15.sp
        )
    }
}
@Composable
fun PlaylistSelectionItem(playlist: Playlist, onSelect: (Playlist) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect(playlist) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (playlist.imagePath.isNullOrEmpty()) {
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFE6E8EB)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_placeholder),
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }
        } else {
            AsyncImage(
                model = playlist.imagePath,
                contentDescription = playlist.name,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.ic_placeholder),
                error = painterResource(R.drawable.ic_placeholder),
                modifier = Modifier
                    .size(45.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFE6E8EB))
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = playlist.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = YSDisplay,
                color = Color.Black
            )
            Text(
                text = "${playlist.tracks.size} треков",
                fontSize = 11.sp,
                color = Color(0xFFAEAFB4),
                fontFamily = YSDisplay
            )
        }
    }
}