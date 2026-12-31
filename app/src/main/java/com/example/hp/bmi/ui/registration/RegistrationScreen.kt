package com.example.hp.bmi.ui.registration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.hp.bmi.R
import com.example.hp.bmi.domain.ProfileValidator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    viewModel: RegistrationViewModel,
    onRegistered: () -> Unit,
) {
    val state = viewModel.uiState
    val focusManager = LocalFocusManager.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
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
                    .padding(horizontal = 20.dp, vertical = 24.dp),
            ) {
                Text(
                    text = stringResource(R.string.registration_eyebrow),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.registration_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.registration_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(28.dp))

                OutlinedTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("name_field"),
                    label = { Text(stringResource(R.string.name_label)) },
                    singleLine = true,
                    isError = state.validation?.nameError != null,
                    supportingText = if (state.validation?.nameError != null) {
                        { Text(stringResource(R.string.name_error)) }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = state.age,
                    onValueChange = viewModel::onAgeChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("age_field"),
                    label = { Text(stringResource(R.string.age_label)) },
                    singleLine = true,
                    isError = state.validation?.ageError != null,
                    supportingText = if (state.validation?.ageError != null) {
                        { Text(stringResource(R.string.age_error)) }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = state.phone,
                    onValueChange = viewModel::onPhoneChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("phone_field"),
                    label = { Text(stringResource(R.string.phone_label)) },
                    singleLine = true,
                    isError = state.validation?.phoneError != null,
                    supportingText = if (state.validation?.phoneError != null) {
                        { Text(stringResource(R.string.phone_error)) }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() },
                    ),
                )
                Spacer(Modifier.height(20.dp))

                Text(
                    text = stringResource(R.string.gender_label),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(8.dp))

                val genderOptions = listOf(
                    ProfileValidator.GENDER_MALE to stringResource(R.string.gender_male),
                    ProfileValidator.GENDER_FEMALE to stringResource(R.string.gender_female),
                )

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth(),
                    space = 0.dp,
                ) {
                    genderOptions.forEachIndexed { index, (value, label) ->
                        SegmentedButton(
                            selected = state.gender == value,
                            onClick = { viewModel.onGenderChange(value) },
                            modifier = Modifier.testTag(
                                if (value == ProfileValidator.GENDER_MALE) "gender_male" else "gender_female",
                            ),
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = genderOptions.size,
                            ),
                            label = { Text(label) },
                        )
                    }
                }

                if (state.validation?.genderError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.gender_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = { viewModel.submit(onRegistered) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("register_button"),
                ) {
                    Text(
                        text = stringResource(R.string.register_button),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
