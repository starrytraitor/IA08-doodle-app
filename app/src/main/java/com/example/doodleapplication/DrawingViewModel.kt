package com.example.doodleapplication;

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel;
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// state to represent the current canvas and tools selected
data class DrawingState (
    val selectedColor: Color = Color.Black,
    val currentPath: PathData? = null,
    val paths: List<PathData> = emptyList(),
    val selectedThickness: Float = 10f
    // val currentTool: Tool
    // val currentBrushSize: number??
    // erasing will go through the paths list, and then removes the offsets from each PathData.path
)

val allColors = listOf(
    Color.Black,
    Color.Red,
    Color.Yellow,
    Color.Green,
    Color.Blue,
    Color.Magenta,
    Color.Transparent
)

data class PathData (
    val id: String,
    val color: Color,
    val path: List<Offset>,
    val thickness: Float
)

// actions that the user can take in the app
sealed interface DrawingAction {
    data object OnNewPathStart: DrawingAction
    data class OnDraw(val offset: Offset): DrawingAction
    data object OnPathEnd: DrawingAction
    data class OnSelectColor(val color: Color): DrawingAction
    data object OnClearCanvasClick: DrawingAction
    data class OnSliderChange(val size: Float): DrawingAction
    // data objects for clicking erase, redo and undo
}


class DrawingViewModel: ViewModel() {
    private val _state = MutableStateFlow(DrawingState())
    val state = _state.asStateFlow()

    fun onAction(action: DrawingAction) {
        when(action) {
            DrawingAction.OnNewPathStart -> onNewPathStart()
            is DrawingAction.OnDraw -> onDraw(action.offset)
            DrawingAction.OnPathEnd -> onPathEnd()
            is DrawingAction.OnSelectColor -> onSelectColor(action.color)
            DrawingAction.OnClearCanvasClick -> onClearCanvasClick()
            is DrawingAction.OnSliderChange -> onSliderChange(action.size)
        }
    }

    private fun onNewPathStart() {
        _state.update { it.copy(
            currentPath = PathData(
                id = System.currentTimeMillis().toString(),
                color = it.selectedColor,
                path = emptyList(),
                thickness = it.selectedThickness
            )
        )}
    }

    private fun onDraw(offset: Offset) {
        val currentPathData = state.value.currentPath ?: return
        _state.update { it.copy(
            currentPath = currentPathData.copy(
                path = currentPathData.path + offset
            )
        ) }
    }

    private fun onPathEnd() {
        val currentPathData = state.value.currentPath ?: return
        _state.update { it.copy(
            currentPath = null,
            paths = it.paths + currentPathData
        ) }
    }

    private fun onSelectColor(color: Color) {
        _state.update { it.copy(
            selectedColor = color
        ) }
    }

    private fun onClearCanvasClick() {
        _state.update { it.copy(
            currentPath = null,
            paths = emptyList()
        )}
    }

    private fun onSliderChange(size: Float) {
        _state.update { it.copy(
            selectedThickness = size
        ) }
    }
}
