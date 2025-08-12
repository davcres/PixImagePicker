package io.ak1.pix.models

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * Created By Akshay Sharma on 17,June,2021
 * https://ak1.io
 */


internal class PixViewModel : ViewModel() {

    val callResults by lazy { MutableLiveData<Event<MutableSet<Img>>>() }

    private lateinit var options: Options

    fun returnObjects(uri: Uri? = null) {
        val resultSet = if (uri == null) {
            hashSetOf<Img>()
        } else {
            hashSetOf(Img(contentUrl = uri))
        }
        callResults.postValue(Event(resultSet))
    }

    fun setOptions(options: Options) {
        this.options = options
    }
}

open class Event<out T>(private val content: T) {

    var hasBeenHandled = false
        private set // Allow external read but not write

    /**
     * Returns the content and prevents its use again.
     */
    fun getContentIfNotHandledOrReturnNull(): T? {
        return if (hasBeenHandled) {
            null
        } else {
            hasBeenHandled = true
            content
        }
    }
}
