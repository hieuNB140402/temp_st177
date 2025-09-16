package com.lovecouple.avatar.maker.ui.finger_play_list

import android.content.Context
import com.lovecouple.avatar.maker.core.base.BaseAdapter
import com.lovecouple.avatar.maker.core.extensions.loadImageGlide
import com.lovecouple.avatar.maker.core.extensions.setBackgroundConnerSmoothImage
import com.lovecouple.avatar.maker.core.extensions.setOnSingleClickWithSound
import com.lovecouple.avatar.maker.data.local.Finger
import com.lovecouple.avatar.maker.databinding.ItemFingerPlayBinding

class FingerPlayListAdapter(val context: Context) :
    BaseAdapter<Finger, ItemFingerPlayBinding>(ItemFingerPlayBinding::inflate) {
    var onItemClick: ((Finger) -> Unit) = {}
    override fun onBind(
        binding: ItemFingerPlayBinding,
        item: Finger,
        position: Int
    ) {
        binding.apply {
            loadImageGlide(root, item.thumbnail, imvImage)
            root.setOnSingleClickWithSound { onItemClick.invoke(item) }
        }
    }
}