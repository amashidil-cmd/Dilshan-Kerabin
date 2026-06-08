package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE studentCardId = :cardId LIMIT 1")
    suspend fun getStudentByCardId(cardId: String): Student?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    @Query("SELECT COUNT(*) FROM students")
    fun getStudentCountFlow(): Flow<Int>
}

@Dao
interface AttendanceLogDao {
    @Query("SELECT * FROM attendance_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AttendanceLog>>

    @Query("SELECT * FROM attendance_logs WHERE studentCardId = :cardId ORDER BY timestamp DESC")
    fun getLogsForStudent(cardId: String): Flow<List<AttendanceLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AttendanceLog)

    @Query("DELETE FROM attendance_logs")
    suspend fun clearLogs()
}

@Dao
interface HandoutDao {
    @Query("SELECT * FROM handouts ORDER BY publishedDate DESC")
    fun getAllHandouts(): Flow<List<Handout>>

    @Query("SELECT * FROM handouts WHERE classLevel = :grade OR classLevel = 'All' ORDER BY publishedDate DESC")
    fun getHandoutsForGrade(grade: String): Flow<List<Handout>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHandout(handout: Handout)

    @Delete
    suspend fun deleteHandout(handout: Handout)
}

@Dao
interface StudentProgressDao {
    @Query("SELECT * FROM student_progress WHERE studentCardId = :cardId ORDER BY testDate DESC")
    fun getProgressForStudent(cardId: String): Flow<List<StudentProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: StudentProgress)

    @Delete
    suspend fun deleteProgress(progress: StudentProgress)
}
