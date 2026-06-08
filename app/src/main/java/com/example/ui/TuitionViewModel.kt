package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface ScanState {
    object Idle : ScanState
    object Processing : ScanState
    data class Success(val student: Student, val attendanceLog: AttendanceLog, val parentNotified: Boolean) : ScanState
    data class Error(val errorMessage: String) : ScanState
}

sealed interface AiGenerationState {
    object Idle : AiGenerationState
    object Generating : AiGenerationState
    data class Success(val generatedContent: String) : AiGenerationState
    data class Error(val message: String) : AiGenerationState
}

enum class UserRole {
    TEACHER,
    STUDENT_SCANNER,
    PARENT
}

class TuitionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TuitionRepository
    private val _currentRole = MutableStateFlow(UserRole.TEACHER)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    // Active student selected for Parent View or detail view
    private val _selectedStudent = MutableStateFlow<Student?>(null)
    val selectedStudent: StateFlow<Student?> = _selectedStudent.asStateFlow()

    // Scan Terminal State
    private val _scanState = MutableStateFlow<ScanState>(ScanState.Idle)
    val scanState: StateFlow<ScanState> = _scanState.asStateFlow()

    // AI Generation State
    private val _aiGenerationState = MutableStateFlow<AiGenerationState>(AiGenerationState.Idle)
    val aiGenerationState: StateFlow<AiGenerationState> = _aiGenerationState.asStateFlow()

    init {
        val database = ClassAppDatabase.getDatabase(application)
        repository = TuitionRepository(database)
        
        // Populate demo database on first start
        viewModelScope.launch {
            try {
                repository.prepopulateIfEmpty()
            } catch (e: Exception) {
                Log.e("TuitionViewModel", "Error pre-populating database", e)
            }
        }
    }

    // Reactive streams from Repository
    val students: StateFlow<List<Student>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendanceLogs: StateFlow<List<AttendanceLog>> = repository.allAttendanceLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val handouts: StateFlow<List<Handout>> = repository.allHandouts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Observe progress for currently selected student
    val selectedStudentProgress: StateFlow<List<StudentProgress>> = _selectedStudent
        .flatMapLatest { student ->
            if (student != null) {
                repository.getProgressForStudent(student.studentCardId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Observe attendance logs for currently selected student
    val selectedStudentAttendance: StateFlow<List<AttendanceLog>> = _selectedStudent
        .flatMapLatest { student ->
            if (student != null) {
                repository.getAttendanceForStudent(student.studentCardId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Role switcher
    fun selectRole(role: UserRole) {
        _currentRole.value = role
        if (role == UserRole.PARENT && _selectedStudent.value == null) {
            // Pick first student by default to avoid empty list
            viewModelScope.launch {
                students.collect { list ->
                    if (list.isNotEmpty() && _selectedStudent.value == null) {
                        _selectedStudent.value = list.first()
                    }
                }
            }
        }
        // Reset scanning terminal when leaving it
        if (role != UserRole.STUDENT_SCANNER) {
            resetScanState()
        }
    }

    // Selected student changer
    fun selectStudent(student: Student) {
        _selectedStudent.value = student
    }

    // --- STUDENT SCAN TERMINAL ACTION ---
    fun scanCard(cardId: String) {
        viewModelScope.launch {
            _scanState.value = ScanState.Processing
            val normalizedId = cardId.trim().uppercase()
            val student = repository.getStudentByCardId(normalizedId)

            if (student != null) {
                // Log attendance record and simulate SMS/Email pushing to parent
                val log = repository.logAttendance(
                    cardId = student.studentCardId,
                    studentName = student.name,
                    parentContact = student.parentEmail,
                    parentMethod = "Email"
                )
                
                // Simulate an instant parent notify broadcast trigger
                _scanState.value = ScanState.Success(
                    student = student,
                    attendanceLog = log,
                    parentNotified = true
                )
            } else {
                _scanState.value = ScanState.Error("Unknown Card ID: '$normalizedId'. Student not registered. Please double check the card ID or register via the Admin Portal.")
            }
        }
    }

    fun resetScanState() {
        _scanState.value = ScanState.Idle
    }

    // --- ADMIN / TEACHER PORTAL ACTIONS ---
    fun addStudent(
        cardId: String,
        name: String,
        grade: String,
        parentName: String,
        parentPhone: String,
        parentEmail: String
    ) {
        viewModelScope.launch {
            val student = Student(
                studentCardId = cardId.trim().uppercase(),
                name = name.trim(),
                grade = grade.trim(),
                parentName = parentName.trim(),
                parentPhone = parentPhone.trim(),
                parentEmail = parentEmail.trim()
            )
            repository.insertStudent(student)
        }
    }

    fun updateStudent(student: Student) {
        viewModelScope.launch {
            repository.updateStudent(student)
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            if (_selectedStudent.value?.studentCardId == student.studentCardId) {
                _selectedStudent.value = null
            }
        }
    }

    fun addProgressEntry(
        cardId: String,
        title: String,
        score: Double,
        maxScore: Double,
        feedback: String
    ) {
        viewModelScope.launch {
            val progress = StudentProgress(
                studentCardId = cardId,
                title = title,
                maxScore = maxScore,
                scoreObtained = score,
                feedback = feedback,
                testDate = System.currentTimeMillis()
            )
            repository.insertProgress(progress)
        }
    }

    fun deleteProgressEntry(progress: StudentProgress) {
        viewModelScope.launch {
            repository.deleteProgress(progress)
        }
    }

    fun addHandout(
        title: String,
        category: String,
        description: String,
        classLevel: String,
        contentText: String,
        attachmentName: String
    ) {
        viewModelScope.launch {
            val handout = Handout(
                title = title.trim(),
                category = category,
                description = description.trim(),
                classLevel = classLevel,
                contentText = contentText.trim(),
                attachmentName = attachmentName.trim()
            )
            repository.insertHandout(handout)
        }
    }

    fun deleteHandout(handout: Handout) {
        viewModelScope.launch {
            repository.deleteHandout(handout)
        }
    }

    fun clearAllAttendanceLogs() {
        viewModelScope.launch {
            repository.clearAttendanceLogs()
        }
    }

    // --- GEMINI HANDOUT GENERATION ---
    fun generateAiHandout(topic: String, category: String, classLevel: String) {
        viewModelScope.launch {
            _aiGenerationState.value = AiGenerationState.Generating
            val response = GeminiService.generateHandoutContent(topic, category, classLevel)
            if (response.startsWith("Error:") || response.startsWith("Exception:")) {
                _aiGenerationState.value = AiGenerationState.Error(response)
            } else {
                _aiGenerationState.value = AiGenerationState.Success(response)
            }
        }
    }

    fun clearAiState() {
        _aiGenerationState.value = AiGenerationState.Idle
    }
}
