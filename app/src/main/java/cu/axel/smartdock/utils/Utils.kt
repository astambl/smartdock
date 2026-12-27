package cu.axel.smartdock.utils

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.net.Uri
import android.view.Display
import android.view.WindowManager
import android.widget.Toast
import androidx.core.content.edit
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri
import androidx.preference.PreferenceManager
import cu.axel.smartdock.R
import java.io.BufferedReader
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date

object Utils {
    var shouldPlayChargeComplete = false
    var startupTime: Long = 0

    fun toggleBuiltinNavigation(editor: SharedPreferences.Editor, value: Boolean) {
        editor.putBoolean("enable_nav_back", value)
        editor.putBoolean("enable_nav_home", value)
        editor.putBoolean("enable_nav_recents", value)
        editor.commit()
    }

    fun dpToPx(context: Context, dp: Int): Int {
        return (dp * context.resources.displayMetrics.density + 0.5f).toInt()
    }

    fun getCircularBitmap(bitmap: Bitmap?): Bitmap? {
        if (bitmap == null) return null

        //Copy the bitmap to avoid software rendering issues
        val bitmapCopy = bitmap.copy(Bitmap.Config.ARGB_8888, false)
        bitmap.recycle()
        val result =
            createBitmap(bitmapCopy.width, bitmapCopy.height)
        val canvas = Canvas(result)
        val color = -0xbdbdbe
        val paint = Paint()
        val rect = Rect(0, 0, bitmapCopy.width, bitmapCopy.height)
        paint.isAntiAlias = true
        canvas.drawARGB(0, 0, 0, 0)
        paint.color = color
        canvas.drawCircle(
            (bitmapCopy.width / 2).toFloat(),
            (bitmapCopy.height / 2).toFloat(),
            (bitmap.width / 2).toFloat(),
            paint
        )
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(bitmapCopy, rect, rect, paint)
        bitmapCopy.recycle()
        return result
    }

    fun getBitmapFromUri(context: Context, uri: Uri): Bitmap? {
        var bitmap: Bitmap? = null
        val contentResolver = context.contentResolver
        try {
            val source = ImageDecoder.createSource(contentResolver, uri)
            bitmap = ImageDecoder.decodeBitmap(source)
        } catch (_: Exception) {
        }
        return bitmap
    }

    fun getBatteryDrawable(level: Int, plugged: Boolean): Int {
        if (plugged) {
            when (level) {
                0 -> return R.drawable.battery_charging_empty
                in 1..29 -> return R.drawable.battery_charging_20
                in 30..49 -> return R.drawable.battery_charging_30
                in 50..59 -> return R.drawable.battery_charging_50
                in 60..79 -> return R.drawable.battery_charging_60
                in 80..89 -> return R.drawable.battery_charging_80
                in 90..99 -> return R.drawable.battery_charging_90
                100 -> return R.drawable.battery_charging_full
            }
        } else {
            when (level) {
                0 -> return R.drawable.battery_empty
                in 1..29 -> return R.drawable.battery_20
                in 30..49 -> return R.drawable.battery_30
                in 50..59 -> return R.drawable.battery_50
                in 60..79 -> return R.drawable.battery_60
                in 80..89 -> return R.drawable.battery_80
                in 90..99 -> return R.drawable.battery_90
                100 -> return R.drawable.battery_full
            }
        }
        return R.drawable.battery_empty
    }

    fun saveLog(context: Context, name: String, log: String) {
        try {
            val fw = FileWriter(
                File(context.getExternalFilesDir(null), name + "_" + currentDateString + ".log")
            )
            fw.write(log)
            fw.close()
        } catch (_: IOException) {
        }
    }

    fun makeWindowParams(
        width: Int, height: Int, context: Context,
        secondary: Boolean = false,
        accessibilityWindow: Boolean = false
    ): WindowManager.LayoutParams {
        val displayId =
            if (secondary) DeviceUtils.getSecondaryDisplay(context).displayId else Display.DEFAULT_DISPLAY
        val displayWidth = DeviceUtils.getDisplayBounds(context, displayId).width()
        val displayHeight = DeviceUtils.getDisplayBounds(context, displayId).height()
        val layoutParams = WindowManager.LayoutParams()
        layoutParams.format = PixelFormat.TRANSLUCENT
        layoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        layoutParams.type =
            if (accessibilityWindow) WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY else WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        layoutParams.width = displayWidth.coerceAtMost(width)
        layoutParams.height = displayHeight.coerceAtMost(height)
        return layoutParams
    }

    fun solve(expression: String): Double {
        if (expression.contains("+")) return expression.split("\\+".toRegex())
            .dropLastWhile { it.isEmpty() }
            .toTypedArray()[0].toDouble() + expression.split("\\+".toRegex())
            .dropLastWhile { it.isEmpty() }
            .toTypedArray()[1].toDouble() else if (expression.contains("-")) return expression.split(
            "-".toRegex()
        ).dropLastWhile { it.isEmpty() }
            .toTypedArray()[0].toDouble() - expression.split("-".toRegex())
            .dropLastWhile { it.isEmpty() }.toTypedArray()[1].toDouble()
        if (expression.contains("/")) return expression.split("/".toRegex())
            .dropLastWhile { it.isEmpty() }
            .toTypedArray()[0].toDouble() / expression.split("/".toRegex())
            .dropLastWhile { it.isEmpty() }.toTypedArray()[1].toDouble()
        return if (expression.contains("*")) expression.split("\\*".toRegex())
            .dropLastWhile { it.isEmpty() }
            .toTypedArray()[0].toDouble() * expression.split("\\*".toRegex())
            .dropLastWhile { it.isEmpty() }.toTypedArray()[1].toDouble() else 0.0
    }

    /** Files kept outside settings that make up the dock layout: pinned apps, pairs, folders */
    private val backupFiles = listOf(
        AppUtils.DOCK_PINNED_LIST, AppUtils.PINNED_LIST, AppUtils.DESKTOP_LIST, "dock_folders.json"
    )

    private fun encode(text: String) =
        android.util.Base64.encodeToString(text.toByteArray(), android.util.Base64.NO_WRAP)

    private fun decode(text: String) = String(android.util.Base64.decode(text, android.util.Base64.NO_WRAP))

    /**
     * One line per item: "<type> <key> <value>". Types: boolean, integer, long, float, string,
     * set (app lists, encoded) and file (dock layout files, encoded). Older backups only have
     * the first, plain types and still restore.
     */
    fun backupPreferences(context: Context, backupUri: Uri) {
        val allPrefs = PreferenceManager.getDefaultSharedPreferences(context).all
        val stringBuilder = StringBuilder()
        for ((key, value) in allPrefs) {
            if (value == null) continue
            // Secret, so it stays out of backup files
            if (key == PairCommand.CODE_KEY) continue
            when (value) {
                is Set<*> -> {
                    val array = org.json.JSONArray(value.map { it.toString() })
                    stringBuilder.append("set ").append(key).append(" ").append(encode(array.toString()))
                        .append("\n")
                    continue
                }

                is String -> if (value.contains("://") || value.contains("\n")) continue
            }
            val type = when (value) {
                is Boolean -> "boolean"
                is Int -> "integer"
                is Long -> "long"
                is Float -> "float"
                else -> "string"
            }
            stringBuilder.append(type).append(" ").append(key).append(" ")
                .append(value.toString()).append("\n")
        }
        for (name in backupFiles) {
            val file = File(context.filesDir, name)
            if (file.exists())
                stringBuilder.append("file ").append(name).append(" ").append(encode(file.readText()))
                    .append("\n")
        }
        val content = stringBuilder.toString().trim { it <= ' ' }
        var outputStream: OutputStream? = null
        try {
            outputStream = context.contentResolver.openOutputStream(backupUri)
            outputStream!!.write(content.toByteArray())
            outputStream.flush()
            Toast.makeText(context, R.string.preferences_saved, Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            if (outputStream != null) {
                try {
                    outputStream.close()
                } catch (_: IOException) {
                }
            }
        }
    }

    fun restorePreferences(context: Context, restoreUri: Uri) {
        var inputStream: InputStream? = null
        try {
            inputStream = context.contentResolver.openInputStream(restoreUri)
            val bufferedReader = BufferedReader(InputStreamReader(inputStream))
            val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
            val lines = bufferedReader.readLines()
            bufferedReader.close()
            // Dock layout files first, so the dock reloads with them below
            for (line in lines) {
                val contents = line.split(" ", limit = 3)
                if (contents.size == 3 && contents[0] == "file" && contents[1] in backupFiles)
                    try {
                        File(context.filesDir, contents[1]).writeText(decode(contents[2]))
                    } catch (_: Exception) {
                    }
            }
            sharedPreferences.edit {
                lines.forEach { line ->
                    // Limit 3 keeps values that contain spaces whole
                    val contents = line.split(" ", limit = 3)
                    if (contents.size > 2) {
                        val type = contents[0]
                        val key = contents[1]
                        val value = contents[2]
                        try {
                            when (type) {
                                "boolean" -> putBoolean(key, java.lang.Boolean.parseBoolean(value))
                                "integer" -> putInt(key, value.toInt())
                                "long" -> putLong(key, value.toLong())
                                "float" -> putFloat(key, value.toFloat())
                                "set" -> {
                                    val array = org.json.JSONArray(decode(value))
                                    putStringSet(key, (0 until array.length()).map { array.getString(it) }.toSet())
                                }

                                "file" -> {}
                                else -> putString(key, value)
                            }
                        } catch (_: Exception) {
                        }
                    }
                }
                // Tell the dock to reload pinned apps, pairs and folders
                putLong("fork_folders_changed", System.currentTimeMillis())
            }
            Toast.makeText(context, R.string.preferences_restored, Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
    }

    val currentDateString: String
        get() = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(Date())

    fun openUrl(context: Context, url: String) {
        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
        val chooserIntent = Intent.createChooser(intent, "Open with...")
        if (chooserIntent.resolveActivity(context.packageManager) != null)
            context.startActivity(chooserIntent)
    }
}
