package com.example.moonly.util

import kotlinx.coroutines.flow.MutableSharedFlow

object SessionEvents {
    val expired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
}