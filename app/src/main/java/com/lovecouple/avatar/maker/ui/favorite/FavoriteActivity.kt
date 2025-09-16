package com.lovecouple.avatar.maker.ui.favorite

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.gson.Gson
import com.lovecouple.avatar.maker.R
import com.lovecouple.avatar.maker.core.base.BaseActivity
import com.lovecouple.avatar.maker.core.extensions.gone
import com.lovecouple.avatar.maker.core.extensions.handleBackLeftToRight
import com.lovecouple.avatar.maker.core.extensions.select
import com.lovecouple.avatar.maker.core.extensions.setOnSingleClickWithSound
import com.lovecouple.avatar.maker.core.extensions.visible
import com.lovecouple.avatar.maker.core.helper.InternetHelper
import com.lovecouple.avatar.maker.core.utils.key.IntentKey
import com.lovecouple.avatar.maker.databinding.ActivityFavoriteBinding
import com.lovecouple.avatar.maker.ui.finger_play_list.FingerPlayListAdapter
import com.lovecouple.avatar.maker.ui.home.DataViewModel
import com.lovecouple.avatar.maker.ui.view_play.ViewPlayActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.jvm.java

@AndroidEntryPoint
class FavoriteActivity : BaseActivity<ActivityFavoriteBinding>() {

    private val viewModel: DataViewModel by viewModels()
    private val favoriteAdapter by lazy { FingerPlayListAdapter(this) }

    override fun setViewBinding(): ActivityFavoriteBinding {
        return ActivityFavoriteBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {
        initRcv()
    }

    override fun dataObservable() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                val favoriteList = viewModel.getFingerByFavorite()
                favoriteAdapter.submitList(favoriteList)
                binding.flNoItem.isVisible = favoriteList.isEmpty()
            }
        }
    }

    override fun viewListener() {
        binding.apply {
            actionBar.btnActionBarLeft.setOnSingleClickWithSound { handleBackLeftToRight() }
        }
        favoriteAdapter.onItemClick = { finger ->
            InternetHelper.checkInternet(this) {
                val intent = Intent(this, ViewPlayActivity::class.java)
                intent.putExtra(IntentKey.INTENT_KEY, Gson().toJson(finger))
                val options = ActivityOptionsCompat.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left)
                startActivity(intent, options.toBundle())
            }
        }
    }

    override fun initActionBar() {
        binding.actionBar.apply {
            btnActionBarLeft.setImageResource(R.drawable.ic_back)
            btnActionBarLeft.visible()

            tvCenter.text = getString(R.string.favorite)
            tvCenter.visible()
            tvCenter.select()
        }
    }

    private fun initRcv() {
        binding.rcvFavorite.apply {
            adapter = favoriteAdapter
            itemAnimator = null
        }
    }

}