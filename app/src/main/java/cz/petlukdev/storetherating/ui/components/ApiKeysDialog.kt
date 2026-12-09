package cz.petlukdev.storetherating.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cz.petlukdev.storetherating.data.local.UserApiKeys
import cz.petlukdev.storetherating.data.remote.model.ApiKeyValidationResult
import kotlinx.coroutines.launch

@Composable
fun ApiKeysDialog(
    currentKeys: UserApiKeys,
    onDismiss: () -> Unit,
    onSave: (tmdbKey: String, igdbClientId: String, igdbClientSecret: String) -> Unit,
    onTestTmdbKey: suspend (String) -> ApiKeyValidationResult,
    onTestIgdbKeys: suspend (String, String) -> ApiKeyValidationResult
) {
    var tmdbKey by remember(currentKeys) { mutableStateOf(currentKeys.tmdbApiKey) }
    var igdbClientId by remember(currentKeys) { mutableStateOf(currentKeys.igdbClientId) }
    var igdbClientSecret by remember(currentKeys) { mutableStateOf(currentKeys.igdbClientSecret) }

    var tmdbStatus by remember { mutableStateOf<ApiKeyValidationResult>(ApiKeyValidationResult.Idle) }
    var igdbStatus by remember { mutableStateOf<ApiKeyValidationResult>(ApiKeyValidationResult.Idle) }

    val scope = rememberCoroutineScope()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(if (isLandscape) 0.85f else 0.92f)
                .widthIn(max = 760.dp)
                .imePadding(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Online Search API Keys",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Enter your own free API keys to enable online autofill for movies, TV shows, and games.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val testTmdbAction: () -> Unit = {
                    scope.launch {
                        tmdbStatus = ApiKeyValidationResult.Loading
                        tmdbStatus = onTestTmdbKey(tmdbKey)
                    }
                }

                val testIgdbAction: () -> Unit = {
                    scope.launch {
                        igdbStatus = ApiKeyValidationResult.Loading
                        igdbStatus = onTestIgdbKeys(igdbClientId, igdbClientSecret)
                    }
                }

                if (isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        TmdbKeySection(
                            tmdbKey = tmdbKey,
                            onTmdbKeyChange = {
                                tmdbKey = it
                                tmdbStatus = ApiKeyValidationResult.Idle
                            },
                            validationStatus = tmdbStatus,
                            onTestClick = testTmdbAction,
                            modifier = Modifier.weight(1f)
                        )
                        IgdbKeysSection(
                            clientId = igdbClientId,
                            onClientIdChange = {
                                igdbClientId = it
                                igdbStatus = ApiKeyValidationResult.Idle
                            },
                            clientSecret = igdbClientSecret,
                            onClientSecretChange = {
                                igdbClientSecret = it
                                igdbStatus = ApiKeyValidationResult.Idle
                            },
                            validationStatus = igdbStatus,
                            onTestClick = testIgdbAction,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    TmdbKeySection(
                        tmdbKey = tmdbKey,
                        onTmdbKeyChange = {
                            tmdbKey = it
                            tmdbStatus = ApiKeyValidationResult.Idle
                        },
                        validationStatus = tmdbStatus,
                        onTestClick = testTmdbAction
                    )
                    HorizontalDivider()
                    IgdbKeysSection(
                        clientId = igdbClientId,
                        onClientIdChange = {
                            igdbClientId = it
                            igdbStatus = ApiKeyValidationResult.Idle
                        },
                        clientSecret = igdbClientSecret,
                        onClientSecretChange = {
                            igdbClientSecret = it
                            igdbStatus = ApiKeyValidationResult.Idle
                        },
                        validationStatus = igdbStatus,
                        onTestClick = testIgdbAction
                    )
                }

                // Spodní tlačítka
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentKeys.hasAnyOnlineSearchEnabled) {
                        TextButton(
                            onClick = {
                                onSave("", "", "")
                                onDismiss()
                            }
                        ) {
                            Text("Clear all", color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(tmdbKey, igdbClientId, igdbClientSecret)
                            onDismiss()
                        }
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

@Composable
private fun TmdbKeySection(
    tmdbKey: String,
    onTmdbKeyChange: (String) -> Unit,
    validationStatus: ApiKeyValidationResult,
    onTestClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TMDB (Movies & TV)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = onTestClick,
                enabled = tmdbKey.isNotBlank() && validationStatus !is ApiKeyValidationResult.Loading,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                if (validationStatus is ApiKeyValidationResult.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                } else {
                    Text("Test", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        OutlinedTextField(
            value = tmdbKey,
            onValueChange = onTmdbKeyChange,
            label = { Text("TMDB API Key (v3 auth)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        ValidationStatusText(status = validationStatus)
    }
}

@Composable
private fun IgdbKeysSection(
    clientId: String,
    onClientIdChange: (String) -> Unit,
    clientSecret: String,
    onClientSecretChange: (String) -> Unit,
    validationStatus: ApiKeyValidationResult,
    onTestClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "IGDB via Twitch (Games)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = onTestClick,
                enabled = clientId.isNotBlank() && clientSecret.isNotBlank() &&
                        validationStatus !is ApiKeyValidationResult.Loading,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                if (validationStatus is ApiKeyValidationResult.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                } else {
                    Text("Test", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        OutlinedTextField(
            value = clientId,
            onValueChange = onClientIdChange,
            label = { Text("Twitch Client ID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = clientSecret,
            onValueChange = onClientSecretChange,
            label = { Text("Twitch Client Secret") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        ValidationStatusText(status = validationStatus)
    }
}

@Composable
private fun ValidationStatusText(status: ApiKeyValidationResult) {
    when (status) {
        is ApiKeyValidationResult.Success -> {
            Text(
                text = "✓ ${status.message}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF10B981),
                fontWeight = FontWeight.Medium
            )
        }
        is ApiKeyValidationResult.Error -> {
            Text(
                text = "✕ ${status.message}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Medium
            )
        }
        else -> Unit
    }
}