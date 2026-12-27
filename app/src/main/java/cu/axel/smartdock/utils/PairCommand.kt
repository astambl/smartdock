package cu.axel.smartdock.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Lets an automation app such as Tasker open an app pair that is already saved on the dock.
 *
 * Broadcast [ACTION] with the extras "code" (the secret code from the settings), "first" and
 * "second" (the package names of the pair's apps, in either order).
 */
object PairCommand {
    const val ACTION = "cu.axel.smartdock.OPEN_PAIR"
    const val EXTRA_CODE = "code"
    const val EXTRA_FIRST = "first"
    const val EXTRA_SECOND = "second"

    const val ENABLED_KEY = "fork_pair_command"
    const val CODE_KEY = "fork_pair_command_code"

    // Letters only: Tasker sends anything that looks like a number as a number, not as text
    private const val LETTERS = "abcdefghijkmnopqrstuvwxyz"
    private const val CODE_LENGTH = 20

    fun isEnabled(context: Context) =
        PreferenceManager.getDefaultSharedPreferences(context).getBoolean(ENABLED_KEY, false)

    /** The secret code, created the first time it's needed */
    fun getCode(context: Context): String =
        PreferenceManager.getDefaultSharedPreferences(context).getString(CODE_KEY, null)
            ?.takeIf { it.isNotEmpty() } ?: newCode(context)

    /** Replaces the secret code, so the old one stops working */
    fun newCode(context: Context): String {
        val random = SecureRandom()
        val code = (1..CODE_LENGTH).map { LETTERS[random.nextInt(LETTERS.length)] }.joinToString("")
        PreferenceManager.getDefaultSharedPreferences(context).edit { putString(CODE_KEY, code) }
        return code
    }

    /** True only if the command is turned on and the intent carries the right code */
    fun isAllowed(context: Context, intent: Intent): Boolean {
        if (intent.action != ACTION || !isEnabled(context)) return false
        val sent = intent.getStringExtra(EXTRA_CODE)?.trim() ?: return false
        return MessageDigest.isEqual(sent.toByteArray(), getCode(context).toByteArray())
    }
}
