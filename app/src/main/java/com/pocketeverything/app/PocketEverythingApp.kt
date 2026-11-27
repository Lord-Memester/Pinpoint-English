package com.pocketeverything.app

import android.app.Application
import com.pocketeverything.app.di.AppContainer
import com.pocketeverything.app.indexer.IncrementalSyncWorker
import com.pocketeverything.app.picker.PinpointDocumentsProvider
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.topjohnwu.superuser.Shell

class PocketEverythingApp : Application() {

    @Volatile
    private var _container: AppContainer? = null

    val container: AppContainer
        get() = _container ?: synchronized(this) {
            _container ?: AppContainer(this).also { _container = it }
        }

    override fun onCreate() {
        super.onCreate()
        Shell.enableVerboseLogging = BuildConfig.DEBUG
        Shell.setDefaultBuilder(
            Shell.Builder.create()
                .setFlags(Shell.FLAG_MOUNT_MASTER)
                .setTimeout(10)
        )
        PDFBoxResourceLoader.init(applicationContext)

        val initialized = container
        IncrementalSyncWorker.schedule(this)
        if (initialized.settingsRepository.settings.value.systemFilePickerEnabled) {
            PinpointDocumentsProvider.notifyRootsChanged(this)
        }
    }
}
