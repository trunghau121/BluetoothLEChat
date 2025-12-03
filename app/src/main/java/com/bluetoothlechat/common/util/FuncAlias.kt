package com.bluetoothlechat.common.util

import androidx.compose.runtime.Composable

typealias EmptyFunc = () -> Unit
typealias ParamFunc<T> = (T) -> Unit
typealias ParamFunc2<I1, I2> = (I1, I2) -> Unit
typealias ParamSuspend<I, O> = suspend (I) -> O
typealias EmptySuspend<O> = suspend () -> O
typealias EmptyCompose = @Composable () -> Unit
