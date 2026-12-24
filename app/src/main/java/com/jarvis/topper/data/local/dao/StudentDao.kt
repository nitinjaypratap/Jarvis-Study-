package com.jarvis.topper.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jarvis.topper.data.local.entity.StudentEntity

@Dao
interface StudentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Query("SELECT * FROM students ORDER BY lastActiveAt DESC LIMIT 1")
    suspend fun getActiveStudent(): StudentEntity?

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    suspend fun getStudentById(id: Int): StudentEntity?

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Query("UPDATE students SET totalXp = :newXp, currentLevel = :newLevel WHERE id = :id")
    suspend fun updateXp(id: Int, newXp: Int, newLevel: Int)

    @Query("UPDATE students SET lastActiveAt = :timestamp WHERE id = :id")
    suspend fun updateLastActive(id: Int, timestamp: Long)

    @Query("DELETE FROM students")
    suspend fun deleteAllStudents()

    @Query("DELETE FROM students WHERE id = :id")
    suspend fun deleteStudentById(id: Int)
}
