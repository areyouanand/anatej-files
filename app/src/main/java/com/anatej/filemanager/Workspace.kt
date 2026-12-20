package com.anatej.filemanager

import com.anatej.filemanager.core.bestEffort
import androidx.core.content.edit
import android.content.Context
import androidx.compose.runtime.*
import com.anatej.filemanager.core.*
import org.json.JSONObject

enum class Finish { Glass, Matte, OLED }
enum class IconSet { Atlas, Outline, Solid, Custom }
enum class Shortcut { Home, Files, Search, More, Recent, Transfers, Bin, Settings }
data class FolderStyle(val hue: Int = 0, val symbol: String = "Auto", val tag: String = "")
data class FolderView(val grid: Boolean, val sort: SortSpec)

val LocalWorkspace = staticCompositionLocalOf<Workspace?> { null }

class Workspace(context: Context) {
    val custom = IconLibrary(context)
    private val storage = context.getSharedPreferences("workspace", Context.MODE_PRIVATE)
    private fun <T : Enum<T>> option(key: String, values: Array<T>) =
        values.firstOrNull { it.name == storage.getString(key, null) } ?: values.first()

    var finish by mutableStateOf(option("finish", Finish.entries.toTypedArray()))
        private set
    var icons by mutableStateOf(option("icons", IconSet.entries.toTypedArray()))
        private set
    var speed by mutableFloatStateOf(storage.getFloat("speed", 1f))
        private set
    var intensity by mutableFloatStateOf(storage.getFloat("intensity", 1f))
        private set
    var textScale by mutableFloatStateOf(storage.getFloat("text", 1f))
        private set
    var thumbnail by mutableIntStateOf(storage.getInt("thumbnail", 42))
        private set
    var gap by mutableIntStateOf(storage.getInt("gap", 2))
        private set
    var shortcuts by mutableStateOf(Shortcut.entries.take(4).mapIndexed { i, default ->
        Shortcut.entries.find { it.name == storage.getString("slot$i", null) } ?: default
    })
        private set

    fun appearance(surface: Finish = finish, pack: IconSet = icons) {
        finish = surface
        icons = pack
        storage.edit {
            putString("finish", surface.name)
            putString("icons", pack.name)
        }
    }

    fun tune(rate: Float = speed, amount: Float = intensity, type: Float = textScale,
             size: Int = thumbnail, spacing: Int = gap) {
        speed = rate
        intensity = amount
        textScale = type
        thumbnail = size
        gap = spacing
        storage.edit {
            putFloat("speed", rate)
            putFloat("intensity", amount)
            putFloat("text", type)
            putInt("thumbnail", size)
            putInt("gap", spacing)
        }
    }

    fun assign(index: Int, shortcut: Shortcut) {
        val next = shortcuts.toMutableList()
        val previous = next.indexOf(shortcut)
        if (previous >= 0) next[previous] = next[index]
        next[index] = shortcut
        shortcuts = next
        storage.edit { next.forEachIndexed { i, item -> putString("slot$i", item.name) } }
    }

    private val views = mutableStateMapOf<String, FolderView>()
    val decorations = mutableStateMapOf<String, FolderStyle>()

    init {
        storage.all.forEach { (key, value) ->
            if (value !is String) return@forEach
            bestEffort {
                when {
                    key.startsWith("folder:") -> {
                        val o = JSONObject(value)
                        decorations[key.removePrefix("folder:")] = FolderStyle(o.getInt("hue"), o.getString("icon"), o.getString("tag"))
                    }
                    key.startsWith("view:") -> {
                        val o = JSONObject(value)
                        views[key.removePrefix("view:")] = FolderView(o.getBoolean("grid"),
                            SortSpec(SortMode.valueOf(o.getString("sort")), o.getBoolean("asc"), o.getBoolean("first")))
                    }
                }
            }
        }
    }

    fun view(location: Location?) = views[location?.key]
    fun resetView(location: Location) {
        views.remove(location.key)
        storage.edit { remove("view:" + location.key) }
    }
    fun rememberView(location: Location, view: FolderView) {
        views[location.key] = view
        val data = JSONObject().put("grid", view.grid).put("sort", view.sort.mode.name)
            .put("asc", view.sort.ascending).put("first", view.sort.foldersFirst)
        storage.edit { putString("view:" + location.key, data.toString()) }
    }

    fun decorate(key: String, style: FolderStyle) {
        if (style == FolderStyle()) {
            decorations.remove(key)
            storage.edit { remove("folder:$key") }
        } else {
            decorations[key] = style
            val data = JSONObject().put("hue", style.hue).put("icon", style.symbol).put("tag", style.tag)
            storage.edit { putString("folder:$key", data.toString()) }
        }
    }
}
