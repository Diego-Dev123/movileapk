package com.dogo.klotinecommercemvvm.presentation.util

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume

class ResultingActivityHandler {
    private companion object {
        const val TAG = "CameraDebug"
    }

    private var _callback = mutableStateOf<(@Composable () -> Unit)?>(null)

    /** Abre la cámara del sistema y guarda la foto completa en [output]. `true` si se tomó la foto. */
    suspend fun takePicture(
        output: Uri,
        maxTry: Int = 10,
        millis: Long = 200,
    ): Boolean {
        return request(
            ActivityResultContracts.TakePicture(),
            maxTry,
            millis
        ){
            it.launch(output)
        } ?: false
    }

    /**
     * Toma una foto con la cámara del sistema y devuelve el archivo ya reducido y enderezado,
     * o null si el usuario canceló o la cámara no pudo abrirse.
     * (Antes se usaba TakePicturePreview, que solo entrega una miniatura de baja resolución.)
     */
    suspend fun takePhoto(context: Context): File? {
        val target = try {
            ComposeFileProvider.createPhotoTarget(context)
        } catch (e: Exception) {
            Log.w(TAG, "No se pudo crear el archivo de la foto: ${e.message}")
            return null
        }
        val taken = takePicture(target.uri)
        if (!taken || target.file.length() == 0L) {
            target.file.delete()
            return null
        }
        withContext(Dispatchers.IO) { ComposeFileProvider.shrinkPhoto(target.file) }
        return target.file
    }
    suspend fun getContent(
        type: String,
        maxTry: Int = 10,
        millis: Long = 200,
    ): Uri?{
        return request(
            ActivityResultContracts.GetContent(),
            maxTry,
            millis
        ){
            it.launch(type)
        }
    }

    suspend fun <I, O> request(
        contract: ActivityResultContract<I, O>,
        maxTry: Int = 10,
        millis: Long = 200,
        launcher: (ManagedActivityResultLauncher<I,O>)->Unit
    ): O? =  suspendCancellableCoroutine {coroutine->
        _callback.value = {
            val a = rememberLauncherForActivityResult(
                contract
            ) {
                coroutine.resume(it)
                _callback.value = null
                return@rememberLauncherForActivityResult
            }

            LaunchedEffect(a){
                var tried = 0
                var tryOn = true
                while (tryOn){
                    ++tried
                    delay(millis)
                    try {
                        launcher(a)
                        tryOn = false
                    } catch (e: Exception) {
                        if(tried>maxTry){
                            //antes este fallo se tragaba en silencio y la cámara "no hacía nada"
                            Log.w(TAG, "No se pudo abrir la actividad tras $tried intentos: $e")
                            tryOn = false
                            coroutine.resume(null)
                            _callback.value = null
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun handle() {
        if(_callback.value!=null){
            _callback.value?.invoke()
        }
    }
}
