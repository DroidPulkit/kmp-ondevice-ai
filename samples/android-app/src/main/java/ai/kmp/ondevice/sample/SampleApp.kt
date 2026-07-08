package ai.kmp.ondevice.sample

import android.app.Application
import ai.kmp.ondevice.inference.OnDeviceAi

class SampleApp : Application() {
    override fun onCreate() {
        super.onCreate()
        OnDeviceAi.install(this)
    }
}
