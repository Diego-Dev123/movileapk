package com.dogo.klotinecommercemvvm.presentation.util

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume

/**
 * Abre la cámara del sistema, la galería o el diálogo de permisos desde un ViewModel y espera el resultado.
 * Los fallos (sin permiso, sin app de cámara, imagen ilegible) se muestran al usuario desde [handle];
 * antes se tragaban en silencio y el botón "no hacía nada".
 */
class ResultingActivityHandler {
    private companion object {
        const val TAG = "CameraDebug"
    }

    /** Imagen elegida en la galería y su copia local, ya reducida y lista para subir. */
    class PickedImage(val uri: Uri, val file: File)

    private var _callback = mutableStateOf<(@Composable () -> Unit)?>(null)
    private val _error = mutableStateOf<String?>(null)
    // motivo por el que no se pudo abrir la última actividad (para elegir el mensaje)
    private var lastLaunchError: Exception? = null

    /** Abre la cámara del sistema y guarda la foto completa en [output]. `true` si la cámara confirmó la foto. */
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
     * o null si el usuario canceló o la cámara no pudo abrirse (en ese caso se avisa al usuario).
     */
    suspend fun takePhoto(context: Context): File? {
        // la cámara del sistema no necesita permiso... salvo que la app lo declare: el lector de QR (zxing) agrega
        // android.permission.CAMERA al manifiesto y entonces Android bloquea la cámara si no está concedido
        if (declaresCameraPermission(context) && !hasCameraPermission(context)) {
            val granted = request(ActivityResultContracts.RequestPermission()) { it.launch(Manifest.permission.CAMERA) } == true
            if (!granted) {
                _error.value = "Permite el acceso a la cámara para tomar la foto (Ajustes > Aplicaciones > permisos)."
                return null
            }
        }
        val target = try {
            withContext(Dispatchers.IO) { ComposeFileProvider.createPhotoTarget(context) }
        } catch (e: Exception) {
            Log.w(TAG, "No se pudo crear el archivo de la foto: ${e.message}")
            _error.value = "No se pudo preparar la foto. Revisa el espacio libre del teléfono."
            return null
        }
        lastLaunchError = null
        val confirmed = takePicture(target.uri)
        // algunas cámaras devuelven "cancelado" aunque guardaron la foto: manda el archivo
        val written = withContext(Dispatchers.IO) { target.file.length() > 0L }
        if (!written) {
            withContext(Dispatchers.IO) { target.file.delete() }
            lastLaunchError?.let { _error.value = launchErrorMessage(it, "la cámara") }
            if (confirmed) _error.value = "La cámara no guardó la foto. Inténtalo de nuevo."
            return null
        }
        withContext(Dispatchers.IO) { ComposeFileProvider.shrinkPhoto(target.file) }
        return target.file
    }

    /** Abre la galería y devuelve la imagen elegida ya copiada y reducida, o null si se canceló o falló. */
    suspend fun pickImage(context: Context): PickedImage? {
        val uri = getContent("image/*") ?: return null
        val file = withContext(Dispatchers.IO) { ComposeFileProvider.createFileFromUri(context, uri) }
        if (file == null || file.length() == 0L) {
            _error.value = "No se pudo leer la imagen seleccionada. Prueba con otra."
            return null
        }
        return PickedImage(uri, file)
    }

    suspend fun getContent(
        type: String,
        maxTry: Int = 10,
        millis: Long = 200,
    ): Uri?{
        lastLaunchError = null
        val result = request(
            ActivityResultContracts.GetContent(),
            maxTry,
            millis
        ){
            it.launch(type)
        }
        if (result == null) lastLaunchError?.let { _error.value = launchErrorMessage(it, "la galería") }
        return result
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
                _callback.value = null
                if (coroutine.isActive) coroutine.resume(it)
                return@rememberLauncherForActivityResult
            }

            LaunchedEffect(a){
                var tried = 0
                while (true){
                    ++tried
                    delay(millis)
                    try {
                        launcher(a)
                        break
                    } catch (e: Exception) {
                        // sin app que lo atienda o bloqueado por permisos: reintentar no lo arregla
                        val permanent = e is ActivityNotFoundException || e is SecurityException
                        if (permanent || tried > maxTry) {
                            Log.w(TAG, "No se pudo abrir la actividad tras $tried intentos: $e")
                            lastLaunchError = e
                            _callback.value = null
                            if (coroutine.isActive) coroutine.resume(null)
                            break
                        }
                    }
                }
            }
        }
        coroutine.invokeOnCancellation { _callback.value = null }
    }

    @Composable
    fun handle() {
        _callback.value?.invoke()
        val messenger = LocalAppMessenger.current
        val error = _error.value
        LaunchedEffect(error) {
            if (error != null) {
                messenger.show(error, MessageType.Error)
                _error.value = null
            }
        }
    }

    private fun launchErrorMessage(e: Exception, what: String): String = when (e) {
        is ActivityNotFoundException -> "No hay una app para abrir $what en este teléfono."
        is SecurityException -> "Permite el acceso a la cámara para tomar la foto (Ajustes > Aplicaciones > permisos)."
        else -> "No se pudo abrir $what. Inténtalo de nuevo."
    }

    private fun hasCameraPermission(context: Context) =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    // se revisa el manifiesto final (con lo que agregan las librerías), no el del proyecto
    private fun declaresCameraPermission(context: Context): Boolean = try {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions?.contains(Manifest.permission.CAMERA) == true
    } catch (e: Exception) {
        true // ante la duda se pide: pedirlo de más no rompe nada
    }
}
