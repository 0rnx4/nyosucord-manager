package app.revenge.manager.installer.step.download

import androidx.compose.runtime.Stable
import app.revenge.manager.R
import app.revenge.manager.installer.step.StepRunner
import app.revenge.manager.installer.step.download.base.DownloadStep
import java.io.File

@Stable
class DownloadModStep(
    workingDir: File
): DownloadStep() {

    override val nameRes = R.string.step_dl_mod

    override val downloadFullUrl: String = "https://github.com/0rnx4/nyosucord-module/releases/latest/download/module.apk"
    override val destination = preferenceManager.moduleLocation
    override val workingCopy = workingDir.resolve("xposed.apk")

    override suspend fun run(runner: StepRunner) {
        destination.delete()
        super.run(runner)
    }

}
