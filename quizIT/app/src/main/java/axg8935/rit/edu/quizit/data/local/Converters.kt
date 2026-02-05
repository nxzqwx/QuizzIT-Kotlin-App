package axg8935.rit.edu.quizit.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.let { gson.fromJson(it, object : TypeToken<List<String>>() {}.type) }
    }

    @TypeConverter
    fun fromIntSet(value: Set<Int>?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toIntSet(value: String?): Set<Int> {
        return value?.let {
            try {
                gson.fromJson<Set<Int>>(it, object : TypeToken<Set<Int>>() {}.type) ?: emptySet()
            } catch (e: Exception) {
                emptySet<Int>()
            }
        } ?: emptySet()
    }

    @TypeConverter
    fun fromIntStringMap(value: Map<Int, String>?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toIntStringMap(value: String?): Map<Int, String> {
        return value?.let {
            try {
                gson.fromJson<Map<Int, String>>(it, object : TypeToken<Map<Int, String>>() {}.type)
                    ?: emptyMap()
            } catch (e: Exception) {
                emptyMap<Int, String>()
            }
        } ?: emptyMap()
    }
}
