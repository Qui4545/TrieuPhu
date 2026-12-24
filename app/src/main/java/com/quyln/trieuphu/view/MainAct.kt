package com.quyln.trieuphu.view

import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import com.quyln.trieuphu.model.App
import com.quyln.trieuphu.repository.MediaManager.Companion.instance
import com.quyln.trieuphu.repository.OnActionCallBack
import com.quyln.trieuphu.R
import com.quyln.trieuphu.databinding.ActivityMainBinding
import com.quyln.trieuphu.db.entites.Question
import com.quyln.trieuphu.view.base.BaseActivity
import com.quyln.trieuphu.view.fragment.M001MainFrg
import com.quyln.trieuphu.view.fragment.M003QuestionFrg
import com.quyln.trieuphu.viewmodel.MainViewModel

class MainAct : BaseActivity<MainViewModel, ActivityMainBinding>() {
    private var listQuestion: MutableList<Question?>? = null

    override fun initView(saveInstanceState: Bundle?) {
        if (saveInstanceState == null) {
            initDB()
            Log.d("listQuestion", "tao db")
        } else {
            mBinding.ivLogo.visibility = View.GONE
            mBinding.progressLoading.visibility = View.GONE
        }
        gotoMainScreen()
        supportFragmentManager.setFragmentResultListener(
            "toPlay", this
        ) { _: String?, _: Bundle? -> showFrg(M003QuestionFrg.TAG) }
        supportFragmentManager.setFragmentResultListener(
            "toMain", this
        ) { _: String?, _: Bundle? -> showFrg(M001MainFrg.TAG) }
        supportFragmentManager.setFragmentResultListener(
            "toContMain", this
        ) { _: String?,_: Bundle? ->
            showFrg(M001MainFrg.TAG)
            supportFragmentManager.setFragmentResult("contBut", Bundle.EMPTY)
        }
        supportFragmentManager.setFragmentResultListener(
            "toRetry", this
        ) { _: String?, _: Bundle? -> initDB() }
    }

    private fun initDB() {
        Thread {
            try {
                listQuestion = App.instance.db.dAO()!!.all
                App.instance.storage.listQuestion = listQuestion
            } catch (e: Exception) {
                Log.e(TAG, "Error loading DB: ", e)
            }
        }.start()
    }

    override fun onStop() {
        super.onStop()
        instance!!.pauseSong()
    }

    override fun onStart() {
        super.onStart()
        instance!!.playSong()
    }

    private fun gotoMainScreen() {
        Handler().postDelayed({
            mBinding.ivLogo.visibility = View.GONE
            mBinding.progressLoading.visibility = View.GONE
            showFrg(M001MainFrg.TAG)
        }, 2000)
    }

    override fun initViewModel(): Class<MainViewModel> {
        return MainViewModel::class.java
    }

   override fun initViewBinding(v: View): ActivityMainBinding {
       return v.let { ActivityMainBinding.bind(it) }
    }

    override val layoutId: Int
        get() = R.layout.activity_main

    fun runOnUI(callBack: OnActionCallBack) {
        runOnUiThread { callBack.callBack(null, null) }
    }

    companion object {
        private val TAG: String = MainAct::class.java.name
    }
}