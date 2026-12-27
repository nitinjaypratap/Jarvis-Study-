package com.jarvis.topper.quantum.domain.geometry

import com.jarvis.topper.quantum.domain.accuracy.MeasurementConfidence
import com.jarvis.topper.quantum.domain.accuracy.MeasurementSource
import com.jarvis.topper.quantum.domain.accuracy.MeasurementStatus
import com.jarvis.topper.quantum.domain.accuracy.MeasurementUncertainty
import com.jarvis.topper.quantum.domain.model.AreaResult
import com.jarvis.topper.quantum.domain.model.Vec3
import com.jarvis.topper.quantum.domain.validation.QuantumValidator
import com.jarvis.topper.quantum.domain.validation.ValidationErrorCode
import com.jarvis.topper.quantum.domain.validation.ValidationResult
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Pure-Kotlin 2D/3D area calculation engine operating strictly in SI square meters (m^2).
 *
 * Uses best-fit plane projection via symmetric 3x3 Jacobi eigendecomposition for
 * irregular 3D polygons, plus planarity residual verification, self-intersection
 * rejection, and concavity detection.
 */
object AreaEngine {

    /**
     * Default maximum allowed perpendicular deviation (meters) from the best-fit plane
     * before a 3D polygon is rejected as non-planar.
     */
    const val DEFAULT_PLANARITY_TOLERANCE_METERS = 0.01 // 1 cm

    private data class Vec2(val x: Double, val y: Double)

    fun squareArea(
        sideMeters: Double,
        source: MeasurementSource = MeasurementSource.MANUAL_INPUT
    ): ValidationResult<AreaResult> {
        val sideCheck = QuantumValidator.validatePositiveDimension(sideMeters, "sideMeters")
        if (sideCheck is ValidationResult.Failure) return sideCheck
        val overflowCheck = QuantumValidator.validateProductOverflow(sideMeters, sideMeters, field = "squareArea")
        if (overflowCheck is ValidationResult.Failure) return overflowCheck

        val area = sideMeters * sideMeters
        val perimeter = 4.0 * sideMeters
        return ValidationResult.Success(
            AreaResult(
                shapeName = "Square",
                areaSquareMeters = area,
                perimeterMeters = if (perimeter.isFinite()) perimeter else null,
                status = MeasurementStatus.VALID,
                confidence = manualOrInvalid(source),
                source = source,
                uncertainty = MeasurementUncertainty.unmeasured("m²")
            )
        )
    }

    fun rectangleArea(
        lengthMeters: Double,
        widthMeters: Double,
        source: MeasurementSource = MeasurementSource.MANUAL_INPUT
    ): ValidationResult<AreaResult> {
        val lCheck = QuantumValidator.validatePositiveDimension(lengthMeters, "lengthMeters")
        if (lCheck is ValidationResult.Failure) return lCheck
        val wCheck = QuantumValidator.validatePositiveDimension(widthMeters, "widthMeters")
        if (wCheck is ValidationResult.Failure) return wCheck
        val overflowCheck = QuantumValidator.validateProductOverflow(lengthMeters, widthMeters, field = "rectangleArea")
        if (overflowCheck is ValidationResult.Failure) return overflowCheck

        val area = lengthMeters * widthMeters
        val perimeter = 2.0 * (lengthMeters + widthMeters)
        return ValidationResult.Success(
            AreaResult(
                shapeName = "Rectangle",
                areaSquareMeters = area,
                perimeterMeters = if (perimeter.isFinite()) perimeter else null,
                status = MeasurementStatus.VALID,
                confidence = manualOrInvalid(source),
                source = source,
                uncertainty = MeasurementUncertainty.unmeasured("m²")
            )
        )
    }

    fun triangleAreaCrossProduct(
        a: Vec3,
        b: Vec3,
        c: Vec3,
        source: MeasurementSource = MeasurementSource.MANUAL_INPUT
    ): ValidationResult<AreaResult> {
        val dupCheck = QuantumValidator.validateNoDuplicateConsecutivePoints(listOf(a, b, c), closed = true)
        if (dupCheck is ValidationResult.Failure) return dupCheck

        val ab = b - a
        val ac = c - a
        val cross = ab.cross(ac)
        val crossMag = cross.magnitude()
        val area = 0.5 * crossMag

        if (!area.isFinite() || area <= QuantumValidator.MIN_TRIANGLE_AREA_SQ_METERS) {
            return ValidationResult.failure(
                ValidationErrorCode.DEGENERATE_TRIANGLE,
                "triangleVertices",
                "Triangle vertices are collinear or have near-zero area."
            )
        }

        val perimeter = a.distanceTo(b) + b.distanceTo(c) + c.distanceTo(a)
        return ValidationResult.Success(
            AreaResult(
                shapeName = "Triangle (Cross Product)",
                areaSquareMeters = area,
                perimeterMeters = if (perimeter.isFinite()) perimeter else null,
                planeNormal = cross.normalizedOrNull(),
                status = MeasurementStatus.VALID,
                confidence = manualOrInvalid(source),
                source = source,
                uncertainty = MeasurementUncertainty.unmeasured("m²")
            )
        )
    }

    fun triangleAreaHeron(
        sideAMeters: Double,
        sideBMeters: Double,
        sideCMeters: Double,
        source: MeasurementSource = MeasurementSource.MANUAL_INPUT
    ): ValidationResult<AreaResult> {
        val sidesCheck = QuantumValidator.validateTriangleSides(sideAMeters, sideBMeters, sideCMeters)
        if (sidesCheck is ValidationResult.Failure) return sidesCheck

        // Kahan's numerically stable Heron formula avoids catastrophic cancellation on thin triangles
        val sorted = doubleArrayOf(sideAMeters, sideBMeters, sideCMeters).apply { sortDescending() }
        val a = sorted[0]
        val b = sorted[1]
        val c = sorted[2]

        val term1 = a + (b + c)
        val term2 = c - (a - b)
        val term3 = c + (a - b)
        val term4 = a + (b - c)

        val product = term1 * term2 * term3 * term4
        if (!product.isFinite() || product <= 0.0) {
            return ValidationResult.failure(
                ValidationErrorCode.DEGENERATE_TRIANGLE,
                "sides",
                "Sides produce a degenerate or non-finite triangle area."
            )
        }

        val area = 0.25 * sqrt(product)
        if (!area.isFinite() || area <= QuantumValidator.MIN_TRIANGLE_AREA_SQ_METERS) {
            return ValidationResult.failure(
                ValidationErrorCode.DEGENERATE_TRIANGLE,
                "sides",
                "Triangle area is below minimum non-degenerate threshold."
            )
        }

        return ValidationResult.Success(
            AreaResult(
                shapeName = "Triangle (Heron)",
                areaSquareMeters = area,
                perimeterMeters = a + b + c,
                status = MeasurementStatus.VALID,
                confidence = manualOrInvalid(source),
                source = source,
                uncertainty = MeasurementUncertainty.unmeasured("m²")
            )
        )
    }

    fun circleArea(
        radiusMeters: Double,
        source: MeasurementSource = MeasurementSource.MANUAL_INPUT
    ): ValidationResult<AreaResult> {
        val rCheck = QuantumValidator.validateRadius(radiusMeters, "radiusMeters")
        if (rCheck is ValidationResult.Failure) return rCheck
        val overflowCheck = QuantumValidator.validateProductOverflow(PI, radiusMeters, radiusMeters, field = "circleArea")
        if (overflowCheck is ValidationResult.Failure) return overflowCheck

        val area = PI * radiusMeters * radiusMeters
        val circumference = 2.0 * PI * radiusMeters
        return ValidationResult.Success(
            AreaResult(
                shapeName = "Circle",
                areaSquareMeters = area,
                perimeterMeters = if (circumference.isFinite()) circumference else null,
                status = MeasurementStatus.VALID,
                confidence = manualOrInvalid(source),
                source = source,
                uncertainty = MeasurementUncertainty.unmeasured("m²")
            )
        )
    }

    /**
     * Computes area for a simple ordered 3D polygon (convex or concave) by:
     * 1. Validating vertex count and non-duplicate consecutive vertices.
     * 2. Computing the least-squares best-fit plane via Jacobi eigendecomposition.
     * 3. Computing max & RMS planarity residuals and rejecting non-planar shapes.
     * 4. Projecting vertices onto the plane's orthonormal 2D basis (u, v).
     * 5. Rejecting any self-intersecting edges (proper crossing or collinear overlap).
     * 6. Applying the 2D shoelace formula and reporting concavity.
     */
    fun polygonArea(
        vertices: List<Vec3>,
        planarityToleranceMeters: Double = DEFAULT_PLANARITY_TOLERANCE_METERS,
        source: MeasurementSource = MeasurementSource.MANUAL_INPUT
    ): ValidationResult<AreaResult> {
        if (vertices.size < 3) {
            return ValidationResult.failure(
                ValidationErrorCode.INSUFFICIENT_POINTS,
                "vertices",
                "At least 3 unique ordered vertices are required for a polygon (got ${vertices.size})."
            )
        }

        val tolCheck = QuantumValidator.validateNonNegative(planarityToleranceMeters, "planarityToleranceMeters")
        if (tolCheck is ValidationResult.Failure) return tolCheck

        val dupCheck = QuantumValidator.validateNoDuplicateConsecutivePoints(vertices, closed = true)
        if (dupCheck is ValidationResult.Failure) return dupCheck

        // 1. Centroid & centered coordinates
        val n = vertices.size
        val cx = vertices.sumOf { it.x } / n
        val cy = vertices.sumOf { it.y } / n
        val cz = vertices.sumOf { it.z } / n
        val centroid = Vec3(cx, cy, cz)
        val centered = vertices.map { it - centroid }

        // 2. Symmetric 3x3 covariance matrix
        var m00 = 0.0; var m01 = 0.0; var m02 = 0.0
        var m11 = 0.0; var m12 = 0.0; var m22 = 0.0
        for (p in centered) {
            m00 += p.x * p.x
            m01 += p.x * p.y
            m02 += p.x * p.z
            m11 += p.y * p.y
            m12 += p.y * p.z
            m22 += p.z * p.z
        }

        val basis = fitPlaneBasisJacobi(m00, m01, m02, m11, m12, m22)
            ?: return ValidationResult.failure(
                ValidationErrorCode.DEGENERATE_POLYGON,
                "vertices",
                "Polygon vertices are collinear or coincident; cannot define a plane."
            )
        val (axisU, axisV, normal) = basis

        // 3. Planarity residuals
        var maxResidual = 0.0
        var sumSqResidual = 0.0
        for (p in centered) {
            val d = abs(p.dot(normal))
            if (d > maxResidual) maxResidual = d
            sumSqResidual += d * d
        }
        val rmsResidual = sqrt(sumSqResidual / n)

        if (maxResidual > planarityToleranceMeters) {
            return ValidationResult.failure(
                ValidationErrorCode.NON_PLANAR_POLYGON,
                "vertices",
                "Polygon is non-planar (max deviation ${"%.4f".format(maxResidual)} m exceeds tolerance $planarityToleranceMeters m)."
            )
        }

        // 4. Project into local 2D plane coordinates
        val projected = centered.map { Vec2(it.dot(axisU), it.dot(axisV)) }

        // 5. Reject self-intersecting simple polygon edges
        if (hasSelfIntersection(projected)) {
            return ValidationResult.failure(
                ValidationErrorCode.SELF_INTERSECTING_POLYGON,
                "vertices",
                "Polygon edges intersect each other. Reorder vertices to form a simple polygon."
            )
        }

        // 6. Shoelace formula (2D signed area) & 3D perimeter
        var signedAreaSum = 0.0
        var perimeter = 0.0
        for (i in 0 until n) {
            val j = (i + 1) % n
            signedAreaSum += projected[i].x * projected[j].y - projected[j].x * projected[i].y
            perimeter += vertices[i].distanceTo(vertices[j])
        }
        val area = 0.5 * abs(signedAreaSum)

        if (!area.isFinite() || area <= QuantumValidator.MIN_POLYGON_AREA_SQ_METERS) {
            return ValidationResult.failure(
                ValidationErrorCode.DEGENERATE_POLYGON,
                "vertices",
                "Polygon area is zero or below minimum non-degenerate threshold."
            )
        }

        val concave = isConcavePolygon(projected)

        return ValidationResult.Success(
            AreaResult(
                shapeName = if (concave) "Irregular Polygon (Concave)" else "Polygon (Convex)",
                areaSquareMeters = area,
                perimeterMeters = if (perimeter.isFinite()) perimeter else null,
                planarityResidualMaxMeters = maxResidual,
                planarityResidualRmsMeters = rmsResidual,
                planeNormal = normal,
                isConcave = concave,
                status = MeasurementStatus.VALID,
                confidence = manualOrInvalid(source),
                source = source,
                uncertainty = MeasurementUncertainty.unmeasured(
                    "m²",
                    "Mathematical planar projection only; physical sensor uncertainty not yet attached."
                )
            )
        )
    }

    /**
     * Exact Jacobi eigendecomposition for a symmetric 3x3 covariance matrix.
     * Returns orthonormal (u, v, normal) sorted by descending eigenvalue, or null
     * if the points lack 2D spread (collinear / coincident).
     */
    private fun fitPlaneBasisJacobi(
        m00: Double, m01: Double, m02: Double,
        m11: Double, m12: Double, m22: Double
    ): Triple<Vec3, Vec3, Vec3>? {
        val a = arrayOf(
            doubleArrayOf(m00, m01, m02),
            doubleArrayOf(m01, m11, m12),
            doubleArrayOf(m02, m12, m22)
        )
        val v = arrayOf(
            doubleArrayOf(1.0, 0.0, 0.0),
            doubleArrayOf(0.0, 1.0, 0.0),
            doubleArrayOf(0.0, 0.0, 1.0)
        )

        repeat(50) {
            // Find largest off-diagonal element
            var p = 0; var q = 1
            var maxOff = abs(a[0][1])
            if (abs(a[0][2]) > maxOff) { maxOff = abs(a[0][2]); p = 0; q = 2 }
            if (abs(a[1][2]) > maxOff) { maxOff = abs(a[1][2]); p = 1; q = 2 }
            if (maxOff <= 1e-15) return@repeat

            val app = a[p][p]
            val aqq = a[q][q]
            val apq = a[p][q]

            val phi = 0.5 * kotlin.math.atan2(2.0 * apq, aqq - app)
            val c = kotlin.math.cos(phi)
            val s = kotlin.math.sin(phi)

            for (i in 0..2) {
                if (i != p && i != q) {
                    val aip = a[i][p]
                    val aiq = a[i][q]
                    a[i][p] = c * aip - s * aiq
                    a[p][i] = a[i][p]
                    a[i][q] = s * aip + c * aiq
                    a[q][i] = a[i][q]
                }
            }
            a[p][p] = c * c * app - 2.0 * s * c * apq + s * s * aqq
            a[q][q] = s * s * app + 2.0 * s * c * apq + c * c * aqq
            a[p][q] = 0.0
            a[q][p] = 0.0

            for (i in 0..2) {
                val vip = v[i][p]
                val viq = v[i][q]
                v[i][p] = c * vip - s * viq
                v[i][q] = s * vip + c * viq
            }
        }

        val indices = listOf(0, 1, 2).sortedByDescending { a[it][it] }
        val lambda0 = a[indices[0]][indices[0]]
        val lambda1 = a[indices[1]][indices[1]]

        // Require meaningful 2D spread (reject collinear or coincident sets)
        if (!lambda0.isFinite() || lambda0 <= 1e-14 || lambda1 <= 1e-12 * max(1.0, lambda0)) {
            return null
        }

        val u = Vec3(v[0][indices[0]], v[1][indices[0]], v[2][indices[0]]).normalizedOrNull() ?: return null
        val w = Vec3(v[0][indices[1]], v[1][indices[1]], v[2][indices[1]]).normalizedOrNull() ?: return null
        val n = u.cross(w).normalizedOrNull() ?: return null
        val orthoV = n.cross(u).normalizedOrNull() ?: return null

        return Triple(u, orthoV, n)
    }

    private fun hasSelfIntersection(points: List<Vec2>): Boolean {
        val n = points.size
        if (n < 4) return false

        for (i in 0 until n) {
            val a1 = points[i]
            val a2 = points[(i + 1) % n]
            for (j in i + 1 until n) {
                // Skip identical or adjacent edges (which intentionally share a vertex)
                val adjacent = (j == i + 1) || (i == 0 && j == n - 1)
                if (adjacent) continue
                val b1 = points[j]
                val b2 = points[(j + 1) % n]
                if (segmentsIntersect(a1, a2, b1, b2)) return true
            }
        }
        return false
    }

    private fun segmentsIntersect(a: Vec2, b: Vec2, c: Vec2, d: Vec2): Boolean {
        val eps = 1e-11
        val o1 = orient2d(a, b, c)
        val o2 = orient2d(a, b, d)
        val o3 = orient2d(c, d, a)
        val o4 = orient2d(c, d, b)

        if ((o1 > eps && o2 < -eps || o1 < -eps && o2 > eps) &&
            (o3 > eps && o4 < -eps || o3 < -eps && o4 > eps)
        ) {
            return true
        }

        if (abs(o1) <= eps && onSegment(a, c, b, eps)) return true
        if (abs(o2) <= eps && onSegment(a, d, b, eps)) return true
        if (abs(o3) <= eps && onSegment(c, a, d, eps)) return true
        if (abs(o4) <= eps && onSegment(c, b, d, eps)) return true

        return false
    }

    private fun orient2d(a: Vec2, b: Vec2, c: Vec2): Double =
        (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x)

    private fun onSegment(a: Vec2, p: Vec2, b: Vec2, eps: Double): Boolean =
        p.x <= max(a.x, b.x) + eps &&
            p.x + eps >= minOf(a.x, b.x) &&
            p.y <= max(a.y, b.y) + eps &&
            p.y + eps >= minOf(a.y, b.y)

    private fun isConcavePolygon(points: List<Vec2>): Boolean {
        val n = points.size
        if (n < 4) return false
        var hasPositive = false
        var hasNegative = false
        val eps = 1e-11
        for (i in 0 until n) {
            val prev = points[i]
            val curr = points[(i + 1) % n]
            val next = points[(i + 2) % n]
            val cross = orient2d(prev, curr, next)
            if (cross > eps) hasPositive = true
            if (cross < -eps) hasNegative = true
            if (hasPositive && hasNegative) return true
        }
        return false
    }

    private fun manualOrInvalid(source: MeasurementSource): MeasurementConfidence =
        if (source == MeasurementSource.UNKNOWN) MeasurementConfidence.INVALID else MeasurementConfidence.HIGH
}
