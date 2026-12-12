package cu.axel.smartdock.preferences

import android.content.Context
import android.util.AttributeSet
import android.widget.EditText
import android.widget.FrameLayout
import androidx.core.content.edit
import androidx.preference.Preference
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import cu.axel.smartdock.R
import cu.axel.smartdock.utils.FolderStore
import cu.axel.smartdock.utils.Utils

/** Lists dock folders and lets you rename, recolour, set an emoji or delete each one */
class FolderManagerPreference(private val context: Context, attrs: AttributeSet?) :
    Preference(context, attrs) {

    override fun onClick() {
        val folders = FolderStore.read(context)
        if (folders.isEmpty()) {
            MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(R.string.fork_no_folders)
                .setPositiveButton(android.R.string.ok, null)
                .show()
            return
        }
        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setItems(folders.map { "${it.name}  (${it.entries.size})" }.toTypedArray()) { _, i ->
                editFolder(folders[i].id)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun editFolder(id: String) {
        val folder = FolderStore.read(context).firstOrNull { it.id == id } ?: return
        val options = arrayOf(
            context.getString(R.string.fork_rename_folder),
            context.getString(R.string.fork_folder_colour),
            context.getString(R.string.fork_folder_emoji),
            context.getString(R.string.fork_delete_folder)
        )
        MaterialAlertDialogBuilder(context)
            .setTitle(folder.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> askText(folder.name, R.string.fork_rename_folder) { text ->
                        if (text.isNotBlank()) update(id) { it.name = text.trim() }
                    }

                    1 -> MaterialAlertDialogBuilder(context)
                        .setTitle(R.string.fork_folder_colour)
                        .setItems(FolderStore.colors.map { it.first }.toTypedArray()) { _, c ->
                            update(id) { it.color = FolderStore.colors[c].second }
                        }.show()

                    2 -> askText(folder.emoji, R.string.fork_folder_emoji) { text ->
                        // Keep it to one emoji or a couple of letters so it fits the icon
                        update(id) { it.emoji = text.trim().take(2) }
                    }

                    3 -> {
                        FolderStore.delete(context, folder)
                        notifyDock()
                    }
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun askText(initial: String, titleRes: Int, onDone: (String) -> Unit) {
        val input = EditText(context).apply {
            setText(initial)
            setSelection(text.length)
            isSingleLine = true
        }
        val frame = FrameLayout(context).apply {
            val pad = Utils.dpToPx(context, 20)
            setPadding(pad, Utils.dpToPx(context, 8), pad, 0)
            addView(input)
        }
        val builder = MaterialAlertDialogBuilder(context)
            .setTitle(titleRes)
            .setView(frame)
            .setPositiveButton(android.R.string.ok) { _, _ -> onDone(input.text.toString()) }
            .setNegativeButton(android.R.string.cancel, null)
        if (titleRes == R.string.fork_folder_emoji)
            builder.setMessage(R.string.fork_folder_emoji_hint)
        builder.show()
    }

    private fun update(id: String, change: (FolderStore.Folder) -> Unit) {
        val folders = FolderStore.read(context)
        folders.firstOrNull { it.id == id }?.let(change)
        FolderStore.write(context, folders)
        notifyDock()
    }

    /** The dock reloads when any "fork_" setting changes */
    private fun notifyDock() {
        sharedPreferences?.edit { putLong("fork_folders_changed", System.currentTimeMillis()) }
    }
}
