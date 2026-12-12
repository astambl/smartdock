package cu.axel.smartdock.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserManager
import cu.axel.smartdock.models.App
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Dock folders, kept in their own file. Each folder's position on the dock is a
 * "folder:<id> 0" line in the dock's pinned list, so it can be moved like an app.
 */
object FolderStore {
    class Folder(
        val id: String,
        var name: String,
        var color: Int,
        var emoji: String,
        /** Each entry is "packageName|userSerial|component" (component may be empty) */
        val entries: MutableList<String>
    ) {
        val key get() = "folder:$id"
    }

    /** Colours offered for folders: name to colour */
    val colors = listOf(
        "Grey" to 0xFF4A4A4A.toInt(),
        "Blue" to 0xFF3B6FD4.toInt(),
        "Green" to 0xFF2E9E5B.toInt(),
        "Orange" to 0xFFE0782F.toInt(),
        "Red" to 0xFFD04545.toInt(),
        "Purple" to 0xFF8A56C8.toInt(),
        "Teal" to 0xFF1E9AA0.toInt(),
        "Pink" to 0xFFD0558F.toInt()
    )

    private fun file(context: Context) = File(context.filesDir, "dock_folders.json")

    fun read(context: Context): MutableList<Folder> {
        val result = ArrayList<Folder>()
        val f = file(context)
        if (!f.exists()) return result
        try {
            val array = JSONObject(f.readText()).getJSONArray("folders")
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                val entries = ArrayList<String>()
                val e = o.getJSONArray("apps")
                for (j in 0 until e.length()) entries.add(e.getString(j))
                result.add(
                    Folder(
                        o.getString("id"), o.optString("name", "Folder"),
                        o.optInt("color", colors[0].second), o.optString("emoji", ""), entries
                    )
                )
            }
        } catch (_: Exception) {
        }
        return result
    }

    fun write(context: Context, folders: List<Folder>) {
        val array = JSONArray()
        for (folder in folders) {
            val o = JSONObject()
            o.put("id", folder.id)
            o.put("name", folder.name)
            o.put("color", folder.color)
            o.put("emoji", folder.emoji)
            o.put("apps", JSONArray(folder.entries))
            array.put(o)
        }
        file(context).writeText(JSONObject().put("folders", array).toString())
    }

    fun entryFor(context: Context, app: App): String {
        val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
        return "${app.packageName}|${userManager.getSerialNumberForUser(app.userHandle)}|" +
                (app.componentName?.flattenToString() ?: "")
    }

    /** The app an entry refers to, or null if it's no longer installed */
    fun resolve(context: Context, entry: String): App? {
        val parts = entry.split("|")
        val packageName = parts.getOrNull(0) ?: return null
        val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        val user = parts.getOrNull(1)?.toLongOrNull()
            ?.let { userManager.getUserForSerialNumber(it) } ?: return null
        val component = parts.getOrNull(2)?.takeIf { it.isNotEmpty() }
            ?.let { ComponentName.unflattenFromString(it) }
        val list = try {
            launcherApps.getActivityList(packageName, user)
        } catch (_: Exception) {
            return null
        }
        val info = list.firstOrNull { component != null && it.componentName == component }
            ?: list.firstOrNull() ?: return null
        return App(info.label.toString(), packageName, info.getBadgedIcon(0), info.componentName, info.user)
    }

    fun sameApp(context: Context, entry: String, app: App) = entry == entryFor(context, app) ||
            entry.substringBeforeLast("|") == entryFor(context, app).substringBeforeLast("|") &&
            entry.endsWith("|")

    /** Adds the folder's place to the dock's pinned list */
    fun addToDock(context: Context, folder: Folder) {
        File(context.filesDir, AppUtils.DOCK_PINNED_LIST).appendText("${folder.key} 0\n")
    }

    /** Removes a folder; its apps are pinned back on the dock so nothing goes missing */
    fun delete(context: Context, folder: Folder) {
        val folders = read(context)
        folders.removeAll { it.id == folder.id }
        write(context, folders)
        AppUtils.unpinApp(context, folder.key, AppUtils.DOCK_PINNED_LIST)
        for (entry in folder.entries) {
            val app = resolve(context, entry) ?: continue
            if (!AppUtils.isPinned(context, app, AppUtils.DOCK_PINNED_LIST))
                AppUtils.pinApp(context, app, AppUtils.DOCK_PINNED_LIST)
        }
    }
}
