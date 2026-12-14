package com.takeruf.perapplocale.ui

import android.text.BidiFormatter

/** Keep endonyms and BCP 47 codes in their own direction inside localized sentences. */
internal fun bidiWrap(text: String): String = BidiFormatter.getInstance().unicodeWrap(text)
