package net.hawkins.gamescore.ui.gamesetup

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.hawkins.gamescore.R
import net.hawkins.gamescore.data.model.Game
import net.hawkins.gamescore.ui.component.BackNavigationIcon
import net.hawkins.gamescore.ui.component.Dropdown
import net.hawkins.gamescore.ui.theme.Typography
import net.hawkins.gamescore.utils.isValidIntegerInput
import net.hawkins.gamescore.utils.trimToNull

@Composable
fun GameSetupScreen(
    viewModel: GameSetupViewModel,
    onCancel: () -> Unit,
    onSaveGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isValidName) {
        viewModel.updateTopAppBar(
            newNavigationIcon = {
                BackNavigationIcon(onBack = onCancel)
            },
            newActions = {
                AppBarActions(
                    onSaveGame = onSaveGame,
                    saveEnabled = uiState.isValidName
                )
            }
        )
    }

    GameSetupScreenContent(
        uiState = uiState,
        onEvent = { event: GameSetupUiEvent -> viewModel.onEvent(event) },
        modifier = modifier
    )
}

@Composable
private fun AppBarActions(
    saveEnabled: Boolean,
    onSaveGame: () -> Unit
) {
    TextButton(
        onClick = onSaveGame,
        colors = ButtonDefaults.textButtonColors(
            contentColor = Color.Blue
        ),
        enabled = saveEnabled
    ) {
        Text(stringResource(R.string.save), fontSize = 20.sp)
    }
}

@Composable
fun GameSetupScreenContent(
    uiState: GameSetupUiState,
    onEvent: (GameSetupUiEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 10.dp)
    ) {
        NameCard(
            uiState = uiState,
            onEvent = onEvent,
            modifier = modifier
        )
        ObjectiveCard(
            uiState = uiState,
            onEvent = onEvent,
            modifier = modifier
        )
        RoundObjectiveCard(
            uiState = uiState,
            onEvent = onEvent,
            modifier = modifier
        )
        ConstraintCard(
            uiState = uiState,
            onEvent = onEvent,
            modifier = modifier
        )
        DisplayColorsCard(
            uiState = uiState,
            onEvent = onEvent,
            modifier = modifier
        )
    }
}

@Composable
private fun NameCard(
    uiState: GameSetupUiState,
    onEvent: (GameSetupUiEvent) -> Unit,
    modifier: Modifier
) {
    GameSectionCard(
        modifier = modifier
    ) {
        GameSectionRow(
            modifier = modifier
        )
        {
            val keyboardController = LocalSoftwareKeyboardController.current
            val hideKeyboard = { keyboardController?.hide() }

            OutlinedTextField(
                value = uiState.gameName,
                onValueChange = { newName -> onEvent(GameSetupUiEvent.SetGameName(newName)) },
                label = { Text(text = stringResource(R.string.name)) },
                singleLine = true,
                shape = shapes.small,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii,
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        hideKeyboard.invoke()
                    }),
                isError = !uiState.isValidName,
                supportingText = {
                    if (!uiState.isValidName) {
                        Text(
                            text = stringResource(R.string.required),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun DisplayColorsCard(
    uiState: GameSetupUiState,
    onEvent: (GameSetupUiEvent) -> Unit,
    modifier: Modifier
) {
    GameSectionCard(
        title = stringResource(R.string.display_colors),
        modifier = modifier
    )
    {
        ColorTypeDropdown(
            label = stringResource(R.string.positive_score),
            value = uiState.gameColorsPositiveScore,
            onChange = { color: Game.Colors.Color ->
                onEvent(
                    GameSetupUiEvent.SetDisplayPositiveColor(
                        color
                    )
                )
            },
            modifier = modifier
        )
        ColorTypeDropdown(
            label = stringResource(R.string.negative_score),
            value = uiState.gameColorsNegativeScore,
            onChange = { color: Game.Colors.Color ->
                onEvent(
                    GameSetupUiEvent.SetDisplayNegativeColor(
                        color
                    )
                )
            },
            modifier = modifier
        )
    }
}

@Composable
private fun ConstraintCard(
    uiState: GameSetupUiState,
    onEvent: (GameSetupUiEvent) -> Unit,
    modifier: Modifier
) {
    GameSectionCard(
        title = stringResource(R.string.score_constraints),
        modifier = modifier
    ) {
        SwitchWithLabel(
            label = stringResource(R.string.only_positive),
            initialState = uiState.gameConstraintPositiveOnly,
            onCheckedChange =
                { newCheckedState ->
                    onEvent(GameSetupUiEvent.SetConstraintPositiveOnlyScores(newCheckedState))
                },
            modifier = modifier
        )
        SwitchWithLabel(
            label = "Require Equal Hand Sizes",
            initialState = uiState.gameConstraintEqualHandSizes,
            onCheckedChange = { newCheckedState ->
                onEvent(GameSetupUiEvent.SetConstraintEqualHandSizes(newCheckedState))
            },
            modifier = modifier
        )
        NullableIntOutlinedTextFieldRow(
            label = stringResource(R.string.multiple_of),
            number = uiState.gameConstraintScoreModulus,
            allowNegative = false,
            onValueChange = { newValue ->
                onEvent(
                    GameSetupUiEvent.SetConstraintScoreModulus(
                        newValue
                    )
                )
            },
            modifier = modifier
        )
    }
}

@Composable
private fun GameSectionCard(
    title: String = "",
    initialExpanded: Boolean = true,
    modifier: Modifier,
    content: @Composable () -> Unit
) {

    var expanded by remember { mutableStateOf(initialExpanded) }
    val rotationState by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "arrowRotation"
    )
    Card(
        modifier = modifier
            .padding(top = 10.dp)
            .animateContentSize()
    ) {
        if (title.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded } // Toggle expansion on click
                    .padding(all = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = title, style = Typography.titleSmall)
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand/Collapse Arrow",
                    modifier = Modifier.rotate(rotationState) // Rotate the arrow icon
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(expandFrom = Alignment.Top),
                exit = shrinkVertically(shrinkTowards = Alignment.Top)
            ) {
                Column {
                    content()
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                content()
            }
        }
    }
}

@Composable
private fun GameSectionRow(
    modifier: Modifier,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        verticalAlignment = verticalAlignment,
        horizontalArrangement = horizontalArrangement,
        modifier = modifier.padding(all = 5.dp)
    ) {
        content()
    }
}

@Composable
private fun ObjectiveCard(
    uiState: GameSetupUiState,
    onEvent: (GameSetupUiEvent) -> Unit,
    modifier: Modifier
) {
    GameSectionCard(
        title = stringResource(R.string.game_objective),
        modifier = modifier
    ) {
        ObjectiveTypeDropdown(
            value = uiState.gameObjectiveType,
            onObjectiveTypeChange = { type: Game.Objective.Type ->
                onEvent(
                    GameSetupUiEvent.SetObjectiveType(
                        type
                    )
                )
            },
            modifier = modifier
        )
        NullableIntOutlinedTextFieldRow(
            label = stringResource(R.string.goal),
            number = uiState.gameObjectiveGoal,
            onValueChange = { goal: Int? -> onEvent(GameSetupUiEvent.SetObjectiveGoal(goal)) },
            modifier = modifier
        )
        NullableIntOutlinedTextFieldRow(
            label = stringResource(R.string.rounds),
            number = uiState.gameObjectiveRounds,
            allowNegative = false,
            onValueChange = { rounds: Int? -> onEvent(GameSetupUiEvent.SetObjectiveRounds(rounds)) },
            modifier = modifier
        )
    }
}

@Composable
private fun RoundObjectiveCard(
    uiState: GameSetupUiState,
    onEvent: (GameSetupUiEvent) -> Unit,
    modifier: Modifier
) {
    GameSectionCard(
        title = stringResource(R.string.round_objective),
        initialExpanded = uiState.gameRoundObjectiveGoal != null,
        modifier = modifier
    ) {
        NullableIntOutlinedTextFieldRow(
            label = stringResource(R.string.goal),
            number = uiState.gameRoundObjectiveGoal,
            onValueChange = { value -> onEvent(GameSetupUiEvent.SetRoundObjectiveGoal(value)) },
            modifier = modifier
        )
        NullableStringOutlinedTextFieldRow(
            label = stringResource(R.string.display_value),
            value = uiState.gameRoundObjectiveDisplayValue,
            onValueChange = { value -> onEvent(GameSetupUiEvent.SetRoundObjectiveDisplayValue(value)) },
            modifier = modifier
        )
        ColorTypeDropdown(
            label = stringResource(R.string.display_color),
            value = uiState.gameRoundObjectiveDisplayColor,
            onChange = { color: Game.Colors.Color ->
                onEvent(
                    GameSetupUiEvent.SetRoundObjectiveDisplayColor(
                        color
                    )
                )
            },
            modifier = modifier
        )
    }
}

@Composable
private fun NullableStringOutlinedTextFieldRow(
    label: String,
    value: String?,
    onValueChange: (String?) -> Unit,
    modifier: Modifier
) {
    GameSectionRow(modifier = modifier) {
        NullableStringOutlinedTextField(
            label = label,
            value = value,
            onValueChange = onValueChange,
            modifier = modifier
        )
    }
}

@Composable
private fun NullableStringOutlinedTextField(
    label: String,
    value: String?,
    onValueChange: (String?) -> Unit,
    modifier: Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val hideKeyboard = { keyboardController?.hide() }

    OutlinedTextField(
        value = value ?: "",
        onValueChange = { newValue -> onValueChange(newValue.trimToNull()) },
        label = { Text(text = label) },
        singleLine = true,
        shape = shapes.small,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                hideKeyboard.invoke()
            }),
        modifier = modifier
    )
}

@Composable
private fun NullableIntOutlinedTextField(
    label: String,
    number: Int?,
    onValueChange: (Int?) -> Unit,
    allowNegative: Boolean = true,
    modifier: Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val hideKeyboard = { keyboardController?.hide() }

    var text by remember { mutableStateOf(number?.toString() ?: "") }
    LaunchedEffect(number) {
        if (text.toIntOrNull() != number) {
            text = number?.toString() ?: ""
        }
    }

    OutlinedTextField(
        value = text,
        onValueChange = { newValue ->
            val normalized = if (allowNegative) newValue.replace('.', '-') else newValue
            // Only update the state if the new value is a valid integer input without Int overflow
            if (normalized.isValidIntegerInput(allowNegative = allowNegative) &&
                (normalized.isEmpty() || normalized == "-" || normalized.toIntOrNull() != null)
            ) {
                text = normalized
                onValueChange(normalized.toIntOrNull())
            }
        },
        label = { Text(text = label) },
        singleLine = true,
        shape = shapes.small,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (allowNegative) KeyboardType.NumberSigned else KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                hideKeyboard.invoke()
            }),
        modifier = modifier
    )
}

@Composable
private fun NullableIntOutlinedTextFieldRow(
    label: String,
    number: Int?,
    onValueChange: (Int?) -> Unit,
    allowNegative: Boolean = true,
    modifier: Modifier
) {
    GameSectionRow(
        modifier = modifier
    )
    {
        NullableIntOutlinedTextField(
            label = label,
            number = number,
            onValueChange = onValueChange,
            allowNegative = allowNegative,
            modifier = modifier
        )
    }
}

@Composable
private fun SwitchWithLabel(
    label: String,
    initialState: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier
) {
    GameSectionRow(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        val (checkedState, setCheckedState) = remember { mutableStateOf(initialState) }

        Switch(
            checked = checkedState,
            onCheckedChange = { checked ->
                setCheckedState(checked)
                onCheckedChange(checked)
            }
        )
        Text(
            text = label,
            modifier = modifier
                .padding(start = 10.dp)
        )
    }
}

@Composable
private fun Game.Objective.Type.toDisplayName(): String {
    return when (this) {
        Game.Objective.Type.HIGH_SCORE -> stringResource(R.string.high_score)
        Game.Objective.Type.LOW_SCORE -> stringResource(R.string.low_score)
    }
}

@Composable
private fun Game.Colors.Color.toDisplayName(): String {
    return when (this) {
        Game.Colors.Color.DEFAULT -> stringResource(R.string.normal)
        Game.Colors.Color.RED -> stringResource(R.string.red)
        Game.Colors.Color.GREEN -> stringResource(R.string.green)
    }
}

@Composable
private fun ObjectiveTypeDropdown(
    value: Game.Objective.Type,
    onObjectiveTypeChange: (Game.Objective.Type) -> Unit,
    modifier: Modifier
) {
    GameSectionRow(
        modifier = modifier
    )
    {
        val options = Game.Objective.Type.entries.map { color ->
            val displayName = color.toDisplayName()
            Pair(color, displayName)
        }
        val selected = Pair(value, value.toDisplayName())

        GameDropdown(
            label = stringResource(R.string.type),
            selected = selected,
            options = options,
            onChange = onObjectiveTypeChange,
            modifier = modifier
        )
    }
}

@Composable
private fun ColorTypeDropdown(
    label: String,
    value: Game.Colors.Color,
    onChange: (Game.Colors.Color) -> Unit,
    modifier: Modifier
) {
    GameSectionRow(
        modifier = modifier
    )
    {
        val options = Game.Colors.Color.entries.map { color ->
            val displayName = color.toDisplayName()
            Pair(color, displayName)
        }
        val selected = Pair(value, value.toDisplayName())

        GameDropdown(
            label = label,
            selected = selected,
            options = options,
            onChange = onChange,
            modifier = modifier
        )
    }
}

@Composable
private fun <T> GameDropdown(
    label: String,
    selected: Pair<T, String>,
    options: List<Pair<T, String>>,
    onChange: (T) -> Unit,
    modifier: Modifier
) {
    GameSectionRow(
        modifier = modifier
    )
    {
        Dropdown(
            label = label,
            selected = selected,
            options = options,
            onChange = onChange,
            modifier = modifier
        )
    }
}

@Preview
@Composable
private fun GameSetupContentPreview() {
    GameSetupScreenContent(
        uiState = GameSetupUiState(
            gameName = "2500",
            gameObjectiveGoal = 2500,
            gameConstraintScoreModulus = 5,
            gameColorsNegativeScore = Game.Colors.Color.RED
        ),
        onEvent = { _ -> },
        modifier = Modifier
    )
}