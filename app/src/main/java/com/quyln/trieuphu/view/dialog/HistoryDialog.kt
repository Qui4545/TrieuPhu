package com.quyln.trieuphu.view.dialog

import android.R
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.quyln.trieuphu.repository.CommonUtils
import com.quyln.trieuphu.view.adapter.HistoryAdapter
import com.quyln.trieuphu.databinding.DialogHistoryBinding

class HistoryDialog(context: Context) : Dialog(context) {
    private lateinit var binding: DialogHistoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.root.background = GradientDrawable().apply {
            cornerRadius = 24f * context.resources.displayMetrics.density
            setColor(Color.parseColor("#F2101A4A"))
        }

        val history = CommonUtils.instance!!.getGameHistory().take(MAX_ITEMS)
        val isEmpty = history.isEmpty()

        binding.tvEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.rvHistory.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.rvHistory.layoutManager = LinearLayoutManager(context)
        binding.rvHistory.adapter = HistoryAdapter(history)
        binding.btnClose.setOnClickListener { dismiss() }

        val screenHeight = context.resources.displayMetrics.heightPixels
        window?.apply {
            setBackgroundDrawableResource(R.color.transparent)
            setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                (screenHeight * (if (isEmpty) 0.3 else 0.8)).toInt()
            )
        }
    }

    companion object {
        private const val MAX_ITEMS = 10
    }
}