package com.example.playlistmaker.ui.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.navigation.safePopBackStack
import com.example.playlistmaker.ui.theme.YPBlack
import com.example.playlistmaker.ui.theme.YSDisplay
import com.example.playlistmaker.ui.theme.YPTextGray

val SearchBarColor = Color(0xFFE6E8EB)
val SearchBarShapeRounded = RoundedCornerShape(8.dp)
val SearchBarShapeTopRounded = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)

@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: SearchViewModel,
    onTrackClick: (Track) -> Unit,
    onBackClick: () -> Unit
) {
    val screenState by viewModel.searchScreenState.collectAsState()
    val history by viewModel.historyState.collectAsState()
    val searchText by viewModel.searchTextState.collectAsState()
    var isSearchFocused by remember { mutableStateOf(false) }
    val isHistoryVisible = searchText.isEmpty() && isSearchFocused && history.isNotEmpty()
    val currentSearchShape = if (isHistoryVisible) SearchBarShapeTopRounded else SearchBarShapeRounded

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.safePopBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = Color.Black
                )
            }
            Text(
                text = stringResource(R.string.search),
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = YSDisplay,
                color = YPBlack,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
        OutlinedTextField(
            value = searchText,
            textStyle = TextStyle(
                fontSize = 16.sp,
                fontFamily = YSDisplay,
                color = Color.Black
            ),
            onValueChange = { newValue ->
                viewModel.onSearchTextChanged(newValue)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { viewModel.search(searchText) }),
            placeholder = {
                Text(
                    text = stringResource(R.string.search),
                    color = Color.Black.copy(alpha = 0.5f),
                    fontSize = 16.sp,
                    fontFamily = YSDisplay
                )
            },
            leadingIcon = {
                IconButton(onClick = { viewModel.search(searchText) }) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search),
                        tint = Color.Gray
                    )
                }
            },
            trailingIcon = if (searchText.isNotEmpty()) {
                {
                    IconButton(onClick = {
                        viewModel.onSearchTextChanged("")
                        viewModel.clearSearch()
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_clear),
                            contentDescription = "Clear Search",
                            tint = Color.Gray
                        )
                    }
                }
            } else null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .onFocusChanged { focusState ->
                    isSearchFocused = focusState.isFocused
                },
            shape = currentSearchShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SearchBarColor,
                unfocusedContainerColor = SearchBarColor,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = Color.Black,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
            )
        )

        Box(modifier = Modifier.fillMaxSize()) {

            if (isHistoryVisible) {
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    thickness = 2.dp,
                    color = Color(0xFFAEAFB4)
                )
                SearchHistoryBlock(
                    historyItems = history,
                    onItemClick = { query ->
                        viewModel.onSearchTextChanged(query)
                        viewModel.search(query)
                    },
                    onClearHistory = {
                        viewModel.clearHistory()
                    }
                )
            } else {
                Spacer(modifier = Modifier.height(16.dp))

                when (val state = screenState) {
                    is SearchState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(top = 16.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            CircularProgressIndicator(color = Color.Blue)
                        }
                    }

                    is SearchState.Content -> {
                        val tracks = state.tracks
                        LazyColumn(
                            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(tracks) { _, track ->
                                SearchTrackItem(
                                    track = track,
                                    onClick = onTrackClick
                                )
                            }
                        }
                    }

                    is SearchState.Empty -> {
                        ErrorPlaceholder(
                            text = stringResource(R.string.nothing_found),
                            imageResId = R.drawable.ic_nothing_found,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }

                    is SearchState.Error -> {
                        ErrorPlaceholder(
                            text = stringResource(R.string.network_error),
                            imageResId = R.drawable.ic_network_error,
                            showRetryButton = true,
                            onRetry = { viewModel.refreshSearch() },
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                    is SearchState.Initial -> { }
                }
            }
        }
    }
}
@Composable
fun SearchHistoryBlock(
    historyItems: List<String>,
    onItemClick: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
            .background(SearchBarColor)
            .padding(bottom = 16.dp)
    ) {
        LazyColumn {
            items(historyItems.reversed()) { item ->
                HistoryItem(text = item, onClick = { onItemClick(item) })
            }
            item {
                Button(
                    onClick = onClearHistory,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp, start = 16.dp, end = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(stringResource(R.string.clear_history), fontFamily = YSDisplay, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun HistoryItem(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_history),
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(20.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = text,
            fontSize = 16.sp,
            fontFamily = YSDisplay,
            fontWeight = FontWeight.Normal,
            color = Color.Black
        )

        Spacer(modifier = Modifier.weight(1f))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun SearchTrackItem(
    track: Track,
    onClick: (Track) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(61.dp)
            .clickable { onClick(track) }
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = track.image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(45.dp)
                .clip(RoundedCornerShape(2.dp)),
            placeholder = painterResource(id = R.drawable.ic_placeholder),
            error = painterResource(id = R.drawable.ic_placeholder)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = track.trackName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontFamily = YSDisplay
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = "${track.artistName} • ${track.trackTime}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = YPTextGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontFamily = YSDisplay
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = Color(0xFFAEAFB4)
        )
    }
}
@Composable
fun ErrorPlaceholder(
    text: String,
    imageResId: Int,
    showRetryButton: Boolean = false,
    onRetry: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(id = imageResId),
            contentDescription = null,
            modifier = Modifier.size(100.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = YSDisplay,
            textAlign = TextAlign.Center,
            color = Color.Black
        )

        if (showRetryButton) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.refresh),
                    fontFamily = YSDisplay,
                    fontSize = 14.sp
                )
            }
        }
    }
}