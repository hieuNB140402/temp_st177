package com.lovecouple.avatar.maker.ui.home

import android.content.Context
import android.util.Log import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.lovecouple.avatar.maker.core.helper.AssetHelper
import com.lovecouple.avatar.maker.core.service.RetrofitClient
import com.lovecouple.avatar.maker.core.service.RetrofitPreventive
import com.lovecouple.avatar.maker.core.utils.DataLocal
import com.lovecouple.avatar.maker.core.utils.key.AssetsKey
import com.lovecouple.avatar.maker.core.utils.key.DomainKey
import com.lovecouple.avatar.maker.core.utils.key.ValueKey
import com.lovecouple.avatar.maker.core.utils.state.HandleState
import com.lovecouple.avatar.maker.data.local.Finger
import com.lovecouple.avatar.maker.data.local.FingerDAO
import com.lovecouple.avatar.maker.data.model.PartAPI
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import javax.inject.Inject
@HiltViewModel
class DataViewModel @Inject constructor(private val fingerDao: FingerDAO): ViewModel() {
    private val _getDataAPI = MutableLiveData<List<PartAPI>>()
    val getDataAPI: LiveData<List<PartAPI>> get() = _getDataAPI

    private val _hotViralList = MutableStateFlow<ArrayList<String>>(arrayListOf())
    val hotViralList = _hotViralList.asStateFlow()

    fun setHotViralList(context: Context){
        _hotViralList.value = AssetHelper.getSubfoldersAsset(context, AssetsKey.HOT_VIRAL_ASSET)
    }

    suspend fun getFingerByFavorite() : List<Finger>{
        return fingerDao.getFingerByFavorite()
    }

    fun getAllParts(context: Context) : Flow<HandleState> = flow {
        emit(HandleState.LOADING)

        val response = withTimeoutOrNull(5_000) {
            try {
                RetrofitClient.api.getAllData()
            } catch (e: Exception) {
                DataLocal.isFailBaseURL = true
                Log.e("nbhieu", "BASE_URL failed: ${e.message}")
                null
            }
        } ?: withTimeoutOrNull(5_000) {
            try {
                RetrofitPreventive.api.getAllData()
            } catch (e: Exception) {
                Log.e("nbhieu", "BASE_URL_PREVENTIVE failed: ${e.message}")
                null
            }
        }

        if (response != null && response.isSuccessful && response.body() != null) {
            val dataMap = ArrayList<PartAPI>()
            response.body()?.forEach { dataBody ->
                dataMap.add(dataBody)
            }
            withContext(Dispatchers.IO){
                convertAPIToModel(dataMap)
            }
            emit(HandleState.SUCCESS)
        } else {
            emit(HandleState.FAIL)
        }
    }

    suspend fun convertAPIToModel(APIList: ArrayList<PartAPI>){
        val baseDomain = if (!DataLocal.isFailBaseURL) DomainKey.BASE_URL else DomainKey.BASE_URL_PREVENTIVE
        APIList.forEachIndexed { index, modelAPI ->
            Log.d("nbhieu", "convertAPIToModel: $index")
            val fingerList = ArrayList<Finger>()
            val touchList = ArrayList<Int>()
            val touch2List = ArrayList<Int>()
            val clawList = ArrayList<Int>()
            val claw2List = ArrayList<Int>()
            val holdList = ArrayList<Int>()
            val hold2List = ArrayList<Int>()
            val shakeList = ArrayList<Int>()

            touchList.addAll(if (modelAPI.Touch != "") modelAPI.Touch.split(",").map { it.trim().toInt() } else arrayListOf())
            touch2List.addAll(if(modelAPI.Touch2 != "") modelAPI.Touch2.split(",").map { it.trim().toInt() } else arrayListOf())
            clawList.addAll(if(modelAPI.Claw != "") modelAPI.Claw.split(",").map { it.trim().toInt() } else arrayListOf())
            claw2List.addAll(if(modelAPI.Claw2 != "") modelAPI.Claw2.split(",").map { it.trim().toInt() } else arrayListOf())
            holdList.addAll(if(modelAPI.Hold != "") modelAPI.Hold.split(",").map { it.trim().toInt() } else arrayListOf())
            hold2List.addAll(if(modelAPI.Hold2 != "") modelAPI.Hold2.split(",").map { it.trim().toInt() } else arrayListOf())
            shakeList.addAll(if(modelAPI.Shake != "") modelAPI.Shake.split(",").map { it.trim().toInt() } else arrayListOf())

            for (i in 1.. modelAPI.quantity) {
                val path = "$baseDomain${DomainKey.SUB_DOMAIN}/${modelAPI.category}/${DomainKey.VIDEO}/${i}.mp4"
                val pathThumbnail = "$baseDomain${DomainKey.SUB_DOMAIN}/${modelAPI.category}/${DomainKey.THUMBNAIL}/${i}.jpg"
                val type = checkType(
                    i,
                        touchList,
                        touch2List,
                        clawList,
                        claw2List,
                        holdList,
                        hold2List,
                        shakeList

                )
                val finger = Finger(category = modelAPI.category, path = path, thumbnail = pathThumbnail,type = type)
                fingerDao.upsertFinger(finger)
                fingerList.add(finger)
            }
        }
    }

    private fun checkType(
        position: Int,
        touchList: ArrayList<Int>,
        touch2List: ArrayList<Int>,
        clawList: ArrayList<Int>,
        claw2List: ArrayList<Int>,
        holdList: ArrayList<Int>,
        hold2List: ArrayList<Int>,
        shakeList: ArrayList<Int>)
    : String{
        return when {
            touchList.contains(position)  -> ValueKey.TOUCH
            touch2List.contains(position) -> ValueKey.TOUCH2
            clawList.contains(position)   -> ValueKey.CLAW
            claw2List.contains(position)  -> ValueKey.CLAW2
            holdList.contains(position)   -> ValueKey.HOLD
            hold2List.contains(position)  -> ValueKey.HOLD2
            shakeList.contains(position)  -> ValueKey.SHAKE
            else                          -> ValueKey.UNKNOWN
        }
    }
}