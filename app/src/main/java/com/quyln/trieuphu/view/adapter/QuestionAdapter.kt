package com.quyln.trieuphu.view.adapter

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.recyclerview.widget.RecyclerView
import com.quyln.trieuphu.R
import com.quyln.trieuphu.view.adapter.QuestionAdapter.QuestionViewHolder
import com.quyln.trieuphu.databinding.ItemQuestionBinding
import com.quyln.trieuphu.db.entites.Question

class QuestionAdapter(private val listener: OnAnswerSelectedListener?) :
    RecyclerView.Adapter<QuestionViewHolder?>() {
    private var currentHolder: QuestionViewHolder? = null
    private var listQuestion: MutableList<Question?>? = null
    private var isAtaUsed: Boolean = false
    private var isXvUsed: Boolean = false
    private val hiddenCases = mutableMapOf<Int, List<String>>()

    companion object {
        private var currentSelectedCase: String? = null
        private const val PAYLOAD_ATA = "payload_ata"
        private const val PAYLOAD_XV = "payload_xv"
    }

    fun hideTwoWrongAnswers(position: Int, trueCase: String) {
        if (hiddenCases.containsKey(position)) return
        val wrongCases = listOf("1", "2", "3", "4")
            .filter { it != trueCase }
            .shuffled()
            .take(2)
        hiddenCases[position] = wrongCases
        notifyItemChanged(position, PAYLOAD_XV)
    }

    fun setAtaUsed(used: Boolean) {
        if (isAtaUsed == used) return
        isAtaUsed = used
        notifyItemRangeChanged(0, itemCount, PAYLOAD_ATA)
    }
    fun isAtaUsed(): Boolean = isAtaUsed
    fun setXvUsed(used: Boolean) {
        if (isXvUsed == used) return
        isXvUsed = used
        notifyItemRangeChanged(0, itemCount, PAYLOAD_XV)
    }
    fun isXvUsed(): Boolean = isXvUsed
    private fun playBlinkVectorEffect(answerView: View, colorStart: Int, colorEnd: Int) {
        cancelAnimator(answerView)
        val colorAnimator = ValueAnimator.ofObject(ArgbEvaluator(), colorStart, colorEnd)
        colorAnimator.duration = 400
        colorAnimator.repeatCount = ValueAnimator.INFINITE
        colorAnimator.repeatMode = ValueAnimator.REVERSE
        colorAnimator.addUpdateListener { animator: ValueAnimator? ->
            val color = animator!!.animatedValue as Int
            var drawable = answerView.background
            if (drawable != null) {
                drawable = DrawableCompat.wrap(drawable).mutate()
                DrawableCompat.setTint(drawable, color)
                answerView.background = drawable
            }
        }
        colorAnimator.start()
        answerView.tag = colorAnimator
    }

    private fun cancelAnimator(view: View) {
        val tag = view.tag
        if (tag is ValueAnimator) {
            tag.cancel()
            view.tag = null
        }
        view.setBackgroundResource(R.drawable.answer)
        var drawable = view.background
        if (drawable != null) {
            drawable = DrawableCompat.wrap(drawable).mutate()
            DrawableCompat.setTintList(drawable, null)
        }
    }

    private fun cancelAllAnimators(holder: QuestionViewHolder) {
        cancelAnimator(holder.binding.anA)
        cancelAnimator(holder.binding.anB)
        cancelAnimator(holder.binding.anC)
        cancelAnimator(holder.binding.anD)
    }

    fun trueCase(trueCase: String) {
        currentHolder?.let { holder ->
            if (currentSelectedCase == null) return
            val targetView: View? = when (trueCase) {
                "1" -> holder.binding.anA
                "2" -> holder.binding.anB
                "3" -> holder.binding.anC
                "4" -> holder.binding.anD
                else -> null
            }
            targetView?.let { _ ->
                val colorStart = ContextCompat.getColor(targetView.context, R.color.colorGreen)
                val colorEnd = ContextCompat.getColor(targetView.context, R.color.colorOrange)
                playBlinkVectorEffect(targetView, colorStart, colorEnd)
            }
        }
    }

    fun setQuestions(list: MutableList<Question?>?) {
        if (list != null) {
            this.listQuestion = list
            notifyDataSetChanged()
        }
    }

    fun getHiddenCasesString(): String =
        hiddenCases.entries.joinToString(";") { (pos, cases) ->
            "$pos:${cases.joinToString(",")}"
        }

    fun setHiddenCases(data: String?) {
        hiddenCases.clear()
        if (!data.isNullOrEmpty()) {
            data.split(";").forEach { item ->
                val parts = item.split(":")
                val pos = parts.getOrNull(0)?.toIntOrNull()
                val cases = parts.getOrNull(1)?.split(",")
                if (pos != null && cases != null) {
                    hiddenCases[pos] = cases
                }
            }
        }
        notifyItemRangeChanged(0, itemCount, PAYLOAD_XV)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionViewHolder {
        val binding = ItemQuestionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QuestionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuestionViewHolder, position: Int) {
        cancelAllAnimators(holder)
        val question = listQuestion!![position]
        holder.bind(question, position)
    }

    override fun onBindViewHolder(
        holder: QuestionViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads)
            return
        }
        if (payloads.contains(PAYLOAD_ATA)) holder.updateAtaIcon()
        if (payloads.contains(PAYLOAD_XV)){
            holder.applyHiddenAnswers(position)
            holder.updateXvIcon()}
    }

    override fun getItemCount(): Int {
        return if (listQuestion != null) listQuestion!!.size else 0
    }

    interface OnAnswerSelectedListener {
        fun onAnswerSelected(question: Question?, selectedCase: String?)
        fun onCheck(question: Question?, selectedCase: String?, position: Int)
        fun onAta()
        fun onXV()
    }

    inner class QuestionViewHolder(val binding: ItemQuestionBinding) :
        RecyclerView.ViewHolder(
            binding.getRoot()
        ) {
        fun bind(question: Question?, position: Int) {
            if (question == null) return
            binding.question.text = "Câu " + question.level + ": " + question.question
            binding.anA.text = "A. " + question.caseA
            binding.anB.text = "B. " + question.caseB
            binding.anC.text = "C. " + question.caseC
            binding.anD.text = "D. " + question.caseD
            currentSelectedCase = null
            resetAnswerBackground()
            applyHiddenAnswers(position)
            binding.anA.setOnClickListener { v: View? ->
                handleAnswerClick(
                    question,
                    "1",
                    v!!
                )
            }
            binding.anB.setOnClickListener { v: View? ->
                handleAnswerClick(
                    question,
                    "2",
                    v!!
                )
            }
            binding.anC.setOnClickListener { v: View? ->
                handleAnswerClick(
                    question,
                    "3",
                    v!!
                )
            }
            binding.anD.setOnClickListener { v: View? ->
                handleAnswerClick(
                    question,
                    "4",
                    v!!
                )
            }
            binding.check.setOnClickListener { _: View? ->
                if (listener != null && currentSelectedCase != null) {
                    listener.onCheck(question, currentSelectedCase, position)
                }
            }
            updateAtaIcon()
            updateXvIcon()
            binding.ata.setOnClickListener { _: View? ->
                if (!isAtaUsed) {
                    isAtaUsed = true
                    Handler(Looper.getMainLooper()).postDelayed({
                        notifyItemRangeChanged(0, itemCount, PAYLOAD_ATA)
                    }, 1000)
                    listener?.onAta()
                }
            }
            binding.xv.setOnClickListener { _: View? ->
                if (!isXvUsed) {
                    isXvUsed = true
                    Handler(Looper.getMainLooper()).postDelayed({
                        notifyItemRangeChanged(0, itemCount, PAYLOAD_XV)
                    }, 1000)
                    listener?.onXV()
                }
            }
        }

        private fun updateIcon(
            view: ImageView,
            used: Boolean,
            @DrawableRes normalRes: Int,
            @DrawableRes usedRes: Int
        ) {
            view.setImageResource(if (used) usedRes else normalRes)
            view.isEnabled = !used
            view.alpha = if (used) 0.6f else 1.0f
        }
        fun updateAtaIcon() =
            updateIcon(binding.ata, isAtaUsed, R.drawable.ata, R.drawable.ata_used)

        fun updateXvIcon() =
            updateIcon(binding.xv, isXvUsed, R.drawable.xv, R.drawable.xv_used)
        fun applyHiddenAnswers(position: Int) {
            val hidden = hiddenCases[position].orEmpty()

            binding.anA.text = if ("1" in hidden) "A. " else binding.anA.text
            binding.anB.text = if ("2" in hidden) "B. " else binding.anB.text
            binding.anC.text = if ("3" in hidden) "C. " else binding.anC.text
            binding.anD.text = if ("4" in hidden) "D. " else binding.anD.text

            binding.anA.isClickable = "1" !in hidden
            binding.anB.isClickable = "2" !in hidden
            binding.anC.isClickable = "3" !in hidden
            binding.anD.isClickable = "4" !in hidden

            if (currentSelectedCase in hidden) {
                currentSelectedCase = null
                binding.check.visibility = View.GONE
            }
        }

        private fun resetAnswerBackground() {
            cancelAnimator(binding.anA)
            cancelAnimator(binding.anB)
            cancelAnimator(binding.anC)
            cancelAnimator(binding.anD)
        }

        private fun handleAnswerClick(question: Question?, selectedCase: String?, v: View) {
            cancelAllAnimators(this)
            currentSelectedCase = selectedCase
            currentHolder = this
            v.setBackgroundResource(R.drawable.answer_press)
            binding.check.visibility = View.VISIBLE
            binding.check.isClickable = true
            listener?.onAnswerSelected(question, selectedCase)
        }
    }

}

