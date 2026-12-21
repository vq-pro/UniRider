package quebec.virtualite.commons.android.utils

import android.content.Context
import android.content.Intent
import android.content.Intent.ACTION_VIEW
import android.net.Uri

class UrlUtils
{
    fun isUrl(url: String): Boolean =
        url.startsWith("http://", ignoreCase = true)
            || url.startsWith("https://", ignoreCase = true)

    fun linkTo(context: Context, url: String)
    {
        val intent = Intent(ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }
}