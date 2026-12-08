package cz.petlukdev.storetherating.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cz.petlukdev.storetherating.ui.symbols.StarFilled
import cz.petlukdev.storetherating.ui.symbols.StarOutlined

@Composable
fun StarRatingBar(
    rating: Float,
    modifier: Modifier = Modifier,
    starSize: Dp = 20.dp,
    starSpacing: Dp = 4.dp,
    onRatingChanged: ((Float) -> Unit)? = null
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(starSpacing)
    ) {
        for (i in 1..5) {
            val isFilled = i <= rating
            Icon(
                imageVector = if (isFilled) StarFilled else StarOutlined,
                contentDescription = "Star $i",
                tint = if (isFilled) Color(0xFFFFC107) else Color(0xFFFFC107).copy(alpha = 0.6f),
                modifier = Modifier
                    .size(starSize)
                    .then(
                        if (onRatingChanged != null) {
                            Modifier.clickable {
                                val newRating = if (i.toFloat() == rating) 0 else i
                                onRatingChanged(newRating.toFloat())
                            }
                        } else {
                            Modifier
                        }
                    )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StarRatingBarPreview() {
    StarRatingBar(rating = 3.5f)
}