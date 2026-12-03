package com.eido.select.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.eido.select.R
import com.eido.select.domain.Contact
import com.eido.select.domain.CriterionEvidence
import com.eido.select.domain.EvidenceStatus
import com.eido.select.domain.Field
import com.eido.select.domain.NetworkInsights
import com.eido.select.domain.NetworkingIntelligenceEngine
import com.eido.select.domain.ProfessionalAnalysis
import com.eido.select.domain.Provenance
import com.eido.select.domain.SearchRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable internal fun CompetencyMatrix(contact: Contact) {
    EidoSectionHeader(R.string.competency_matrix)
    Text(stringResource(R.string.unknown_help), style = MaterialTheme.typography.bodySmall, color = EidoTokens.Silver)
    ProfessionalAnalysis.matrixFields.forEach { field ->
        val facts = contact.facts.filter { it.field == field }
        if (facts.isEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(EidoTokens.Space)) {
                Text(stringResource(fieldLabel(field)), Modifier.weight(1f))
                Text(stringResource(R.string.evidence_unknown), color = EidoTokens.Silver)
            }
            HorizontalDivider(color = EidoTokens.Border)
        } else {
            ProfileFactSection(fieldLabel(field), facts)
        }
    }
}

@Composable internal fun MatchCoverage(evidence: List<CriterionEvidence>) {
    if (evidence.isEmpty()) return
    Text(
        stringResource(R.string.criteria_coverage, evidence.count { it.supported }, evidence.size),
        style = MaterialTheme.typography.labelLarge,
        color = EidoTokens.EidoAccent
    )
    evidence.forEach { row ->
        DisclosureText(row)
    }
}

@Composable private fun DisclosureText(row: CriterionEvidence) {
    Column(Modifier.padding(vertical = EidoTokens.Tiny)) {
        Text(stringResource(fieldLabel(row.requirement.field)) + " · " + row.requirement.value)
        Text(
            stringResource(if (row.mandatory) R.string.criterion_mandatory else R.string.criterion_preferred) +
                " · " + stringResource(evidenceLabel(row.status)),
            style = MaterialTheme.typography.bodySmall,
            color = EidoTokens.Silver
        )
        row.facts.forEach { fact ->
            Text(
                fact.value + " · " + stringResource(
                    if (fact.provenance == Provenance.VERIFIED) {
                        R.string.evidence_verified
                    } else {
                        R.string.evidence_self_reported
                    }
                ),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun evidenceLabel(status: EvidenceStatus): Int = when (status) {
    EvidenceStatus.VERIFIED -> R.string.evidence_verified
    EvidenceStatus.SELF_REPORTED -> R.string.evidence_self_reported
    EvidenceStatus.UNKNOWN -> R.string.evidence_unknown
    EvidenceStatus.UNSUPPORTED_CRITERION -> R.string.evidence_unsupported
}

@Composable internal fun ComparisonMatrix(contacts: List<Contact>, request: SearchRequest, detail: (String) -> Unit) {
    EidoSectionHeader(R.string.comparison_matrix)
    Text(
        stringResource(R.string.comparison_help),
        style = MaterialTheme.typography.bodySmall,
        color = EidoTokens.Silver
    )
    val engine = remember { NetworkingIntelligenceEngine() }
    val selected = contacts.take(ProfessionalAnalysis.COMPARISON_MAX)
    Column(Modifier.horizontalScroll(rememberScrollState())) {
        ComparisonHeader(selected, request, detail)
        val rows = selected.map { engine.evidence(it, request) }
        rows.firstOrNull().orEmpty().indices.forEach { index ->
            HorizontalDivider(color = EidoTokens.Border)
            Row {
                rows.forEach { evidence ->
                    Column(Modifier.width(EidoTokens.ComparisonColumn).padding(EidoTokens.Small)) {
                        DisclosureText(evidence[index])
                    }
                }
            }
        }
        ProfessionalAnalysis.matrixFields.forEach { field -> ComparisonFactRow(selected, field) }
    }
}

@Composable private fun ComparisonHeader(
    selected: List<Contact>,
    request: SearchRequest,
    detail: (String) -> Unit
) {
    val engine = remember { NetworkingIntelligenceEngine() }
    Row {
        selected.forEach { contact ->
            Column(Modifier.width(EidoTokens.ComparisonColumn).padding(EidoTokens.Small)) {
                TextButton(onClick = { detail(contact.id) }) { Text(contact.name) }
                Text(contact.role, style = MaterialTheme.typography.bodySmall)
                Text(contact.company, style = MaterialTheme.typography.bodySmall)
                val evidence = engine.evidence(contact, request)
                if (evidence.isNotEmpty()) {
                    Text(
                        stringResource(
                            R.string.criteria_coverage,
                            evidence.count { it.supported },
                            evidence.size
                        ),
                        color = EidoTokens.EidoAccent
                    )
                }
            }
        }
    }
}

@Composable private fun ComparisonFactRow(contacts: List<Contact>, field: Field) {
    HorizontalDivider(color = EidoTokens.Border)
    Row {
        contacts.forEach { contact ->
            Column(Modifier.width(EidoTokens.ComparisonColumn).padding(EidoTokens.Small)) {
                Text(stringResource(fieldLabel(field)), style = MaterialTheme.typography.labelLarge)
                val facts = contact.facts.filter { it.field == field }
                if (facts.isEmpty()) Text(stringResource(R.string.evidence_unknown), color = EidoTokens.Silver)
                facts.forEach { fact ->
                    Text(fact.value)
                    val status = if (fact.provenance == Provenance.VERIFIED) {
                        R.string.evidence_verified
                    } else {
                        R.string.evidence_self_reported
                    }
                    Text(stringResource(status), style = MaterialTheme.typography.bodySmall, color = EidoTokens.Silver)
                }
            }
        }
    }
}

@Composable internal fun NetworkInsightsPanel(contacts: List<Contact>) {
    val loaded by produceState<NetworkInsights?>(null, contacts) {
        value = withContext(Dispatchers.Default) { ProfessionalAnalysis.insights(contacts, System.currentTimeMillis()) }
    }
    Disclosure(R.string.network_insights) {
        val insights = loaded
        if (insights == null) {
            Text(stringResource(R.string.intelligence_processing))
            return@Disclosure
        }
        Text(stringResource(R.string.insight_totals, insights.activeContacts, insights.companies))
        Text(stringResource(R.string.insight_followups, insights.dueFollowUps, insights.futureFollowUps))
        ProfessionalAnalysis.matrixFields.forEach { field ->
            Disclosure(fieldLabel(field)) {
                Text(stringResource(R.string.insight_missing, insights.missing.getValue(field)))
                val groups = insights.distributions.getValue(field)
                Text(stringResource(R.string.insight_groups, groups.size, ProfessionalAnalysis.DISPLAY_GROUPS))
                groups.entries.take(ProfessionalAnalysis.DISPLAY_GROUPS).forEach { (value, count) ->
                    Text(stringResource(R.string.insight_distribution, value, count))
                }
            }
        }
    }
}
