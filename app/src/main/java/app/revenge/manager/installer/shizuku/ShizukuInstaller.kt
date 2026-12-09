package app.revenge.manager.installer.shizuku

import android.content.Context
import app.revenge.manager.R
import app.revenge.manager.domain.manager.InstallManager
import app.revenge.manager.domain.manager.PreferenceManager
import app.revenge.manager.installer.Installer
import app.revenge.manager.utils.showToast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import rikka.shizuku.Shizuku
import java.io.File

class ShizukuInstaller(private val context: Context) : Installer, KoinComponent {

    val installManager: InstallManager by inject()
    private val preferences: PreferenceManager by inject()

    override suspend fun installApks(silent: Boolean, vararg apks: File) {
        if (!ShizukuPermissions.waitShizukuPermissions()) {
            withContext(Dispatchers.Main) {
                context.showToast(R.string.msg_shizuku_denied, short = false)
            }

            throw Error("Failed to install due to missing Shizuku permissions")
        }

        val sessionTempDir = File("/data/local/tmp", "nyosucord-${System.currentTimeMillis()}")
        val copiedApks = mutableListOf<File>()

        // Copy each split to an isolated temp dir
        try {
            executeShellCommand("mkdir -p ${shellQuote(sessionTempDir.absolutePath)}")
            apks.forEachIndexed { index, apk ->
                val dest = File(sessionTempDir, "split_${index}_${apk.name}")
                val copyCommand = "cp ${shellQuote(apk.absolutePath)} ${shellQuote(dest.absolutePath)}"
                executeShellCommand(copyCommand)
                copiedApks.add(dest)
            }

            val flags = if (preferences.allowDowngrade) "-r -d" else "-r"
            val installCommand = "pm install $flags ${copiedApks.joinToString(" ") { shellQuote(it.absolutePath) }}"
            executeShellCommand(installCommand)

            installManager.getInstalled()
        } finally {
            runCatching { executeShellCommand("rm -rf ${shellQuote(sessionTempDir.absolutePath)}") }
        }
    }

    private fun shellQuote(arg: String): String = "'${arg.replace("'", "'\\''")}'"

    private fun executeShellCommand(command: String): String {
        @Suppress("DEPRECATION")
        val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)

        val output = process.inputStream.bufferedReader().use { it.readText().trim() }
        val errorStr = process.errorStream.bufferedReader().use { it.readText().trim() }
        val exitCode = process.waitFor()
        if (exitCode != 0) {
            throw RuntimeException("Failed to execute $command (exit=$exitCode):\n\n${errorStr.ifBlank { output }}")
        }

        return output
    }

}
