package com.example.hp.bmi.ui.calculator

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.hp.bmi.R
import com.example.hp.bmi.domain.BmiCalculator
import com.example.hp.bmi.domain.CalculatorFieldError
import com.example.hp.bmi.domain.CalculatorValidator
import com.example.hp.bmi.ui.components.BmiTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    profileName: String,
    onCalculate: (Double) -> Unit,
    onHistory: () -> Unit,
    onExit: () -> Unit,
) {
    var feet by rememberSaveable { mutableIntStateOf(0) }
    var inches by rememberSaveable { mutableIntStateOf(0) }
    var weightText by rememberSaveable { mutableStateOf("") }
    var heightError by rememberSaveable { mutableStateOf<CalculatorFieldError?>(null) }
    var weightError by rememberSaveable { mutableStateOf<CalculatorFieldError?>(null) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    var showExit by rememberSaveable { mutableStateOf(false) }
    var menuExpanded by rememberSaveable { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    fun calculate() {
        val validation = CalculatorValidator.validate(feet, inches, weightText)
        heightError = validation.heightError
        weightError = validation.weightError

        if (validation.isValid) {
            val totalInches = feet * 12 + inches
            onCalculate(BmiCalculator.calculate(requireNotNull(validation.weightKg), totalInches))
        }
    }

    BackHandler(enabled = true) {
        showExit = true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BmiTopBar(
                title = stringResource(R.string.calculator_title),
                actions = {
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("more_options_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = stringResource(R.string.more_options),
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.about_action)) },
                                modifier = Modifier.testTag("about_item"),
                                onClick = {
                                    menuExpanded = false
                                    showAbout = true
                                },
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Text(
                    text = if (profileName.isBlank()) {
                        stringResource(R.string.welcome_default)
                    } else {
                        stringResource(R.string.welcome_with_name, profileName)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.calculator_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(24.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.height_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            HeightDropdown(
                                label = stringResource(R.string.feet_label),
                                value = feet,
                                range = 0..12,
                                onValueSelected = {
                                    feet = it
                                    heightError = null
                                },
                                testTag = "feet_dropdown",
                                modifier = Modifier.weight(1f),
                            )
                            HeightDropdown(
                                label = stringResource(R.string.inches_label),
                                value = inches,
                                range = 0..12,
                                onValueSelected = {
                                    inches = it
                                    heightError = null
                                },
                                testTag = "inches_dropdown",
                                modifier = Modifier.weight(1f),
                            )
                        }

                        if (heightError != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.height_error_required),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }

                        Spacer(Modifier.height(20.dp))

                        OutlinedTextField(
                            value = weightText,
                            onValueChange = {
                                weightText = it
                                weightError = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("weight_field"),
                            label = { Text(stringResource(R.string.weight_label)) },
                            suffix = { Text(stringResource(R.string.weight_unit)) },
                            singleLine = true,
                            isError = weightError != null,
                            supportingText = when (weightError) {
                                CalculatorFieldError.WEIGHT_REQUIRED -> {
                                    { Text(stringResource(R.string.weight_error_required)) }
                                }
                                CalculatorFieldError.WEIGHT_INVALID -> {
                                    { Text(stringResource(R.string.weight_error_invalid)) }
                                }
                                else -> null
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    calculate()
                                },
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        calculate()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("calculate_button"),
                ) {
                    Text(stringResource(R.string.calculate_button))
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onHistory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("history_button"),
                ) {
                    Text(stringResource(R.string.history_button))
                }
            }
        }
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text(stringResource(R.string.about_title)) },
            text = { Text(stringResource(R.string.about_message)) },
            confirmButton = {
                TextButton(
                    onClick = { showAbout = false },
                    modifier = Modifier.testTag("about_close"),
                ) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }

    if (showExit) {
        AlertDialog(
            onDismissRequest = { showExit = false },
            title = { Text(stringResource(R.string.exit_title)) },
            text = { Text(stringResource(R.string.exit_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExit = false
                        onExit()
                    },
                ) {
                    Text(stringResource(R.string.exit_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showExit = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HeightDropdown(
    label: String,
    value: Int,
    range: IntRange,
    onValueSelected: (Int) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.testTag(testTag),
    ) {
        OutlinedTextField(
            value = value.toString(),
            onValueChange = {},
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            range.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.toString()) },
                    onClick = {
                        onValueSelected(option)
                        expanded = false
                    },
                )
            }
        }
    }
}
