package com.nammametro.sahaya

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.nammametro.sahaya.data.local.db.MetroGraphSeeder
import javax.inject.Inject

@HiltAndroidApp
class NammaMetroApp : Application() {

    @Inject lateinit var seeder: MetroGraphSeeder

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            seeder.seedIfEmpty()
        }
    }
}
