package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

class TuitionRepository(private val database: ClassAppDatabase) {

    private val studentDao = database.studentDao()
    private val attendanceLogDao = database.attendanceLogDao()
    private val handoutDao = database.handoutDao()
    private val studentProgressDao = database.studentProgressDao()

    // Students
    val allStudents: Flow<List<Student>> = studentDao.getAllStudents()
    val studentCount: Flow<Int> = studentDao.getStudentCountFlow()

    suspend fun getStudentByCardId(cardId: String): Student? {
        return studentDao.getStudentByCardId(cardId)
    }

    suspend fun insertStudent(student: Student) {
        studentDao.insertStudent(student)
    }

    suspend fun updateStudent(student: Student) {
        studentDao.updateStudent(student)
    }

    suspend fun deleteStudent(student: Student) {
        studentDao.deleteStudent(student)
    }

    // Attendance
    val allAttendanceLogs: Flow<List<AttendanceLog>> = attendanceLogDao.getAllLogs()

    fun getAttendanceForStudent(cardId: String): Flow<List<AttendanceLog>> {
        return attendanceLogDao.getLogsForStudent(cardId)
    }

    suspend fun logAttendance(cardId: String, studentName: String, parentContact: String, parentMethod: String): AttendanceLog {
        val log = AttendanceLog(
            studentCardId = cardId,
            studentName = studentName,
            timestamp = System.currentTimeMillis(),
            isNotified = true,
            notificationMethod = parentMethod,
            notifiedTo = parentContact
        )
        attendanceLogDao.insertLog(log)
        return log
    }

    suspend fun clearAttendanceLogs() {
        attendanceLogDao.clearLogs()
    }

    // Handouts
    val allHandouts: Flow<List<Handout>> = handoutDao.getAllHandouts()

    fun getHandoutsForGrade(grade: String): Flow<List<Handout>> {
        return handoutDao.getHandoutsForGrade(grade)
    }

    suspend fun insertHandout(handout: Handout) {
        handoutDao.insertHandout(handout)
    }

    suspend fun deleteHandout(handout: Handout) {
        handoutDao.deleteHandout(handout)
    }

    // Student Progress
    fun getProgressForStudent(cardId: String): Flow<List<StudentProgress>> {
        return studentProgressDao.getProgressForStudent(cardId)
    }

    suspend fun insertProgress(progress: StudentProgress) {
        studentProgressDao.insertProgress(progress)
    }

    suspend fun deleteProgress(progress: StudentProgress) {
        studentProgressDao.deleteProgress(progress)
    }

    // Prepopulate some interactive tuition demo data if DB is empty
    suspend fun prepopulateIfEmpty() {
        val count = database.studentDao().getStudentByCardId("ENG-001")
        if (count == null) {
            // Add Students
            val students = listOf(
                Student(
                    studentCardId = "ENG-001",
                    name = "Benjamin Carter",
                    grade = "Grade 10 Upper",
                    parentName = "Sarah Carter",
                    parentPhone = "+44 7911 123456",
                    parentEmail = "sarah.carter@example.com",
                    imageUrl = ""
                ),
                Student(
                    studentCardId = "ENG-002",
                    name = "Amara Sterling",
                    grade = "Grade 11 Honors",
                    parentName = "Arthur Sterling",
                    parentPhone = "+44 7911 654321",
                    parentEmail = "arthur.sterling@example.com",
                    imageUrl = ""
                ),
                Student(
                    studentCardId = "ENG-003",
                    name = "Ethan Cole",
                    grade = "Grade 10 Upper",
                    parentName = "Helena Cole",
                    parentPhone = "+44 7911 987654",
                    parentEmail = "helena.cole@example.com",
                    imageUrl = ""
                ),
                Student(
                    studentCardId = "ENG-004",
                    name = "Chloe Jenkins",
                    grade = "Young Scholars Yr 8",
                    parentName = "Dennis Jenkins",
                    parentPhone = "+44 7911 234567",
                    parentEmail = "dennis.j@example.com",
                    imageUrl = ""
                )
            )
            for (s in students) {
                studentDao.insertStudent(s)
            }

            // Add Handouts
            val handouts = listOf(
                Handout(
                    title = "Descriptive Writing Vocabulary Booster",
                    category = "Vocabulary",
                    description = "A reference guide to sensory adjectives, metaphors, and sensory details for the upcoming GCSE narrative writing assessment.",
                    classLevel = "Grade 10 Upper",
                    contentText = "Essential words: Resplendent, Cacophonous, Mellifluous, Ephemeral.\nPractice Task: Re-write the kitchen setting draft using at least 5 sensory verbs.",
                    attachmentName = "vocab-descriptor-g10.pdf"
                ),
                Handout(
                    title = "Understanding Clause Structures & Punctuation",
                    category = "Handout",
                    description = "Comprehensive summary sheets for identifying relative clauses, parenthetical dashes, and subordinate configurations.",
                    classLevel = "All",
                    contentText = "Use semicolons [;] only to combine independent clauses that exhibit thematic proximity! Avoid comma splices by substituting coordinates or periods.",
                    attachmentName = "clause-structures-cheat-sheet.pdf"
                ),
                Handout(
                    title = "Hamlet Act III Soliloquy Analysis Sheets",
                    category = "Homework",
                    description = "Analytical prompts assessing theme development and syntactic double-meanings in the 'To be or not to be' monologue.",
                    classLevel = "Grade 11 Honors",
                    contentText = "Please complete Questions 1 through 5 on slide 12. Submit your finalized text response on Monday before class begins.",
                    attachmentName = "hamlet-act3-homework.pdf"
                )
            )
            for (h in handouts) {
                handoutDao.insertHandout(h)
            }

            // Add Student Progress
            val progresses = listOf(
                StudentProgress(
                    studentCardId = "ENG-001",
                    title = "Persuasive Essay Assignment",
                    maxScore = 100.0,
                    scoreObtained = 88.0,
                    feedback = "Excellent hook and strong rhetorical devices! Benjamin can improve by introducing more quantitative supporting figures in paragraph three."
                ),
                StudentProgress(
                    studentCardId = "ENG-001",
                    title = "Weekly Spell & Definition Quiz #3",
                    maxScore = 30.0,
                    scoreObtained = 28.5,
                    feedback = "Excellent vocabulary expansion. Only minor slip-up in formatting the spelling of 'acquiesce'."
                ),
                StudentProgress(
                    studentCardId = "ENG-002",
                    title = "Advanced Syntax Exam",
                    maxScore = 50.0,
                    scoreObtained = 49.0,
                    feedback = "Outstanding response structures, Arthur! Amara ranks absolute top of class. Beautiful paragraph flow."
                ),
                StudentProgress(
                    studentCardId = "ENG-003",
                    title = "Weekly Spell & Definition Quiz #3",
                    maxScore = 30.0,
                    scoreObtained = 22.0,
                    feedback = "Good progress, but needs to review homophones. Let's practice active-recall list before the main review exam."
                )
            )
            for (p in progresses) {
                studentProgressDao.insertProgress(p)
            }
        }
    }
}
