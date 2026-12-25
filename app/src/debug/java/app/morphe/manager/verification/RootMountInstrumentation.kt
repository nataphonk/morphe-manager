package app.morphe.manager.verification

import android.app.Activity
import android.app.Instrumentation
import android.os.Bundle
import android.os.SystemClock
import app.morphe.manager.domain.installer.RootInstaller
import kotlinx.coroutines.runBlocking
import org.koin.core.context.GlobalContext

class RootMountInstrumentation : Instrumentation() {
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        start()
    }

    override fun onStart() {
        val result = Bundle()
        try {
            runBlocking {
                val installer = GlobalContext.get().get<RootInstaller>()
                check(installer.execute("id -u").out.singleOrNull() == "0") {
                    "The debug manager has not been granted root"
                }

                val startedAt = SystemClock.elapsedRealtime()
                installer.mount("com.facebook.katana")
                result.putLong("mount_wall_ms", SystemClock.elapsedRealtime() - startedAt)
            }
            finish(Activity.RESULT_OK, result)
        } catch (error: Exception) {
            result.putString("error", error.stackTraceToString())
            finish(Activity.RESULT_CANCELED, result)
        }
    }
}
