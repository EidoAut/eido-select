/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Brand and destination chrome.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eido.select.R

/** Original published raster is kept intact; no substituted or recolored corporate mark. */
@Composable fun EidoBrand() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)
    ) {
        EidoBrandMark()
        Text(
            stringResource(R.string.product_select),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = EidoTokens.BrandTracking
        )
    }
}

/** Owner-supplied product artwork, displayed square without recoloring or cropping. */
@Composable
fun EidoBrandMark() {
    Image(
        painterResource(R.drawable.eido_select_logo),
        stringResource(R.string.eido_logo),
        Modifier.size(EidoTokens.BrandFrame)
    )
}

/**
 * Renders the approved brand and accessible navigation actions; callbacks own navigation effects.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EidoTopAppBar(back: (() -> Unit)? = null, settings: (() -> Unit)? = null) {
    Column(Modifier.statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = EidoTokens.HeaderHeight).padding(horizontal = EidoTokens.Small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            back?.let { IconButton(onClick = it) { Icon(Icons.Outlined.ArrowBack, stringResource(R.string.back)) } }
            Box(Modifier.weight(1f).padding(start = if (back == null) EidoTokens.Compact else 0.dp)) { EidoBrand() }
            settings?.let {
                IconButton(onClick = it) {
                    Icon(Icons.Outlined.Settings, stringResource(R.string.settings), tint = EidoTokens.Silver)
                }
            }
        }
        HorizontalDivider(color = EidoTokens.Border)
    }
}

/** Custom destination chrome with native selectable semantics and scalable labels. */
// Five stable destinations share one selection/focus contract; visual nesting is intentionally kept together.
@Suppress("LongMethod")
@Composable
fun EidoNavigation(selected: Int, select: (Int) -> Unit) {
    val labels = listOf(R.string.overview, R.string.network, R.string.scan, R.string.intelligence, R.string.my_card)
    val compact = listOf(R.string.nav_home, R.string.network, R.string.scan_short, R.string.nav_ai, R.string.nav_card)
    val icons =
        listOf(
            Icons.Outlined.Dashboard,
            Icons.Outlined.PeopleOutline,
            Icons.Outlined.QrCodeScanner,
            Icons.Outlined.TravelExplore,
            Icons.Outlined.CreditCard
        )
    Surface(color = EidoTokens.Carbon) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = EidoTokens.Border)
            Row(Modifier.fillMaxWidth()) {
                labels.forEachIndexed { index, label ->
                    val description = stringResource(label)
                    Column(
                        Modifier.weight(
                            1f
                        ).heightIn(
                            min = EidoTokens.NavigationHeight
                        ).selectable(selected == index, role = Role.Tab, onClick = {
                            select(index)
                        }).semantics {
                            contentDescription =
                                description
                        }.padding(vertical = EidoTokens.Compact),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)
                    ) {
                        NavigationGlyph(icons[index], selected == index)
                        Text(
                            stringResource(compact[index]),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (selected ==
                                index
                            ) {
                                EidoTokens.EidoAccent
                            } else {
                                EidoTokens.Silver
                            }
                        )
                    }
                }
            }
        }
    }
}
