package com.hippo.ehviewer.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.ehviewer.core.i18n.R

@Composable
fun StaticLoading(modifier: Modifier = Modifier) {
    Text(stringResource(R.string.please_wait), modifier = modifier, textAlign = TextAlign.Center)
}
