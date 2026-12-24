package com.quyln.trieuphu.view.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.viewbinding.ViewBinding
import com.quyln.trieuphu.R
import com.quyln.trieuphu.viewmodel.BaseVM

abstract class BaseActivity<V : BaseVM, B : ViewBinding>
    : AppCompatActivity(), View.OnClickListener {
    protected lateinit var mModel: V
    protected lateinit var mBinding: B

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val v = LayoutInflater.from(this).inflate(this.layoutId, null)
        mBinding = initViewBinding(v)
        mModel = ViewModelProvider(this)[initViewModel()]
        setContentView(v)
        initView(savedInstanceState)
    }

    protected abstract fun initView(saveInstanceState: Bundle?)

    protected abstract fun initViewModel(): Class<V>

    protected abstract fun initViewBinding(v: View): B

    protected abstract val layoutId: Int

    override fun onClick(v: View) {
        v.startAnimation(AnimationUtils.loadAnimation(this, androidx.appcompat.R.anim.abc_fade_in))
        clickView(v)
    }

    private fun clickView(v: View?) {
    }

    fun showFrg(tag: String) {
        showFrg(R.id.ln_main, tag, null, false)
    }

    fun showFrg(tag: String, isBacked: Boolean) {
        showFrg(R.id.ln_main, tag, null, isBacked)
    }

    fun showFrg(tag: String, data: Any?, isBacked: Boolean) {
        showFrg(R.id.ln_main, tag, data, isBacked)
    }

    fun showFrg(layoutId: Int, tag: String, data: Any?, isBacked: Boolean) {
        try {
            val clazz = Class.forName(tag)
            val frg = clazz.newInstance() as BaseFragment<*, *>
            frg.setData(data)
            val frgMgr = getSupportFragmentManager()
            val frgTrans = frgMgr.beginTransaction()
            frgTrans.replace(layoutId, frg)
            if (isBacked) {
                frgTrans.addToBackStack(null)
            }
            frgTrans.commit()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}