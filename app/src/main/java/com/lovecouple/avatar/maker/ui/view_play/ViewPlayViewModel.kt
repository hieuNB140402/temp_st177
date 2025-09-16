package com.lovecouple.avatar.maker.ui.view_play

import androidx.lifecycle.ViewModel
import com.lovecouple.avatar.maker.data.local.Finger
import com.lovecouple.avatar.maker.data.local.FingerDAO
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ViewPlayViewModel @Inject constructor(private val dao: FingerDAO) : ViewModel() {
    val DELAY_TIME = 2000L
    private val _fingerModel = MutableStateFlow<Finger>(Finger())
    val fingerModel = _fingerModel.asStateFlow()

    // Có đang phát hay không
    private val _isPlaying = MutableStateFlow<Boolean>(false)
    val isPlaying = _isPlaying.asStateFlow()

    // Trạng thái hiện actionBar
    private val _isShowPlaying = MutableStateFlow<Boolean>(false)
    val isShowPlaying = _isShowPlaying.asStateFlow()

    // Loại action
    private val _type = MutableStateFlow<String>("")
    val type = _type.asStateFlow()

    // Trạng thái load video
    private val _isLoadVideoSuccess = MutableStateFlow<Boolean>(false)
    val isLoadVideoSuccess = _isLoadVideoSuccess.asStateFlow()

    // Trạng thái đợi action
    private val _isEventPlay = MutableStateFlow<Boolean>(false)
    val isEventPlay = _isEventPlay.asStateFlow()

    // Đã bấm nút play chưa
    private val _isClickPlay = MutableStateFlow<Boolean>(false)
    val isClickPlay = _isClickPlay.asStateFlow()

    private val _isEndPlay = MutableStateFlow<Boolean>(false)
    val isEndPlay = _isEndPlay.asStateFlow()

    //-------------------------------------------------------------------------------------------------------------------
    // Setter

    suspend fun setFingerModel(finger: Finger){
        _fingerModel.value = finger
    }

    suspend fun setIsPlaying(isPlaying: Boolean){
        _isPlaying.value = isPlaying
    }

    suspend fun setIsShowPlaying(isShowing: Boolean){
        _isShowPlaying.value = isShowing
    }

    suspend fun setType(type: String){
        _type.value = type
    }

    suspend fun setIsLoadVideoSuccess(status: Boolean){
        _isLoadVideoSuccess.value = status
    }

    suspend fun setIsEventPlay(status: Boolean){
        _isEventPlay.value = status
    }

    suspend fun setIsClickPlay(status: Boolean){
        _isClickPlay.value = status
    }

    suspend fun setIsEndPlay(status: Boolean){
        _isEndPlay.value = status
    }
    //-------------------------------------------------------------------------------------------------------------------
    // DAO
    suspend fun updateIsFavoriteById(id: Int, isFavorite: Boolean){
        _fingerModel.value = fingerModel.value.copy(isFavorite = isFavorite)
        dao.updateFavoriteById(id, isFavorite)
    }

    suspend fun selectFingerById(id: Int) : Finger{
        return dao.selectFingerById(id)
    }

    suspend fun selectNextVideoById(id: Int) : Finger{
        val allFinger = dao.getAllFinger()
        val index = allFinger.indexOfFirst { it.id == id }
        return allFinger[(index + 1) % allFinger.size]

    }
}