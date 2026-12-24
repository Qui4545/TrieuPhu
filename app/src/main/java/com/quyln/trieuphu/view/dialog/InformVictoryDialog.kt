package com.quyln.trieuphu.view.dialog

import android.app.Dialog
import android.content.Context
import android.view.View
import android.widget.TextView
import com.quyln.trieuphu.repository.OnActionCallBack
import com.quyln.trieuphu.R

class InformVictoryDialog(
    context: Context,
    message: String,
    callBack: OnActionCallBack
) : Dialog(context) {
    private val callBack: OnActionCallBack

    init {
        setContentView(R.layout.view_victory)
        findViewById<TextView>(R.id.nd).text = message
        initViews()
        this.callBack = callBack
    }

    private fun initViews() {
        setCancelable(false)
        setCanceledOnTouchOutside(false)
        findViewById<View>(R.id.bt_ready).setOnClickListener { _: View? -> doReady() }
        findViewById<View>(R.id.bt_back).setOnClickListener { _: View? -> doBack() }
    }

    private fun doBack() {
        callBack.callBack(null, KEY_MAIN)
        dismiss()
    }

    private fun doReady() {
        callBack.callBack(null, KEY_RETRY)
        dismiss()
    }

    companion object {
        const val KEY_MAIN: String = "KEY_MAIN"
        const val KEY_RETRY: String = "KEY_RETRY"
    }
}