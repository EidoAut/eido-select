package com.eido.select.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.eido.select.R
import com.eido.select.domain.Contact
import com.eido.select.integrations.CardImages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable fun ProfessionalCard(profile: Contact?, reverse: Boolean, click: () -> Unit) {
    val shared = profile?.shared()
    var bitmap by remember(profile) { mutableStateOf<android.graphics.Bitmap?>(null) }; var failed by remember(profile) { mutableStateOf(false) }
    LaunchedEffect(profile, reverse) { if (profile != null && reverse) { try { bitmap = withContext(Dispatchers.Default) { CardImages.qr(profile) } } catch (e: IllegalArgumentException) { failed = true } catch (e: com.google.zxing.WriterException) { failed = true } } }
    Surface(modifier = Modifier.fillMaxWidth().aspectRatio(1.586f).clickable(onClick = click), shape = RoundedCornerShape(22.dp), border = BorderStroke(1.dp, EidoTokens.Titanium.copy(alpha = .45f))) {
        Box(Modifier.background(Brush.linearGradient(listOf(EidoTokens.Graphite, EidoTokens.Obsidian, EidoTokens.Carbon))).padding(24.dp)) {
            if (reverse) {
                if (bitmap != null) Image(bitmap!!.asImageBitmap(), stringResource(R.string.my_card), Modifier.fillMaxHeight().aspectRatio(1f).align(Alignment.Center))
                else if (failed) Text(stringResource(R.string.qr_large), Modifier.align(Alignment.Center))
                else CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(stringResource(R.string.brand), fontWeight = FontWeight.SemiBold); Text("◇", color = EidoTokens.Silver) }
                Column { Text(shared?.name?.ifBlank { null } ?: stringResource(R.string.create_profile), style = MaterialTheme.typography.titleLarge, maxLines = 2); if (!shared?.role.isNullOrBlank()) Text(shared!!.role, color = EidoTokens.Silver, maxLines = 1); if (!shared?.company.isNullOrBlank()) Text(shared!!.company, color = EidoTokens.Titanium, maxLines = 1) }
                Text(stringResource(R.string.tagline), style = MaterialTheme.typography.labelSmall, color = EidoTokens.Silver)
            }
        }
    }
}
@Composable fun CardScreen(profile: Contact?, edit: () -> Unit, share: (Contact) -> Unit, export: () -> Unit, png: () -> Unit) {
    var reverse by remember { mutableStateOf(false) }; var fullscreen by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(stringResource(R.string.my_card), style = MaterialTheme.typography.headlineLarge); Text(stringResource(R.string.card_empty), color = EidoTokens.Silver)
        AnimatedContent(reverse, label = "card-face") { face -> ProfessionalCard(profile, face) { if (profile == null) edit() else reverse = !reverse } }
        Button(onClick = edit, modifier = Modifier.fillMaxWidth()) { Text(stringResource(if (profile == null) R.string.create_profile else R.string.edit)) }
        if (profile != null) { OutlinedButton(onClick = { share(profile) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.share)) }; Row { TextButton(onClick = { reverse = !reverse }) { Text(stringResource(R.string.flip_card)) }; TextButton(onClick = { fullscreen = true }) { Text(stringResource(R.string.fullscreen)) } }; OutlinedButton(onClick = export, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.export_json)) }; OutlinedButton(onClick = png, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.export_png)) } }
    }
    if (fullscreen) Dialog(onDismissRequest = { fullscreen = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) { Surface(Modifier.fillMaxSize()) { Column(Modifier.safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.Center) { ProfessionalCard(profile, reverse) { reverse = !reverse }; TextButton(onClick = { fullscreen = false }) { Text(stringResource(R.string.back)) } } } }
}
