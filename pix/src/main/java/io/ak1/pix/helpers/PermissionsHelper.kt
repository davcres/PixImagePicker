package io.ak1.pix.helpers

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import io.ak1.pix.models.Options

/**
 * Created By Akshay Sharma on 17,June,2021
 * https://ak1.io
 */

private val REQUIRED_PERMISSIONS_CAMERA =
    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
        arrayOf(
            Manifest.permission.CAMERA,
        )
    } else {
        arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
        )
    }

// TODO: 20/06/21 call onBackPressed() method if any permission is denied
fun ActivityResultLauncher<Array<String>>.permissionsFilter(
    fragmentActivity: FragmentActivity,
    options: Options,
    callback: () -> Unit
) {
    if (fragmentActivity.allPermissionsGranted()) {
        callback()
    } else {
        this.launch(REQUIRED_PERMISSIONS_CAMERA)
    }
}

private fun Activity.allPermissionsGranted() =
    REQUIRED_PERMISSIONS_CAMERA.all {
        val check = ContextCompat.checkSelfPermission(
            this, it
        ) == PackageManager.PERMISSION_GRANTED
        check
    }