package com.quyln.trieuphu.view.dialog

import android.app.Dialog
import android.content.Context
import android.view.View
import com.quyln.trieuphu.repository.OnActionCallBack
import com.quyln.trieuphu.R

class InformReadyDialog(context: Context, callBack: OnActionCallBack) : Dialog(context) {
    private val callBack: OnActionCallBack

    init {
        setContentView(R.layout.view_ready)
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
        callBack.callBack(null, KEY_BACK)
        dismiss()
    }

    private fun doReady() {
        callBack.callBack(null, KEY_READY)
        dismiss()
    }

    companion object {
        const val KEY_BACK: String = "KEY_BACK"
        const val KEY_READY: String = "KEY_READY"
    }
}