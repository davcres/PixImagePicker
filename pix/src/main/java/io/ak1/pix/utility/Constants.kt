package io.ak1.pix.utility

import android.provider.MediaStore

/**
 * Created By Akshay Sharma on 17,June,2021
 * https://ak1.io
 */
internal const val TAG = "Pix logs"
internal val IMAGE_VIDEO_URI = MediaStore.Files.getContentUri("external")!!
var WIDTH = 0
const val ARG_PARAM_PIX = "param_pix"
internal const val ARG_PARAM_PIX_KEY = "param_pix_key"