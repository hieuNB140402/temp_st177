package com.lovecouple.avatar.maker.ui.hot_viral

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.lovecouple.avatar.maker.R
import com.lovecouple.avatar.maker.core.base.BaseActivity
import com.lovecouple.avatar.maker.core.extensions.checkPermissions
import com.lovecouple.avatar.maker.core.extensions.dLog
import com.lovecouple.avatar.maker.core.extensions.visibleAnim
import com.lovecouple.avatar.maker.core.extensions.goneAnim
import com.lovecouple.avatar.maker.core.extensions.goToSettings
import com.lovecouple.avatar.maker.core.extensions.gone
import com.lovecouple.avatar.maker.core.extensions.handleBackLeftToRight
import com.lovecouple.avatar.maker.core.extensions.invisible
import com.lovecouple.avatar.maker.core.extensions.playAssetVideo
import com.lovecouple.avatar.maker.core.extensions.requestPermission
import com.lovecouple.avatar.maker.core.extensions.setGradientTextHeightColorWithAngle
import com.lovecouple.avatar.maker.core.extensions.setOnSingleClickWithSound
import com.lovecouple.avatar.maker.core.extensions.shareAssetVideo
import com.lovecouple.avatar.maker.core.extensions.showToast
import com.lovecouple.avatar.maker.core.extensions.visible
import com.lovecouple.avatar.maker.core.helper.MediaHelper
import com.lovecouple.avatar.maker.core.utils.key.IntentKey
import com.lovecouple.avatar.maker.core.utils.key.RequestKey
import com.lovecouple.avatar.maker.core.utils.state.HandleState
import com.lovecouple.avatar.maker.databinding.ActivityHotViralBinding
import com.lovecouple.avatar.maker.ui.permission.PermissionViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HotViralActivity : BaseActivity<ActivityHotViralBinding>() {
    private val viewModel: HotViralViewModel by viewModels()
    private val permissionViewModel: PermissionViewModel by viewModels()
    private var player: ExoPlayer? = null

    private var job: Job? = null

    override fun setViewBinding(): ActivityHotViralBinding {
        return ActivityHotViralBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {
        player = ExoPlayer.Builder(this).build()
        binding.plVideo.player = player
        viewModel.setPathAssetVideo(intent.getStringExtra(IntentKey.INTENT_KEY)!!)
    }

    override fun dataObservable() {
        lifecycleScope.launch {
            viewModel.pathAssetVideo.collect { path ->
                if (path != "") {
                    playAssetVideo(this@HotViralActivity, viewModel.pathAssetVideo.value, player!!)
                    player?.addListener(object : Player.Listener {
                        override fun onPlaybackStateChanged(playbackState: Int) {
                            when (playbackState) {
                                Player.STATE_IDLE -> {}

                                Player.STATE_BUFFERING -> {
                                    lifecycleScope.launch {
                                        showLoading()
                                    }
                                }

                                Player.STATE_READY -> {
                                    lifecycleScope.launch {
                                        dismissLoading(true)
                                    }
                                }

                                Player.STATE_ENDED -> {}
                            }
                        }
                    })
                }
            }
        }

        lifecycleScope.launch {
            viewModel.isShowPlaying.collect { status ->
                if (status) {
                    job?.cancel()
                    job = CoroutineScope(Dispatchers.Main).launch {
                        binding.layoutActionBar.visibleAnim()
                        delay(1500)
                        binding.layoutActionBar.goneAnim()
                        viewModel.setIsShowPlaying(!status)
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.isPlaying.collect { status ->
                if (status) {
                    player?.play()
                }
            }
        }
    }

    override fun viewListener() {
        binding.apply {
            actionBar.apply {
                btnActionBarLeft.setOnSingleClickWithSound { handleBackLeftToRight() }
                btnActionBarNextToRight.setOnSingleClickWithSound { handleShare() }
                btnActionBarRight.setOnSingleClickWithSound { checkStoragePermission() }
            }
            btnPlay.setOnSingleClickWithSound { handlePlay() }

            vDoubleClick.setOnClickListener(object : View.OnClickListener {

                var lastClickTime: Long = 0
                var DOUBLE_CLICK_TIME_DELTA: Long = 300
                override fun onClick(v: View?) {
                    val clickTime = System.currentTimeMillis()
                    if (clickTime - lastClickTime < DOUBLE_CLICK_TIME_DELTA) {
                        if (viewModel.isPlaying.value) {
                            viewModel.setIsShowPlaying(true)
                        }
                    }
                    lastClickTime = clickTime
                }

            })
        }
    }

    override fun initActionBar() {
        binding.actionBar.apply {
            btnActionBarLeft.setImageResource(R.drawable.ic_back)
            btnActionBarLeft.visible()

            btnActionBarRight.setImageResource(R.drawable.ic_download)
            btnActionBarRight.visible()

            btnActionBarNextToRight.setImageResource(R.drawable.ic_share)
            btnActionBarNextToRight.visible()
        }
    }

    override fun initText() {
        binding.apply {
            setGradientTextHeightColorWithAngle(tvPlayGradient, "#FF94E9", "#A9FFF0")

        }
    }

    private fun handleShare() {
        lifecycleScope.launch {
            shareAssetVideo(this@HotViralActivity, viewModel.pathAssetVideo.value).collect { status ->
                when (status) {
                    HandleState.LOADING -> {
                        showLoading()
                    }

                    HandleState.SUCCESS -> {
                        dismissLoading(true)
                    }

                    HandleState.FAIL -> {
                        dismissLoading(true)
                        showToast(R.string.sharing_failed_please_try_again)
                    }
                }
            }
        }
    }

    private fun handleDownload() {
        lifecycleScope.launch {
            MediaHelper.downloadAssetVideo(this@HotViralActivity, viewModel.pathAssetVideo.value).collect { status ->
                when (status) {
                    HandleState.LOADING -> {
                        showLoading()
                    }

                    HandleState.SUCCESS -> {
                        dismissLoading(true)
                        showToast(R.string.download_success)
                    }

                    HandleState.FAIL -> {
                        dismissLoading(true)
                        showToast(R.string.download_failed_please_try_again_later)
                    }
                }
            }
        }
    }

    private fun checkStoragePermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (checkPermissions(permissionViewModel.getStoragePermissions())) {
                handleDownload()
            } else if (permissionViewModel.needGoToSettings(sharePreference, true)) {
                goToSettings()
            } else {
                val requestCode = RequestKey.STORAGE_PERMISSION_CODE
                requestPermission(permissionViewModel.getStoragePermissions(), requestCode)
            }
        } else {
            handleDownload()
        }
    }

    private fun handlePlay() {
        binding.apply {
            actionBar.apply {
                btnActionBarRight.goneAnim()
                btnActionBarNextToRight.goneAnim()
            }
            layoutActionBar.goneAnim()
            btnPlay.goneAnim()
            viewModel.setIsPlaying(true)
            viewModel.setIsShowPlaying(false)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        val granted = grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }
        when (requestCode) {
            RequestKey.STORAGE_PERMISSION_CODE -> permissionViewModel.updateStorageGranted(sharePreference, granted)
        }
        if (granted) {
            handleDownload()
        }
    }

    override fun onStop() {
        super.onStop()
        if (viewModel.isPlaying.value){
            player?.pause()
        }
    }

    override fun onRestart() {
        super.onRestart()
        if (viewModel.isPlaying.value){
            player?.play()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
        job?.cancel()
    }


}
