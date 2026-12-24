package com.quyln.trieuphu.view.base

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.viewbinding.ViewBinding
import com.quyln.trieuphu.viewmodel.BaseVM

abstract class BaseFragment<V : BaseVM, B : ViewBinding>
    : Fragment(), View.OnClickListener {
    protected lateinit var mModel: V


    protected lateinit var mBinding: B
    @JvmField
    protected var mContext: Context? = null
    protected var mData: Any? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mContext = context
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val v = inflater.inflate(this.layoutId, container, false)
        mBinding = initViewBinding(v)
        mModel = ViewModelProvider(this)[initViewModel()]
        initView()
        return v
    }

    protected abstract fun initView()

    protected abstract fun initViewModel(): Class<V>

    protected abstract fun initViewBinding(v: View): B

    protected abstract val layoutId: Int

    override fun onClick(v: View) {
        v.startAnimation(
            AnimationUtils.loadAnimation(
                mContext,
                androidx.appcompat.R.anim.abc_fade_in
            )
        )
        clickView(v)
    }

    protected open fun clickView(v: View?) {
    }

    fun setData(data: Any?) {
        mData = data
    }
}