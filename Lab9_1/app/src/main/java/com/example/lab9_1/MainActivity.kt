package com.example.lab9_1

import android.os.Bundle
import android.widget.Button
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    // 建立兩個數值，用於計算兔子與烏龜的進度
    private var progressRabbit = 0
    private var progressTurtle = 0
    // 建立變數以利後續綁定元件
    private lateinit var btnStart: Button
    private lateinit var sbRabbit: SeekBar
    private lateinit var sbTurtle: SeekBar
    private val activityScope = MainScope()
    private var raceJob: Job? = null
    private var winner: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 將變數與XML元件綁定
        btnStart = findViewById(R.id.btnStart)
        sbRabbit = findViewById(R.id.sbRabbit)
        sbTurtle = findViewById(R.id.sbTurtle)
        // 對開始按鈕設定監聽器
        btnStart.setOnClickListener {
            // 進行賽跑後按鈕不可被操作
            btnStart.isEnabled = false
            // 初始化兔子的賽跑進度
            progressRabbit = 0
            // 初始化烏龜的賽跑進度
            progressTurtle = 0
            winner = null
            // 初始化兔子的SeekBar進度
            sbRabbit.progress = 0
            // 初始化烏龜的SeekBar進度
            sbTurtle.progress = 0
            raceJob?.cancel()
            raceJob = activityScope.launch {
                // 兩個子協程會交錯執行，不會阻塞主執行緒。
                val rabbitJob = launch { runRabbit() }
                val turtleJob = launch { runTurtle() }
                rabbitJob.join()
                turtleJob.join()

                showToast("${winner ?: "平手"}勝利")
                btnStart.isEnabled = true
            }
        }
    }

    override fun onDestroy() {
        activityScope.cancel()
        super.onDestroy()
    }

    // 建立 showToast 方法顯示Toast訊息
    private fun showToast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    // 用 Coroutine 模擬兔子移動
    private suspend fun runRabbit() {
        // 兔子有三分之二的機率會偷懶
        val sleepProbability = arrayOf(true, true, false)
        while (winner == null) {
            delay(100) // 延遲 0.1 秒更新賽況，但不阻塞執行緒
            if (sleepProbability.random()) {
                delay(300) // 兔子偷懶 0.3 秒
            }
            if (winner != null) break

            progressRabbit = (progressRabbit + 3).coerceAtMost(100)
            sbRabbit.progress = progressRabbit
            if (progressRabbit >= 100) winner = "兔子"
        }
    }

    // 用 Coroutine 模擬烏龜移動
    private suspend fun runTurtle() {
        while (winner == null) {
            delay(100) // 延遲 0.1 秒更新賽況，但不阻塞執行緒
            if (winner != null) break

            progressTurtle = (progressTurtle + 1).coerceAtMost(100)
            sbTurtle.progress = progressTurtle
            if (progressTurtle >= 100) winner = "烏龜"
        }
    }
}
