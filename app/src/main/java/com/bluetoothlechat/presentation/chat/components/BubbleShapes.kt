package com.bluetoothle.presentation.chat.components

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.Shape

fun bubbleShapeMe(): Shape = GenericShape { size, _ ->
    val tail = 12f
    moveTo(0f, 0f)
    lineTo(size.width - tail, 0f)
    quadraticBezierTo(size.width, size.height / 2, size.width - tail, size.height)
    lineTo(0f, size.height)
    close()
}

fun bubbleShapeOther(): Shape = GenericShape { size, _ ->
    val tail = 12f
    moveTo(tail, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(tail, size.height)
    quadraticBezierTo(0f, size.height / 2, tail, 0f)
    close()
}
