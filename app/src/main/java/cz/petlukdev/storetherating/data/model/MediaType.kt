package cz.petlukdev.storetherating.data.model

import androidx.compose.ui.graphics.vector.ImageVector
import cz.petlukdev.storetherating.ui.symbols.Book
import cz.petlukdev.storetherating.ui.symbols.Dehaze
import cz.petlukdev.storetherating.ui.symbols.GameController
import cz.petlukdev.storetherating.ui.symbols.Movie
import cz.petlukdev.storetherating.ui.symbols.Television

enum class MediaType(val displayName: String, val icon: ImageVector) {
    BOOK("Book", Book),
    MOVIE("Movie", Movie),
    TV_SHOW("TV Show", Television),
    GAME("Game", GameController),
    OTHER("Other", Dehaze)
}