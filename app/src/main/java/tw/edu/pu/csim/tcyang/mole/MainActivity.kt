package tw.edu.pu.csim.tcyang.mole

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel


@Composable
fun MoleScreen(moleViewModel: MoleViewModel = viewModel()) {


    val counter by moleViewModel.counter.collectAsState(initial = 0)
    val stay by moleViewModel.stay.collectAsState(initial = 0)
    val offsetX by moleViewModel.offsetX.collectAsState(initial = 0)
    val offsetY by moleViewModel.offsetY.collectAsState(initial = 0)
    val gameActive by moleViewModel.gameActive.collectAsState(initial = true) // 👈 觀察遊戲狀態

    // DP-to-pixel轉換
    val density = LocalDensity.current
    val moleSizeDp = 150.dp
    val moleSizePx = with(density) { moleSizeDp.roundToPx() }

    // 2. 修正 Box 參數並將 Image 移入 Box 內
    Box (
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { intSize ->
                // 傳遞正確的 moleSizePx 給 ViewModel
                moleViewModel.getArea(intSize, moleSizePx)
            },
        contentAlignment = Alignment.Center // 修正：使用具名參數 contentAlignment
    ) {
        // 文字顯示：置中 (繼承 Box 的 Center)
        Text(
            text = "打地鼠遊戲(陳宇謙)\n\n分數: $counter \n時間: $stay",
            // 由於 Box 是 Center，Text 會置中。這裡使用 .align(TopCenter) 固定在上方。
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 50.dp)
        )

        // 3. 地鼠 Image (現在在 Box 內)
        Image(
            painter = painterResource(id = R.drawable.mole),
            contentDescription = "地鼠",
            modifier = Modifier
                .offset { IntOffset(offsetX, offsetY) }
                .size(moleSizeDp)
                // 4. 遊戲停止時，地鼠不可點擊 (clickable(enabled = false))
                .clickable(enabled = gameActive) {
                    moleViewModel.incrementCounter()
                }
        )

        // 5. 遊戲結束文字
        if (!gameActive) {
            Text(
                text = "遊戲結束！最終分數: $counter",
                modifier = Modifier.align(Alignment.Center)
                    .padding(top = 100.dp) // 避免與分數重疊
            )
        }
    }
}