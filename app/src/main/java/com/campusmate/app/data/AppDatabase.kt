package com.campusmate.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// ============================================================================
// 1. DATABASE ENTITIES (TABLES)
// Each class below represents a table in our local SQLite/Room database.
// ============================================================================

/**
 * Timetable Table: Stores scheduled college classes.
 */
@Entity(tableName = "timetable")
data class TimetableEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectName: String,
    val teacherName: String,
    val classroom: String,
    val dayOfWeek: String,   // e.g. "Monday", "Tuesday", etc.
    val startTime: String,   // e.g. "09:00 AM"
    val endTime: String      // e.g. "10:00 AM"
)

/**
 * Assignments Table: Stores academic assignments and homework.
 */
@Entity(tableName = "assignments")
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subjectName: String,
    val description: String,
    val deadline: String,    // e.g. "2026-11-25" or "Nov 25, 2026"
    val isCompleted: Boolean = false
)

/**
 * Notes Table: Stores personal digital study notes.
 */
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val dateModified: String // e.g. "Nov 22, 2026"
)

/**
 * Attendance Table: Stores class attendance records per subject.
 */
@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectName: String,
    val totalClasses: Int,
    val attendedClasses: Int
)

// ============================================================================
// 2. DATA ACCESS OBJECTS (DAOs)
// DAOs provide simple functions to Read, Insert, Update, and Delete rows.
// Using Flow<> ensures the UI updates automatically whenever data changes!
// ============================================================================

@Dao
interface TimetableDao {
    @Query("SELECT * FROM timetable ORDER BY id ASC")
    fun getAllClasses(): Flow<List<TimetableEntity>>

    @Query("SELECT * FROM timetable WHERE dayOfWeek = :day ORDER BY startTime ASC")
    fun getClassesForDay(day: String): Flow<List<TimetableEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(classItem: TimetableEntity)

    @Update
    suspend fun updateClass(classItem: TimetableEntity)

    @Delete
    suspend fun deleteClass(classItem: TimetableEntity)
}

@Dao
interface AssignmentDao {
    @Query("SELECT * FROM assignments ORDER BY isCompleted ASC, id DESC")
    fun getAllAssignments(): Flow<List<AssignmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: AssignmentEntity)

    @Update
    suspend fun updateAssignment(assignment: AssignmentEntity)

    @Delete
    suspend fun deleteAssignment(assignment: AssignmentEntity)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance ORDER BY id ASC")
    fun getAllAttendance(): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity)

    @Update
    suspend fun updateAttendance(attendance: AttendanceEntity)

    @Delete
    suspend fun deleteAttendance(attendance: AttendanceEntity)
}

// ============================================================================
// 3. ROOM DATABASE CLASS
// The main database holder that connects all entities and DAOs.
// ============================================================================

@Database(
    entities = [
        TimetableEntity::class,
        AssignmentEntity::class,
        NoteEntity::class,
        AttendanceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun timetableDao(): TimetableDao
    abstract fun assignmentDao(): AssignmentDao
    abstract fun noteDao(): NoteDao
    abstract fun attendanceDao(): AttendanceDao

    companion object {
        // Volatile ensures changes made by one thread are immediately visible to others
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "campusmate_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
