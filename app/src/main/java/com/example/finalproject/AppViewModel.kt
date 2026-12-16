package com.example.finalproject

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.AppDatabase
import com.example.finalproject.data.LookEntity
import com.example.finalproject.data.ProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val profileDao = db.profileDao()
    private val lookDao = db.lookDao()

    var name by mutableStateOf("")
    var photo by mutableStateOf<Bitmap?>(null)

    val looks: Flow<List<LookEntity>> = lookDao.getAll()

    init {
        viewModelScope.launch {
            profileDao.get()?.let { profile ->
                name = profile.name
                photo = profile.photo
            }
        }
    }

    fun updateName(value: String) {
        name = value
    }

    fun updatePhoto(bitmap: Bitmap?) {
        photo = bitmap
    }

    fun saveProfile() = viewModelScope.launch {
        profileDao.save(ProfileEntity(id = 1, name = name.trim(), photo = photo))
    }

    fun saveLook(title: String, image: Bitmap) = viewModelScope.launch {
        lookDao.insert(LookEntity(name = title, image = image))
    }

    fun deleteLook(look: LookEntity) = viewModelScope.launch {
        lookDao.delete(look)
    }

    fun clearLooks() = viewModelScope.launch {
        lookDao.deleteAll()
    }
}
