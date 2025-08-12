package io.ak1.pix.helpers

import io.ak1.pix.adapters.InstantImageAdapter
import io.ak1.pix.adapters.MainImageAdapter

/**
 * Created By Akshay Sharma on 17,June,2021
 * https://ak1.io
 */

// TODO: 18/06/21 if possible include in fragment class
internal lateinit var instantImageAdapter: InstantImageAdapter
internal lateinit var mainImageAdapter: MainImageAdapter

fun Int.selection(b: Boolean) {
    instantImageAdapter.select(b, this)
    mainImageAdapter.select(b, this)
}
