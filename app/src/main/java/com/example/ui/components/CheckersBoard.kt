package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.BoardState
import com.example.domain.Move
import com.example.domain.Piece
import com.example.domain.PieceType
import com.example.domain.PlayerColor
import com.example.domain.RuleVariant
import com.example.domain.SquareCoord
import com.example.ui.theme.BoardDarkCedar
import com.example.ui.theme.BoardDarkWalnut
import com.example.ui.theme.BoardFrame
import com.example.ui.theme.BoardLightCedar
import com.example.ui.theme.BoardLightWalnut
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassLight
import com.example.ui.theme.CinnabarGlow
import com.example.ui.theme.HintHighlight
import com.example.ui.theme.PieceDarkBase
import com.example.ui.theme.PieceDarkEdge
import com.example.ui.theme.PieceDarkTop
import com.example.ui.theme.PieceLightBase
import com.example.ui.theme.PieceLightEdge
import com.example.ui.theme.PieceLightTop
import com.example.ui.theme.TrapAlert
import com.example.ui.theme.TrapSuccess
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class VariantBoardPalette(
    val frame: Color,
    val playableSquare: Color,
    val emptySquare: Color,
    val accent: Color,
    val labelTextArgb: Int
)

fun variantBoardPalette(@Suppress("UNUSED_PARAMETER") variant: RuleVariant): VariantBoardPalette =
    // Ethiopian Dama double-corner-on-the-left board layout:
    // playable squares are the warm light tan squares; non-playable squares are darker bronze.
    VariantBoardPalette(
        frame = Color(0xFF8C6736),
        playableSquare = Color(0xFFDCC193),
        emptySquare = Color(0xFF9F7A46),
        accent = Color(0xFFF0C973),
        labelTextArgb = android.graphics.Color.argb(185, 62, 39, 14)
    )

@Composable
fun CheckersBoard(
    state: BoardState,
    selectedSquare: Int?,
    legalMovesForSelected: List<Move>,
    mandatoryOriginSquares: Set<Int>,
    lastMove: Move?,
    hintMove: Move?,
    showSquareNumbers: Boolean,
    flipped: Boolean,
    onSquareTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    mistakeMove: Move? = null,
    bestMoveArrow: Move? = null
) {
    val palette = variantBoardPalette(state.variant)
    // Ethiopian Dama places the double corner on the LEFT side (horizontal mirror preserves all rules & PDN!)
    val mirrorHorizontal = state.variant == RuleVariant.ETHIOPIAN
    val density = LocalDensity.current
    val targetSquares = remember(legalMovesForSelected) {
        legalMovesForSelected.associateBy { it.to }
    }
    val labelPaint = remember(density, palette.labelTextArgb) {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = with(density) { 9.dp.toPx() }
            color = palette.labelTextArgb
            typeface = android.graphics.Typeface.create(
                android.graphics.Typeface.MONOSPACE,
                android.graphics.Typeface.BOLD
            )
        }
    }
    val rimPaint = remember(density) {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = with(density) { 9.dp.toPx() }
            color = android.graphics.Color.argb(215, 248, 236, 210)
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(
                android.graphics.Typeface.SANS_SERIF,
                android.graphics.Typeface.BOLD
            )
        }
    }

    val isEthiopian = state.variant == RuleVariant.ETHIOPIAN
    val outerPadding = if (isEthiopian && showSquareNumbers) 18.dp else 8.dp

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(16.dp, RoundedCornerShape(14.dp), clip = false)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.frame)
            .border(1.5.dp, BrassGold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
    ) {
        // Optional H..A / 1..8 rim coordinates for Ethiopian Dama matching the traditional board layout
        if (isEthiopian && showSquareNumbers) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val padPx = with(density) { outerPadding.toPx() }
                val boardSize = size.width - padPx * 2f
                val cell = boardSize / 8f
                val files = if (flipped) listOf("A", "B", "C", "D", "E", "F", "G", "H")
                else listOf("H", "G", "F", "E", "D", "C", "B", "A")
                val ranks = if (flipped) listOf("8", "7", "6", "5", "4", "3", "2", "1")
                else listOf("1", "2", "3", "4", "5", "6", "7", "8")

                for (i in 0..7) {
                    drawContext.canvas.nativeCanvas.drawText(
                        files[i],
                        padPx + (i + 0.5f) * cell,
                        size.height - padPx * 0.28f,
                        rimPaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        ranks[i],
                        padPx * 0.5f,
                        padPx + (i + 0.5f) * cell + with(density) { 3.dp.toPx() },
                        rimPaint
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
                .clip(RoundedCornerShape(6.dp))
                .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                .semantics {
                    contentDescription = "${state.variant.displayName} checkers board, ${state.turn.displayName} to move"
                }
                .pointerInput(interactive, flipped, mirrorHorizontal, onSquareTap) {
                    if (!interactive) return@pointerInput
                    detectTapGestures { offset ->
                        val cell = size.width / 8f
                        val visCol = (offset.x / cell).toInt().coerceIn(0, 7)
                        val visRow = (offset.y / cell).toInt().coerceIn(0, 7)
                        val row = if (flipped) 7 - visRow else visRow
                        val unflippedCol = if (flipped) 7 - visCol else visCol
                        val col = if (mirrorHorizontal) 7 - unflippedCol else unflippedCol
                        val coord = SquareCoord(row, col)
                        if (coord.isDark) {
                            onSquareTap(coord.toPdnNumber())
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cellSize = size.width / 8f

                // 1. Draw squares + subtle wood grain
                for (visRow in 0..7) {
                    for (visCol in 0..7) {
                        val row = if (flipped) 7 - visRow else visRow
                        val unflippedCol = if (flipped) 7 - visCol else visCol
                        val col = if (mirrorHorizontal) 7 - unflippedCol else unflippedCol
                        val isPlayable = (row + col) % 2 == 1
                        val topLeft = Offset(visCol * cellSize, visRow * cellSize)
                        val baseColor = if (isPlayable) palette.playableSquare else palette.emptySquare

                        drawRect(
                            color = baseColor,
                            topLeft = topLeft,
                            size = Size(cellSize + 0.5f, cellSize + 0.5f)
                        )

                        // Subtle horizontal wood grain streaks
                        val grainAlpha = if (isEthiopian) 0.045f else if (isPlayable) 0.08f else 0.055f
                        val grainColor = if (isPlayable && !isEthiopian) Color.Black else Color(0xFF7B5B33)
                        val seed = (row * 17 + col * 31) % 5
                        for (g in 0..2) {
                            val yOff = cellSize * (0.18f + g * 0.28f + seed * 0.015f)
                            drawLine(
                                color = grainColor.copy(alpha = grainAlpha),
                                start = Offset(topLeft.x, topLeft.y + yOff),
                                end = Offset(
                                    topLeft.x + cellSize,
                                    topLeft.y + yOff + (if (g % 2 == 0) 1.2f else -1.2f)
                                ),
                                strokeWidth = cellSize * 0.025f
                            )
                        }

                        if (!isPlayable) continue
                        val sq = SquareCoord(row, col).toPdnNumber()

                        // Last move highlight
                        if (lastMove != null && (sq == lastMove.from || sq == lastMove.to)) {
                            val isMistakeHighlight = mistakeMove != null && (sq == mistakeMove.from || sq == mistakeMove.to)
                            drawRect(
                                color = if (isMistakeHighlight) {
                                    CinnabarGlow.copy(alpha = if (sq == mistakeMove.to) 0.42f else 0.24f)
                                } else {
                                    BrassGold.copy(alpha = if (sq == lastMove.to) 0.34f else 0.20f)
                                },
                                topLeft = topLeft,
                                size = Size(cellSize, cellSize)
                            )
                        }

                        // Mistake ring emphasis
                        if (mistakeMove != null && sq == mistakeMove.to) {
                            drawRoundRect(
                                color = CinnabarGlow.copy(alpha = 0.95f),
                                topLeft = topLeft + Offset(2f, 2f),
                                size = Size(cellSize - 4f, cellSize - 4f),
                                cornerRadius = CornerRadius(4f, 4f),
                                style = Stroke(width = 3.5f)
                            )
                        }

                        // Selected square highlight
                        if (sq == selectedSquare) {
                            drawRect(
                                color = BrassLight.copy(alpha = 0.28f),
                                topLeft = topLeft,
                                size = Size(cellSize, cellSize)
                            )
                            drawRoundRect(
                                color = BrassLight.copy(alpha = 0.92f),
                                topLeft = topLeft + Offset(2f, 2f),
                                size = Size(cellSize - 4f, cellSize - 4f),
                                cornerRadius = CornerRadius(4f, 4f),
                                style = Stroke(width = 3f)
                            )
                        }

                        // Captured squares ring
                        if (lastMove != null && sq in lastMove.captures) {
                            drawCircle(
                                color = TrapAlert.copy(alpha = 0.42f),
                                radius = cellSize * 0.24f,
                                center = Offset(topLeft.x + cellSize / 2f, topLeft.y + cellSize / 2f),
                                style = Stroke(width = 2.8f)
                            )
                        }

                        // PDN square number label
                        if (showSquareNumbers) {
                            drawContext.canvas.nativeCanvas.drawText(
                                sq.toString(),
                                topLeft.x + cellSize * 0.08f,
                                topLeft.y + cellSize * 0.22f,
                                labelPaint
                            )
                        }
                    }
                }

                // 2. Legal move targets
                for ((toSq, move) in targetSquares) {
                    val center = squareCenter(toSq, cellSize, flipped, mirrorHorizontal)
                    if (move.isCapture) {
                        drawCircle(
                            color = if (isEthiopian) Color(0xFF9C2F23) else BrassLight.copy(alpha = 0.9f),
                            radius = cellSize * 0.36f,
                            center = center,
                            style = Stroke(width = cellSize * 0.075f)
                        )
                        drawCircle(
                            color = TrapAlert.copy(alpha = 0.28f),
                            radius = cellSize * 0.26f,
                            center = center
                        )
                    } else {
                        drawCircle(
                            color = if (isEthiopian) Color(0xFF4A3112).copy(alpha = 0.72f) else BrassLight.copy(alpha = 0.84f),
                            radius = cellSize * 0.145f,
                            center = center
                        )
                    }
                }

                // 3. Draw pieces (Ethiopian uses deep obsidian-ebony vs ivory discs matching the user's board!)
                for ((sq, piece) in state.pieces) {
                    val center = squareCenter(sq, cellSize, flipped, mirrorHorizontal)
                    val isSelected = sq == selectedSquare
                    val isMandatory = sq in mandatoryOriginSquares && selectedSquare == null
                    drawWoodenPiece(
                        center = center,
                        cellSize = cellSize,
                        piece = piece,
                        isSelected = isSelected,
                        isMandatory = isMandatory,
                        flyingKings = state.variant.flyingKings,
                        obsidianDark = isEthiopian
                    )
                }

                // 4. Draw mistake / hint / best-move arrows
                if (mistakeMove != null) {
                    drawArrowPath(mistakeMove, cellSize, flipped, mirrorHorizontal, CinnabarGlow.copy(alpha = 0.85f))
                }
                if (bestMoveArrow != null) {
                    drawArrowPath(bestMoveArrow, cellSize, flipped, mirrorHorizontal, TrapSuccess.copy(alpha = 0.92f))
                }
                if (hintMove != null) {
                    drawArrowPath(hintMove, cellSize, flipped, mirrorHorizontal, HintHighlight.copy(alpha = 0.9f))
                }
            }
        }
    }
}

private fun squareCenter(
    square: Int,
    cellSize: Float,
    flipped: Boolean,
    mirrorHorizontal: Boolean
): Offset {
    val coord = SquareCoord.fromPdnNumber(square)
    val unflippedCol = if (mirrorHorizontal) 7 - coord.col else coord.col
    val visRow = if (flipped) 7 - coord.row else coord.row
    val visCol = if (flipped) 7 - unflippedCol else unflippedCol
    return Offset(
        x = (visCol + 0.5f) * cellSize,
        y = (visRow + 0.5f) * cellSize
    )
}

private fun DrawScope.drawWoodenPiece(
    center: Offset,
    cellSize: Float,
    piece: Piece,
    isSelected: Boolean,
    isMandatory: Boolean,
    flyingKings: Boolean,
    obsidianDark: Boolean
) {
    val radius = cellSize * (if (isSelected) 0.405f else 0.375f)

    if (isMandatory) {
        drawCircle(
            color = TrapAlert.copy(alpha = 0.88f),
            radius = radius * 1.12f,
            center = center,
            style = Stroke(width = cellSize * 0.055f)
        )
    }

    drawCircle(
        color = Color.Black.copy(alpha = if (isSelected) 0.48f else 0.35f),
        radius = radius * 1.02f,
        center = center + Offset(cellSize * 0.02f, cellSize * (if (isSelected) 0.055f else 0.04f))
    )

    val edgeColor = when {
        piece.color == PlayerColor.DARK && obsidianDark -> Color(0xFF0E0E0E)
        piece.color == PlayerColor.DARK -> PieceDarkEdge
        else -> PieceLightEdge
    }
    val baseColor = when {
        piece.color == PlayerColor.DARK && obsidianDark -> Color(0xFF262626)
        piece.color == PlayerColor.DARK -> PieceDarkBase
        else -> PieceLightBase
    }
    val topColor = when {
        piece.color == PlayerColor.DARK && obsidianDark -> Color(0xFF474747)
        piece.color == PlayerColor.DARK -> PieceDarkTop
        else -> PieceLightTop
    }

    drawCircle(
        color = edgeColor,
        radius = radius,
        center = center + Offset(0f, cellSize * 0.026f)
    )

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(topColor, baseColor, edgeColor),
            center = center - Offset(radius * 0.28f, radius * 0.28f),
            radius = radius * 1.45f
        ),
        radius = radius,
        center = center
    )

    // Classic concentric turned wood rings (extra crisp on Ethiopian pieces matching reference image!)
    val grooveColor = when {
        piece.color == PlayerColor.DARK && obsidianDark -> Color(0xFF0A0A0A).copy(alpha = 0.72f)
        piece.color == PlayerColor.DARK -> Color(0xFF42110C).copy(alpha = 0.55f)
        else -> Color(0xFF8C7B63).copy(alpha = 0.55f)
    }
    val highlightRing = Color.White.copy(alpha = if (piece.color == PlayerColor.DARK) 0.16f else 0.48f)

    drawCircle(color = grooveColor, radius = radius * 0.78f, center = center, style = Stroke(width = cellSize * 0.036f))
    drawCircle(color = highlightRing, radius = radius * 0.68f, center = center, style = Stroke(width = cellSize * 0.022f))
    drawCircle(color = grooveColor, radius = radius * 0.49f, center = center, style = Stroke(width = cellSize * 0.032f))
    if (piece.type == PieceType.MAN) {
        drawCircle(color = highlightRing, radius = radius * 0.36f, center = center, style = Stroke(width = cellSize * 0.018f))
    }

    if (piece.type == PieceType.KING) {
        val crownColor = if (piece.color == PlayerColor.DARK) BrassLight else Color(0xFF9F6A1A)
        val crownOutline = if (piece.color == PlayerColor.DARK) Color(0xFF23180A) else Color(0xFF4A310B)
        if (flyingKings) {
            drawCircle(
                color = crownColor.copy(alpha = 0.32f),
                radius = radius * 0.66f,
                center = center,
                style = Stroke(width = cellSize * 0.04f)
            )
        }
        val r = radius * 0.46f
        val crownPath = Path().apply {
            moveTo(center.x - r * 0.85f, center.y + r * 0.55f)
            lineTo(center.x - r * 0.95f, center.y - r * 0.35f)
            lineTo(center.x - r * 0.38f, center.y + r * 0.08f)
            lineTo(center.x, center.y - r * 0.68f)
            lineTo(center.x + r * 0.38f, center.y + r * 0.08f)
            lineTo(center.x + r * 0.95f, center.y - r * 0.35f)
            lineTo(center.x + r * 0.85f, center.y + r * 0.55f)
            close()
        }
        drawPath(crownPath, color = crownColor)
        drawPath(crownPath, color = crownOutline, style = Stroke(width = cellSize * 0.028f))
    }
}

private fun DrawScope.drawArrowPath(
    move: Move,
    cellSize: Float,
    flipped: Boolean,
    mirrorHorizontal: Boolean,
    color: Color
) {
    val points = move.path.map { squareCenter(it, cellSize, flipped, mirrorHorizontal) }
    if (points.size < 2) return
    val strokeW = cellSize * 0.105f

    for (i in 0 until points.lastIndex) {
        drawLine(
            color = color,
            start = points[i],
            end = points[i + 1],
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }

    val tail = points[points.lastIndex - 1]
    val tip = points.last()
    val angle = atan2((tip.y - tail.y).toDouble(), (tip.x - tail.x).toDouble())
    val headLen = cellSize * 0.27f
    val spread = PI / 6.0
    val left = Offset(
        tip.x - (headLen * cos(angle - spread)).toFloat(),
        tip.y - (headLen * sin(angle - spread)).toFloat()
    )
    val right = Offset(
        tip.x - (headLen * cos(angle + spread)).toFloat(),
        tip.y - (headLen * sin(angle + spread)).toFloat()
    )
    val arrow = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(left.x, left.y)
        lineTo(right.x, right.y)
        close()
    }
    drawPath(arrow, color = color)
}

@Composable
fun PieceChipDot(
    color: PlayerColor,
    size: Dp = 18.dp,
    variant: RuleVariant = RuleVariant.ETHIOPIAN,
    modifier: Modifier = Modifier
) {
    val isObsidian = color == PlayerColor.DARK && variant == RuleVariant.ETHIOPIAN
    val fill = when {
        isObsidian -> Color(0xFF333333)
        color == PlayerColor.DARK -> PieceDarkTop
        else -> PieceLightTop
    }
    val borderColor = when {
        isObsidian -> Color(0xFF0A0A0A)
        color == PlayerColor.DARK -> PieceDarkEdge
        else -> PieceLightEdge
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(fill)
            .border(1.5.dp, borderColor, CircleShape)
    )
}
