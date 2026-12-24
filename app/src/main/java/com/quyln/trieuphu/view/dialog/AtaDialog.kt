package com.quyln.trieuphu.view.dialog

import android.app.Dialog
import android.content.Context
import android.view.View
import android.widget.TextView
import com.quyln.trieuphu.repository.OnActionCallBack
import com.quyln.trieuphu.R
import com.quyln.trieuphu.repository.RandomAnswer

class AtaDialog(context: Context, private val list: RandomAnswer, callBack: OnActionCallBack) : Dialog(context) {
    private val callBack: OnActionCallBack

    init {
        setContentView(R.layout.view_ata)
        initViews()
        this.callBack = callBack
    }

    private fun initViews() {
        setCancelable(false)
        setCanceledOnTouchOutside(false)
        findViewById<TextView>(R.id.cotA).changeHeight(findViewById(R.id.ptA), list[0])
        findViewById<TextView>(R.id.cotB).changeHeight(findViewById(R.id.ptB), list[1])
        findViewById<TextView>(R.id.cotC).changeHeight(findViewById(R.id.ptC), list[2])
        findViewById<TextView>(R.id.cotD).changeHeight(findViewById(R.id.ptD), list[3])
        findViewById<View>(R.id.close).setOnClickListener { _: View? -> doClose() }
    }

    fun TextView.changeHeight(valueTextView: TextView, random: Int) {
        val layoutParams = this.layoutParams
        val so = random * 5
        valueTextView.text = "$random%"

        val dp = (so * context.resources.displayMetrics.density).toInt()
        layoutParams.height = dp
        this.layoutParams = layoutParams
    }
    private fun doClose() {
        callBack.callBack(null, null)
        dismiss()
    }
}