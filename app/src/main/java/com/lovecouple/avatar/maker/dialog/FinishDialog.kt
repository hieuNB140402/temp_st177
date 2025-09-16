package com.lovecouple.avatar.maker.dialog

import android.app.Activity
import com.lovecouple.avatar.maker.R
import com.lovecouple.avatar.maker.core.base.BaseDialog
import com.lovecouple.avatar.maker.core.extensions.select
import com.lovecouple.avatar.maker.core.extensions.setBackgroundConnerSmooth
import com.lovecouple.avatar.maker.databinding.DialogFinishBinding
import com.lovecouple.avatar.maker.databinding.DialogLoadingBinding

class FinishDialog(val context: Activity) :
    BaseDialog<DialogFinishBinding>(context, maxWidth = true, maxHeight = true) {
    override val layoutId: Int = R.layout.dialog_finish
    override val isCancelOnTouchOutside: Boolean = false
    override val isCancelableByBack: Boolean = false

    var onReplayClick: (() -> Unit) = {}
    var onNextClick: (() -> Unit) = {}
    var onHomeClick: (() -> Unit) = {}

    override fun initView() {
        setBackgroundConnerSmooth(context, binding.flMain, "#FFFFFF", 32)
        binding.apply {
            tvNext.select()
            tvReplay.select()
        }
    }

    override fun initAction() {
        binding.apply {
            btnReplay.setOnClickListener {
                onReplayClick.invoke()
            }
            btnNext.setOnClickListener {
                onNextClick.invoke()
            }
            btnBackToHome.setOnClickListener {
                dismiss()
                onHomeClick.invoke()
            }
        }
    }

    override fun onDismissListener() {}

}