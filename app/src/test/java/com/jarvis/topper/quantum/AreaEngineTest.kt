package com.jarvis.topper.quantum

import com.jarvis.topper.quantum.domain.geometry.AreaEngine
import com.jarvis.topper.quantum.domain.model.Vec3
import com.jarvis.topper.quantum.domain.validation.ValidationErrorCode
import com.jarvis.topper.quantum.domain.validation.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class AreaEngineTest {

    private val eps = 1e-7

    @Test
    fun squareArea_exact() {
        val res = AreaEngine.squareArea(4.0)
        assertTrue(res is ValidationResult.Success)
        val area = (res as ValidationResult.Success).value
        assertEquals(16.0, area.areaSquareMeters, eps)
        assertEquals(16.0, area.perimeterMeters!!, eps)
    }

    @Test
    fun rectangleArea_exact() {
        val res = AreaEngine.rectangleArea(5.0, 3.0)
        assertTrue(res is ValidationResult.Success)
        val area = (res as ValidationResult.Success).value
        assertEquals(15.0, area.areaSquareMeters, eps)
        assertEquals(16.0, area.perimeterMeters!!, eps)
    }

    @Test
    fun rightTriangle_crossProductAndHeronAgree() {
        val a = Vec3(0.0, 0.0, 0.0)
        val b = Vec3(3.0, 0.0, 0.0)
        val c = Vec3(0.0, 4.0, 0.0)

        val crossRes = AreaEngine.triangleAreaCrossProduct(a, b, c)
        val heronRes = AreaEngine.triangleAreaHeron(3.0, 4.0, 5.0)
        assertTrue(crossRes is ValidationResult.Success)
        assertTrue(heronRes is ValidationResult.Success)
        assertEquals(6.0, (crossRes as ValidationResult.Success).value.areaSquareMeters, eps)
        assertEquals(6.0, (heronRes as ValidationResult.Success).value.areaSquareMeters, eps)
    }

    @Test
    fun arbitraryTriangle_crossProductMatchesHeron() {
        val a = Vec3(1.0, 2.0, -1.0)
        val b = Vec3(5.0, 3.0, 1.0)
        val c = Vec3(2.0, 7.0, 2.0)

        val crossRes = AreaEngine.triangleAreaCrossProduct(a, b, c)
        val heronRes = AreaEngine.triangleAreaHeron(
            a.distanceTo(b),
            b.distanceTo(c),
            c.distanceTo(a)
        )
        assertTrue(crossRes is ValidationResult.Success)
        assertTrue(heronRes is ValidationResult.Success)
        assertEquals(
            (crossRes as ValidationResult.Success).value.areaSquareMeters,
            (heronRes as ValidationResult.Success).value.areaSquareMeters,
            eps
        )
    }

    @Test
    fun circleArea_exact() {
        val r = 2.5
        val res = AreaEngine.circleArea(r)
        assertTrue(res is ValidationResult.Success)
        val area = (res as ValidationResult.Success).value
        assertEquals(PI * r * r, area.areaSquareMeters, eps)
        assertEquals(2.0 * PI * r, area.perimeterMeters!!, eps)
    }

    @Test
    fun convexPolygon_pentagonInXYPlane() {
        val r = 2.0
        val vertices = (0 until 5).map { i ->
            val theta = 2.0 * PI * i / 5.0
            Vec3(r * cos(theta), r * sin(theta), 0.0)
        }
        val expectedArea = 0.5 * 5.0 * r * r * sin(2.0 * PI / 5.0)
        val res = AreaEngine.polygonArea(vertices)
        assertTrue(res is ValidationResult.Success)
        val area = (res as ValidationResult.Success).value
        assertEquals(expectedArea, area.areaSquareMeters, eps)
        assertFalse(area.isConcave)
        assertEquals(0.0, area.planarityResidualMaxMeters, eps)
    }

    @Test
    fun concavePolygon_LShapeAreaAndFlag() {
        // 4x4 square minus 2x2 upper-right cutout => area = 16 - 4 = 12
        val lShape = listOf(
            Vec3(0.0, 0.0, 0.0),
            Vec3(4.0, 0.0, 0.0),
            Vec3(4.0, 2.0, 0.0),
            Vec3(2.0, 2.0, 0.0),
            Vec3(2.0, 4.0, 0.0),
            Vec3(0.0, 4.0, 0.0)
        )
        val res = AreaEngine.polygonArea(lShape)
        assertTrue(res is ValidationResult.Success)
        val area = (res as ValidationResult.Success).value
        assertEquals(12.0, area.areaSquareMeters, eps)
        assertEquals(16.0, area.perimeterMeters!!, eps)
        assertTrue(area.isConcave)
    }

    @Test
    fun rotated3DPlanarPolygon_preservesExactArea() {
        // 3m x 2m rectangle rotated around X by 37 deg and Y by 23 deg, shifted in 3D
        val ax = Math.toRadians(37.0)
        val ay = Math.toRadians(23.0)
        fun rotateAndShift(x: Double, y: Double): Vec3 {
            val y1 = y * cos(ax)
            val z1 = y * sin(ax)
            val x2 = x * cos(ay) + z1 * sin(ay)
            val z2 = -x * sin(ay) + z1 * cos(ay)
            return Vec3(x2 + 1.5, y1 - 0.8, z2 + 3.2)
        }

        val vertices = listOf(
            rotateAndShift(0.0, 0.0),
            rotateAndShift(3.0, 0.0),
            rotateAndShift(3.0, 2.0),
            rotateAndShift(0.0, 2.0)
        )
        val res = AreaEngine.polygonArea(vertices)
        assertTrue(res is ValidationResult.Success)
        val area = (res as ValidationResult.Success).value
        assertEquals(6.0, area.areaSquareMeters, 1e-6)
        assertTrue(area.planarityResidualMaxMeters < 1e-9)
    }

    @Test
    fun selfIntersectingBowtie_isRejected() {
        val bowtie = listOf(
            Vec3(0.0, 0.0, 0.0),
            Vec3(2.0, 2.0, 0.0),
            Vec3(2.0, 0.0, 0.0),
            Vec3(0.0, 2.0, 0.0)
        )
        val res = AreaEngine.polygonArea(bowtie)
        assertTrue(res is ValidationResult.Failure)
        assertEquals(
            ValidationErrorCode.SELF_INTERSECTING_POLYGON,
            (res as ValidationResult.Failure).errors.first().code
        )
    }

    @Test
    fun degenerateCollinearPolygon_isRejected() {
        val collinear = listOf(
            Vec3(0.0, 0.0, 0.0),
            Vec3(1.0, 1.0, 0.0),
            Vec3(2.0, 2.0, 0.0),
            Vec3(3.0, 3.0, 0.0)
        )
        val res = AreaEngine.polygonArea(collinear)
        assertTrue(res is ValidationResult.Failure)
        assertEquals(
            ValidationErrorCode.DEGENERATE_POLYGON,
            (res as ValidationResult.Failure).errors.first().code
        )
    }

    @Test
    fun nonPlanarPolygon_isRejected() {
        val warped = listOf(
            Vec3(0.0, 0.0, 0.0),
            Vec3(2.0, 0.0, 0.0),
            Vec3(2.0, 2.0, 0.5), // 0.5 m out of plane (> 0.01 m tolerance)
            Vec3(0.0, 2.0, 0.0)
        )
        val res = AreaEngine.polygonArea(warped, planarityToleranceMeters = 0.01)
        assertTrue(res is ValidationResult.Failure)
        assertEquals(
            ValidationErrorCode.NON_PLANAR_POLYGON,
            (res as ValidationResult.Failure).errors.first().code
        )
    }

    @Test
    fun duplicateConsecutiveVertices_areRejected() {
        val dup = listOf(
            Vec3(0.0, 0.0, 0.0),
            Vec3(2.0, 0.0, 0.0),
            Vec3(2.0, 0.0, 0.0),
            Vec3(0.0, 2.0, 0.0)
        )
        val res = AreaEngine.polygonArea(dup)
        assertTrue(res is ValidationResult.Failure)
        assertEquals(
            ValidationErrorCode.DUPLICATE_CONSECUTIVE_POINTS,
            (res as ValidationResult.Failure).errors.first().code
        )
    }
}
