package com.example.playlistmaker.ui.playlist

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.playlistmaker.R
import com.example.playlistmaker.ui.theme.ButtonDisabledColor
import com.example.playlistmaker.ui.theme.PlaceholderColor
import com.example.playlistmaker.ui.theme.PlaylistBlue
import com.example.playlistmaker.ui.theme.YSDisplay

@Composable
fun CreatePlaylistScreen(
    onBackClick: () -> Unit,
    onCreateClick: (name: String, description: String, imageUri: String?) -> Unit
) {
    var playlistName by remember { mutableStateOf("") }
    var playlistDescription by remember { mutableStateOf("") }
    var isCreating by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            selectedImageUri = uri?.toString()
        }
    )

    val isCreateButtonEnabled = playlistName.isNotBlank() && !isCreating

    Scaffold(
        containerColor = Color.White,
        topBar = {
            PlaylistTopBar(onBackClick = onBackClick)
        },
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CoverPlaceholder(
                    imageUri = selectedImageUri,
                    modifier = Modifier.padding(vertical = 26.dp),
                    onClick = { imagePicker.launch("image/*") }
                )
                PlaylistInputField(
                    label = stringResource(R.string.playlist_name_required),
                    value = playlistName,
                    onValueChange = { playlistName = it },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
                PlaylistInputField(
                    label = stringResource(R.string.playlist_description),
                    value = playlistDescription,
                    onValueChange = { playlistDescription = it },
                    singleLine = false
                )

                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        if (!isCreating) {
                            isCreating = true
                            onCreateClick(playlistName, playlistDescription, selectedImageUri)
                        }
                    },
                    enabled = isCreateButtonEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlaylistBlue,
                        disabledContainerColor = ButtonDisabledColor,
                        contentColor = Color.White,
                        disabledContentColor = Color.White
                    )
                ) {
                    Text(
                        text = stringResource(R.string.create),
                        fontFamily = YSDisplay,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    )
}

@Composable
fun PlaylistTopBar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(top = 22.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back),
                tint = Color.Black
            )
        }
        Text(
            text = stringResource(R.string.new_playlist),
            modifier = Modifier.padding(start = 4.dp),
            fontFamily = YSDisplay,
            fontWeight = FontWeight.Medium,
            fontSize = 22.sp,
            color = Color.Black
        )
    }
}

@Composable
fun CoverPlaceholder(
    imageUri: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (imageUri != null) {
            AsyncImage(
                model = imageUri,
                contentDescription = stringResource(R.string.playlist_cover),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                painter = painterResource(id = R.drawable.ic_add_image),
                contentDescription = stringResource(R.string.add_image),
                tint = PlaceholderColor,
                modifier = Modifier.size(80.dp)
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = singleLine,
        modifier = modifier.fillMaxWidth(),
        label = {
            Text(
                text = label,
                fontSize = 16.sp,
                fontFamily = YSDisplay,
                color = PlaceholderColor
            )
        },
        textStyle = TextStyle(
            fontSize = 16.sp,
            fontFamily = YSDisplay,
            color = Color.Black
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = PlaylistBlue,
            unfocusedBorderColor = PlaceholderColor,
            cursorColor = PlaylistBlue,
            focusedLabelColor = PlaylistBlue,
            unfocusedLabelColor = PlaceholderColor
        ),
        shape = RoundedCornerShape(8.dp)
    )
}