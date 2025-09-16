package com.lovecouple.avatar.maker.ui.view_play

import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.google.gson.Gson
import com.lovecouple.avatar.maker.R
import com.lovecouple.avatar.maker.core.base.BaseActivity
import com.lovecouple.avatar.maker.core.extensions.checkPermissions
import com.lovecouple.avatar.maker.core.extensions.dLog
import com.lovecouple.avatar.maker.core.extensions.getParcelableCompat
import com.lovecouple.avatar.maker.core.extensions.goToSettings
import com.lovecouple.avatar.maker.core.extensions.goneAnim
import com.lovecouple.avatar.maker.core.extensions.handleBackLeftToRight
import com.lovecouple.avatar.maker.core.extensions.invisibleAnim
import com.lovecouple.avatar.maker.core.extensions.requestPermission
import com.lovecouple.avatar.maker.core.extensions.setGradientTextHeightColorWithAngle
import com.lovecouple.avatar.maker.core.extensions.setOnSingleClickWithSound
import com.lovecouple.avatar.maker.core.extensions.shareVideoUrl
import com.lovecouple.avatar.maker.core.extensions.showToast
import com.lovecouple.avatar.maker.core.extensions.startIntentWithClearTop
import com.lovecouple.avatar.maker.core.extensions.visible
import com.lovecouple.avatar.maker.core.extensions.visibleAnim
import com.lovecouple.avatar.maker.core.helper.GestureHelper
import com.lovecouple.avatar.maker.core.helper.InternetHelper
import com.lovecouple.avatar.maker.core.helper.LanguageHelper
import com.lovecouple.avatar.maker.core.helper.MediaHelper
import com.lovecouple.avatar.maker.core.helper.StringHelper
import com.lovecouple.avatar.maker.core.utils.key.IntentKey
import com.lovecouple.avatar.maker.core.utils.key.RequestKey
import com.lovecouple.avatar.maker.core.utils.key.ValueKey
import com.lovecouple.avatar.maker.core.utils.state.HandleState
import com.lovecouple.avatar.maker.data.local.Finger
import com.lovecouple.avatar.maker.databinding.ActivityViewPlayBinding
import com.lovecouple.avatar.maker.dialog.FinishDialog
import com.lovecouple.avatar.maker.ui.home.HomeActivity
import com.lovecouple.avatar.maker.ui.permission.PermissionViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class ViewPlayActivity : BaseActivity<ActivityViewPlayBinding>(), GestureHelper.GestureCallback {
    private val viewModel: ViewPlayViewModel by viewModels()
    private val permissionViewModel: PermissionViewModel by viewModels()

    private var player: ExoPlayer? = null

    private var job: Job? = null

    private lateinit var gestureHelper: GestureHelper
    private val finishDialog: FinishDialog by lazy { FinishDialog(this) }

    override fun setViewBinding(): ActivityViewPlayBinding {
        return ActivityViewPlayBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {
        player = ExoPlayer.Builder(this).build()
        binding.plVideo.player = player
        gestureHelper = GestureHelper(this, this)
        lifecycleScope.launch {
            viewModel.setFingerModel(
                Gson().fromJson(
                    intent.getStringExtra(IntentKey.INTENT_KEY), Finger::class.java
                )
            )
        }
    }

    override fun dataObservable() {
//        fingerModel
        lifecycleScope.launch {
            viewModel.fingerModel.collect { model ->
                dLog("model: $model")
                if (model.path != "") {
                    if (!viewModel.isLoadVideoSuccess.value) {
                        viewModel.setType(model.type)
                        prepareVideo(model.path)
                    }
                    val res = if (model.isFavorite) R.drawable.ic_favorite else R.drawable.ic_not_favorite
                    binding.actionBar.btnActionBarRight.setImageResource(res)
                }
            }
        }
        lifecycleScope.launch {
            viewModel.type.collect { type ->
                if (type == ValueKey.SHAKE) {
                    gestureHelper.registerShakeListener()
                } else {
                    gestureHelper.unregisterShakeListener()
                }
            }
        }

//        isPlaying
        lifecycleScope.launch {
            viewModel.isPlaying.collect { isPlaying ->
                if (isPlaying) {
                    binding.apply {
                        actionBar.apply {
                            layoutActionBar.invisibleAnim()
                            btnActionBarRight.goneAnim()
                        }
                        lnlBottom.goneAnim()
                    }
                }
            }
        }

//        isShowPlaying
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

//        isEventPlay
        lifecycleScope.launch {
            viewModel.isEventPlay.collect { status ->
                if (status) {
                    player?.play()
                    viewModel.setIsPlaying(true)
                    viewModel.setIsEventPlay(false)
                }
            }
        }

//        isClickPlay
        lifecycleScope.launch {
            viewModel.isClickPlay.collect { status ->
                if (status) {
                    handlePlay()
                }
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun viewListener() {
        binding.apply {
            actionBar.apply {
                btnActionBarLeft.setOnSingleClickWithSound { handleBackLeftToRight() }
                btnActionBarRight.setOnSingleClickWithSound {
                    lifecycleScope.launch(Dispatchers.IO) {
                        viewModel.updateIsFavoriteById(
                            viewModel.fingerModel.value.id, !viewModel.fingerModel.value.isFavorite
                        )
                    }
                }
            }
            btnDownload.setOnSingleClickWithSound {
                InternetHelper.checkInternet(this@ViewPlayActivity) { checkStoragePermission() }
            }
            btnShare.setOnSingleClickWithSound { shareVideoUrl(viewModel.fingerModel.value.path) }
            btnPlay.setOnSingleClickWithSound {
                InternetHelper.checkInternet(this@ViewPlayActivity) {
                    lifecycleScope.launch { viewModel.setIsClickPlay(true) }
                }
            }
            vDoubleClick.setOnTouchListener { _, event ->
                gestureHelper.onTouchEvent(event)
                true
            }
        }
    }

    override fun initActionBar() {
        binding.actionBar.apply {
            btnActionBarLeft.setImageResource(R.drawable.ic_back)
            btnActionBarLeft.visible()

            btnActionBarRight.visible()
        }
    }

    override fun initText() {
        setGradientTextHeightColorWithAngle(binding.tvPlayGradient, "#FF94E9", "#A9FFF0")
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

    private fun handleDownload() {

        lifecycleScope.launch {
            MediaHelper.downloadVideoURL(
                this@ViewPlayActivity, viewModel.fingerModel.value.path, StringHelper.generateRandomVideoFileName()
            ).flowOn(Dispatchers.IO).collect { state ->
                when (state) {
                    HandleState.LOADING -> showLoading()
                    HandleState.FAIL -> {
                        dismissLoading(true)
                        showToast(R.string.download_failed_please_try_again_later)
                    }

                    HandleState.SUCCESS -> {
                        dismissLoading(true)
                        showToast(R.string.download_success)
                    }
                }
            }
        }
    }

    private fun prepareVideo(path: String) {
        player?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_IDLE -> {}

                    Player.STATE_BUFFERING -> {
                        lifecycleScope.launch {
                            finishDialog.dismiss()
                            showLoading()
                        }
                    }

                    Player.STATE_READY -> {
                        lifecycleScope.launch {
                            viewModel.setIsLoadVideoSuccess(true)
                            delay(500)
                            dismissLoading(true)
                        }
                    }

                    Player.STATE_ENDED -> {
                        handleEndVideo()
                    }
                }
            }
        })

        player?.setMediaItem(MediaItem.fromUri(path.toUri()))
        player?.prepare()


    }

    private fun handlePlay() {
        if (viewModel.fingerModel.value.type == ValueKey.UNKNOWN) {
            lifecycleScope.launch {
                viewModel.setIsPlaying(true)
                viewModel.setIsShowPlaying(false)
                player?.play()
            }
        } else {
            lifecycleScope.launch {
                player?.play()
                viewModel.setIsPlaying(true)
                viewModel.setIsShowPlaying(false)
                delay(viewModel.DELAY_TIME)
                player?.pause()
                viewModel.setIsPlaying(false)
            }
        }
    }

    private fun handleEndVideo() {
        lifecycleScope.launch { viewModel.setIsEndPlay(true) }
        player?.stop()
        LanguageHelper.setLocale(this@ViewPlayActivity)
        finishDialog.show()
        finishDialog.onHomeClick = {
            startIntentWithClearTop(HomeActivity::class.java)
        }
        finishDialog.onReplayClick = {
            InternetHelper.checkInternet(this@ViewPlayActivity) {
                finishDialog.dismiss()
                handleReplay()
            }
        }
        finishDialog.onNextClick = {
            InternetHelper.checkInternet(this@ViewPlayActivity) {
                finishDialog.dismiss()
                handleNextVideo()
            }
        }
    }

    private fun handleReplay() {
        lifecycleScope.launch {
            viewModel.apply {
                setIsPlaying(false)
                setIsShowPlaying(false)
                setIsEventPlay(false)
                setIsEndPlay(false)
            }
        }
        prepareVideo(viewModel.fingerModel.value.path)
    }

    private fun handleNextVideo() {
        lifecycleScope.launch {
            viewModel.apply {
                setIsPlaying(false)
                setIsShowPlaying(false)
                setIsLoadVideoSuccess(false)
                setIsEventPlay(false)
                setIsClickPlay(false)
                setIsEndPlay(false)
                setFingerModel(selectNextVideoById(viewModel.fingerModel.value.id))
            }
            binding.apply {
                layoutActionBar.visibleAnim()
                actionBar.btnActionBarRight.visibleAnim()
                lnlBottom.visibleAnim()
            }
            player?.pause()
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
        if (viewModel.isPlaying.value) {
            player?.pause()
        }
    }

    override fun onRestart() {
        super.onRestart()
        if (viewModel.isPlaying.value && !viewModel.isEndPlay.value) {
            player?.play()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
        job?.cancel()
    }

    private fun handleAction(type: String) {
        if (!viewModel.isClickPlay.value) return

        if (!viewModel.isPlaying.value && !viewModel.isEventPlay.value && viewModel.type.value == type) {
            lifecycleScope.launch { viewModel.setIsEventPlay(true) }
        }
    }

    override fun onClick() {
        handleAction(ValueKey.TOUCH)
//        if (!viewModel.isClickPlay.value) return
//
//        if (!viewModel.isPlaying.value && !viewModel.isEventPlay.value && viewModel.type.value == ValueKey.TOUCH) {
//            viewModel.setIsEventPlay(true)
//        }
    }

    override fun onDoubleClick() {
        if (!viewModel.isClickPlay.value) return

        lifecycleScope.launch {
            when {
                viewModel.isPlaying.value && !viewModel.isEventPlay.value -> {
                    viewModel.setIsShowPlaying(true)
                }

                !viewModel.isPlaying.value && !viewModel.isEventPlay.value && viewModel.type.value != ValueKey.TOUCH2 -> {
                    viewModel.setIsShowPlaying(true)
                }

                !viewModel.isPlaying.value && !viewModel.isEventPlay.value && viewModel.type.value == ValueKey.TOUCH2 -> {
                    viewModel.setIsEventPlay(true)
                }
            }
        }

    }

    override fun onSwipe() {
        handleAction(ValueKey.CLAW)
    }

    override fun onSwipeMultiTouch() {
        handleAction(ValueKey.CLAW2)
    }

    override fun onHold() {
        handleAction(ValueKey.HOLD)
    }

    override fun onHoldMultiTouch() {
        if (!viewModel.isClickPlay.value) return

        lifecycleScope.launch {
            if (!viewModel.isPlaying.value && !viewModel.isEventPlay.value && (viewModel.type.value == ValueKey.HOLD2 || viewModel.type.value == ValueKey.HOLD)) {
                viewModel.setIsEventPlay(true)
            }
        }
    }

    override fun onShake() {
        handleAction(ValueKey.SHAKE)
    }
}