package com.watermarkcamera.ui.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.watermarkcamera.data.model.PhotoItem
import com.watermarkcamera.data.repository.PhotoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GalleryViewModel @Inject constructor(
    private val photoRepository: PhotoRepository
) : ViewModel() {

    private val _photos = MutableStateFlow<List<PhotoItem>>(emptyList())
    val photos: StateFlow<List<PhotoItem>> = _photos.asStateFlow()

    private val _selectedPhoto = MutableStateFlow<PhotoItem?>(null)
    val selectedPhoto: StateFlow<PhotoItem?> = _selectedPhoto.asStateFlow()

    fun loadPhotos() {
        viewModelScope.launch {
            photoRepository.getAllPhotos().collect { photoList ->
                _photos.value = photoList
            }
        }
    }

    fun selectPhoto(photo: PhotoItem) {
        _selectedPhoto.value = photo
    }

    fun clearSelection() {
        _selectedPhoto.value = null
    }
}
