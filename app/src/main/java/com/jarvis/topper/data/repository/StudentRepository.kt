package com.jarvis.topper.data.repository

import com.jarvis.topper.data.local.dao.StudentDao
import com.jarvis.topper.data.local.entity.StudentEntity

class StudentRepository(
    private val studentDao: StudentDao
) {

    suspend fun createStudent(
        name: String,
        classLevel: String,
        board: String,
        subjects: String,
        isGuest: Boolean = false,
        heroName: String = "",
        preferredLanguage: String = "Hindi"
    ): Long {
        val now = System.currentTimeMillis()
        val student = StudentEntity(
            name = name.trim(),
            heroName = heroName.trim(),
            classLevel = classLevel.trim(),
            board = board.trim(),
            subjects = subjects.trim(),
            preferredLanguage = preferredLanguage.trim().ifEmpty { "Hindi" },
            isGuest = isGuest,
            createdAt = now,
            lastActiveAt = now
        )
        return studentDao.insertStudent(student)
    }

    suspend fun getActiveStudent(): StudentEntity? {
        return studentDao.getActiveStudent()
    }

    suspend fun getStudentById(id: Int): StudentEntity? {
        return studentDao.getStudentById(id)
    }

    suspend fun addXp(studentId: Int, xpToAdd: Int) {
        if (xpToAdd <= 0) return
        val student = studentDao.getStudentById(studentId) ?: return
        val newXp = student.totalXp + xpToAdd
        val newLevel = (newXp / 100) + 1
        studentDao.updateXp(id = studentId, newXp = newXp, newLevel = newLevel)
        studentDao.updateLastActive(id = studentId, timestamp = System.currentTimeMillis())
    }

    suspend fun updateLastActive(studentId: Int) {
        studentDao.updateLastActive(id = studentId, timestamp = System.currentTimeMillis())
    }

    suspend fun updateStudent(student: StudentEntity) {
        studentDao.updateStudent(student)
    }

    suspend fun deleteStudentById(id: Int) {
        studentDao.deleteStudentById(id)
    }

    suspend fun deleteAllStudents() {
        studentDao.deleteAllStudents()
    }
}
