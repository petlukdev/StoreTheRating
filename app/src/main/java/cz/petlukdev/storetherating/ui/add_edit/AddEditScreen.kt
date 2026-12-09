package cz.petlukdev.storetherating.ui.add_edit

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.MenuAnchorType
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import cz.petlukdev.storetherating.data.local.saveImageToInternalStorage
import cz.petlukdev.storetherating.data.model.MediaType
import cz.petlukdev.storetherating.data.model.PredefinedGenres
import cz.petlukdev.storetherating.ui.components.MediaPoster
import cz.petlukdev.storetherating.ui.components.StarRatingBar
import cz.petlukdev.storetherating.ui.symbols.Add
import cz.petlukdev.storetherating.ui.symbols.ArrowBack
import cz.petlukdev.storetherating.ui.symbols.Search
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditScreen(
    viewModel: AddEditViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToOnlineSearch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = saveImageToInternalStorage(context, uri)
            viewModel.updateImagePath(savedPath)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.id == null) "New entry" else "Edit entry") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (uiState.id == null) {
                        TextButton(onClick = onNavigateToOnlineSearch) {
                            Icon(
                                imageVector = Search,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Autofill")
                        }
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        val baseModifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
            .fillMaxSize()
            .imePadding()

        if (isLandscape) {
            Row(
                modifier = baseModifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                PosterPickerSection(
                    imagePath = uiState.imagePath,
                    posterWidth = 105.dp,
                    onPickImage = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemoveImage = { viewModel.updateImagePath(null) },
                    modifier = Modifier
                        .weight(0.3f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp)
                )
                AddEditFormFields(
                    uiState = uiState,
                    viewModel = viewModel,
                    onNavigateBack = onNavigateBack,
                    modifier = Modifier
                        .weight(0.7f)
                        .fillMaxHeight()
                        .verticalScroll(scrollState)
                        .padding(vertical = 16.dp)
                )
            }
        } else {
            Column(
                modifier = baseModifier
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PosterPickerSection(
                    imagePath = uiState.imagePath,
                    posterWidth = 120.dp,
                    onPickImage = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemoveImage = { viewModel.updateImagePath(null) },
                    modifier = Modifier.fillMaxWidth()
                )
                AddEditFormFields(
                    uiState = uiState,
                    viewModel = viewModel,
                    onNavigateBack = onNavigateBack
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddEditFormFields(
    uiState: AddEditUiState,
    viewModel: AddEditViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = uiState.title,
            onValueChange = viewModel::updateTitle,
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        var expanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = uiState.type.displayName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Media Type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                MediaType.entries.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type.displayName) },
                        onClick = {
                            viewModel.updateType(type)
                            expanded = false
                        }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Genres",
                style = MaterialTheme.typography.labelLarge
            )

            val displayedGenres = remember(uiState.genres) {
                (PredefinedGenres.entries.map { it.displayName } + uiState.genres).distinct()
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                displayedGenres.forEach { genre ->
                    val isSelected = uiState.genres.contains(genre)
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.toggleGenre(genre) },
                        label = { Text(genre) }
                    )
                }
            }

            OutlinedTextField(
                value = uiState.genreInput,
                onValueChange = viewModel::updateGenreInput,
                label = { Text("Your genres") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    if (uiState.genreInput.isNotBlank()) {
                        IconButton(onClick = viewModel::addGenre) {
                            Icon(
                                imageVector = Add,
                                contentDescription = "Add genre"
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { viewModel.addGenre() })
            )
        }

        Column {
            Text("Rating", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(4.dp))
            StarRatingBar(
                rating = uiState.rating,
                starSize = 42.dp,
                starSpacing = 8.dp,
                onRatingChanged = viewModel::updateRating
            )
        }

        OutlinedTextField(
            value = uiState.description,
            onValueChange = viewModel::updateDescription,
            label = { Text("Description") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            maxLines = 4
        )

        OutlinedTextField(
            value = uiState.review,
            onValueChange = viewModel::updateReview,
            label = { Text("My review") },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            maxLines = 5
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onNavigateBack) {
                Text("Cancel")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { viewModel.saveMedia(onNavigateBack) },
                enabled = uiState.title.isNotBlank()
            ) {
                Text("Save")
            }
        }
    }
}

@Composable
private fun PosterPickerSection(
    imagePath: String?,
    posterWidth: Dp,
    onPickImage: () -> Unit,
    onRemoveImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        MediaPoster(
            imagePath = imagePath,
            contentDescription = "Selected poster",
            width = posterWidth,
            cornerRadius = 12.dp,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            onClick = onPickImage
        ) {
            Text(
                text = "Add\nposter",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        if (imagePath != null) {
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(onClick = onRemoveImage) {
                Text("Remove image")
            }
        }
    }
}