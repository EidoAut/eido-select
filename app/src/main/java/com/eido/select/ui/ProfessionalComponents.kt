package com.eido.select.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eido.select.R
import com.eido.select.domain.*

/** Original published raster is kept intact; no substituted or recolored corporate mark. */
@Composable fun EidoBrand() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
        Image(painterResource(R.drawable.eido_logo), stringResource(R.string.eido_logo), Modifier.size(EidoTokens.LogoWidth, EidoTokens.LogoHeight))
        Text(stringResource(R.string.product_select), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun EidoTopAppBar(back: (() -> Unit)? = null, settings: (() -> Unit)? = null) {
    TopAppBar(title = { EidoBrand() }, navigationIcon = { back?.let { IconButton(onClick = it) { Icon(Icons.Outlined.ArrowBack, stringResource(R.string.back)) } } }, actions = { settings?.let { IconButton(onClick = it) { Icon(Icons.Outlined.Settings, stringResource(R.string.settings)) } } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = EidoTokens.Obsidian))
}
@Composable fun EidoSectionHeader(label: Int) {
    Text(stringResource(label), Modifier.padding(top = EidoTokens.Small).semantics { heading() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}
@Composable fun EidoSearchBar(value: String, change: (String) -> Unit) {
    OutlinedTextField(value, { change(it.take(Limits.QUERY)) }, Modifier.fillMaxWidth(), singleLine = true,
        label = { Text(stringResource(R.string.search_hint)) }, leadingIcon = { Icon(Icons.Outlined.Search, null) },
        trailingIcon = { if (value.isNotEmpty()) IconButton(onClick = { change("") }) { Icon(Icons.Outlined.Close, stringResource(R.string.clear_search)) } },
        shape = RoundedCornerShape(EidoTokens.Space))
}
@Composable fun EidoSkillChip(text: String) {
    Surface(color = EidoTokens.Graphite, shape = RoundedCornerShape(EidoTokens.Compact)) {
        Text(text, Modifier.padding(horizontal = EidoTokens.Compact, vertical = EidoTokens.Tiny), style = MaterialTheme.typography.labelMedium, color = EidoTokens.Silver)
    }
}
@Composable fun EidoEmptyState(title: Int, detail: Int? = null) {
    Column(Modifier.fillMaxWidth().padding(vertical = EidoTokens.Section), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
        Icon(Icons.Outlined.PeopleOutline, null, tint = EidoTokens.EidoAccent, modifier = Modifier.size(EidoTokens.TouchTarget))
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
        detail?.let { Text(stringResource(it), style = MaterialTheme.typography.bodyMedium, color = EidoTokens.Silver) }
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable fun EidoContactCard(contact: Contact, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(EidoTokens.Space), color = EidoTokens.Carbon, border = BorderStroke(1.dp, EidoTokens.Border)) {
        Column(Modifier.padding(EidoTokens.Space), verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
                ContactAvatar(contact)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) {
                    Text(contact.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (contact.role.isNotBlank()) Text(contact.role, style = MaterialTheme.typography.bodyMedium)
                    if (contact.company.isNotBlank()) Text(contact.company, style = MaterialTheme.typography.bodySmall, color = EidoTokens.Silver)
                }
                ContactActions(contact)
            }
            val location = contact.facts.filter { it.field in setOf(Field.CITY, Field.COUNTRY) }.joinToString(" · ") { it.value }
            val sector = contact.facts.firstOrNull { it.field == Field.INDUSTRY }?.value.orEmpty()
            if (location.isNotBlank() || sector.isNotBlank()) Text(listOf(location, sector).filter(String::isNotBlank).joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = EidoTokens.Silver)
            val skills = contact.facts.filter { it.field == Field.SKILL }.take(EidoTokens.PreviewSkills)
            if (skills.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(EidoTokens.Tiny), verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) { skills.forEach { EidoSkillChip(it.value) } }
            contact.facts.firstOrNull { it.field == Field.AVAILABILITY }?.let { Text(it.value, style = MaterialTheme.typography.labelMedium, color = EidoTokens.EidoAccent) }
        }
    }
}
/** Engine evidence only. Ranking scores are intentionally not presented as compatibility. */
@Composable fun EidoEvidence(result: Recommendation) {
    var expanded by rememberSaveable(result.contact.id) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) {
        val status = when { result.unmet.isNotEmpty() -> R.string.evidence_conflict; result.unknown.isNotEmpty() -> R.string.evidence_partial; result.matched.isNotEmpty() -> R.string.evidence_match; else -> R.string.evidence_no_criteria }
        Text(stringResource(status), style = MaterialTheme.typography.labelLarge, color = if (result.unmet.isNotEmpty()) EidoTokens.Error else EidoTokens.Silver)
        TextButton(onClick = { expanded = !expanded }) { Text(stringResource(R.string.intelligence_evidence)); Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null) }
        if (expanded) {
            result.matched.forEach { Text(it.actual + " · " + stringResource(if (it.provenance == Provenance.VERIFIED) R.string.verified else R.string.declared), style = MaterialTheme.typography.bodyMedium) }
            if (result.unknown.isNotEmpty()) Text(stringResource(R.string.unknown) + ": " + result.unknown.map { evidenceCriterion(it) }.joinToString(), color = EidoTokens.Warning)
            if (result.unmet.isNotEmpty()) Text(stringResource(R.string.unmet) + ": " + result.unmet.map { evidenceCriterion(it) }.joinToString(), color = EidoTokens.Error)
        }
    }
}
@Composable fun EidoIntelligenceResult(contact: Contact, match: Recommendation?, detail: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)) {
        EidoContactCard(contact) { detail(contact.id) }
        match?.let { Box(Modifier.padding(horizontal = EidoTokens.Small)) { EidoEvidence(it) } }
    }
}
@Composable fun EidoMessage(message: ConversationMessage) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.user) Arrangement.End else Arrangement.Start) {
        Surface(Modifier.fillMaxWidth(if (message.user) .9f else 1f), shape = RoundedCornerShape(EidoTokens.Space), color = if (message.user) EidoTokens.Graphite else EidoTokens.Carbon, border = BorderStroke(1.dp, EidoTokens.Border)) {
            Column(Modifier.padding(EidoTokens.Space), verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)) {
                Text(stringResource(if (message.user) R.string.intelligence_you else if (message.verifiedResultCount != null) R.string.verified_contact_data else R.string.ai_explanation), style = MaterialTheme.typography.labelMedium, color = EidoTokens.EidoAccent)
                Text(if (message.verifiedResultCount != null) stringResource(if (message.verifiedResultCount == 0) R.string.no_results else if (!message.explanationRequested) R.string.engine_results else R.string.intelligence_verified_fallback) else message.text)
            }
        }
    }
}

@Composable private fun evidenceCriterion(value: String): String {
    val key = value.substringBefore(":")
    val field = Field.entries.firstOrNull { it.name == key } ?: return value
    return stringResource(fieldLabel(field)) + ":" + value.substringAfter(":")
}
