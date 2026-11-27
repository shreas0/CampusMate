package com.campusmate.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.campusmate.app.data.AppDatabase
import com.campusmate.app.data.AssignmentEntity
import com.campusmate.app.data.AttendanceEntity
import com.campusmate.app.data.NoteEntity
import com.campusmate.app.data.TimetableEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * CampusMateViewModel serves as the bridge between our Room Database
 * and the Jetpack Compose User Interface.
 *
 * It keeps data safe during configuration changes (like screen rotation)
 * and runs database operations in background coroutines.
 */
class CampusMateViewModel(application: Application) : AndroidViewModel(application) {

    // Database instance and DAOs
    private val database = AppDatabase.getDatabase(application)
    private val timetableDao = database.timetableDao()
    private val assignmentDao = database.assignmentDao()
    private val noteDao = database.noteDao()
    private val attendanceDao = database.attendanceDao()

    // ------------------------------------------------------------------------
    // Live Data Streams (StateFlow)
    // The UI observes these. When the database updates, the UI automatically refreshes!
    // ------------------------------------------------------------------------

    val timetableList: StateFlow<List<TimetableEntity>> = timetableDao.getAllClasses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val assignmentList: StateFlow<List<AssignmentEntity>> = assignmentDao.getAllAssignments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val noteList: StateFlow<List<NoteEntity>> = noteDao.getAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendanceList: StateFlow<List<AttendanceEntity>> = attendanceDao.getAllAttendance()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ------------------------------------------------------------------------
    // TIMETABLE OPERATIONS
    // ------------------------------------------------------------------------

    fun addClass(subject: String, teacher: String, classroom: String, day: String, start: String, end: String) {
        viewModelScope.launch {
            val item = TimetableEntity(
                subjectName = subject.trim(),
                teacherName = teacher.trim(),
                classroom = classroom.trim(),
                dayOfWeek = day.trim(),
                startTime = start.trim(),
                endTime = end.trim()
            )
            timetableDao.insertClass(item)
        }
    }

    fun updateClass(classItem: TimetableEntity) {
        viewModelScope.launch {
            timetableDao.updateClass(classItem)
        }
    }

    fun deleteClass(classItem: TimetableEntity) {
        viewModelScope.launch {
            timetableDao.deleteClass(classItem)
        }
    }

    // ------------------------------------------------------------------------
    // ASSIGNMENT OPERATIONS
    // ------------------------------------------------------------------------

    fun addAssignment(title: String, subject: String, description: String, deadline: String) {
        viewModelScope.launch {
            val item = AssignmentEntity(
                title = title.trim(),
                subjectName = subject.trim(),
                description = description.trim(),
                deadline = deadline.trim(),
                isCompleted = false
            )
            assignmentDao.insertAssignment(item)
        }
    }

    fun toggleAssignmentStatus(assignment: AssignmentEntity) {
        viewModelScope.launch {
            val updated = assignment.copy(isCompleted = !assignment.isCompleted)
            assignmentDao.updateAssignment(updated)
        }
    }

    fun updateAssignment(assignment: AssignmentEntity) {
        viewModelScope.launch {
            assignmentDao.updateAssignment(assignment)
        }
    }

    fun deleteAssignment(assignment: AssignmentEntity) {
        viewModelScope.launch {
            assignmentDao.deleteAssignment(assignment)
        }
    }

    // ------------------------------------------------------------------------
    // NOTES OPERATIONS
    // ------------------------------------------------------------------------

    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            val currentDate = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
            val item = NoteEntity(
                title = title.trim(),
                content = content.trim(),
                dateModified = currentDate
            )
            noteDao.insertNote(item)
        }
    }

    fun updateNote(note: NoteEntity) {
        viewModelScope.launch {
            val currentDate = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
            val updated = note.copy(dateModified = currentDate)
            noteDao.updateNote(updated)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            noteDao.deleteNote(note)
        }
    }

    // ------------------------------------------------------------------------
    // ATTENDANCE OPERATIONS
    // ------------------------------------------------------------------------

    fun addAttendance(subject: String, total: Int, attended: Int) {
        viewModelScope.launch {
            val validTotal = if (total < 0) 0 else total
            val validAttended = if (attended < 0) 0 else if (attended > validTotal) validTotal else attended
            val item = AttendanceEntity(
                subjectName = subject.trim(),
                totalClasses = validTotal,
                attendedClasses = validAttended
            )
            attendanceDao.insertAttendance(item)
        }
    }

    fun updateAttendance(item: AttendanceEntity) {
        viewModelScope.launch {
            attendanceDao.updateAttendance(item)
        }
    }

    // Quick helper: student attended today's class (+1 to attended, +1 to total)
    fun markPresent(item: AttendanceEntity) {
        viewModelScope.launch {
            val updated = item.copy(
                totalClasses = item.totalClasses + 1,
                attendedClasses = item.attendedClasses + 1
            )
            attendanceDao.updateAttendance(updated)
        }
    }

    // Quick helper: student missed today's class (+0 to attended, +1 to total)
    fun markAbsent(item: AttendanceEntity) {
        viewModelScope.launch {
            val updated = item.copy(
                totalClasses = item.totalClasses + 1
            )
            attendanceDao.updateAttendance(updated)
        }
    }

    fun deleteAttendance(item: AttendanceEntity) {
        viewModelScope.launch {
            attendanceDao.deleteAttendance(item)
        }
    }
}
