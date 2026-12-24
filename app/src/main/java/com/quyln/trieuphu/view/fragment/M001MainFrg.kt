package com.quyln.trieuphu.view.fragment

import android.os.Bundle
import android.view.View
import com.quyln.trieuphu.repository.MediaManager.Companion.instance
import com.quyln.trieuphu.R
import com.quyln.trieuphu.databinding.FrgM001MainBinding
import com.quyln.trieuphu.repository.CommonUtils
import com.quyln.trieuphu.view.dialog.HistoryDialog
import com.quyln.trieuphu.view.MainAct
import com.quyln.trieuphu.view.base.BaseFragment
import com.quyln.trieuphu.view.dialog.SettingsDialog
import com.quyln.trieuphu.viewmodel.M001MainViewModel

class M001MainFrg : BaseFragment<M001MainViewModel, FrgM001MainBinding>() {
    override fun initView() {
        getParentFragmentManager().setFragmentResultListener(
            "contBut", this
        ) { _: String?, _: Bundle? ->
            mBinding.ivConti.visibility = View.VISIBLE
        }
        instance!!.playBG(R.raw.song_intro)
        mBinding.ivPlay.setOnClickListener(this)
        mBinding.ivCup.setOnClickListener(this)
        mBinding.ivInfo.setOnClickListener(this)
        mBinding.ivSetting.setOnClickListener(this)
        mBinding.ivConti.setOnClickListener(this)
        mBinding.ivCup.setOnClickListener { view ->
            HistoryDialog(mContext!!).show()
         }
        mBinding.ivSetting.setOnClickListener {
            SettingsDialog(mContext!!).show()
        }
    }

    override fun initViewModel(): Class<M001MainViewModel> {
        return M001MainViewModel::class.java
    }

    override fun initViewBinding(v: View): FrgM001MainBinding {
        return FrgM001MainBinding.bind(v)
    }

    override val layoutId: Int
        get() = R.layout.frg_m001_main

    override fun clickView(v: View?) {
        if (v?.id == R.id.iv_play) {
            CommonUtils.instance!!.setGameInProgress(false)
            instance!!.stopBG()
            val act = mContext as MainAct?
            getParentFragmentManager().setFragmentResult("toRetry", Bundle.EMPTY)
            act!!.showFrg(M002RuleFrg.TAG, true)
        }

        if (v?.id == R.id.iv_conti) {
            mBinding.ivConti.visibility = View.GONE
            instance!!.stopBG()
            val act = mContext as MainAct?
            act!!.showFrg(M003QuestionFrg.TAG, true)
            getParentFragmentManager().setFragmentResult("toCont", Bundle.EMPTY)
        }
    }

    companion object {
        val TAG: String = M001MainFrg::class.java.name
    }
}
