package com.stardazz.smeeting.data.db

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.stardazz.smeeting.domain.model.MeetingSummary

class Converters {

    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }

    @TypeConverter
    fun fromMeetingSummary(value: MeetingSummary?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toMeetingSummary(value: String?): MeetingSummary? {
        return value?.let {
            gson.fromJson(it, MeetingSummary::class.java)
        }
    }
}
