package app.hafiz.quran.ui

import android.os.Build

fun animationsDisabledForTest(): Boolean =
    Build.FINGERPRINT.startsWith("robolectric")
