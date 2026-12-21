package quebec.virtualite.commons.android.utils

import android.content.Context
import android.webkit.MimeTypeMap
import java.io.File

class FileUtils
{
    fun deleteFile(context: Context, filename: String): Boolean
    {
        return File(context.filesDir, filename)
            .delete()
    }

    fun doesFileExist(context: Context, filename: String): Boolean
    {
        val file = File(context.filesDir, filename)
        return file.exists() && file.isFile
    }

    fun fileExtension(filename: String): String =
        when
        {
            filename.endsWith(".yml") -> "yml"
            filename.endsWith(".yaml") -> "yaml"
            else -> MimeTypeMap.getFileExtensionFromUrl(filename) ?: "txt"
        }

    fun readFile(context: Context, filename: String): String?
    {
        val file = File(context.filesDir, filename)
        return if (file.exists()) file.readText() else null
    }

    fun writeFile(context: Context, filename: String, content: String)
    {
        File(context.filesDir, filename)
            .writeText(content)
    }
}