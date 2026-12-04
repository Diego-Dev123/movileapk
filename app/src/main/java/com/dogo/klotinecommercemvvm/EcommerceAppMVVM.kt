package com.dogo.klotinecommercemvvm

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class EcommerceAppMVVM: Application(), SingletonImageLoader.Factory {

    //el ImageLoader (cachés, cliente HTTP, logs) se construye en ImageModule
    @Inject lateinit var imageLoader: Lazy<ImageLoader>

    override fun newImageLoader(context: PlatformContext): ImageLoader = imageLoader.get()
}
