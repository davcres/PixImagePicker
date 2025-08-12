package io.ak1.pix.models

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Parcelable

import kotlinx.parcelize.Parcelize
import java.util.*

/**
 * Created By Akshay Sharma on 17,June,2021
 * https://ak1.io
 */
@SuppressLint("ParcelCreator")
@Parcelize
data class Img(
    var headerDate: String = "",
    var contentUrl: Uri = Uri.EMPTY,
    var scrollerDate: String = ""
) : Parcelable

@SuppressLint("ParcelCreator")
@Parcelize
class Options : Parcelable {
    var ratio = Ratio.RATIO_AUTO
    var path = "Pix/Camera"
    var isFrontFacing = false
    var flash = Flash.Auto
    var preSelectedUrls = ArrayList<Uri>()
}

@Parcelize
enum class Flash : Parcelable {
    Disabled, On, Off, Auto
}

@Parcelize
enum class Ratio : Parcelable {
    RATIO_4_3, RATIO_16_9, RATIO_AUTO
}
