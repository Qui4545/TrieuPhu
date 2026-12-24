package com.quyln.trieuphu.viewmodel

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.quyln.trieuphu.repository.RandomAnswer
import com.quyln.trieuphu.repository.RandomAnswer.Companion.generateCorrect

class MainViewModel : BaseVM() {
    val timeLeftText = MutableLiveData<String?>()
    private val timerHandler = Handler(Looper.getMainLooper())
    val random = MutableLiveData<RandomAnswer>()
    private var timerRunnable: Runnable? = null
    var secondsRemaining: Int = 0
        private set

    fun startTimer(time: Int) {
        stopTimer()
        secondsRemaining = time
        timeLeftText.setValue(secondsRemaining.toString())
        timerRunnable = object : Runnable {
            override fun run() {
                if (secondsRemaining > 0) {
                    timeLeftText.setValue(secondsRemaining.toString())
                    secondsRemaining--
                    timerHandler.postDelayed(this, 1000)
                } else {
                    timeLeftText.setValue("Hết giờ!")
                }
            }
        }
        timerHandler.post(timerRunnable!!)
    }

    fun stopTimer() {
        if (timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable!!)
        }
    }

    fun getRandom(): LiveData<RandomAnswer?> {
        return random
    }

    fun randomPer(index: Int) {
        random.setValue(generateCorrect(index))
    }

    fun getTimeLeftText(): LiveData<String?> {
        return timeLeftText
    }

    companion object {
        var time: Int = 30
    }
}
