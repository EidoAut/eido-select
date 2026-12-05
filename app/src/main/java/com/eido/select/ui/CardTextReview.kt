package com.eido.select.ui

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.eido.select.R

@Composable
fun CardTextReview(text: String) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Text(stringResource(R.string.ocr_review_title), style = MaterialTheme.typography.titleLarge)
    Text(stringResource(R.string.ocr_review_help))
    TextButton(onClick = { expanded = !expanded }) { Text(stringResource(R.string.ocr_original)) }
    if (expanded) SelectionContainer { Text(text) }
}
