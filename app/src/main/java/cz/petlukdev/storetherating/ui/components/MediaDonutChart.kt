package cz.petlukdev.storetherating.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.petlukdev.storetherating.ui.theme.CategoryBook
import cz.petlukdev.storetherating.ui.theme.CategoryGame
import cz.petlukdev.storetherating.ui.theme.CategoryMovie
import cz.petlukdev.storetherating.ui.theme.CategoryOther
import cz.petlukdev.storetherating.ui.theme.CategoryTvShow

@Composable
fun MediaDonutChart(
    booksCount: Int,
    moviesCount: Int,
    tvShowsCount: Int,
    gameCount: Int,
    otherCount: Int,
    modifier: Modifier = Modifier
) {
    val totalCount = booksCount + moviesCount + tvShowsCount + gameCount + otherCount
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier.size(160.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 32f

            val sweepBooks = if (totalCount > 0) 360f * (booksCount.toFloat() / totalCount) else 0f
            val sweepMovies = if (totalCount > 0) 360f * (moviesCount.toFloat() / totalCount) else 0f
            val sweepTvShows = if (totalCount > 0) 360f * (tvShowsCount.toFloat() / totalCount) else 0f
            val sweepGames = if (totalCount > 0) 360f * (gameCount.toFloat() / totalCount) else 0f
            val sweepOther = if (totalCount > 0) 360f * (otherCount.toFloat() / totalCount) else 0f

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )

            if (sweepBooks > 0f) {
                drawArc(
                    color = CategoryBook,
                    startAngle = -90f,
                    sweepAngle = sweepBooks,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            if (sweepMovies > 0f) {
                drawArc(
                    color = CategoryMovie,
                    startAngle = -90f + sweepBooks,
                    sweepAngle = sweepMovies,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            if (sweepTvShows > 0f) {
                drawArc(
                    color = CategoryTvShow,
                    startAngle = -90f + sweepBooks + sweepMovies,
                    sweepAngle = sweepTvShows,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            if (sweepGames > 0f) {
                drawArc(
                    color = CategoryGame,
                    startAngle = -90f + sweepBooks + sweepMovies + sweepTvShows,
                    sweepAngle = sweepGames,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            if (sweepOther > 0f) {
                drawArc(
                    color = CategoryOther,
                    startAngle = -90f + sweepBooks + sweepMovies + sweepTvShows + sweepGames,
                    sweepAngle = sweepOther,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = totalCount.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Total",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MediaDonutChartPreview() {
    MediaDonutChart(
        booksCount = 8,
        moviesCount = 45,
        tvShowsCount = 20,
        gameCount = 10,
        otherCount = 5
    )
}
