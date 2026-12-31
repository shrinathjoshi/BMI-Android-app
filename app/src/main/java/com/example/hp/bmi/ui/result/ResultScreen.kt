package com.example.hp.bmi.ui.result

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.hp.bmi.R
import com.example.hp.bmi.domain.BmiCalculator
import com.example.hp.bmi.ui.components.BmiRangeBar
import com.example.hp.bmi.ui.components.BmiTopBar
import com.example.hp.bmi.ui.components.CategoryBadge
import com.example.hp.bmi.ui.components.RangeLabels
import com.example.hp.bmi.ui.theme.label
import kotlinx.coroutines.launch

@Composable
fun ResultScreen(
    viewModel: ResultViewModel,
    onBack: () -> Unit,
) {
    val saveState by viewModel.saveState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val categoryLabel = viewModel.category.label()
    val shareText = BmiCalculator.shareText(viewModel.bmi, categoryLabel)

    val savedMessage = stringResource(R.string.result_saved)
    val saveFailedMessage = stringResource(R.string.result_save_failed)
    val shareFailedMessage = stringResource(R.string.result_share_failed)
    var savedMessageShown by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(saveState) {
        when (saveState) {
            SaveState.SAVED -> {
                if (!savedMessageShown) {
                    savedMessageShown = true
                    snackbarHostState.showSnackbar(savedMessage)
                }
            }

            SaveState.ERROR -> {
                snackbarHostState.showSnackbar(saveFailedMessage)
                viewModel.errorShown()
            }

            else -> Unit
        }
    }

    fun shareResult() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        try {
            context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_button)))
        } catch (_: ActivityNotFoundException) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(shareFailedMessage)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BmiTopBar(
                title = stringResource(R.string.result_title),
                onBack = onBack,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.result_heading),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = BmiCalculator.formatBmi(viewModel.bmi),
                            modifier = Modifier.testTag("result_bmi"),
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.bmi_unit),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(16.dp))
                        CategoryBadge(
                            category = viewModel.category,
                            modifier = Modifier.testTag("result_category"),
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.bmi_ranges_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(12.dp))
                BmiRangeBar(bmi = viewModel.bmi)
                Spacer(Modifier.height(10.dp))
                RangeLabels(activeCategory = viewModel.category)
                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = viewModel::save,
                    enabled = saveState == SaveState.IDLE || saveState == SaveState.ERROR,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_button"),
                ) {
                    if (saveState == SaveState.SAVING) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = LocalContentColor.current,
                        )
                        Spacer(Modifier.size(8.dp))
                    }
                    Text(
                        text = when (saveState) {
                            SaveState.SAVING -> stringResource(R.string.saving_button)
                            SaveState.SAVED -> stringResource(R.string.saved_button)
                            else -> stringResource(R.string.save_button)
                        },
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { shareResult() },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("share_button"),
                    ) {
                        Text(stringResource(R.string.share_button))
                    }
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("result_back_button"),
                    ) {
                        Text(stringResource(R.string.back_button))
                    }
                }
            }
        }
    }
}
