package app.revenge.manager.installer.step.patching

import app.revenge.manager.R
import app.revenge.manager.installer.step.Step
import app.revenge.manager.installer.step.StepGroup
import app.revenge.manager.installer.step.StepRunner
import app.revenge.manager.installer.util.Merger
import java.io.File

class MergeSplitsStep(
    private val splitsDir: File,
    val mergedApk: File
) : Step() {

    override val group = StepGroup.PATCHING
    override val nameRes = R.string.step_merge

    override suspend fun run(runner: StepRunner) {
        val splits = splitsDir.listFiles()
            ?.filter { it.isFile && it.extension == "apk" }
            ?.takeIf { it.isNotEmpty() }
            ?: throw Error("Missing APKs from download steps")

        runner.logger.i("Merging ${splits.size} splits from ${splitsDir.absolutePath}")
        Merger.merge(splitsDir, mergedApk)
        runner.logger.i("Merged APK: ${mergedApk.absolutePath} (${mergedApk.length()} bytes)")

        runner.logger.i("Deleting merged splits")
        splitsDir.deleteRecursively()
    }

}
