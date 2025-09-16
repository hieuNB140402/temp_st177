package com.lovecouple.avatar.maker.ui.finger_play_list

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.gson.Gson
import com.lovecouple.avatar.maker.R
import com.lovecouple.avatar.maker.core.base.BaseActivity
import com.lovecouple.avatar.maker.core.extensions.handleBackLeftToRight
import com.lovecouple.avatar.maker.core.extensions.setOnSingleClickWithSound
import com.lovecouple.avatar.maker.core.extensions.visible
import com.lovecouple.avatar.maker.core.helper.InternetHelper
import com.lovecouple.avatar.maker.core.utils.key.IntentKey
import com.lovecouple.avatar.maker.databinding.ActivityFingerPlayBinding
import com.lovecouple.avatar.maker.databinding.ActivityFingerPlayListBinding
import com.lovecouple.avatar.maker.ui.view_play.ViewPlayActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FingerPlayListActivity : BaseActivity<ActivityFingerPlayListBinding>() {

    private val viewModel: FingerPlayListViewModel by viewModels()
    private val fingerPlayListAdapter by lazy { FingerPlayListAdapter(this) }

    override fun setViewBinding(): ActivityFingerPlayListBinding {
        return ActivityFingerPlayListBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {
        initRcv()
        viewModel.setCategory(intent.getStringExtra(IntentKey.INTENT_KEY)!!)
    }

    override fun dataObservable() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.category.collect { category ->
                    if (category != "") {
                        viewModel.setFingerPlayList(viewModel.getFingerByCategory(category).toCollection(ArrayList()))
                    }
                }
            }
        }
        lifecycleScope.launch {
            viewModel.fingerPlayList.collect { list ->
                if (list.isNotEmpty()) {
                    fingerPlayListAdapter.submitList(list)
                }
            }
        }
    }

    override fun viewListener() {
        binding.apply {
            actionBar.btnActionBarLeft.setOnSingleClickWithSound { handleBackLeftToRight() }
        }
        fingerPlayListAdapter.onItemClick = { finger ->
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

            tvCenter.text = getString(R.string.finger_play)
            tvCenter.visible()
        }
    }

    private fun initRcv() {
        binding.rcvFingerPlay.apply {
            adapter = fingerPlayListAdapter
            itemAnimator = null
        }
    }

}