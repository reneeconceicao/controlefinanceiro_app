package com.firebaseapp.controlefinanceiro.charts.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.firebaseapp.controlefinanceiro.charts.components.drawGrid
import com.firebaseapp.controlefinanceiro.charts.data.DataPoint
import com.firebaseapp.controlefinanceiro.charts.data.DataSeries
import com.firebaseapp.controlefinanceiro.charts.style.ChartStyle
import com.firebaseapp.controlefinanceiro.defaults.paddingDefault
import com.firebaseapp.controlefinanceiro.defaults.paddingSmall
import com.firebaseapp.controlefinanceiro.helpers.CurrencyHelper
import kotlin.math.roundToInt

/**
 * Composable pour afficher un graphique en courbe
 *
 * @param dataSeries Liste des séries de données à afficher
 * @param modifier Modifier pour personnaliser l'apparence
 * @param style Style du graphique
 * @param title Titre du graphique (optionnel)
 * @param xAxisTitle Titre de l'axe X (optionnel)
 * @param yAxisTitle Titre de l'axe Y (optionnel)
 * @param smoothCurve Si true, lisse les courbes
 * @param showPoints Si true, affiche les points de données
 * @param fillArea Si true, remplit la zone sous la courbe
 * @param showLegend Si true, affiche la légende
 * @param showGrid Si true, affiche la grille de fond
 * @param showTooltip Si true, affiche des tooltips au survol/tap
 * @param yAxisRange Plage de l'axe Y (min, max) si null, calculé automatiquement
 * @param pointRadius Rayon des points sur le graphique
 * @param lineWidth Épaisseur des lignes du graphique
 */
@Composable
fun LineChart(
    dataSeries: List<DataSeries>,
    modifier: Modifier = Modifier,
    style: ChartStyle = ChartStyle(
        backgroundColor = MaterialTheme.colorScheme.background,
        gridColor = Color.LightGray.copy(alpha = 0.5f),
        axisColor = Color.DarkGray,
        legendTextStyle = TextStyle(
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 14.sp,

        ),
        axisLabelStyle = TextStyle(
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        ),
    ),
    title: String? = null,
    xAxisTitle: String? = null,
    yAxisTitle: String? = null,
    smoothCurve: Boolean = true,
    showPoints: Boolean = true,
    fillArea: Boolean = false,
    showLegend: Boolean = true,
    showGrid: Boolean = true,
    showTooltip: Boolean = true,
    yAxisRange: Pair<Float, Float>? = null,
    pointRadius: Float = 4f,
    lineWidth: Float = 2f
) {
    require(dataSeries.isNotEmpty()) { "Data series list cannot be empty" }

    // Animation du graphique
    val animatedProgress = remember { Animatable(0f) }

    // État pour le point survolé/sélectionné
    var selectedPoint by remember { mutableStateOf<Pair<DataPoint, DataSeries>?>(null) }
    var tooltipPosition by remember { mutableStateOf<Offset?>(null) }

    // Lancer l'animation au chargement
    LaunchedEffect(dataSeries) {
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = style.animationDuration,
                easing = style.animationEasing
            )
        )
    }

    // Calculer les plages d'axes
    val allPoints = dataSeries.flatMap { it.points }
    val xMin = allPoints.minOfOrNull { it.x } ?: 0f
    val xMax = allPoints.maxOfOrNull { it.x } ?: 0f
    val yMin = yAxisRange?.first ?: (if (fillArea) 0f else (allPoints.minOfOrNull { it.y } ?: 0f))
    val yMax = yAxisRange?.second ?: (allPoints.maxOfOrNull { it.y } ?: 0f).let {
        // Ajouter un peu d'espace au-dessus
        it + (it - yMin) * 0.1f
    }

    val chartPadding = 36.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(16.dp)
            .padding(start = paddingDefault())
            .padding(top = paddingDefault()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Titre du graphique
        if (title != null) {
            Text(
                text = title,
                style = style.titleStyle,
                modifier = Modifier.padding(bottom = style.titlePadding)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(start = chartPadding, end = chartPadding, bottom = chartPadding)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(dataSeries) {
                        detectTapGestures { offset ->
                            if (!showTooltip) return@detectTapGestures

                            // Convertir l'offset en coordonnées de graphique
                            val chartWidth = size.width
                            val chartHeight = size.height

                            val x = xMin + (offset.x / chartWidth) * (xMax - xMin)
                            val y = yMax - (offset.y / chartHeight) * (yMax - yMin)

                            // Trouver le point le plus proche
                            var closestPoint: DataPoint? = null
                            var closestSeries: DataSeries? = null
                            var minDistance = Float.MAX_VALUE

                            for (series in dataSeries) {
                                for (point in series.points) {
                                    val pointX = ((point.x - xMin) / (xMax - xMin)) * chartWidth
                                    val pointY = chartHeight - ((point.y - yMin) / (yMax - yMin)) * chartHeight

                                    val distance = kotlin.math.sqrt(
                                        (offset.x - pointX).pow(2) + (offset.y - pointY).pow(2)
                                    )

                                    if (distance < minDistance && distance < 30f) {
                                        minDistance = distance
                                        closestPoint = point
                                        closestSeries = series
                                    }
                                }
                            }

                            if (closestPoint != null && closestSeries != null) {
                                selectedPoint = closestPoint to closestSeries
                                tooltipPosition = offset
                            } else {
                                selectedPoint = null
                                tooltipPosition = null
                            }
                        }
                    }
            ) {
                val chartWidth = size.width
                val chartHeight = size.height

                // Dessiner la grille et les axes
                if (showGrid) {
                    drawGrid(chartWidth, chartHeight, yMin, yMax, style)
                }

                // Dessiner les courbes
                for (series in dataSeries) {
                    val points = series.points
                    if (points.size < 2) continue

                    // Créer le chemin pour la ligne
                    val path = Path()
                    val fillPath = Path()

                    // Premier point
                    val firstX = ((points[0].x - xMin) / (xMax - xMin)) * chartWidth
                    val firstY = chartHeight - ((points[0].y - yMin) / (yMax - yMin)) * chartHeight * animatedProgress.value

                    path.moveTo(firstX, firstY)
                    fillPath.moveTo(firstX, chartHeight)
                    fillPath.lineTo(firstX, firstY)

                    if (smoothCurve) {
                        // Courbe lissée avec Bézier
                        for (i in 1 until points.size) {
                            val prevX = ((points[i-1].x - xMin) / (xMax - xMin)) * chartWidth
                            val prevY = chartHeight - ((points[i-1].y - yMin) / (yMax - yMin)) * chartHeight * animatedProgress.value

                            val currX = ((points[i].x - xMin) / (xMax - xMin)) * chartWidth
                            val currY = chartHeight - ((points[i].y - yMin) / (yMax - yMin)) * chartHeight * animatedProgress.value

                            // Points de contrôle pour la courbe de Bézier
                            val ctrl1X = prevX + (currX - prevX) / 3
                            val ctrl1Y = prevY
                            val ctrl2X = prevX + 2 * (currX - prevX) / 3
                            val ctrl2Y = currY

                            path.cubicTo(ctrl1X, ctrl1Y, ctrl2X, ctrl2Y, currX, currY)
                            fillPath.cubicTo(ctrl1X, ctrl1Y, ctrl2X, ctrl2Y, currX, currY)
                        }
                    } else {
                        // Ligne brisée (segments droits)
                        for (i in 1 until points.size) {
                            val x = ((points[i].x - xMin) / (xMax - xMin)) * chartWidth
                            val y = chartHeight - ((points[i].y - yMin) / (yMax - yMin)) * chartHeight * animatedProgress.value

                            path.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                    }

                    // Compléter le chemin de remplissage
                    if (fillArea) {
                        fillPath.lineTo(
                            ((points.last().x - xMin) / (xMax - xMin)) * chartWidth,
                            chartHeight
                        )
                        fillPath.close()

                        // Dessiner le remplissage
                        drawPath(
                            path = fillPath,
                            color = series.color.copy(alpha = 0.2f)
                        )
                    }

                    // Dessiner la ligne
                    drawPath(
                        path = path,
                        color = series.color,
                        style = Stroke(width = lineWidth.dp.toPx())
                    )

                    // Dessiner les points
                    if (showPoints) {
                        for (point in points) {
                            if (point.y <= 0) {
                                continue
                            }
                            val x = ((point.x - xMin) / (xMax - xMin)) * chartWidth
                            val y = chartHeight - ((point.y - yMin) / (yMax - yMin)) * chartHeight * animatedProgress.value

                            // Point extérieur
                            drawCircle(
                                color = series.color,
                                radius = pointRadius.dp.toPx(),
                                center = Offset(x, y)
                            )

                            // Point intérieur (blanc)
                            drawCircle(
                                color = Color.White,
                                radius = (pointRadius / 2).dp.toPx(),
                                center = Offset(x, y)
                            )

                            // Surbrillance pour le point sélectionné
                            if (selectedPoint?.first == point && selectedPoint?.second == series) {
                                drawCircle(
                                    color = series.color.copy(alpha = 0.3f),
                                    radius = (pointRadius * 2).dp.toPx(),
                                    center = Offset(x, y)
                                )
                            }
                        }
                    }
                }

                // Dessiner les étiquettes d'axe X
                val xAxisSteps = 4
                for (i in 0..xAxisSteps) {
                    val xValue = xMin + (xMax - xMin) * i / xAxisSteps
                    val xPos = chartWidth * i / xAxisSteps

                    // Ligne verticale
                    if (showGrid && i > 0 && i < xAxisSteps) {
                        drawLine(
                            color = style.gridColor,
                            start = Offset(xPos, 0f),
                            end = Offset(xPos, chartHeight),
                            strokeWidth = style.gridLineWidth.toPx()
                        )
                    }

                    // Étiquette
                    drawContext.canvas.nativeCanvas.drawText(
                        xValue.toInt().toString(),
                        xPos,
                        chartHeight + 40,
                        android.graphics.Paint().apply {
                            color = style.legendTextStyle.color.toArgb()
                            textAlign = android.graphics.Paint.Align.CENTER
                            textSize = style.axisLabelStyle.fontSize.toPx()
                        }
                    )
                }

                // Dessiner les étiquettes d'axe Y
                val yAxisSteps = 5
                for (i in 0..yAxisSteps) {
                    val yValue = yMin + (yMax - yMin) * i / yAxisSteps
                    val yPos = chartHeight - chartHeight * i / yAxisSteps

                    // Ligne horizontale
                    if (showGrid && i > 0 && i < yAxisSteps) {
                        drawLine(
                            color = style.gridColor,
                            start = Offset(0f, yPos),
                            end = Offset(chartWidth, yPos),
                            strokeWidth = style.gridLineWidth.toPx()
                        )
                    }

                    // Étiquette
                    val formattedValue = if (yValue.toInt().toFloat() == yValue) {
                        yValue.toInt().toString()
                    } else {
                        "%.1f".format(yValue)
                    }

                    drawContext.canvas.nativeCanvas.drawText(
                        formattedValue,
                        -10f,
                        yPos + 5f,
                        android.graphics.Paint().apply {
                            color = style.legendTextStyle.color.toArgb()
                            textAlign = android.graphics.Paint.Align.RIGHT
                            textSize = style.axisLabelStyle.fontSize.toPx()
                        }
                    )
                }

                // Dessiner les axes principaux
                drawLine(
                    color = style.axisColor,
                    start = Offset(0f, chartHeight),
                    end = Offset(chartWidth, chartHeight),
                    strokeWidth = style.axisLineWidth.toPx()
                )

                drawLine(
                    color = style.axisColor,
                    start = Offset(0f, 0f),
                    end = Offset(0f, chartHeight),
                    strokeWidth = style.axisLineWidth.toPx()
                )
            }



            // Afficher le titre de l'axe Y
            if (yAxisTitle != null) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(end = 16.dp)
                        .align(Alignment.CenterStart)
                ) {
                    Text(
                        text = yAxisTitle,
                        style = style.axisLabelStyle,
                        modifier = Modifier
                            .rotate(-90f)
                            .align(Alignment.Center)
                    )
                }
            }

            // Afficher le titre de l'axe X
            if (xAxisTitle != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    Text(
                        text = xAxisTitle,
                        style = style.axisLabelStyle,
                        modifier = Modifier.align(Alignment.Center).padding(bottom = paddingDefault())
                    )
                }
            }

            // Tooltip
            if (showTooltip && selectedPoint != null && tooltipPosition != null) {

                val density = LocalDensity.current

                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val tooltipWidth = 150.dp
                    val tooltipHeight = 90.dp

                    val tooltipWidthPx = with(density) { tooltipWidth.toPx() }
                    val tooltipHeightPx = with(density) { tooltipHeight.toPx() }

                    val maxX = constraints.maxWidth.toFloat()
                    val maxY = constraints.maxHeight.toFloat()

                    val x = (tooltipPosition!!.x - tooltipWidthPx / 2)
                        .coerceIn(0f, (maxX - tooltipWidthPx).coerceAtLeast(0f))

                    // Prioriza mostrar acima do ponto.
                    // Se não houver espaço, mostra abaixo.
                    val y = if (tooltipPosition!!.y >= tooltipHeightPx + 12.dp.value * density.density) {
                        tooltipPosition!!.y - tooltipHeightPx - with(density) { 12.dp.toPx() }
                    } else {
                        tooltipPosition!!.y + with(density) { 12.dp.toPx() }
                    }.coerceIn(0f, (maxY - tooltipHeightPx).coerceAtLeast(0f))

                    Surface(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x.roundToInt(),
                                    y.roundToInt()
                                )
                            }
                            .width(tooltipWidth),
                        color = style.tooltipBackgroundColor,
                        shadowElevation = style.tooltipShadowElevation,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(
                            style.tooltipCornerRadius
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(style.tooltipPadding),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = selectedPoint!!.second.name,
                                style = style.tooltipTextStyle.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "${selectedPoint!!.first.x.toInt()} - ${
                                    CurrencyHelper.currencyFormat(
                                        selectedPoint!!.first.y.toString()
                                    )
                                }",
                                style = style.tooltipTextStyle
                            )
                        }
                    }
                }
            }
        }

        // Légende
        if (showLegend && dataSeries.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                dataSeries.forEach { series ->
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(paddingDefault())
                                .background(series.color, shape = RectangleShape)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = series.name,
                            style = style.legendTextStyle
                        )
                    }
                    Spacer(Modifier.width(paddingSmall()))
                }
            }
        }
    }
}

// Extension pour l'élévation au carré
private fun Float.pow(n: Int): Float {
    var result = 1f
    repeat(n) { result *= this }
    return result
}