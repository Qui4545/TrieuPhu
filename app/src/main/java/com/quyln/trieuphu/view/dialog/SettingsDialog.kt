package com.quyln.trieuphu.view.dialog

import android.app.Dialog
import android.content.Context
import android.view.View
import android.widget.SeekBar
import android.widget.TextView
import com.quyln.trieuphu.repository.CommonUtils
import com.quyln.trieuphu.repository.MediaManager
import com.quyln.trieuphu.R
import com.quyln.trieuphu.viewmodel.MainViewModel

class SettingsDialog(context: Context) : Dialog(context) {

    init {
        setContentView(R.layout.view_settings)
        setCanceledOnTouchOutside(true)
        initViews()
    }

    private fun initViews() {
        val utils = CommonUtils.instance!!

        val sbVolume = findViewById<SeekBar>(R.id.sb_volume)
        val tvVolume = findViewById<TextView>(R.id.tv_volume)
        val sbTime = findViewById<SeekBar>(R.id.sb_time)
        val tvTime = findViewById<TextView>(R.id.tv_time)
        val tvLocked = findViewById<TextView>(R.id.tv_time_locked)
        if (utils.isGameInProgress()) {
            sbTime.isEnabled = false
            sbTime.alpha = 0.5f
            tvLocked.visibility = View.VISIBLE
        }
        sbVolume.max = 100
        sbVolume.progress = utils.getSoundVolume()
        tvVolume.text = "${sbVolume.progress}%"
        sbVolume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                tvVolume.text = "$progress%"
                MediaManager.instance?.setVolume(progress / 100f)
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {
                utils.saveSoundVolume(sb.progress)
            }
        })

        val min = CommonUtils.MIN_TIME
        val step = CommonUtils.TIME_STEP
        sbTime.max = (CommonUtils.MAX_TIME - min) / step
        sbTime.progress = (utils.getQuestionTime() - min) / step
        tvTime.text = "${utils.getQuestionTime()} giây"
        sbTime.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                val seconds = min + progress * step
                tvTime.text = "$seconds giây"
                if (fromUser) {
                    utils.saveQuestionTime(seconds)
                    MainViewModel.time = seconds
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        findViewById<View>(R.id.bt_close).setOnClickListener { dismiss() }
    }
}