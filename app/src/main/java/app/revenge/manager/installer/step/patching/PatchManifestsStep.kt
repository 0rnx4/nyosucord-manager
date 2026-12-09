package app.revenge.manager.installer.step.patching

import com.github.diamondminer88.zip.ZipReader
import com.github.diamondminer88.zip.ZipWriter
import app.revenge.manager.R
import app.revenge.manager.domain.manager.PreferenceManager
import app.revenge.manager.installer.step.Step
import app.revenge.manager.installer.step.StepGroup
import app.revenge.manager.installer.step.StepRunner
import app.revenge.manager.installer.util.ManifestPatcher
import org.koin.core.component.inject

class PatchManifestsStep : Step() {

    private val preferences: PreferenceManager by inject()

    override val group = StepGroup.PATCHING
    override val nameRes = R.string.step_patch_manifests

    override suspend fun run(runner: StepRunner) {
        val apk = runner.getCompletedStep<MergeSplitsStep>().mergedApk

        runner.logger.i("Reading AndroidManifest.xml from ${apk.name}")
        val manifest = ZipReader(apk)
            .use { zip -> zip.openEntry("AndroidManifest.xml")?.read() }
            ?: throw IllegalStateException("No manifest in ${apk.name}")

        ZipWriter(apk, true).use { zip ->
            runner.logger.i("Changing package and app name in ${apk.name}")
            val patchedManifestBytes = ManifestPatcher.patchManifest(
                manifestBytes = manifest,
                packageName = preferences.packageName,
                appName = preferences.appName,
                debuggable = preferences.debuggable,
            )

            runner.logger.i("Deleting old AndroidManifest.xml in ${apk.name}")
            zip.deleteEntry("AndroidManifest.xml", /* fillVoid = */ true)

            runner.logger.i("Adding patched AndroidManifest.xml in ${apk.name}")
            zip.writeEntry("AndroidManifest.xml", patchedManifestBytes)
        }
    }

}
