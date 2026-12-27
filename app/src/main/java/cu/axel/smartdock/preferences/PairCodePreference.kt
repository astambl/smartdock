package cu.axel.smartdock.preferences

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import android.util.AttributeSet
import androidx.preference.Preference
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import cu.axel.smartdock.R
import cu.axel.smartdock.utils.PairCommand

/** Shows the secret code for the "open pair" command, to copy it or replace it */
class PairCodePreference(private val context: Context, attrs: AttributeSet?) :
    Preference(context, attrs) {

    override fun onClick() = showCode(PairCommand.getCode(context))

    private fun showCode(code: String) {
        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setMessage(context.getString(R.string.fork_pair_code_message, code))
            .setPositiveButton(R.string.fork_pair_code_copy) { _, _ -> copy(code) }
            .setNeutralButton(R.string.fork_pair_code_new) { _, _ ->
                showCode(PairCommand.newCode(context))
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun copy(code: String) {
        val clip = ClipData.newPlainText(title, code)
        // Keeps the code out of the clipboard preview
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        context.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
    }
}
