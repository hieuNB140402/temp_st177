package com.lovecouple.avatar.maker.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.lovecouple.avatar.maker.core.base.BaseActivity
import com.lovecouple.avatar.maker.core.extensions.initNetworkMonitor
import com.lovecouple.avatar.maker.core.extensions.select
import com.lovecouple.avatar.maker.core.extensions.setBackgroundConnerSmooth
import com.lovecouple.avatar.maker.core.utils.DataLocal
import com.lovecouple.avatar.maker.core.utils.state.HandleState
import com.lovecouple.avatar.maker.databinding.ActivitySplashBinding
import com.lovecouple.avatar.maker.ui.intro.IntroActivity
import com.lovecouple.avatar.maker.ui.language.LanguageActivity
import com.lovecouple.avatar.maker.ui.home.DataViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplashActivity : BaseActivity<ActivitySplashBinding>() {
    var intentActivity: Intent? = null
    private val dataViewModel: DataViewModel by viewModels()
    override fun setViewBinding(): ActivitySplashBinding {
        return ActivitySplashBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {
        if (!isTaskRoot && intent.hasCategory(Intent.CATEGORY_LAUNCHER) && intent.action != null && intent.action.equals(
                Intent.ACTION_MAIN
            )
        ) {
            finish(); return;
        }

        intentActivity = if (sharePreference.getIsFirstLang()) {
            Intent(this, LanguageActivity::class.java)
        } else {
            Intent(this, IntroActivity::class.java)
        }
        initNetworkMonitor()

    }

    override fun dataObservable() {
        lifecycleScope.launch {
            dataViewModel.getAllParts(this@SplashActivity).collect { dataAPI ->
                when (dataAPI) {
                    HandleState.LOADING -> {}
                    HandleState.SUCCESS -> {
                        DataLocal.isCallDataAlready = true
                        startActivity(intentActivity)
                        finishAffinity()
                    }

                    else -> {
                        DataLocal.isCallDataAlready = false
                        startActivity(intentActivity)
                        finishAffinity()
                    }
                }
            }
        }
    }

    override fun viewListener() {
    }

    override fun initText() {
        binding.tvWelcome.select()
    }

    override fun initActionBar() {}

    @SuppressLint("GestureBackNavigation", "MissingSuperCall")
    override fun onBackPressed() {
    }
}