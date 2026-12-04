package com.example.doodleapplication

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.util.fastForEach
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DrawingCanvas(
    paths: List<PathData>,
    currentPath: PathData?,
    onAction: (DrawingAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clipToBounds()
            .background(Color.White)
            .pointerInput(true) {
                detectDragGestures(
                    onDragStart = {
                        onAction(DrawingAction.OnNewPathStart)
                    },
                    onDrag = { change, _ ->
                        onAction(DrawingAction.OnDraw(change.position))
                    },
                    onDragEnd = {
                        onAction(DrawingAction.OnPathEnd)
                    },
                    onDragCancel = {
                        onAction(DrawingAction.OnPathEnd)
                    },
                )
            }
    ) {
        paths.fastForEach { pathData ->
            drawPath(
                path = pathData.path,
                color = pathData.color,
                thickness = pathData.thickness,
                opacity = pathData.opacity
            )
        }
        currentPath?.let {
            drawPath(
                path = it.path,
                color = it.color,
                thickness = it.thickness,
                opacity = it.opacity
            )
        }
    }
}


@Composable
fun SizeSlider(
    modifier: Modifier = Modifier,
    onAction: (DrawingAction) -> Unit
) {
    var sizeSliderPosition by remember { mutableFloatStateOf(10f) }
    var opacitySliderPosition by remember { mutableFloatStateOf(1f) }
    Column(
        modifier = Modifier
            .wrapContentHeight(align = Alignment.CenterVertically)
    ) {
        Row {
            Column( modifier = Modifier
                .width(80.dp)
                .padding(10.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "Size",
                    modifier = Modifier
                        .height(20.dp)
                        .wrapContentHeight(align = Alignment.CenterVertically, unbounded = true),
                    fontSize = 15.sp)

                Text(
                    text = "${sizeSliderPosition}pt",
                    modifier = Modifier
                        .height(20.dp)
                        .wrapContentHeight(align = Alignment.CenterVertically, unbounded = true),
                    fontSize = 15.sp
                )
            }

            Slider(
                value = sizeSliderPosition,
                onValueChange = { sizeSliderPosition = it.roundToInt().toFloat()},
                valueRange = 1f..200f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.secondary,
                    activeTrackColor = MaterialTheme.colorScheme.secondary,
                    inactiveTrackColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier
                    .padding(10.dp)
                    .width(250.dp),
                onValueChangeFinished = {
                    onAction(DrawingAction.OnSizeChange(sizeSliderPosition))
                }
            )

        }

        Row {
            Column( modifier = Modifier
                .width(80.dp)
                .padding(10.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Opacity",
                    modifier = Modifier
                        .height(20.dp)
                        .wrapContentHeight(align = Alignment.CenterVertically, unbounded = true),
                    fontSize = 15.sp)

                Text(
                    text = "${(opacitySliderPosition * 100).toInt()}%",
                    modifier = Modifier
                        .height(20.dp)
                        .wrapContentHeight(align = Alignment.CenterVertically, unbounded = true),
                    fontSize = 15.sp
                )
            }

            Slider(
                value = opacitySliderPosition,
                onValueChange = { opacitySliderPosition = (((it * 100).roundToInt()).toFloat()/100)},
                valueRange = 0.05f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.secondary,
                    activeTrackColor = MaterialTheme.colorScheme.secondary,
                    inactiveTrackColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier
                    .padding(10.dp)
                    .width(250.dp),
                onValueChangeFinished = {
                    onAction(DrawingAction.OnOpacityChange(opacitySliderPosition))
                }
            )
        }
    }

}

private fun DrawScope.drawPath(
    path: List<Offset>,
    color: Color,
    thickness: Float,
    opacity: Float
) {
    val smoothedPath = Path().apply {
        if(path.isNotEmpty()) {
            moveTo(path.first().x, path.first().y)

            val smoothness = 5
            for (i in 1..path.lastIndex) {
                val from = path[i - 1]
                val to = path [i]
                val dx = abs(from.x - to.x)
                val dy = abs(from.y - to.y)
                if (dx >= smoothness || dy >= smoothness) {
                    quadraticTo(
                        x1 = (from.x + to.x) / 2,
                        y1 =  (from.y + to.y) / 2,
                        x2 = to.x,
                        y2 = to.y
                    )
                }
            }
        }
    }

    drawPath(
        path = smoothedPath,
        color = color,
        style = Stroke(
            width = thickness,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
        alpha = opacity
    )
}