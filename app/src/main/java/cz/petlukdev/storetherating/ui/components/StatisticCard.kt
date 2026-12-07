package cz.petlukdev.storetherating.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.petlukdev.storetherating.ui.theme.CategoryBook
import cz.petlukdev.storetherating.ui.theme.CategoryGame
import cz.petlukdev.storetherating.ui.theme.CategoryMovie
import cz.petlukdev.storetherating.ui.theme.CategoryOther
import cz.petlukdev.storetherating.ui.theme.CategoryTvShow

@Composable
fun StatisticCard(
    modifier: Modifier = Modifier,
    booksCount: Int = 0,
    moviesCount: Int = 0,
    tvShowsCount: Int = 0,
    gameCount: Int = 0,
    otherCount: Int = 0,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MediaDonutChart(
                booksCount = booksCount,
                moviesCount = moviesCount,
                tvShowsCount = tvShowsCount,
                gameCount = gameCount,
                otherCount = otherCount,
                modifier = Modifier.padding(16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp)
            ) {
                Text(
                    text = "Summary",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                LegendRow(color = CategoryBook, label = "Read: $booksCount books")
                Spacer(modifier = Modifier.height(8.dp))
                LegendRow(color = CategoryMovie, label = "Viewed: $moviesCount movies")
                Spacer(modifier = Modifier.height(8.dp))
                LegendRow(color = CategoryTvShow, label = "Viewed: $tvShowsCount TV shows")
                Spacer(modifier = Modifier.height(8.dp))
                LegendRow(color = CategoryGame, label = "Finished: $gameCount games")
                Spacer(modifier = Modifier.height(8.dp))
                LegendRow(color = CategoryOther, label = "Others: $otherCount")
            }
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color = color, shape = CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StatisticCardPreview() {
    StatisticCard(
        booksCount = 8,
        moviesCount = 45,
        tvShowsCount = 20,
        gameCount = 10,
        otherCount = 5
    )
}
