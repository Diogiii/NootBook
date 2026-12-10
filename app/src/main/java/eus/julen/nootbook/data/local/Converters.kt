package eus.julen.nootbook.data.local

import androidx.room.TypeConverter
import eus.julen.nootbook.data.local.entity.ReadingStatus
import eus.julen.nootbook.data.local.entity.TrackingMode

class Converters {
    @TypeConverter
    fun fromReadingStatus(value: ReadingStatus?): String? = value?.name

    @TypeConverter
    fun toReadingStatus(value: String?): ReadingStatus? = value?.let {
        try { ReadingStatus.valueOf(it) } catch (e: Exception) { ReadingStatus.TO_READ }
    }

    @TypeConverter
    fun fromTrackingMode(value: TrackingMode?): String? = value?.name

    @TypeConverter
    fun toTrackingMode(value: String?): TrackingMode? = value?.let {
        try { TrackingMode.valueOf(it) } catch (e: Exception) { TrackingMode.PAGES }
    }
}
