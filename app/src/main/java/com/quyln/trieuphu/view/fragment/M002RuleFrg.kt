package com.quyln.trieuphu.view.fragment

import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import com.quyln.trieuphu.repository.MediaManager.Companion.instance
import com.quyln.trieuphu.repository.OnActionCallBack
import com.quyln.trieuphu.R
import com.quyln.trieuphu.databinding.FrgM002RuleBinding
import com.quyln.trieuphu.view.dialog.InformReadyDialog
import com.quyln.trieuphu.view.MainAct
import com.quyln.trieuphu.view.base.BaseFragment
import com.quyln.trieuphu.viewmodel.CommonVM

class M002RuleFrg : BaseFragment<CommonVM, FrgM002RuleBinding>() {
    override fun initView() {
        instance!!.playGame(
            R.raw.song_rule
        ) { _: MediaPlayer? ->
            instance!!.playGame(
                R.raw.song_ready
            ) { _: MediaPlayer? -> showReadyDialog() }
        }
        mBinding.lnMilestone.startAnimation(
            AnimationUtils.loadAnimation(
                mContext,
                R.anim.slide_left
            )
        )
        mBinding.btHide.setOnClickListener { _: View? ->
            instance!!.stopPlayGame()
            showReadyDialog()
        }
    }

    private fun showReadyDialog() {
        val inform = InformReadyDialog(mContext!!, object : OnActionCallBack {
            override fun callBack(data: Any?, key: String?) {
                if (key == InformReadyDialog.KEY_BACK) {
                    doBack()
                } else if (key == InformReadyDialog.KEY_READY) {
                    doReady()
                }
            }
        })
        inform.show()
    }

    private fun doReady() {
        instance!!.stopPlayGame()
        getParentFragmentManager().setFragmentResult("toPlay", Bundle.EMPTY)
    }

    private fun doBack() {
        instance!!.stopPlayGame()
        val act = mContext as MainAct?
        act!!.onBackPressed()
    }

    override fun initViewModel(): Class<CommonVM> {
        return CommonVM::class.java
    }

    override fun initViewBinding(v: View): FrgM002RuleBinding {
        return FrgM002RuleBinding.bind(v)
    }

    override val layoutId: Int
        get() = R.layout.frg_m002_rule

    companion object {
        val TAG: String = M002RuleFrg::class.java.name
    }
}
