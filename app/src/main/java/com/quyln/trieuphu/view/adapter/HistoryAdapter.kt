package com.quyln.trieuphu.view.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.quyln.trieuphu.repository.GameResult
import com.quyln.trieuphu.R
import com.quyln.trieuphu.databinding.ItemHistoryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(private val items: List<GameResult>) :
    RecyclerView.Adapter<HistoryAdapter.VH>() {

    class VH(val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val b = holder.binding
        val ctx = b.root.context

        b.tvStatus.text = if (item.isWin) "Chiến thắng" else "Thất bại"
        b.tvStatus.setTextColor(
            if (item.isWin) ContextCompat.getColor(ctx, R.color.colorGreen)
            else Color.parseColor("#FF5252")
        )
        b.tvDate.text = dateFormat.format(Date(item.playedAt))
        b.tvQuestions.text = "Câu: ${item.questionsReached}"
        b.tvTime.text = "Tổng thời gian: %02d:%02d".format(
            item.totalTimeSeconds / 60,
            item.totalTimeSeconds % 60
        )
        b.tvHelps.text = "Trợ giúp: ${item.helpsRemaining}/$TOTAL_HELPS"
    }

    companion object {
        private const val TOTAL_HELPS = 2
    }
}