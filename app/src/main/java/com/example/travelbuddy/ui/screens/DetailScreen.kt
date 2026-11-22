package com.example.travelbuddy.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelbuddy.R
import com.example.travelbuddy.data.model.Guide
import com.example.travelbuddy.ui.components.AppTopBar
import com.example.travelbuddy.ui.components.Avatar
import com.example.travelbuddy.ui.components.ErrorMessage
import com.example.travelbuddy.ui.components.InfoBlock
import com.example.travelbuddy.ui.components.LoadingIndicator
import com.example.travelbuddy.ui.components.SectionCard
import com.example.travelbuddy.ui.startSafely
import com.example.travelbuddy.ui.state.GuidesUiState

/**
 * Screen 2: real details for the guide that was tapped.
 *
 * Only the [guideId] (an Int) travels through the navigation route.
 * The full guide is found again in the list that was already downloaded, so no second
 * request is needed and nothing complex is passed between screens.
 */
@Composable
fun DetailScreen(
    guideId: Int,
    uiState: GuidesUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    val guide = (uiState as? GuidesUiState.Success)
        ?.guides
        ?.firstOrNull { it.id == guideId }

    Scaffold(
        topBar = {
            AppTopBar(
                title = guide?.name ?: stringResource(R.string.title_detail_fallback),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (uiState) {
            is GuidesUiState.Loading -> LoadingIndicator(modifier = contentModifier)

            is GuidesUiState.Error -> ErrorMessage(
                messageRes = uiState.messageRes,
                httpCode = uiState.httpCode,
                onRetry = onRetry,
                modifier = contentModifier
            )

            is GuidesUiState.Success ->
                if (guide == null) {
                    // Unknown id: show a message instead of crashing
                    Text(
                        text = stringResource(R.string.error_no_guide),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = contentModifier.padding(24.dp)
                    )
                } else {
                    GuideDetailContent(guide = guide, modifier = contentModifier)
                }
        }
    }
}

@Composable
private fun GuideDetailContent(
    guide: Guide,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val notAvailable = stringResource(R.string.not_available)

    // Saved across rotation. Keyed by id so each guide has its own value.
    var isFavourite by rememberSaveable(guide.id) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Avatar(text = guide.initials, size = 96.dp)

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = guide.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = "@${guide.username}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        SectionCard(title = stringResource(R.string.label_location)) {
            InfoBlock(
                label = stringResource(R.string.label_city),
                value = guide.city.ifBlank { notAvailable }
            )
            InfoBlock(
                label = stringResource(R.string.label_address),
                value = guide.addressLine.ifBlank { notAvailable }
            )
            InfoBlock(
                label = stringResource(R.string.label_coordinates),
                value = if (guide.lat != null && guide.lng != null) {
                    stringResource(R.string.coordinates_format, guide.lat, guide.lng)
                } else {
                    notAvailable
                }
            )
        }

        SectionCard(title = stringResource(R.string.label_contact)) {
            InfoBlock(
                label = stringResource(R.string.label_phone),
                value = guide.phone.ifBlank { notAvailable }
            )
            InfoBlock(
                label = stringResource(R.string.label_email),
                value = guide.email.ifBlank { notAvailable }
            )
            InfoBlock(
                label = stringResource(R.string.label_website),
                value = guide.website.ifBlank { notAvailable }
            )
        }

        SectionCard(title = stringResource(R.string.label_about_guide)) {
            InfoBlock(
                label = stringResource(R.string.label_company),
                value = guide.companyName.ifBlank { notAvailable }
            )
            Text(
                text = guide.catchPhrase,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Favourite toggle
        OutlinedButton(
            onClick = { isFavourite = !isFavourite },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = if (isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.size(8.dp))
            Text(
                text = stringResource(
                    if (isFavourite) R.string.favourite_remove else R.string.favourite_add
                )
            )
        }

        // Implicit Intents: each button hands the work to another app
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ACTION_DIAL opens the dialer with the number filled in
            Button(
                onClick = {
                    context.startSafely(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${guide.dialNumber}")))
                },
                enabled = guide.dialNumber.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.action_call))
            }

            // ACTION_SENDTO with a mailto: URI only matches email apps
            Button(
                onClick = {
                    context.startSafely(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${guide.email}")))
                },
                enabled = guide.email.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.action_email))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ACTION_VIEW with a geo: URI opens a maps app at the guide's coordinates
            Button(
                onClick = {
                    val geoUri = Uri.parse("geo:${guide.lat},${guide.lng}?q=${guide.lat},${guide.lng}(${Uri.encode(guide.name)})")
                    context.startSafely(Intent(Intent.ACTION_VIEW, geoUri))
                },
                enabled = guide.lat != null && guide.lng != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.action_open_map))
            }

            // ACTION_VIEW with a web URL opens the browser
            Button(
                onClick = {
                    context.startSafely(Intent(Intent.ACTION_VIEW, Uri.parse(guide.websiteUrl)))
                },
                enabled = guide.website.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.action_open_web))
            }
        }

        // ACTION_SEND opens the system share sheet
        OutlinedButton(
            onClick = {
                val message = context.getString(
                    R.string.share_text_format,
                    guide.name,
                    guide.city.ifBlank { notAvailable },
                    guide.email.ifBlank { notAvailable }
                )
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, guide.name)
                    putExtra(Intent.EXTRA_TEXT, message)
                }
                context.startSafely(
                    Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_title))
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.action_share))
        }

        Spacer(Modifier.height(8.dp))
    }
}
