package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey val studentCardId: String, // e.g. "STU-1001" or scrolled from a barcode/QR
    val name: String,
    val grade: String,     // e.g., "Year 10 Advanced", "GCSE Prep"
    val parentName: String,
    val parentPhone: String,
    val parentEmail: String,
    val imageUrl: String = "", // Optional profile avatar
    val registeredDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance_logs")
data class AttendanceLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentCardId: String,
    val studentName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isNotified: Boolean = false,
    val notificationMethod: String = "SMS/Email", // SMS or Email
    val notifiedTo: String = "" // Phone or Email address
)

@Entity(tableName = "handouts")
data class Handout(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "Worksheet", "Handout", "Homework", "Vocabulary"
    val description: String,
    val classLevel: String, // target grade e.g., "Year 10 Advanced", "All"
    val contentText: String, // Rich instruction text or links
    val attachmentName: String = "", // e.g., "Gerunds_Participles_Exercises.pdf"
    val publishedDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_progress")
data class StudentProgress(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentCardId: String,
    val title: String, // e.g., "Reading test (Critical Analysis)", "Grammar Mock"
    val maxScore: Double,
    val scoreObtained: Double,
    val feedback: String,
    val testDate: Long = System.currentTimeMillis()
)
