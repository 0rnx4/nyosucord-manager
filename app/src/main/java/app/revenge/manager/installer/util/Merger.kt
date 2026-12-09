package app.revenge.manager.installer.util

import com.reandroid.apkeditor.Main
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object Merger {

    suspend fun merge(inputDir: File, outputFile: File) {
        withContext(Dispatchers.IO) {
            val exitCode = Main.execute(
                arrayOf(
                    "m",
                    "-i",
                    inputDir.absolutePath,
                    "-o",
                    outputFile.absolutePath
                )
            )

            if (exitCode != 0) {
                throw IllegalStateException("APKEditor merge failed with exit code $exitCode")
            }

            if (!outputFile.exists() || outputFile.length() == 0L) {
                throw IllegalStateException("APKEditor merge produced no output")
            }
        }
    }

}
