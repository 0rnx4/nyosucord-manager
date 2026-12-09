package app.revenge.manager.installer.shizuku

import android.content.pm.PackageManager
import kotlinx.coroutines.suspendCancellableCoroutine
import rikka.shizuku.Shizuku
import rikka.shizuku.Shizuku.OnRequestPermissionResultListener
import kotlin.coroutines.resume

object ShizukuPermissions {

    private const val REQUEST_CODE = 1

    suspend fun waitShizukuPermissions(): Boolean {
        if (!Shizuku.pingBinder()) return false
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) return true

        return suspendCancellableCoroutine { cont ->
            lateinit var listener: OnRequestPermissionResultListener
            listener = OnRequestPermissionResultListener { requestCode, grantResult ->
                if (requestCode != REQUEST_CODE) return@OnRequestPermissionResultListener
                Shizuku.removeRequestPermissionResultListener(listener)
                if (cont.isActive) {
                    cont.resume(grantResult == PackageManager.PERMISSION_GRANTED)
                }
            }
            cont.invokeOnCancellation {
                runCatching { Shizuku.removeRequestPermissionResultListener(listener) }
            }
            Shizuku.addRequestPermissionResultListener(listener)
            Shizuku.requestPermission(REQUEST_CODE)
        }
    }

}
