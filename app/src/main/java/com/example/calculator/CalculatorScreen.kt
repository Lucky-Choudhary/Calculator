package com.example.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.ui.theme.Black200
import com.example.calculator.ui.theme.Black500
import com.example.calculator.ui.theme.ButtonDark
import com.example.calculator.ui.theme.Cyan
import com.example.calculator.ui.theme.Red
import com.example.calculator.ui.theme.TextPrimary
import com.example.calculator.ui.theme.TextSecondary

private val calculatorButtons = listOf(
    CalculatorButton("AC", CalculatorButtonType.Reset, action = CalculatorAction.Clear),
    CalculatorButton("±", CalculatorButtonType.Reset, action = CalculatorAction.ToggleSign),
    CalculatorButton("%", CalculatorButtonType.Reset, action = CalculatorAction.Percent),
    CalculatorButton("÷", CalculatorButtonType.Action, action = CalculatorAction.Operator("÷")),

    CalculatorButton("7", CalculatorButtonType.Normal, action = CalculatorAction.Digit("7")),
    CalculatorButton("8", CalculatorButtonType.Normal, action = CalculatorAction.Digit("8")),
    CalculatorButton("9", CalculatorButtonType.Normal, action = CalculatorAction.Digit("9")),
    CalculatorButton("×", CalculatorButtonType.Action, action = CalculatorAction.Operator("×")),

    CalculatorButton("4", CalculatorButtonType.Normal, action = CalculatorAction.Digit("4")),
    CalculatorButton("5", CalculatorButtonType.Normal, action = CalculatorAction.Digit("5")),
    CalculatorButton("6", CalculatorButtonType.Normal, action = CalculatorAction.Digit("6")),
    CalculatorButton("-", CalculatorButtonType.Action, action = CalculatorAction.Operator("-")),

    CalculatorButton("1", CalculatorButtonType.Normal, action = CalculatorAction.Digit("1")),
    CalculatorButton("2", CalculatorButtonType.Normal, action = CalculatorAction.Digit("2")),
    CalculatorButton("3", CalculatorButtonType.Normal, action = CalculatorAction.Digit("3")),
    CalculatorButton("+", CalculatorButtonType.Action, action = CalculatorAction.Operator("+")),

    CalculatorButton(
        type = CalculatorButtonType.Normal,
        icon = Icons.Outlined.Backspace,
        action = CalculatorAction.Backspace,
    ),
    CalculatorButton("0", CalculatorButtonType.Normal, action = CalculatorAction.Digit("0")),
    CalculatorButton(".", CalculatorButtonType.Normal, action = CalculatorAction.Decimal),
    CalculatorButton("=", CalculatorButtonType.Equals, action = CalculatorAction.Equals),
)

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    val engine = remember { CalculatorEngine() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Black200),
    ) {
        CalculatorDisplay(
            expression = engine.expression,
            display = engine.display,
            isError = engine.hasError,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Black500)
                .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 32.dp),
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(4.dp),
            ) {
                items(calculatorButtons) { button ->
                    CalculatorKey(
                        button = button,
                        onClick = { engine.onAction(button.action) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorDisplay(
    expression: String,
    display: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End,
    ) {
        if (expression.isNotEmpty()) {
            Text(
                text = expression,
                color = TextSecondary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Text(
            text = display,
            color = if (isError) Red else TextPrimary,
            fontSize = if (display.length > 9) 48.sp else 64.sp,
            fontWeight = FontWeight.Light,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun CalculatorKey(
    button: CalculatorButton,
    onClick: () -> Unit,
) {
    val backgroundColor = when (button.type) {
        CalculatorButtonType.Normal -> ButtonDark
        CalculatorButtonType.Action -> Cyan.copy(alpha = 0.18f)
        CalculatorButtonType.Reset -> Red.copy(alpha = 0.22f)
        CalculatorButtonType.Equals -> Cyan
    }

    val contentColor = when (button.type) {
        CalculatorButtonType.Normal -> TextPrimary
        CalculatorButtonType.Action -> Cyan
        CalculatorButtonType.Reset -> Red
        CalculatorButtonType.Equals -> Black200
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (button.icon != null) {
            Icon(
                imageVector = button.icon,
                contentDescription = button.text ?: "Backspace",
                tint = contentColor,
            )
        } else {
            Text(
                text = button.text.orEmpty(),
                color = contentColor,
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
