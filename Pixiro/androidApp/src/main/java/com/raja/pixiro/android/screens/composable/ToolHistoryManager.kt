package com.raja.pixiro.android.screens.composable

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel

class ToolHistoryManager {
    private val undoStack = mutableListOf<Bitmap>()
    private val redoStack = mutableListOf<Bitmap>()
    fun push(bitmap: Bitmap) {
        undoStack.add(bitmap.copy(Bitmap.Config.ARGB_8888, true))
        redoStack.clear()
    }

    fun undo(): Bitmap? {
        if (undoStack.size <= 1) return null
        val current = undoStack.removeAt(undoStack.lastIndex)
        redoStack.add(current)
        return undoStack.last().copy(Bitmap.Config.ARGB_8888, true)
    }

    fun redo(): Bitmap? {
        if (redoStack.isEmpty()) return null
        val bitmap = redoStack.removeAt(redoStack.lastIndex)
        undoStack.add(bitmap)
        return bitmap.copy(Bitmap.Config.ARGB_8888, true)
    }

    fun reset() {
        undoStack.clear()
        redoStack.clear()
    }

    fun hasUndo() = undoStack.size > 1
    fun hasRedo() = redoStack.isNotEmpty()
}
