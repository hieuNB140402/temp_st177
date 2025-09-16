package com.lovecouple.avatar.maker.ui.language

import android.annotation.SuppressLint
import android.content.Context
import com.bumptech.glide.Glide
import com.lovecouple.avatar.maker.R
import com.lovecouple.avatar.maker.core.base.BaseAdapter
import com.lovecouple.avatar.maker.core.extensions.gone
import com.lovecouple.avatar.maker.core.extensions.loadImageGlide
import com.lovecouple.avatar.maker.core.extensions.setBackgroundConnerSmooth
import com.lovecouple.avatar.maker.core.extensions.setFont
import com.lovecouple.avatar.maker.core.extensions.setOnSingleClickWithSound
import com.lovecouple.avatar.maker.core.extensions.visible
import com.lovecouple.avatar.maker.data.model.LanguageModel
import com.lovecouple.avatar.maker.databinding.ItemLanguageBinding

class LanguageAdapter(val context: Context) : BaseAdapter<LanguageModel, ItemLanguageBinding>(
    ItemLanguageBinding::inflate
) {
    var onItemClick: ((String) -> Unit) = {}
    override fun onBind(
        binding: ItemLanguageBinding, item: LanguageModel, position: Int
    ) {
        binding.apply {
            loadImageGlide(root, item.flag, imvFlag, false)
            setBackgroundConnerSmooth(context, itemLang, "#EDDAFF", "#7C28CA", 2, 16)
            tvLang.text = item.name

            if (item.activate) {
                loadImageGlide(root, R.drawable.ic_tick_lang, rdbLang, false)
            } else {
                loadImageGlide(root, R.drawable.ic_not_tick_lang, rdbLang, false)
            }

            root.setOnSingleClickWithSound {
                onItemClick.invoke(item.code)
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun submitItem(position: Int) {
        items.forEach { it.activate = false }
        items[position].activate = true
        notifyDataSetChanged()
    }
}