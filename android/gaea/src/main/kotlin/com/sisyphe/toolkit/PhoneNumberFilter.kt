package com.sisyphe.toolkit

import android.text.InputFilter
import android.text.Spanned

class PhoneNumberFilter : InputFilter {

    override fun filter(source: CharSequence, start: Int, end: Int, dest: Spanned, dstart: Int, dend: Int): CharSequence? {
        val formatStringBuilder = StringBuilder()
        return if (source.isEmpty()) {
            null
        } else {
            formatStringBuilder.append(source)
            if (2 == dest.length || 7 == dest.length) {
                formatStringBuilder.append(" ")
            }
            formatStringBuilder
        }
    }

}