// 檔案名：MoleViewModel.kt
package tw.edu.pu.csim.tcyang.mole

import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class MoleViewModel : ViewModel() {
    private val GAME_DURATION = 60 // 遊戲時間 (秒)
    private var gameLoop: Job? = null // 用來控制計時器協程

    // 🏆 遊戲狀態 (使用 StateFlow)
    private val _counter = MutableStateFlow(0)
    val counter: StateFlow<Int> = _counter

    private val _stay = MutableStateFlow(0)
    val stay: StateFlow<Int> = _stay

    private val _gameActive = MutableStateFlow(true)
    val gameActive: StateFlow<Boolean> = _gameActive // 遊戲是否進行中

    // 🌍 地鼠位置狀態 (使用 StateFlow)
    private val _offsetX = MutableStateFlow(0)
    val offsetX: StateFlow<Int> = _offsetX

    private val _offsetY = MutableStateFlow(0)
    val offsetY: StateFlow<Int> = _offsetY

    // 佈局尺寸
    private var maxWidth = 0
    private var maxHeight = 0

    init {
        startTimerAndMoleMovement()
    }

    // Composable 傳遞螢幕可移動區域尺寸
    fun getArea(intSize: IntSize, moleSizePx: Int) {
        // 計算地鼠可移動的最大範圍
        maxWidth = (intSize.width - moleSizePx).coerceAtLeast(1)
        maxHeight = (intSize.height - moleSizePx).coerceAtLeast(1)

        // 確保初始位置在範圍內
        if (_offsetX.value == 0 && _offsetY.value == 0) {
            moveMoleRandomly()
        }
    }

    fun incrementCounter() {
        // 只有遊戲進行中才加分和移動地鼠
        if (_gameActive.value) {
            _counter.value++
            moveMoleRandomly() // 點擊後立即移動地鼠
        }
    }

    private fun moveMoleRandomly() {
        if (maxWidth > 0 && maxHeight > 0) {
            _offsetX.value = Random.nextInt(0, maxWidth)
            _offsetY.value = Random.nextInt(0, maxHeight)
        }
    }

    private fun startTimerAndMoleMovement() {
        gameLoop = viewModelScope.launch {
            // 每 1.5 秒自動移動地鼠
            launch {
                while (_gameActive.value) {
                    delay(1500L) // 1.5 秒移動一次
                    moveMoleRandomly()
                }
            }

            // 計時器和遊戲結束邏輯
            while (_stay.value < GAME_DURATION) {
                delay(1000L) // 1 秒計時
                _stay.value++
            }

            // 達到 60 秒後，停止遊戲
            _gameActive.value = false
            gameLoop?.cancel() // 取消協程
        }
    }
}