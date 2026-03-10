package org.example.project.util

import java.util.Locale

actual fun Double.format(digits: Int): String {
    return String.format(Locale.getDefault(), "%.${digits}f", this)
}