package com.lovecouple.avatar.maker.ui.intro

import android.content.Context
import com.bumptech.glide.Glide
import com.lovecouple.avatar.maker.R
import com.lovecouple.avatar.maker.core.base.BaseAdapter
import com.lovecouple.avatar.maker.core.extensions.loadImageGlide
import com.lovecouple.avatar.maker.core.extensions.select
import com.lovecouple.avatar.maker.core.extensions.setTextContent
import com.lovecouple.avatar.maker.data.model.IntroModel
import com.lovecouple.avatar.maker.databinding.ItemIntroBinding

class IntroAdapter(val context: Context) : BaseAdapter<IntroModel, ItemIntroBinding>(
    ItemIntroBinding::inflate
) {
    override fun onBind(binding: ItemIntroBinding, item: IntroModel, position: Int) {
        binding.apply {
            loadImageGlide(root, item.image, imvImage, false)
            tvContent.setTextContent(context, item.content)
            tvContent.select()
        }
    }
}