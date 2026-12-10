package com.pocketeverything.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SyntaxGuideSheet(
    onInsertSnippet: (String) -> Unit,
    onApplyExample: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val formalRules = listOf(
        "Boolean operators" to "A space means AND; | or OR means OR; prefix - or ! to exclude; grouping with (...) is supported.",
        "Exact matches & wildcards" to "Use \"phrase\" for exact text including spaces or punctuation. * matches any number of characters; ? matches one character. File-name matching is anchored to the entire name.",
        "Strict regular expressions" to "Use regex:pattern, re:pattern, or /pattern/ (case-insensitive by default; use cregex: or /pattern/c for case-sensitive matching).",
        "Field qualifiers" to "name: matches file names only; path: matches paths only; content: or body: matches document contents only.",
        "Attribute filters" to "ext: comma-separated extensions; type:file or type:folder; size:>1m or 100k..10m; dm:today, 7d, or a date range."
    )

    val quickKeys = listOf(
        "ext:", "name:", "path:", "content:", "regex:", "size:>", "dm:", "-", "|", "*"
    )

    val quickExamples = listOf(
        "ext:pdf",
        "type:folder",
        "type:file",
        "dm:today",
        "size:>1m",
        "name:*.txt",
        "regex:^\\d{4}.*\\.pdf$",
        "content:keyword"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            Text("Search syntax reference", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))

            // 1. Formal complete syntax specification
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    formalRules.forEach { (title, desc) ->
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(12.dp))

            // 2. Interactive shortcut keys and sample query buttons
            Text("Common prefix buttons (tap to append)", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickKeys.forEach { key ->
                    Surface(
                        onClick = {
                            onInsertSnippet(key)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = key,
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("Common combinations (tap to replace the query)", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickExamples.forEach { sample ->
                    Surface(
                        onClick = {
                            onApplyExample(sample)
                            onDismiss()
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = sample,
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
        }
    }
}
