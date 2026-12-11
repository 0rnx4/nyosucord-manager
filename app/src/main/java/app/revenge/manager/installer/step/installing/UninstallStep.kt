package app.revenge.manager.installer.step.installing

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import app.revenge.manager.R
import app.revenge.manager.domain.manager.PreferenceManager
import app.revenge.manager.installer.step.Step
import app.revenge.manager.installer.step.StepGroup
import app.revenge.manager.installer.step.StepRunner
import kotlinx.coroutines.delay
import org.koin.core.component.inject

class UninstallStep : Step() {

    private val preferences: PreferenceManager by inject()
    private val context: Context by inject()

    override val group = StepGroup.INSTALLING
    override val nameRes = R.string.step_uninstalling

    override suspend fun run(runner: StepRunner) {
        val pkg = preferences.packageName
        if (pkg == "com.discord") {
            runner.logger.i("Keeping existing app; installing over it")
            return
        }
        if (!isInstalled(pkg)) {
            runner.logger.i("No previous install found")
            return
        }
        runner.logger.i("Removing previous install so the new one starts clean")
        val intent = Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        var waited = 0L
        while (isInstalled(pkg) && waited < 120_000L) {
            delay(500)
            waited += 500
        }
        if (isInstalled(pkg)) {
            runner.logger.i("Previous install kept; continuing over it")
        }
    }

    private fun isInstalled(pkg: String): Boolean = try {
        context.packageManager.getPackageInfo(pkg, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}
