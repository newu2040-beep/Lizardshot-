package com.example.data

import android.content.Context
import com.example.data.dao.ProjectDao
import com.example.data.model.ProjectEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class ProjectRepository(
    private val projectDao: ProjectDao,
    private val context: Context
) {
    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()
    val favoriteProjects: Flow<List<ProjectEntity>> = projectDao.getFavoriteProjects()

    suspend fun initializeDefaultCreationsIfNeeded() = withContext(Dispatchers.IO) {
        if (projectDao.getProjectCount() == 0) {
            val defaults = listOf(
                ProjectEntity(
                    id = 1L,
                    title = "Cinematic Vlog",
                    filePath = "",
                    thumbnailDrawableName = "thumb_mountains",
                    durationMs = 32000L,
                    resolution = "4K",
                    fps = 60,
                    fileSizeBytes = 184 * 1024 * 1024L,
                    createdAt = System.currentTimeMillis() - 1000 * 60 * 60 * 2,
                    filterName = "Cinematic",
                    aspectRatio = "16:9",
                    isFavorite = true
                ),
                ProjectEntity(
                    id = 2L,
                    title = "Urban Life",
                    filePath = "",
                    thumbnailDrawableName = "thumb_city",
                    durationMs = 28000L,
                    resolution = "4K",
                    fps = 60,
                    fileSizeBytes = 158 * 1024 * 1024L,
                    createdAt = System.currentTimeMillis() - 1000 * 60 * 60 * 24,
                    filterName = "Warm",
                    aspectRatio = "16:9",
                    isFavorite = false
                ),
                ProjectEntity(
                    id = 3L,
                    title = "Travel",
                    filePath = "",
                    thumbnailDrawableName = "thumb_coastal",
                    durationMs = 24000L,
                    resolution = "1080p",
                    fps = 60,
                    fileSizeBytes = 96 * 1024 * 1024L,
                    createdAt = System.currentTimeMillis() - 1000 * 60 * 60 * 48,
                    filterName = "Cool",
                    aspectRatio = "16:9",
                    isFavorite = true
                )
            )
            projectDao.insertAll(defaults)
        }
    }

    suspend fun getProjectById(id: Long): ProjectEntity? = withContext(Dispatchers.IO) {
        projectDao.getProjectById(id)
    }

    fun searchProjects(query: String): Flow<List<ProjectEntity>> {
        return projectDao.searchProjects(query)
    }

    suspend fun saveProject(project: ProjectEntity): Long = withContext(Dispatchers.IO) {
        projectDao.insertProject(project)
    }

    suspend fun updateProject(project: ProjectEntity) = withContext(Dispatchers.IO) {
        projectDao.updateProject(project)
    }

    suspend fun deleteProject(project: ProjectEntity) = withContext(Dispatchers.IO) {
        if (project.filePath.isNotEmpty()) {
            try {
                val file = File(project.filePath)
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        projectDao.deleteProject(project)
    }

    suspend fun toggleFavorite(id: Long) = withContext(Dispatchers.IO) {
        projectDao.toggleFavorite(id)
    }

    suspend fun renameProject(id: Long, newTitle: String) = withContext(Dispatchers.IO) {
        projectDao.renameProject(id, newTitle)
    }
}
