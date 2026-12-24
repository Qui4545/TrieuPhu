package com.quyln.trieuphu.view.fragment

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.core.content.edit
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.quyln.trieuphu.R
import com.quyln.trieuphu.databinding.FrgM003QuestionBinding
import com.quyln.trieuphu.db.entites.Question
import com.quyln.trieuphu.model.App
import com.quyln.trieuphu.repository.CommonUtils
import com.quyln.trieuphu.repository.MediaManager.Companion.instance
import com.quyln.trieuphu.repository.OnActionCallBack
import com.quyln.trieuphu.view.adapter.QuestionAdapter
import com.quyln.trieuphu.view.adapter.QuestionAdapter.OnAnswerSelectedListener
import com.quyln.trieuphu.view.base.BaseFragment
import com.quyln.trieuphu.view.dialog.AtaDialog
import com.quyln.trieuphu.view.dialog.InformGameOverDialog
import com.quyln.trieuphu.view.dialog.InformVictoryDialog
import com.quyln.trieuphu.viewmodel.MainViewModel

class M003QuestionFrg : BaseFragment<MainViewModel, FrgM003QuestionBinding>() {
    private var questions: MutableList<Question?>? = null
    private lateinit var adapter: QuestionAdapter
    private var gameOverDialog: InformGameOverDialog? = null
    private var victoryDialog: InformVictoryDialog? = null
    private var ataDialog: AtaDialog? = null
    private var totalSeconds = 0

    companion object {
        @JvmField
        val TAG: String = M003QuestionFrg::class.java.name
        private const val WIN_QUESTION = 15
    }

    override fun initView() {
        totalSeconds = 0
        instance!!.playBG(R.raw.question)
        questions = App.instance.storage.listQuestion
        adapter = QuestionAdapter(object : OnAnswerSelectedListener {
            override fun onAnswerSelected(question: Question?, selectedCase: String?) {}
            override fun onCheck(question: Question?, selectedCase: String?, position: Int) {
                Log.d(selectedCase, "onCheck:$selectedCase")
                Log.d("trueCase", "onCheck: " + question?.trueCase)

                mModel.stopTimer()
                totalSeconds += MainViewModel.time - mModel.secondsRemaining
                if (selectedCase.equals(question?.trueCase, ignoreCase = true)) {
                    adapter.trueCase(question?.trueCase!!)
                    val next = position + 1
                    instance!!.playGame(R.raw.correct, null)
                    if (position + 1 >= WIN_QUESTION) {
                        Handler(Looper.getMainLooper()).postDelayed({
                            instance!!.stopBG()
                            showVictoryDialog()
                        }, 2500)
                    } else {
                        val next = position + 1
                        Handler(Looper.getMainLooper()).postDelayed({
                            setCurrentItemSlow(mBinding.viewpager2, next, 700)
                            instance!!.playBG(R.raw.question)
                            mModel.startTimer(MainViewModel.time)
                        }, 2500)
                    }
                } else {
                    adapter.trueCase(question?.trueCase!!)
                    instance!!.playGame(R.raw.wrong, null)
                    Handler(Looper.getMainLooper()).postDelayed({
                        showGameOverDialog()
                        instance!!.stopBG()
                    }, 2500)
                }
            }

            override fun onAta() {
                val currentPos = mBinding.viewpager2.currentItem
                val currentQuestion = questions?.getOrNull(currentPos)
                val trueIndex = currentQuestion?.trueCase!!.toInt() - 1
                mModel.randomPer(trueIndex)
                showAtaDialog()
            }

            override fun onXV() {
                val pos = mBinding.viewpager2.currentItem
                val question = questions?.getOrNull(pos) ?: return
                val trueCase = question.trueCase ?: return
                adapter.hideTwoWrongAnswers(pos, trueCase)
            }
        })
        adapter.setQuestions(questions)
        mBinding.viewpager2.setAdapter(adapter)
        mBinding.viewpager2.setOffscreenPageLimit(3)
        mBinding.viewpager2.setUserInputEnabled(false)
        mBinding.back.setOnClickListener { _: View? -> toContMain() }
        continueGame()
        mModel.startTimer(MainViewModel.time)
        setTimer()
    }

    private fun saveResult(questionsReached: Int) {
        val helpsLeft = (if (adapter.isAtaUsed()) 0 else 1) +
                (if (adapter.isXvUsed()) 0 else 1)
        CommonUtils.instance!!.saveGameResult(questionsReached, totalSeconds, helpsLeft)
    }

    private fun setCurrentItemSlow(viewPager: ViewPager2, item: Int, duration: Long) {
        try {
            val recyclerViewField = ViewPager2::class.java.getDeclaredField("mRecyclerView")
            recyclerViewField.isAccessible = true
            val recyclerView = recyclerViewField.get(viewPager) as RecyclerView?
            val smoothScroller: LinearSmoothScroller =
                object : LinearSmoothScroller(viewPager.context) {
                    override fun calculateTimeForScrolling(dx: Int): Int {
                        return duration.toInt()
                    }

                    override fun calculateTimeForDeceleration(dx: Int): Int {
                        return duration.toInt()
                    }
                }
            smoothScroller.targetPosition = item
            val layoutManager = recyclerView!!.layoutManager
            layoutManager?.startSmoothScroll(smoothScroller)
        } catch (e: Exception) {
            viewPager.setCurrentItem(item, true)
            e.printStackTrace()
        }
    }

    private fun setTimer() {
        mModel.timeLeftText.observe(getViewLifecycleOwner(), Observer { timeText: String? ->
            mBinding.timer.text = timeText
            if ("Hết giờ!" == timeText) {
                showGameOverDialog()
                mModel.stopTimer()
                Handler(Looper.getMainLooper()).postDelayed({
                    instance!!.stopBG()
                }, 1000)
            }
        })
    }

    private fun showAtaDialog() {
        if (ataDialog != null && ataDialog!!.isShowing) {
            return
        }
        mModel.random.observe(getViewLifecycleOwner(), Observer { random ->
            ataDialog = AtaDialog(mContext!!, random, object : OnActionCallBack {
                override fun callBack(data: Any?, key: String?) {
                    ataDialog!!.dismiss()
                }
            })
            ataDialog!!.show()
        })
    }

    private fun showGameOverDialog() {
        if (gameOverDialog != null && gameOverDialog!!.isShowing) {
            return
        }
        saveResult(mBinding.viewpager2.currentItem)
        CommonUtils.instance!!.setGameInProgress(false)
        gameOverDialog = InformGameOverDialog(mContext!!, object : OnActionCallBack {
            override fun callBack(data: Any?, key: String?) {
                if (key == InformGameOverDialog.KEY_MAIN) {
                    goToMain()
                } else if (key == InformGameOverDialog.KEY_RETRY) {
                    doRetry()
                }
            }
        })

        setDialog(gameOverDialog!!, 300)
        gameOverDialog!!.show()
    }

    private fun showVictoryDialog() {
        if (victoryDialog != null && victoryDialog!!.isShowing) return
        saveResult(WIN_QUESTION)
        CommonUtils.instance!!.setGameInProgress(false)
        val message = "Bạn đã vượt qua $WIN_QUESTION câu hỏi!\n" +
                "Thời gian: %02d:%02d".format(totalSeconds / 60, totalSeconds % 60)

        victoryDialog = InformVictoryDialog(mContext!!, message, object : OnActionCallBack {
            override fun callBack(data: Any?, key: String?) {
                if (key == InformVictoryDialog.KEY_MAIN) {
                    goToMain()
                } else if (key == InformVictoryDialog.KEY_RETRY) {
                    doRetry()
                }
            }
        })
        setDialog(victoryDialog!!, 300)
        victoryDialog!!.show()
    }

    private fun goToMain() {
        getParentFragmentManager().setFragmentResult("toMain", Bundle.EMPTY)
    }

    private fun setDialog(inform: Dialog, gtY: Int) {
        val window = inform.window
        if (window != null) {
            window.setBackgroundDrawableResource(
                android.R.color.transparent
            )
            window.setLayout(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            val params = window.attributes
            params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            params.y = gtY
            window.attributes = params
        }
    }

    private fun saveGameState() {
        val savedIndex = mBinding.viewpager2.currentItem
        val savedTime = mModel.secondsRemaining
        val prefs = requireActivity().getSharedPreferences("GamePrefs", Context.MODE_PRIVATE)
        prefs.edit {
            putInt("KEY_SAVED_INDEX", savedIndex)
            putInt("KEY_SAVED_TIME", savedTime)
            putBoolean("KEY_ATA_USED", adapter.isAtaUsed())
            putBoolean("KEY_XV_USED", adapter.isXvUsed())
            putString("KEY_HIDDEN_CASES", adapter.getHiddenCasesString())
        }
        CommonUtils.instance!!.setGameInProgress(true)
    }

    private fun toContMain() {
        saveGameState()
        getParentFragmentManager().setFragmentResult("toContMain", Bundle.EMPTY)
    }

    private fun continueGame() {
        getParentFragmentManager().setFragmentResultListener(
            "toCont", this
        ) { _: String?, _: Bundle? ->
            CommonUtils.instance!!.setGameInProgress(false)
            val prefs =
                requireActivity().getSharedPreferences("GamePrefs", Context.MODE_PRIVATE)
            val savedIndex = prefs.getInt("KEY_SAVED_INDEX", 0)
            val savedTime = prefs.getInt("KEY_SAVED_TIME", MainViewModel.time)
            val isAtaUsed = prefs.getBoolean("KEY_ATA_USED", false)
            val isXvUsed = prefs.getBoolean("KEY_XV_USED", false)
            adapter.setAtaUsed(isAtaUsed)
            adapter.setXvUsed(isXvUsed)
            adapter.setHiddenCases(prefs.getString("KEY_HIDDEN_CASES", ""))
            mBinding.viewpager2.setCurrentItem(savedIndex, false)
            mModel.startTimer(savedTime)
        }
    }

    private fun doRetry() {
        CommonUtils.instance!!.setGameInProgress(false)
        if (gameOverDialog != null && gameOverDialog!!.isShowing) {
            gameOverDialog!!.dismiss()
        }
        requireActivity().getSharedPreferences("GamePrefs", Context.MODE_PRIVATE).edit {
            clear()
        }
        adapter.setAtaUsed(false)
        adapter.setXvUsed(false)
        getParentFragmentManager().setFragmentResult("toRetry", Bundle.EMPTY)
        Handler().postDelayed({ this.initView() }, 150)
    }

    override fun initViewModel(): Class<MainViewModel> {
        return MainViewModel::class.java
    }

    override fun initViewBinding(v: View): FrgM003QuestionBinding {
        return FrgM003QuestionBinding.bind(v)
    }

    override val layoutId: Int
        get() = R.layout.frg_m003_question

}
