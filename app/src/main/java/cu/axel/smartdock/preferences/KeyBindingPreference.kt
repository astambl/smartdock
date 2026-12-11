package cu.axel.smartdock.preferences

import android.content.Context
import android.util.AttributeSet
import android.view.KeyEvent
import android.widget.Toast
import androidx.core.content.edit
import androidx.preference.Preference
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import cu.axel.smartdock.R

/**
 * Records a button or key combination. Stored as "modifierMask:keyCode", where the mask
 * is 1 = Alt, 2 = Ctrl, 4 = Shift, 8 = Meta. Empty means no key is set.
 */
class KeyBindingPreference(private val context: Context, attrs: AttributeSet?) :
    Preference(context, attrs) {

    override fun onAttached() {
        updateSummary()
    }

    private fun updateSummary() {
        val value = sharedPreferences?.getString(key, "") ?: ""
        summary = if (value.isEmpty()) context.getString(R.string.fork_key_not_set)
        else describe(value)
    }

    override fun onClick() {
        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setMessage(R.string.fork_key_press_now)
            .setNeutralButton(R.string.fork_key_clear) { _, _ ->
                sharedPreferences!!.edit { putString(key, "") }
                updateSummary()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .create()
        dialog.setOnKeyListener { d, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            // Back still closes the dialog; lone modifier keys wait for the main key
            if (keyCode == KeyEvent.KEYCODE_BACK) return@setOnKeyListener false
            if (KeyEvent.isModifierKey(keyCode)) return@setOnKeyListener true
            val mask = modifierMask(event)
            if (mask == 0 && event.isPrintingKey) {
                Toast.makeText(context, R.string.fork_key_needs_modifier, Toast.LENGTH_LONG).show()
                return@setOnKeyListener true
            }
            val value = "$mask:$keyCode"
            sharedPreferences!!.edit { putString(key, value) }
            updateSummary()
            d.dismiss()
            true
        }
        dialog.show()
    }

    companion object {
        fun modifierMask(event: KeyEvent): Int {
            var mask = 0
            if (event.isAltPressed) mask = mask or 1
            if (event.isCtrlPressed) mask = mask or 2
            if (event.isShiftPressed) mask = mask or 4
            if (event.isMetaPressed) mask = mask or 8
            return mask
        }

        /** True when the key event is the recorded button or combination */
        fun matches(value: String?, event: KeyEvent): Boolean {
            if (value.isNullOrEmpty()) return false
            val parts = value.split(":")
            val mask = parts.getOrNull(0)?.toIntOrNull() ?: return false
            val keyCode = parts.getOrNull(1)?.toIntOrNull() ?: return false
            return event.keyCode == keyCode && modifierMask(event) == mask
        }

        fun describe(value: String): String {
            val parts = value.split(":")
            val mask = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val keyCode = parts.getOrNull(1)?.toIntOrNull() ?: return value
            val names = ArrayList<String>()
            if (mask and 2 != 0) names.add("Ctrl")
            if (mask and 1 != 0) names.add("Alt")
            if (mask and 4 != 0) names.add("Shift")
            if (mask and 8 != 0) names.add("Meta")
            names.add(
                KeyEvent.keyCodeToString(keyCode).removePrefix("KEYCODE_").replace('_', ' ')
                    .lowercase().replaceFirstChar { it.uppercase() }
            )
            return names.joinToString("+")
        }
    }
}
