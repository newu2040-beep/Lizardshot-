package com.example.util

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object GalleryStorageHelper {

    private const val TAG = "GalleryStorageHelper"

    /**
     * Copies a video file into the public DCIM / Movies gallery via MediaStore or File operations
     * and broadcasts media scan so it immediately appears in Photos/Gallery app.
     */
    fun saveVideoToGallery(context: Context, videoFile: File): Uri? {
        if (!videoFile.exists() || videoFile.length() == 0L) return null

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, videoFile.name)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_DCIM}/Lizardshot")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)

                uri?.let { destUri ->
                    resolver.openOutputStream(destUri)?.use { outStream ->
                        FileInputStream(videoFile).use { inStream ->
                            inStream.copyTo(outStream)
                        }
                    }

                    contentValues.clear()
                    contentValues.put(MediaStore.Video.Media.IS_PENDING, 0)
                    resolver.update(destUri, contentValues, null, null)

                    scanFile(context, videoFile.absolutePath, "video/mp4")
                    return destUri
                }
            } else {
                val dcimDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Lizardshot")
                if (!dcimDir.exists()) dcimDir.mkdirs()
                val targetFile = File(dcimDir, videoFile.name)

                FileInputStream(videoFile).use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                }

                scanFile(context, targetFile.absolutePath, "video/mp4")
                return Uri.fromFile(targetFile)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error saving video to gallery", e)
            scanFile(context, videoFile.absolutePath, "video/mp4")
        }
        return null
    }

    /**
     * Copies a photo file into the public Pictures/DCIM gallery via MediaStore
     * and broadcasts media scan.
     */
    fun savePhotoToGallery(context: Context, photoFile: File): Uri? {
        if (!photoFile.exists() || photoFile.length() == 0L) return null

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, photoFile.name)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Lizardshot")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

                uri?.let { destUri ->
                    resolver.openOutputStream(destUri)?.use { outStream ->
                        FileInputStream(photoFile).use { inStream ->
                            inStream.copyTo(outStream)
                        }
                    }

                    contentValues.clear()
                    contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(destUri, contentValues, null, null)

                    scanFile(context, photoFile.absolutePath, "image/jpeg")
                    return destUri
                }
            } else {
                val picturesDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Lizardshot")
                if (!picturesDir.exists()) picturesDir.mkdirs()
                val targetFile = File(picturesDir, photoFile.name)

                FileInputStream(photoFile).use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                }

                scanFile(context, targetFile.absolutePath, "image/jpeg")
                return Uri.fromFile(targetFile)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error saving photo to gallery", e)
            scanFile(context, photoFile.absolutePath, "image/jpeg")
        }
        return null
    }

    fun scanFile(context: Context, filePath: String, mimeType: String) {
        try {
            MediaScannerConnection.scanFile(
                context.applicationContext,
                arrayOf(filePath),
                arrayOf(mimeType)
            ) { path, uri ->
                Log.d(TAG, "Scanned $path: uri=$uri")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error scanning file with MediaScanner", e)
        }
    }
}
