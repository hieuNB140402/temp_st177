package com.lovecouple.avatar.maker.ui.finger_play

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.lovecouple.avatar.maker.R
import com.lovecouple.avatar.maker.core.base.BaseActivity
import com.lovecouple.avatar.maker.core.extensions.handleBackLeftToRight
import com.lovecouple.avatar.maker.core.extensions.select
import com.lovecouple.avatar.maker.core.extensions.setOnSingleClickWithSound
import com.lovecouple.avatar.maker.core.extensions.showToast
import com.lovecouple.avatar.maker.core.extensions.startIntentRightToLeft
import com.lovecouple.avatar.maker.core.extensions.visible
import com.lovecouple.avatar.maker.core.helper.InternetHelper
import com.lovecouple.avatar.maker.core.utils.key.ValueKey
import com.lovecouple.avatar.maker.core.utils.state.HandleState
import com.lovecouple.avatar.maker.databinding.ActivityFingerPlayBinding
import com.lovecouple.avatar.maker.databinding.ActivityHomeBinding
import com.lovecouple.avatar.maker.ui.finger_play_list.FingerPlayListActivity
import com.lovecouple.avatar.maker.ui.home.HomeActivity

class FingerPlayActivity : BaseActivity<ActivityFingerPlayBinding>() {
    override fun setViewBinding(): ActivityFingerPlayBinding {
        return ActivityFingerPlayBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {
        binding.stv0.setShadowLayer(2f, 0f, 0f, Color.BLACK)
        binding.stv1.setShadowLayer(2f, 0f, 0f, Color.BLACK)
        binding.stv2.setShadowLayer(2f, 0f, 0f, Color.BLACK)
        binding.stv3.setShadowLayer(2f, 0f, 0f, Color.BLACK)
        binding.stv4.setShadowLayer(2f, 0f, 0f, Color.BLACK)
        binding.stv5.setShadowLayer(2f, 0f, 0f, Color.BLACK)
        binding.stv6.setShadowLayer(2f, 0f, 0f, Color.BLACK)

    }

    override fun viewListener() {
        binding.apply {
            actionBar.btnActionBarLeft.setOnSingleClickWithSound { handleBackLeftToRight() }
            btn0.setOnSingleClickWithSound { handleClickCategory(ValueKey.WINTER_BOY) }
            btn1.setOnSingleClickWithSound { handleClickCategory(ValueKey.CUTE_BABY_MONKEY) }
            btn2.setOnSingleClickWithSound { handleClickCategory(ValueKey.CLASSY_CAT) }
            btn3.setOnSingleClickWithSound { handleClickCategory(ValueKey.LAZZY_BEAR) }
            btn4.setOnSingleClickWithSound { handleClickCategory(ValueKey.HAPPY_SHEEP) }
            btn5.setOnSingleClickWithSound { handleClickCategory(ValueKey.SUMMER_KINO) }
            btn6.setOnSingleClickWithSound { handleClickCategory(ValueKey.HUMAN_FINGER) }
        }
    }

    override fun initActionBar() {
        binding.actionBar.apply {
            btnActionBarLeft.setImageResource(R.drawable.ic_back)
            btnActionBarLeft.visible()

            tvCenter.text = getString(R.string.finger_play)
            tvCenter.visible()
            tvCenter.select()
        }
    }

    private fun handleClickCategory(category: String) {
        InternetHelper.checkInternet(this@FingerPlayActivity) {
            startIntentRightToLeft(FingerPlayListActivity::class.java, category)
        }
    }
}