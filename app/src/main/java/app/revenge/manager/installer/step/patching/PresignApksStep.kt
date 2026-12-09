package app.revenge.manager.installer.step.patching

import android.os.Build
import com.github.diamondminer88.zip.ZipCompression
import com.github.diamondminer88.zip.ZipReader
import com.github.diamondminer88.zip.ZipWriter
import app.revenge.manager.R
import app.revenge.manager.installer.step.Step
import app.revenge.manager.installer.step.StepGroup
import app.revenge.manager.installer.step.StepRunner
import app.revenge.manager.installer.util.Signer
import java.io.File

class PresignApksStep(
    private val signedDir: File
) : Step() {

    override val group = StepGroup.PATCHING
    override val nameRes = R.string.step_signing

    override suspend fun run(runner: StepRunner) {
        val apk = runner.getCompletedStep<MergeSplitsStep>().mergedApk

        runner.logger.i("Creating dir for signed apks: ${signedDir.absolutePath}")
        signedDir.mkdirs()

        if (Build.VERSION.SDK_INT >= 30) {
            runner.logger.i("Byte aligning ${apk.name}")
            val bytes = ZipReader(apk).use {
                if (it.entryNames.contains("resources.arsc")) {
                    it.openEntry("resources.arsc")?.read()
                } else {
                    null
                }
            }

            if (bytes != null) {
                ZipWriter(apk, true).use {
                    runner.logger.i("Removing old resources.arsc")
                    it.deleteEntry("resources.arsc", true)

                    runner.logger.i("Adding aligned resources.arsc")
                    it.writeEntry("resources.arsc", bytes, ZipCompression.NONE, 4096)
                }
            }
        }

        runner.logger.i("Signing ${apk.name}")
        Signer.signApk(apk, File(signedDir, apk.name))
    }

}
