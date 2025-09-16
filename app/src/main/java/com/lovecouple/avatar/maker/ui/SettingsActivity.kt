package com.lovecouple.avatar.maker.ui

import android.view.LayoutInflater
import com.lovecouple.avatar.maker.R
import com.lovecouple.avatar.maker.core.base.BaseActivity
import com.lovecouple.avatar.maker.core.extensions.gone
import com.lovecouple.avatar.maker.core.extensions.handleBackLeftToRight
import com.lovecouple.avatar.maker.core.extensions.policy
import com.lovecouple.avatar.maker.core.extensions.rateApp
import com.lovecouple.avatar.maker.core.extensions.select
import com.lovecouple.avatar.maker.core.extensions.setBackgroundConnerSmooth
import com.lovecouple.avatar.maker.core.extensions.setOnSingleClickWithSound
import com.lovecouple.avatar.maker.core.extensions.setTextContent
import com.lovecouple.avatar.maker.core.extensions.shareApp
import com.lovecouple.avatar.maker.core.extensions.startIntentRightToLeft
import com.lovecouple.avatar.maker.core.extensions.visible
import com.lovecouple.avatar.maker.core.utils.key.IntentKey
import com.lovecouple.avatar.maker.core.utils.state.RateState
import com.lovecouple.avatar.maker.databinding.ActivitySettingsBinding
import com.lovecouple.avatar.maker.ui.language.LanguageActivity
import kotlin.jvm.java

class SettingsActivity : BaseActivity<ActivitySettingsBinding>() {
    override fun setViewBinding(): ActivitySettingsBinding {
        return ActivitySettingsBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {
        initRate()
        setBackgroundConnerSmooth(this, binding.btnLang, "#EDDAFF", "#7C28CA", 2, 16)
        setBackgroundConnerSmooth(this, binding.btnRate, "#EDDAFF", "#7C28CA", 2, 16)
        setBackgroundConnerSmooth(this, binding.btnShare, "#EDDAFF", "#7C28CA", 2, 16)
        setBackgroundConnerSmooth(this, binding.btnPolicy, "#EDDAFF", "#7C28CA", 2, 16)
    }

    override fun viewListener() {
        binding.apply {
            actionBar.btnActionBarLeft.setOnSingleClickWithSound { handleBackLeftToRight() }
            btnLang.setOnSingleClickWithSound { startIntentRightToLeft(LanguageActivity::class.java, IntentKey.INTENT_KEY) }
            btnShare.setOnSingleClickWithSound(1500) { shareApp() }
            btnRate.setOnSingleClickWithSound {
                rateApp(sharePreference) { state ->
                    if (state != RateState.CANCEL) {
                        binding.btnRate.gone()
                    }
                }
            }
            btnPolicy.setOnSingleClickWithSound(1500) { policy() }
        }
    }

    override fun initText() {
        binding.actionBar.tvCenter.select()
    }

    override fun initActionBar() {
        binding.actionBar.apply {
            tvCenter.setTextContent(this@SettingsActivity, R.string.settings)
            tvCenter.visible()

            btnActionBarLeft.setImageResource(R.drawable.ic_back)
            btnActionBarLeft.visible()
        }
    }

    private fun initRate() {
        if (sharePreference.getIsRate(this)) {
            binding.btnRate.gone()
        } else {
            binding.btnRate.visible()
        }
    }
}