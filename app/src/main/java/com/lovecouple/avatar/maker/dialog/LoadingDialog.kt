package com.lovecouple.avatar.maker.dialog

import android.app.Activity
import com.lovecouple.avatar.maker.R
import com.lovecouple.avatar.maker.core.base.BaseDialog
import com.lovecouple.avatar.maker.core.extensions.setBackgroundConnerSmooth
import com.lovecouple.avatar.maker.databinding.DialogLoadingBinding

class LoadingDialog(val context: Activity) :
    BaseDialog<DialogLoadingBinding>(context, maxWidth = true, maxHeight = true) {
    override val layoutId: Int = R.layout.dialog_loading
    override val isCancelOnTouchOutside: Boolean = false
    override val isCancelableByBack: Boolean = false

    override fun initView() {
        setBackgroundConnerSmooth(context, binding.flMain, "#FFFFFF")
    }

    override fun initAction() {}

    override fun onDismissListener() {}

}