package com.eido.select.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eido.select.R
import com.eido.select.domain.*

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

/** Decorative frame uses corporate tokens; the original mark remains unchanged. */
@Composable
fun EidoBrandMark() {
    Surface(
        color = EidoTokens.Carbon,
        shape = RoundedCornerShape(EidoTokens.RadiusSmall),
        border = androidx.compose.foundation.BorderStroke(EidoTokens.Hairline, EidoTokens.Border),
        tonalElevation = EidoTokens.FlatElevation
    ) {
        Box(Modifier.size(EidoTokens.BrandFrame), contentAlignment = Alignment.Center) {
            Image(
                painterResource(R.drawable.eido_logo),
                stringResource(R.string.eido_logo),
                Modifier.size(EidoTokens.LogoWidth, EidoTokens.LogoHeight)
            )
        }
    }
}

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

@Composable fun EidoSectionHeader(label: Int) {
    Text(
        stringResource(label),
        Modifier.padding(top = EidoTokens.Small).semantics {
            heading()
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable fun EidoSearchBar(value: String, change: (String) -> Unit, filters: (() -> Unit)? = null, active: Boolean = false) {
    val hint = stringResource(R.string.search_hint)
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    Surface(color = EidoTokens.Graphite, shape = RoundedCornerShape(EidoTokens.Compact)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = EidoTokens.TouchTarget),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, null, Modifier.padding(horizontal = EidoTokens.Small), tint = EidoTokens.Silver)
            BasicTextField(
                value, {
                    change(it.take(Limits.QUERY))
                },
                Modifier.weight(1f).padding(vertical = EidoTokens.Small).semantics {
                    contentDescription =
                        hint
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    focus.clearFocus()
                    keyboard?.hide()
                }),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = EidoTokens.Platinum
                ),
                cursorBrush = SolidColor(EidoTokens.EidoAccent),
                decorationBox = { field ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                hint,
                                color = EidoTokens.Silver,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        field()
                    }
                }
            )
            if (value.isNotEmpty()) {
                IconButton(onClick = {
                    change("")
                }) { Icon(Icons.Outlined.Close, stringResource(R.string.clear_search)) }
            }
            filters?.let {
                IconButton(onClick = it) {
                    Icon(
                        Icons.Outlined.Tune,
                        stringResource(R.string.filters),
                        tint = if (active) EidoTokens.EidoAccent else EidoTokens.Silver
                    )
                }
            }
        }
    }
}

/** Custom destination chrome with native selectable semantics and scalable labels. */
@Composable fun EidoNavigation(selected: Int, select: (Int) -> Unit) {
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
                        Icon(
                            icons[index],
                            null,
                            tint = if (selected ==
                                index
                            ) {
                                EidoTokens.EidoAccent
                            } else {
                                EidoTokens.Silver
                            }
                        )
                        Text(
                            stringResource(compact[index]),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected ==
                                index
                            ) {
                                EidoTokens.EidoAccent
                            } else {
                                EidoTokens.Silver
                            }
                        )
                        Box(
                            Modifier.width(EidoTokens.Large).height(EidoTokens.Hairline).background(
                                if (selected ==
                                    index
                                ) {
                                    EidoTokens.EidoAccent
                                } else {
                                    Color.Transparent
                                }
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable fun EidoSkillChip(text: String) {
    Surface(color = EidoTokens.Graphite, shape = RoundedCornerShape(EidoTokens.Compact)) {
        Text(
            text,
            Modifier.padding(horizontal = EidoTokens.Compact, vertical = EidoTokens.Tiny),
            style = MaterialTheme.typography.labelMedium,
            color = EidoTokens.Silver
        )
    }
}

/** Shared multiline query control. Execution and cancellation stay with the caller. */
@Composable fun EidoComposer(
    value: String,
    change: (String) -> Unit,
    send: () -> Unit,
    enabled: Boolean,
    busy: Boolean = false,
    cancel: (() -> Unit)? = null,
    hint: Int = R.string.intelligence_ask,
    sendLabel: Int = R.string.intelligence_send
) {
    val placeholder = stringResource(hint)
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    Surface(color = EidoTokens.Graphite, shape = RoundedCornerShape(EidoTokens.Small)) {
        Row(Modifier.fillMaxWidth().padding(EidoTokens.Tiny), verticalAlignment = Alignment.Bottom) {
            BasicTextField(
                value,
                {
                    change(it.take(Limits.QUERY))
                },
                Modifier.weight(1f).heightIn(min = EidoTokens.TouchTarget).padding(EidoTokens.Small).semantics {
                    contentDescription =
                        placeholder
                },
                maxLines = EidoTokens.ComposerMaxLines,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = EidoTokens.Platinum),
                cursorBrush = SolidColor(EidoTokens.EidoAccent),
                decorationBox = { field ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = EidoTokens.Silver
                            )
                        }
                        field()
                    }
                }
            )
            if (busy &&
                cancel != null
            ) {
                IconButton(onClick = cancel) { Icon(Icons.Outlined.Stop, stringResource(R.string.cancel)) }
            } else {
                FilledTonalIconButton(
                    onClick = {
                        focus.clearFocus()
                        keyboard?.hide()
                        send()
                    },
                    enabled =
                        enabled && !busy,
                    shape = RoundedCornerShape(EidoTokens.Compact)
                ) {
                    Icon(Icons.Outlined.ArrowUpward, stringResource(sendLabel))
                }
            }
        }
    }
}

@Composable fun EidoEmptyState(title: Int, detail: Int? = null) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = EidoTokens.Section),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)
    ) {
        Icon(
            Icons.Outlined.PeopleOutline,
            null,
            tint = EidoTokens.EidoAccent,
            modifier = Modifier.size(EidoTokens.TouchTarget)
        )
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
        detail?.let { Text(stringResource(it), style = MaterialTheme.typography.bodyMedium, color = EidoTokens.Silver) }
    }
}

/** Compact editorial result; identity remains fully readable at enlarged font scales. */
@Composable fun EidoContactCard(contact: Contact, onClick: () -> Unit) {
    Column {
        Surface(onClick = onClick, color = Color.Transparent, modifier = Modifier.fillMaxWidth()) {
            Row(
                Modifier.padding(vertical = EidoTokens.Small),
                horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)
            ) {
                ContactAvatar(contact, EidoTokens.AvatarCompact)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) {
                    Text(contact.name, style = MaterialTheme.typography.titleMedium)
                    if (contact.role.isNotBlank()) Text(contact.role, style = MaterialTheme.typography.bodyMedium)
                    val location =
                        contact.facts.firstOrNull { it.field == Field.CITY }?.value
                            ?: contact.facts.firstOrNull { it.field == Field.COUNTRY }?.value
                    val context = listOfNotNull(
                        contact.company.takeIf(String::isNotBlank),
                        location
                    ).joinToString(" · ")
                    if (context.isNotBlank()) {
                        Text(
                            context,
                            style = MaterialTheme.typography.bodySmall,
                            color = EidoTokens.Silver
                        )
                    }
                    val skills = contact.facts.filter { it.field == Field.SKILL }.take(EidoTokens.PreviewSkills)
                    if (skills.isNotEmpty()) {
                        Text(
                            skills.joinToString(" · ") {
                                it.value
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = EidoTokens.EidoAccent
                        )
                    }
                    contact.facts.firstOrNull {
                        it.field == Field.AVAILABILITY
                    }?.let { Text(it.value, style = MaterialTheme.typography.labelSmall, color = EidoTokens.Positive) }
                }
            }
        }
        HorizontalDivider(color = EidoTokens.Border)
    }
}

/** Engine evidence only. Ranking scores are intentionally not presented as compatibility. */
@Composable fun EidoEvidence(result: Recommendation) {
    var expanded by rememberSaveable(result.contact.id) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) {
        val status = when {
            result.unmet.isNotEmpty() -> R.string.evidence_conflict
            result.unknown.isNotEmpty() -> R.string.evidence_partial
            result.matched.isNotEmpty() -> R.string.evidence_match
            else -> R.string.evidence_no_criteria
        }
        Text(
            stringResource(status),
            style = MaterialTheme.typography.labelLarge,
            color = if (result.unmet.isNotEmpty()) EidoTokens.Error else EidoTokens.Silver
        )
        TextButton(onClick = { expanded = !expanded }) {
            Text(stringResource(R.string.intelligence_evidence))
            Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null)
        }
        if (expanded) {
            result.matched.forEach {
                Text(
                    it.actual + " · " +
                        stringResource(
                            if (it.provenance ==
                                Provenance.VERIFIED
                            ) {
                                R.string.verified
                            } else {
                                R.string.declared
                            }
                        ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (result.unknown.isNotEmpty()) {
                Text(
                    stringResource(R.string.unknown) + ": " + result.unknown.map {
                        evidenceCriterion(it)
                    }.joinToString(),
                    color = EidoTokens.Warning
                )
            }
            if (result.unmet.isNotEmpty()) {
                Text(
                    stringResource(R.string.unmet) + ": " + result.unmet.map {
                        evidenceCriterion(it)
                    }.joinToString(),
                    color = EidoTokens.Error
                )
            }
        }
    }
}

@Composable fun EidoIntelligenceResult(contact: Contact, match: Recommendation?, detail: (String) -> Unit) {
    Surface(color = EidoTokens.Carbon, shape = RoundedCornerShape(EidoTokens.Compact)) {
        Column(Modifier.padding(horizontal = EidoTokens.Small).padding(bottom = EidoTokens.Small)) {
            EidoContactCard(contact) { detail(contact.id) }
            match?.let { Box(Modifier.padding(top = EidoTokens.Small)) { EidoEvidence(it) } }
        }
    }
}

@Composable fun EidoMessage(message: ConversationMessage) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.user) Arrangement.End else Arrangement.Start) {
        Surface(
            Modifier.fillMaxWidth(if (message.user) .9f else 1f),
            shape = RoundedCornerShape(EidoTokens.Space),
            color = if (message.user) EidoTokens.Graphite else Color.Transparent
        ) {
            Column(
                Modifier.padding(
                    horizontal = if (message.user) EidoTokens.Space else 0.dp,
                    vertical = EidoTokens.Small
                ),
                verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
            ) {
                Text(
                    stringResource(
                        if (message.user) {
                            R.string.intelligence_you
                        } else if (message.verifiedResultCount !=
                            null
                        ) {
                            R.string.verified_contact_data
                        } else {
                            R.string.ai_explanation
                        }
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = EidoTokens.EidoAccent
                )
                Text(
                    if (message.verifiedResultCount !=
                        null
                    ) {
                        stringResource(
                            if (message.verifiedResultCount ==
                                0
                            ) {
                                R.string.no_results
                            } else if (!message.explanationRequested) {
                                R.string.engine_results
                            } else {
                                R.string.intelligence_verified_fallback
                            }
                        )
                    } else {
                        message.text
                    }
                )
            }
        }
    }
}

@Composable private fun evidenceCriterion(value: String): String {
    val key = value.substringBefore(":")
    val field = Field.entries.firstOrNull { it.name == key } ?: return value
    return stringResource(fieldLabel(field)) + ":" + value.substringAfter(":")
}
