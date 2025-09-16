package com.lovecouple.avatar.maker.ui.home

import android.annotation.SuppressLint
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.lovecouple.avatar.maker.R
import com.lovecouple.avatar.maker.core.base.BaseActivity
import com.lovecouple.avatar.maker.core.extensions.rateApp
import com.lovecouple.avatar.maker.core.extensions.select
import com.lovecouple.avatar.maker.core.extensions.setOnSingleClickWithSound
import com.lovecouple.avatar.maker.core.extensions.startIntentRightToLeft
import com.lovecouple.avatar.maker.core.extensions.visible
import com.lovecouple.avatar.maker.core.helper.LanguageHelper
import com.lovecouple.avatar.maker.core.helper.MediaHelper
import com.lovecouple.avatar.maker.core.utils.DataLocal
import com.lovecouple.avatar.maker.core.utils.key.ValueKey
import com.lovecouple.avatar.maker.core.utils.state.HandleState
import com.lovecouple.avatar.maker.core.utils.state.RateState
import com.lovecouple.avatar.maker.databinding.ActivityHomeBinding
import com.lovecouple.avatar.maker.ui.SettingsActivity
import com.lovecouple.avatar.maker.ui.favorite.FavoriteActivity
import com.lovecouple.avatar.maker.ui.finger_play.FingerPlayActivity
import com.lovecouple.avatar.maker.ui.hot_viral.HotViralActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.system.exitProcess

@AndroidEntryPoint
class HomeActivity : BaseActivity<ActivityHomeBinding>() {

    private val dataViewModel: DataViewModel by viewModels()
    private val hotViralAdapter by lazy { HotViralAdapter(this) }

    override fun setViewBinding(): ActivityHomeBinding {
        return ActivityHomeBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {

        initRcv()
        dataViewModel.setHotViralList(this)
        deleteTempFolder()
    }

    override fun dataObservable() {
        lifecycleScope.launch {
            DataLocal.isConnectInternet.observe(this@HomeActivity) { status ->
                if (status) {
                    if (!DataLocal.isCallDataAlready) {
                        lifecycleScope.launch {
                            dataViewModel.getAllParts(this@HomeActivity).collect { state ->
                                when (state) {
                                    HandleState.LOADING -> showLoading()
                                    HandleState.SUCCESS -> {
                                        DataLocal.isCallDataAlready = true
                                        dismissLoading(true)
                                    }

                                    else -> {
                                        DataLocal.isCallDataAlready = false
                                        dismissLoading(true)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        lifecycleScope.launch {
            dataViewModel.hotViralList.collect { list ->
                if (list.isNotEmpty()){
                    hotViralAdapter.submitList(list)
                }
            }
        }
    }

    override fun viewListener() {
        binding.apply {
            actionBar.btnActionBarRight.setOnSingleClickWithSound { startIntentRightToLeft(SettingsActivity::class.java) }
            btnFingerPlay.setOnSingleClickWithSound { startIntentRightToLeft(FingerPlayActivity::class.java) }
            btnFavorite.setOnSingleClickWithSound { startIntentRightToLeft(FavoriteActivity::class.java) }
        }
        hotViralAdapter.onIemClick = {path -> startIntentRightToLeft(HotViralActivity::class.java, path)}
    }

    override fun initText() {
        super.initText()
        binding.actionBar.tvCenter.select()
    }

    override fun initActionBar() {
        binding.actionBar.apply {
            btnActionBarRight.setImageResource(R.drawable.ic_settings)
            btnActionBarRight.visible()
        }
    }

    private fun initRcv(){
        binding.rcvHotViral.apply {
            adapter = hotViralAdapter
            itemAnimator = null
        }
    }

    @SuppressLint("MissingSuperCall", "GestureBackNavigation")
    override fun onBackPressed() {
        if (!sharePreference.getIsRate(this) && sharePreference.getCountBack() % 2 == 0) {
            rateApp(sharePreference) { state ->
                when (state) {
                    RateState.LESS3 -> {
                        lifecycleScope.launch(Dispatchers.Main) {
                            delay(1000)
                            exitProcess(0)
                        }
                    }

                    RateState.GREATER3 -> {}
                    RateState.CANCEL -> {
                        lifecycleScope.launch {
                            sharePreference.setCountBack(sharePreference.getCountBack() + 1)
                            withContext(Dispatchers.Main) {
                                delay(1000)
                                exitProcess(0)
                            }
                        }
                    }
                }
            }
        } else {
            exitProcess(0)
        }
    }

    private fun deleteTempFolder() {
        lifecycleScope.launch(Dispatchers.IO) {
            val dataTemp = MediaHelper.getImageInternal(this@HomeActivity, ValueKey.DOWNLOAD_ALBUM_BACKGROUND)
            if (dataTemp.isNotEmpty()) {
                dataTemp.forEach {
                    val file = File(it)
                    file.delete()
                }
            }
        }
    }

    private fun updateText() {
        binding.apply {
            stvFinger.text = getString(R.string.finger_play)
            tvFinger.text = getString(R.string.finger_play)
            stvFavorite.text = getString(R.string.favorite)
            tvFavorite.text = getString(R.string.favorite)
            tvHotViral.text = getString(R.string.hot_viral)
        }
    }

    override fun onRestart() {
        super.onRestart()
        LanguageHelper.setLocale(this)
        updateText()
    }
}