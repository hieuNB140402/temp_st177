package com.lovecouple.avatar.maker.ui.finger_play_list

import androidx.lifecycle.ViewModel
import com.lovecouple.avatar.maker.data.local.Finger
import com.lovecouple.avatar.maker.data.local.FingerDAO
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class FingerPlayListViewModel @Inject constructor(val dao: FingerDAO) : ViewModel() {
    private val _fingerPlayList = MutableStateFlow<ArrayList<Finger>>(arrayListOf())
    val fingerPlayList = _fingerPlayList.asStateFlow()

    private val _category = MutableStateFlow<String>("")
    val category = _category.asStateFlow()

//----------------------------------------------------------------------------------------------------------------------
    // Setter

    suspend fun setFingerPlayList(fingerList: ArrayList<Finger>){
        _fingerPlayList.value.clear()
        _fingerPlayList.value = fingerList
    }

    fun setCategory(category: String){
        _category.value = category
    }

    suspend fun getFingerByCategory(category: String): List<Finger> {
        return dao.getFingerListByCategory(category)
    }
}