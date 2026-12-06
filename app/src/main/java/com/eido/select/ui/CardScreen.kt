/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card screen for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.eido.select.R
import com.eido.select.domain.Contact
import com.eido.select.integrations.CardImages
import com.eido.select.integrations.CardRenderer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Unwraps the local context to its owning Activity when available.
 */

fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

/**
 * Renders a card preview from the supplied profile and explicit appearance without changing sharing
 * policy.
 */
@Composable fun ProfessionalCard(profile: Contact?, reverse: Boolean, click: (() -> Unit)?) {
    val context = LocalContext.current
    var bitmap by remember(profile, reverse) { mutableStateOf<android.graphics.Bitmap?>(null) }
    var failed by remember(profile, reverse) { mutableStateOf(false) }
    LaunchedEffect(profile, reverse) {
        if (profile !=
            null
        ) {
            try {
                bitmap =
                    withContext(Dispatchers.Default) {
                        if (reverse) CardImages.qr(profile) else CardRenderer.render(context, profile)
                    }
            } catch (
                e: CancellationException
            ) {
                throw e
            } catch (_: Exception) {
                failed = true
            }
        }
    }
    Surface(
        Modifier.fillMaxWidth().aspectRatio(
            CardRenderer.WIDTH.toFloat() / CardRenderer.HEIGHT
        ).then(click?.let { Modifier.clickable(onClick = it) } ?: Modifier),
        shape = RoundedCornerShape(EidoTokens.Radius),
        border = BorderStroke(1.dp, EidoTokens.Titanium.copy(alpha = .3f))
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when {
                profile == null -> Column(
                    Modifier.padding(EidoTokens.Space),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Outlined.CreditCard, null, tint = EidoTokens.EidoAccent)
                    Spacer(Modifier.height(EidoTokens.Small))
                    Text(stringResource(R.string.create_profile))
                }

                failed -> Text(
                    stringResource(if (reverse) R.string.qr_large else R.string.error),
                    Modifier.padding(EidoTokens.Space)
                )

                bitmap != null -> Image(
                    bitmap!!.asImageBitmap(),
                    if (reverse) {
                        stringResource(
                            R.string.show_qr
                        )
                    } else {
                        listOf(
                            profile.shared().name,
                            profile.shared().role,
                            profile.shared().company
                        ).filter(String::isNotBlank).joinToString(", ")
                    },
                    if (reverse) {
                        Modifier.padding(
                            EidoTokens.Small
                        ).fillMaxHeight().aspectRatio(1f)
                    } else {
                        Modifier.fillMaxSize()
                    }
                )

                else -> CircularProgressIndicator()
            }
        }
    }
}

/**
 * Displays the owner card and delegates editing, sharing and capture actions to their owners.
 */
@Composable fun CardScreen(
    profile: Contact?,
    edit: () -> Unit,
    share: (Contact) -> Unit,
    export: () -> Unit,
    png: () -> Unit
) {
    var reverse by rememberSaveable { mutableStateOf(false) }
    var fullscreen by rememberSaveable { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    DisposableEffect(reverse) {
        val window = context.activity()?.window
        val previous = window?.attributes?.screenBrightness
        if (reverse && window != null) window.attributes = window.attributes.apply { screenBrightness = 1f }
        onDispose {
            if (window != null &&
                previous != null
            ) {
                window.attributes = window.attributes.apply { screenBrightness = previous }
            }
        }
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(EidoTokens.Page),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Space)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PageHeading(R.string.my_card, R.string.card_intro, Modifier.weight(1f))
            if (profile !=
                null
            ) {
                Box {
                    IconButton(onClick = {
                        menu = true
                    }) { Icon(Icons.Outlined.MoreHoriz, stringResource(R.string.more)) }
                    DropdownMenu(menu, { menu = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.fullscreen)) }, onClick = {
                            fullscreen = true
                            menu =
                                false
                        })
                        DropdownMenuItem(text = { Text(stringResource(R.string.export_png)) }, onClick = {
                            png()
                            menu =
                                false
                        })
                        DropdownMenuItem(text = { Text(stringResource(R.string.export_json)) }, onClick = {
                            export()
                            menu =
                                false
                        })
                        DropdownMenuItem(text = { Text(stringResource(R.string.share_qr)) }, onClick = {
                            menu = false
                            scope.launch {
                                try {
                                    withContext(Dispatchers.IO) {
                                        CardImages.shareBytes(
                                            context,
                                            CardImages.qrPng(profile),
                                            "eido-qr.png",
                                            "image/png"
                                        )
                                    }
                                } catch (
                                    e: CancellationException
                                ) {
                                    throw e
                                } catch (_: Exception) {
                                    error =
                                        true
                                }
                            }
                        })
                    }
                }
            }
        }
        AnimatedContent(reverse, label = "card-face") { face ->
            ProfessionalCard(profile, face) {
                if (profile ==
                    null
                ) {
                    edit()
                } else {
                    fullscreen = true
                }
            }
        }
        if (profile ==
            null
        ) {
            Text(stringResource(R.string.card_empty), color = EidoTokens.Silver)
            Button(onClick = edit) { Text(stringResource(R.string.create_profile)) }
        } else {
            FilledTonalButton(onClick = {
                reverse = !reverse
            }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(EidoTokens.Compact)) {
                Icon(Icons.Outlined.QrCode, null)
                Spacer(Modifier.width(EidoTokens.Compact))
                Text(stringResource(if (reverse) R.string.my_card else R.string.show_qr))
            }
            ProfileActionRow {
                TextButton(onClick = { share(profile) }) {
                    Icon(Icons.Outlined.Share, null)
                    Spacer(Modifier.width(EidoTokens.Compact))
                    Text(stringResource(R.string.share))
                }
                TextButton(onClick = edit) {
                    Icon(Icons.Outlined.Edit, null)
                    Spacer(Modifier.width(EidoTokens.Compact))
                    Text(stringResource(R.string.edit))
                }
            }
        }
    }
    if (fullscreen) {
        Dialog(onDismissRequest = {
            fullscreen = false
        }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
            DisposableEffect(dialogWindow, reverse) {
                val previous = dialogWindow?.attributes?.screenBrightness
                if (reverse &&
                    dialogWindow != null
                ) {
                    dialogWindow.attributes = dialogWindow.attributes.apply { screenBrightness = 1f }
                }
                onDispose {
                    if (dialogWindow != null &&
                        previous != null
                    ) {
                        dialogWindow.attributes =
                            dialogWindow.attributes.apply { screenBrightness = previous }
                    }
                }
            }
            Surface(Modifier.fillMaxSize()) {
                Column(
                    Modifier.safeDrawingPadding().padding(EidoTokens.Space),
                    verticalArrangement = Arrangement.Center
                ) {
                    ProfessionalCard(profile, reverse) {
                        reverse =
                            !reverse
                    }
                    TextButton(onClick = { fullscreen = false }) { Text(stringResource(R.string.back)) }
                }
            }
        }
    }
    if (LocalAppUnlocked.current &&
        error
    ) {
        AlertDialog(onDismissRequest = {
            error = false
        }, text = { Text(stringResource(R.string.error)) }, confirmButton = {
            TextButton(onClick = {
                error =
                    false
            }) { Text(stringResource(R.string.dismiss)) }
        })
    }
}
