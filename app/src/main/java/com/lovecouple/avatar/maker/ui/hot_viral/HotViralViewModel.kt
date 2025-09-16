package com.lovecouple.avatar.maker.ui.hot_viral

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class HotViralViewModel : ViewModel() {
    private val _pathAssetVideo = MutableStateFlow<String>("")
    val pathAssetVideo = _pathAssetVideo.asStateFlow()

    private val _isPlaying = MutableStateFlow<Boolean>(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _isShowPlaying = MutableStateFlow<Boolean>(false)
    val isShowPlaying = _isShowPlaying.asStateFlow()

//-------------------------------------------------------------------------------------------------------------------
    // Setter

    fun setPathAssetVideo(path: String){
        _pathAssetVideo.value = path
    }

    fun setIsPlaying(isPlaying: Boolean){
        _isPlaying.value = isPlaying
    }

    fun setIsShowPlaying(isShowing: Boolean){
        _isShowPlaying.value = isShowing
    }
}