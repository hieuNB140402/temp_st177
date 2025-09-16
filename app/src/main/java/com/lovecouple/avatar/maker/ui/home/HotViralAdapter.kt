package com.lovecouple.avatar.maker.ui.home

import android.content.Context
import com.lovecouple.avatar.maker.core.base.BaseAdapter
import com.lovecouple.avatar.maker.core.extensions.loadImageGlide
import com.lovecouple.avatar.maker.core.extensions.setBackgroundConnerSmoothImage
import com.lovecouple.avatar.maker.core.extensions.setOnSingleClickWithSound
import com.lovecouple.avatar.maker.databinding.ItemHotViralBinding

class HotViralAdapter(val context: Context) : BaseAdapter<String, ItemHotViralBinding>(ItemHotViralBinding::inflate){
    var onIemClick: ((String) -> Unit) = {}
    override fun onBind(
        binding: ItemHotViralBinding,
        item: String,
        position: Int
    ) {
        binding.apply {
            loadImageGlide(root, item, imvImage)
            setBackgroundConnerSmoothImage(context, imvImage,32)
            root.setOnSingleClickWithSound { onIemClick.invoke(item) }

        }
    }
}