// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import java.net.URLEncoder

const val STILL_REPO_URL = "https://github.com/hammer1900/done-launcher"
const val DISCORD_URL = "https://discord.gg/gUpTwwxfSu"
const val OPEN_METEO_URL = "https://open-meteo.com/"
private const val FEEDBACK_ADDRESS = "ali84908@gmail.com"

fun isHttpsLink(url: String): Boolean = url.startsWith("https://") && url.length > "https://".length

fun feedbackMailtoUri(subject: String): String =
    "mailto:$FEEDBACK_ADDRESS?subject=" +
        URLEncoder.encode(subject, "UTF-8").replace("+", "%20")

/**
 * Opens an external https link without package preflight queries. Returns false
 * when the target URL is rejected or no external app can handle it.
 */
fun openHttpsLink(context: Context, url: String): Boolean {
    if (!isHttpsLink(url)) return false
    return try {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}

/** Hands a feedback/thanks mail draft to the phone's mail app. No UI address text. */
fun openFeedbackMail(context: Context, subject: String): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_SENDTO, feedbackMailtoUri(subject).toUri())
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
