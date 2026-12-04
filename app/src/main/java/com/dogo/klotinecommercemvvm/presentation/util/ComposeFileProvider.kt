package com.dogo.klotinecommercemvvm.presentation.util


import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.dogo.klotinecommercemvvm.R
import org.apache.commons.io.FileUtils

import java.io.File

class ComposeFileProvider: FileProvider(R.xml.file_paths) {

    /** Destino de una foto de la cámara: el archivo y su URI (FileProvider) que se le entrega a la app de cámara. */
    class PhotoTarget(val file: File, val uri: Uri)

    companion object {

        private const val TAG = "CameraDebug"

        fun createFileFromUri(context: Context, uri: Uri): File? {
            return try {
                val stream = context.contentResolver.openInputStream(uri)
                val file = File.createTempFile(
                    "${System.currentTimeMillis()}",
                    ".png",
                    context.cacheDir
                )
                FileUtils.copyInputStreamToFile(stream, file)
                return file
            } catch (e: Exception) {
                e.printStackTrace()
                return null
            }
        }

        fun getImageUri(context: Context): Uri {

            val directory = File(context.cacheDir, "images")
            directory.mkdirs()
            val file = File.createTempFile(
                "selected_image_",
                ".jpg",
                directory
            )
            val authority = context.packageName + ".fileprovider"
            return getUriForFile(
                context,
                authority,
                file
            )
        }

        //archivo temporal dentro de cache/images (ruta declarada en file_paths.xml) para que la cámara escriba la foto completa
        fun createPhotoTarget(context: Context): PhotoTarget {
            val directory = File(context.cacheDir, "images")
            directory.mkdirs()
            val file = File.createTempFile("photo_", ".jpg", directory)
            val uri = getUriForFile(context, context.packageName + ".fileprovider", file)
            return PhotoTarget(file, uri)
        }

        /**
         * Una foto de cámara pesa varios MB (12-50 MP) y llega con la orientación guardada en EXIF.
         * La reduce a [maxSide] px, la endereza y la recomprime en el mismo archivo.
         * Si algo falla deja el original intacto (sigue siendo válido, solo más pesado).
         */
        fun shrinkPhoto(file: File, maxSide: Int = 1600, quality: Int = 85): Boolean {
            return try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.path, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false

                var sample = 1
                while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
                val decoded = BitmapFactory.decodeFile(
                    file.path,
                    BitmapFactory.Options().apply { inSampleSize = sample }
                ) ?: return false

                val matrix = Matrix()
                when (ExifInterface(file.path).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )) {
                    ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                    ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                    ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                    ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.postRotate(90f); matrix.postScale(-1f, 1f) }
                    ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                    ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.postRotate(-90f); matrix.postScale(-1f, 1f) }
                    ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(-90f)
                }
                val scale = maxSide.toFloat() / maxOf(decoded.width, decoded.height)
                if (scale < 1f) matrix.postScale(scale, scale)

                val result = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                file.outputStream().use { result.compress(Bitmap.CompressFormat.JPEG, quality, it) }
                if (result !== decoded) decoded.recycle()
                result.recycle()
                true
            } catch (e: Exception) {
                Log.w(TAG, "No se pudo reducir la foto: ${e.message}")
                false
            } catch (e: OutOfMemoryError) {
                Log.w(TAG, "Sin memoria al reducir la foto")
                false
            }
        }

    }

}
