package app.nekoshelf.launcher.ui

import android.content.Context
import coil3.ImageLoader
import coil3.request.crossfade

/**
 * The app's one Coil image loader: no crossfade (no animations on e-ink). Requests should set a target size so big images are
 * decoded downsampled.
 */
object EinkImages {
    @Volatile private var instance: ImageLoader? = null

    fun loader(context: Context): ImageLoader =
        instance ?: synchronized(this) {
            instance ?: ImageLoader.Builder(context.applicationContext)
                .crossfade(false)
                .build()
                .also { instance = it }
        }
}
