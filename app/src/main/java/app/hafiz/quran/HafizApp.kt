package app.hafiz.quran

import android.app.Application
import app.hafiz.quran.data.AppDatabase

class HafizApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.get(this) }
}
