package com.jarvis.topper

import com.jarvis.topper.data.local.dao.StudentDao
import com.jarvis.topper.data.local.entity.StudentEntity
import com.jarvis.topper.data.repository.StudentRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class StudentRepositoryTest {

    private class FakeStudentDao : StudentDao {
        private var nextId = 1
        private val students = mutableMapOf<Int, StudentEntity>()

        override suspend fun insertStudent(student: StudentEntity): Long {
            val id = if (student.id == 0) nextId++ else student.id
            students[id] = student.copy(id = id)
            return id.toLong()
        }

        override suspend fun getActiveStudent(): StudentEntity? {
            return students.values.maxByOrNull { it.lastActiveAt }
        }

        override suspend fun getStudentById(id: Int): StudentEntity? {
            return students[id]
        }

        override suspend fun updateStudent(student: StudentEntity) {
            students[student.id] = student
        }

        override suspend fun updateXp(id: Int, newXp: Int, newLevel: Int) {
            val existing = students[id] ?: return
            students[id] = existing.copy(totalXp = newXp, currentLevel = newLevel)
        }

        override suspend fun updateLastActive(id: Int, timestamp: Long) {
            val existing = students[id] ?: return
            students[id] = existing.copy(lastActiveAt = timestamp)
        }

        override suspend fun deleteAllStudents() {
            students.clear()
        }

        override suspend fun deleteStudentById(id: Int) {
            students.remove(id)
        }
    }

    @Test
    fun createStudent_trimsFieldsAndDefaultsLanguage() = runBlocking {
        val repo = StudentRepository(FakeStudentDao())
        val id = repo.createStudent(
            name = "  Aarav  ",
            classLevel = " 10 ",
            board = " CBSE ",
            subjects = "Maths,Science",
            preferredLanguage = "   "
        ).toInt()

        val saved = repo.getStudentById(id)
        assertNotNull(saved)
        assertEquals("Aarav", saved?.name)
        assertEquals("10", saved?.classLevel)
        assertEquals("CBSE", saved?.board)
        assertEquals("Hindi", saved?.preferredLanguage)
    }

    @Test
    fun addXp_updatesTotalXpAndCalculatesLevel() = runBlocking {
        val repo = StudentRepository(FakeStudentDao())
        val id = repo.createStudent(
            name = "Diya",
            classLevel = "9",
            board = "ICSE",
            subjects = "Science"
        ).toInt()

        repo.addXp(id, 250)
        val updated = repo.getStudentById(id)
        assertEquals(250, updated?.totalXp)
        assertEquals(3, updated?.currentLevel)
    }

    @Test
    fun addXp_ignoresZeroOrNegativeValues() = runBlocking {
        val repo = StudentRepository(FakeStudentDao())
        val id = repo.createStudent(
            name = "Rohan",
            classLevel = "8",
            board = "CBSE",
            subjects = "Maths"
        ).toInt()

        repo.addXp(id, -50)
        repo.addXp(id, 0)
        val updated = repo.getStudentById(id)
        assertEquals(0, updated?.totalXp)
        assertEquals(1, updated?.currentLevel)
    }

    @Test
    fun deleteAllStudents_clearsLocalData() = runBlocking {
        val repo = StudentRepository(FakeStudentDao())
        repo.createStudent(
            name = "Meera",
            classLevel = "11",
            board = "CBSE",
            subjects = "English"
        )

        repo.deleteAllStudents()
        assertNull(repo.getActiveStudent())
    }
}
