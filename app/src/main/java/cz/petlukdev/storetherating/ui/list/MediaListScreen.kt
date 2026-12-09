package cz.petlukdev.storetherating.ui.list

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import cz.petlukdev.storetherating.data.local.UserApiKeys
import cz.petlukdev.storetherating.data.model.MediaItem
import cz.petlukdev.storetherating.data.model.MediaType
import cz.petlukdev.storetherating.data.remote.model.ApiKeyValidationResult
import cz.petlukdev.storetherating.ui.components.ApiKeysDialog
import cz.petlukdev.storetherating.ui.components.MediaListItem
import cz.petlukdev.storetherating.ui.components.StatisticCard
import cz.petlukdev.storetherating.ui.components.ThemeMenu
import cz.petlukdev.storetherating.ui.symbols.Add
import cz.petlukdev.storetherating.ui.symbols.Close
import cz.petlukdev.storetherating.ui.symbols.Key
import cz.petlukdev.storetherating.ui.symbols.List_Alt
import cz.petlukdev.storetherating.ui.symbols.Pie_Chart
import cz.petlukdev.storetherating.ui.symbols.Search
import cz.petlukdev.storetherating.ui.theme.ThemeMode

private enum class PortraitTab {
    LIST, STATS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaListScreen(
    viewModel: MediaListViewModel,
    navigateToDetail: (Int) -> Unit,
    navigateToAdd: () -> Unit,
    currentThemeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    currentApiKeys: UserApiKeys = UserApiKeys(),
    onSaveApiKeys: (String, String, String) -> Unit = { _, _, _ -> },
    onTestTmdbKey: suspend (String) -> ApiKeyValidationResult = { ApiKeyValidationResult.Idle },
    onTestIgdbKeys: suspend (String, String) -> ApiKeyValidationResult = { _, _ -> ApiKeyValidationResult.Idle },
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var selectedTab by rememberSaveable { mutableStateOf(PortraitTab.LIST) }
    var showApiKeysDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (!isLandscape && selectedTab == PortraitTab.STATS) "Statistics"
                        else "My Database"
                    )
                },
                actions = {
                    if (isLandscape || selectedTab == PortraitTab.LIST) {
                        IconButton(onClick = { showApiKeysDialog = true }) {
                            Icon(
                                imageVector = Key,
                                contentDescription = "Configure API keys"
                            )
                        }
                    }
                    if (isLandscape) {
                        IconButton(onClick = navigateToAdd) {
                            Icon(
                                imageVector = Add,
                                contentDescription = "Add new entry"
                            )
                        }
                    }
                    ThemeMenu(
                        currentThemeMode = currentThemeMode,
                        onThemeModeChange = onThemeModeChange
                    )
                }
            )
        },
        floatingActionButton = {
            if (!isLandscape && selectedTab == PortraitTab.LIST) {
                FloatingActionButton(onClick = navigateToAdd) {
                    Icon(
                        imageVector = Add,
                        contentDescription = "Add new entry"
                    )
                }
            }
        },
        bottomBar = {
            if (!isLandscape) {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == PortraitTab.LIST,
                        onClick = { selectedTab = PortraitTab.LIST },
                        icon = {
                            Icon(
                                imageVector = List_Alt,
                                contentDescription = "Database"
                            )
                        },
                        label = { Text("Database") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == PortraitTab.STATS,
                        onClick = { selectedTab = PortraitTab.STATS },
                        icon = {
                            Icon(
                                imageVector = Pie_Chart,
                                contentDescription = "Statistics"
                            )
                        },
                        label = { Text("Statistics") }
                    )
                }
            }
        },
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets,
        modifier = modifier
    ) { innerPadding ->
        if (isLandscape) {
            Row(
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ListWithFiltersContent(
                    searchQuery = searchQuery,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    selectedFilter = selectedFilter,
                    onFilterSelected = viewModel::setFilter,
                    items = uiState.items,
                    onItemClick = navigateToDetail,
                    modifier = Modifier.weight(1.4f)
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp)
                ) {
                    StatisticCard(
                        booksCount = uiState.allItems.count { it.type == MediaType.BOOK },
                        moviesCount = uiState.allItems.count { it.type == MediaType.MOVIE },
                        tvShowsCount = uiState.allItems.count { it.type == MediaType.TV_SHOW },
                        gameCount = uiState.allItems.count { it.type == MediaType.GAME },
                        otherCount = uiState.allItems.count { it.type == MediaType.OTHER }
                    )
                }
            }
        } else {
            when (selectedTab) {
                PortraitTab.LIST -> {
                    ListWithFiltersContent(
                        searchQuery = searchQuery,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        selectedFilter = selectedFilter,
                        onFilterSelected = viewModel::setFilter,
                        items = uiState.items,
                        onItemClick = navigateToDetail,
                        modifier = Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                            .imePadding()
                            .fillMaxSize()
                    )
                }
                PortraitTab.STATS -> {
                    StatsTabContent(
                        allItems = uiState.allItems,
                        modifier = Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                            .imePadding()
                    )
                }
            }
        }
    }

    if (showApiKeysDialog) {
        ApiKeysDialog(
            currentKeys = currentApiKeys,
            onDismiss = { showApiKeysDialog = false },
            onSave = onSaveApiKeys,
            onTestTmdbKey = onTestTmdbKey,
            onTestIgdbKeys = onTestIgdbKeys
        )
    }
}

@Composable
fun SearchAndFilterSection(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedFilter: MediaType?,
    onFilterSelected: (MediaType?) -> Unit
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = { Text("Search by title or genre...") },
        leadingIcon = {
            Icon(
                imageVector = Search,
                contentDescription = "Search"
            )
        },
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                    Icon(
                        imageVector = Close,
                        contentDescription = "Clear Search"
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    )

    FilterRow(
        selectedFilter = selectedFilter,
        onFilterSelected = onFilterSelected,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun FilterRow(
    selectedFilter: MediaType?,
    onFilterSelected: (MediaType?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedFilter == null,
                onClick = { onFilterSelected(null) },
                label = { Text("All") }
            )
        }
        items(MediaType.entries.toTypedArray()) { type ->
            FilterChip(
                selected = selectedFilter == type,
                onClick = { onFilterSelected(type) },
                label = { Text(type.displayName) }
            )
        }
    }
}

@Composable
private fun MediaList(
    items: List<MediaItem>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = 80.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = items, key = { it.id }) { item ->
            MediaListItem(
                item = item,
                onClick = { onItemClick(item.id) }
            )
        }
    }
}

@Composable
private fun ListWithFiltersContent(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedFilter: MediaType?,
    onFilterSelected: (MediaType?) -> Unit,
    items: List<MediaItem>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        SearchAndFilterSection(
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            selectedFilter = selectedFilter,
            onFilterSelected = onFilterSelected
        )
        MediaList(
            items = items,
            onItemClick = onItemClick
        )
    }
}