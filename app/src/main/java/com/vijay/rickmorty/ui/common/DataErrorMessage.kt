package com.vijay.rickmorty.ui.common

import androidx.annotation.StringRes
import com.vijay.rickmorty.R
import com.vijay.rickmorty.domain.util.DataError

/**
 * The domain says WHAT went wrong (DataError). The presentation layer decides HOW to say it.
 * Keeping string resources out of the ViewModel means it stays testable without Android Context,
 * and the text follows the device language automatically.
 */
@StringRes
fun DataError.toMessageRes(): Int = when (this) {
    DataError.NO_INTERNET -> R.string.error_no_internet
    DataError.TIMEOUT -> R.string.error_timeout
    DataError.NOT_FOUND -> R.string.error_not_found
    DataError.SERVER -> R.string.error_server
    DataError.SERIALIZATION -> R.string.error_serialization
    DataError.UNKNOWN -> R.string.error_unknown
}
