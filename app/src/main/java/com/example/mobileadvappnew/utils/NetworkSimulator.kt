package com.example.mobileadvappnew.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object NetworkSimulator {

    fun fetchRealtimeData(simulateError: Boolean = false): Flow<Int> = flow {
        for (i in 1..5) {
            delay(1000)
            val progress = i * 20

            if (simulateError && progress == 60) {
                throw IllegalStateException("Koneksi jaringan terputus pada $progress%!")
            }

            emit(progress)
        }
    }.flowOn(Dispatchers.IO)

    fun fetchUserProfile(): Flow<String> = flow {
        delay(2000)
        emit("Tino (Mahasiswa AMIKOM)")
    }.flowOn(Dispatchers.IO)
}