package cz.petlukdev.storetherating.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.petlukdev.storetherating.ui.symbols.StarFilled
import cz.petlukdev.storetherating.ui.symbols.StarOutlined

@Composable
fun StarRatingBar(
    rating: Float,
    modifier: Modifier = Modifier,
    onRatingChanged: ((Float) -> Unit)? = null
) {
    Row(modifier = modifier) {
        for (i in 1..5) {
            val icon = if (i <= rating) StarFilled else StarOutlined
            Icon(
                imageVector = icon,
                contentDescription = "Rating: $i",
                tint = Color(0xFFFFC107),
                modifier = Modifier
                    .size(28.dp)
                    .padding(1.dp)
                    .then(
                        if (onRatingChanged != null) {
                            Modifier.clickable { onRatingChanged(i.toFloat()) }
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