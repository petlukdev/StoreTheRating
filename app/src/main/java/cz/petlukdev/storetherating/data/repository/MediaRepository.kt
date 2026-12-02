package cz.petlukdev.storetherating.data.repository

import cz.petlukdev.storetherating.data.local.MediaDao
import cz.petlukdev.storetherating.data.local.deleteImageFromInternalStorage
import cz.petlukdev.storetherating.data.model.MediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MediaRepository(private val mediaDao: MediaDao) {
    fun getAllMediaStream(): Flow<List<MediaItem>> = mediaDao.getAllMediaStream()

    fun getMediaStream(id: Int): Flow<MediaItem?> = mediaDao.getMediaStream(id)

    suspend fun insertMedia(mediaItem: MediaItem) {
        mediaDao.insertMedia(mediaItem)
    }

    suspend fun deleteMedia(mediaItem: MediaItem) {
        mediaDao.deleteMedia(mediaItem)
        withContext(Dispatchers.IO) {
            deleteImageFromInternalStorage(mediaItem.imagePath)
        }
    }
}