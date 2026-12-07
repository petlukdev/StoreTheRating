package cz.petlukdev.storetherating.ui.list

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.petlukdev.storetherating.data.model.MediaItem
import cz.petlukdev.storetherating.data.model.MediaType
import cz.petlukdev.storetherating.ui.components.StatisticCard

@Composable
fun StatsTabContent(
    allItems: List<MediaItem>,
    modifier: Modifier = Modifier
) {
    val booksCount = allItems.count { it.type == MediaType.BOOK }
    val moviesCount = allItems.count { it.type == MediaType.MOVIE }
    val tvShowsCount = allItems.count { it.type == MediaType.TV_SHOW }
    val gamesCount = allItems.count { it.type == MediaType.GAME }
    val otherCount = allItems.count { it.type == MediaType.OTHER }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Overview of My Database",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        StatisticCard(
            booksCount = booksCount,
            moviesCount = moviesCount,
            tvShowsCount = tvShowsCount,
            gameCount = gamesCount,
            otherCount = otherCount
        )
    }
}