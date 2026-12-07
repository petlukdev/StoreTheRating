package cz.petlukdev.storetherating.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.petlukdev.storetherating.ui.symbols.Contrast
import cz.petlukdev.storetherating.ui.symbols.Dark_Mode
import cz.petlukdev.storetherating.ui.symbols.Light_Mode
import cz.petlukdev.storetherating.ui.theme.ThemeMode

@Composable
fun ThemeMenu(
    currentThemeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    val icon = when (currentThemeMode) {
        ThemeMode.SYSTEM -> Contrast
        ThemeMode.LIGHT -> Light_Mode
        ThemeMode.DARK -> Dark_Mode
    }

    Box(modifier = modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = icon,
                contentDescription = "Změnit motiv (${currentThemeMode.displayName})"
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            ThemeMode.entries.forEach { mode ->
                val isSelected = mode == currentThemeMode
                val itemIcon = when (mode) {
                    ThemeMode.SYSTEM -> Contrast
                    ThemeMode.LIGHT -> Light_Mode
                    ThemeMode.DARK -> Dark_Mode
                }

                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = itemIcon,
                                contentDescription = mode.displayName,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = mode.displayName,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    onClick = {
                        onThemeModeChange(mode)
                        expanded = false
                    }
                )
            }
        }
    }
}
