package phantom.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Root [Application]. Hilt generates the DI container here; everything else
 * (repositories, ViewModels, WorkManager workers) is wired through constructor
 * injection rather than through this class.
 */
@HiltAndroidApp
class PhantomApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
