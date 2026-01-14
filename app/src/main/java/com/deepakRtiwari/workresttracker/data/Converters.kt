package com.deepakRtiwari.workresttracker.data

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromBreakList(value: List<BreakInterval>?): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toBreakList(value: String): List<BreakInterval> {
        val listType = object : TypeToken<List<BreakInterval>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }
}
