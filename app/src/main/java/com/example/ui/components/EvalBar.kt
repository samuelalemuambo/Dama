package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.GameAnalyzer
import com.example.ui.theme.BrassGold
import com.example.ui.theme.WalnutBorder
import kotlin.math.abs
import kotlin.math.tanh

private val EvalBlackFill = Color(0xFF1D1A17)
private val EvalWhiteFill = Color(0xFFF1EAE0)
private val EvalWhiteLabelOnBlack = Color(0xFFF5EFE3)
private val EvalBlackLabelOnWhite = Color(0xFF1D1A17)

/**
 * Vertical chess-style evaluation bar for Ethiopian Dama.
 *
 * @param evalDark Evaluation score from Black (DARK) perspective (positive = Black ahead, negative = White ahead).
 * @param flipped Matches the board orientation. When false, Black is at the top and White is at the bottom.
 */
@Composable
fun EvalBar(
    evalDark: Int,
    flipped: Boolean,
    modifier: Modifier = Modifier
) {
    // Convert raw score to Black's visual fraction [0.05..0.95] using a smooth sigmoid curve
    val targetBlackFraction = (0.5f + 0.45f * tanh(evalDark / 420.0).toFloat()).coerceIn(0.05f, 0.95f)
    val blackFraction by animateFloatAsState(
        targetValue = targetBlackFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
        label = "eval_bar_black_fraction"
    )
    val whiteFraction = 1f - blackFraction

    val isBlackAhead = evalDark >= 0
    val scoreText = if (abs(evalDark) >= 850) {
        if (evalDark > 0) "B+" else "W+"
    } else {
        GameAnalyzer.formatSignedEval(evalDark)
    }

    val topFraction = if (flipped) whiteFraction else blackFraction
    val bottomFraction = 1f - topFraction
    val topColor = if (flipped) EvalWhiteFill else EvalBlackFill
    val bottomColor = if (flipped) EvalBlackFill else EvalWhiteFill

    val topLabelColor = if (flipped) EvalBlackLabelOnWhite else EvalWhiteLabelOnBlack
    val bottomLabelColor = if (flipped) EvalWhiteLabelOnBlack else EvalBlackLabelOnWhite

    val labelOnTop = if (flipped) !isBlackAhead else isBlackAhead

    Box(
        modifier = modifier
            .width(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, WalnutBorder, RoundedCornerShape(8.dp))
            .testTag("eval_bar")
    ) {
        Column(modifier = Modifier.fillMaxHeight().fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .weight(topFraction.coerceAtLeast(0.01f))
                    .fillMaxWidth()
                    .background(topColor),
                contentAlignment = Alignment.TopCenter
            ) {
                if (labelOnTop) {
                    Text(
                        text = scoreText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 10.sp
                        ),
                        color = topLabelColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(top = 5.dp, start = 1.dp, end = 1.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(bottomFraction.coerceAtLeast(0.01f))
                    .fillMaxWidth()
                    .background(bottomColor),
                contentAlignment = Alignment.BottomCenter
            ) {
                if (!labelOnTop) {
                    Text(
                        text = scoreText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 10.sp
                        ),
                        color = bottomLabelColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(bottom = 5.dp, start = 1.dp, end = 1.dp)
                    )
                }
            }
        }
        // Subtle 0.0 midpoint marker line
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(1.5.dp)
                .background(BrassGold.copy(alpha = 0.65f))
        )
    }
}
