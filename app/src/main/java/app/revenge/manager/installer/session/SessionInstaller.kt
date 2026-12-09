package app.revenge.manager.installer.session

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller.SessionParams
import android.content.pm.PackageManager
import android.os.Build
import app.revenge.manager.installer.Installer
import java.io.File

internal class SessionInstaller(private val context: Context) : Installer {

    private val packageManager: PackageManager = context.packageManager

    override suspend fun installApks(silent: Boolean, vararg apks: File) {
        val totalSize = apks.sumOf { it.length() }
        val params = SessionParams(SessionParams.MODE_FULL_INSTALL).apply {
            if (totalSize > 0L) setSize(totalSize)
            if (Build.VERSION.SDK_INT >= 31) {
                setInstallScenario(PackageManager.INSTALL_SCENARIO_FAST)

                if (silent) {
                    setRequireUserAction(SessionParams.USER_ACTION_NOT_REQUIRED)
                }
            }
        }

        val packageInstaller = packageManager.packageInstaller
        val sessionId = packageInstaller.createSession(params)
        val session = packageInstaller.openSession(sessionId)

        try {
            apks.forEachIndexed { index, apk ->
                session.openWrite("split_${index}_${apk.name}", 0, apk.length()).use { out ->
                    apk.inputStream().use { input ->
                        input.copyTo(out)
                    }
                    session.fsync(out)
                }
            }

            val callbackIntent = Intent(context, InstallService::class.java).apply {
                action = "revenge.actions.ACTION_INSTALL"
            }

            @SuppressLint("UnspecifiedImmutableFlag")
            val contentIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.getService(
                    context,
                    1,
                    callbackIntent,
                    PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            } else {
                PendingIntent.getService(context, 1, callbackIntent, PendingIntent.FLAG_UPDATE_CURRENT)
            }

            session.commit(contentIntent.intentSender)
        } catch (t: Throwable) {
            runCatching { session.abandon() }
            throw t
        } finally {
            session.close()
        }
    }
}