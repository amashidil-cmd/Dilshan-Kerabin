package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Student::class,
        AttendanceLog::class,
        Handout::class,
        StudentProgress::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ClassAppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun attendanceLogDao(): AttendanceLogDao
    abstract fun handoutDao(): HandoutDao
    abstract fun studentProgressDao(): StudentProgressDao

    companion object {
        @Volatile
        private var INSTANCE: ClassAppDatabase? = null

        fun getDatabase(context: Context): ClassAppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ClassAppDatabase::class.java,
                    "class_app_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
