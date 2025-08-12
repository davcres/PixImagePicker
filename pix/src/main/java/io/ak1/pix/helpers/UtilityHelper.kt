package io.ak1.pix.helpers

import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.util.DisplayMetrics
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updateMargins
import androidx.fragment.app.FragmentActivity
import io.ak1.pix.R

import io.ak1.pix.utility.IMAGE_VIDEO_URI
import io.ak1.pix.utility.PixBindings
import java.io.File

/**
 * Created By Akshay Sharma on 17,June,2021
 * https://ak1.io
 */


fun Context.toDp(px: Float): Float =
    px / (resources.displayMetrics.densityDpi.toFloat() / DisplayMetrics.DENSITY_DEFAULT)

fun Context.toPx(dp: Float): Float =
    dp * (resources.displayMetrics.densityDpi.toFloat() / DisplayMetrics.DENSITY_DEFAULT)


fun View.hide() {
    visibility = View.GONE
}

fun View.show() {
    visibility = View.VISIBLE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun Context.scanPhoto(file: File, callback: ((Uri) -> Unit)? = null){
    MediaScannerConnection.scanFile(
        this,
        arrayOf(file.toString()),
        arrayOf(file.name),
    ) { _, uri ->
        val mainUri = Uri.withAppendedPath(
            IMAGE_VIDEO_URI,
            uri.lastPathSegment
        )
        callback?.invoke(mainUri)
    }}

fun FragmentActivity.setUpMargins(binding: PixBindings) {
    val height =
        if (this@setUpMargins.navigationBarHeight < 50) 0 else this@setUpMargins.navigationBarHeight
    binding.controlsLayout.controlsLayout.updateLayoutParams<ViewGroup.MarginLayoutParams> {
        updateMargins(0, 0, 0, height)
    }
}

fun Context.toast(size: Int) {
    Toast.makeText(
        this, String.format(
            resources.getString(R.string.pix_selection_limiter),
            size
        ), Toast.LENGTH_SHORT
    ).show()
}

fun Context.color(@ColorRes color: Int) = ResourcesCompat.getColor(resources, color, null)