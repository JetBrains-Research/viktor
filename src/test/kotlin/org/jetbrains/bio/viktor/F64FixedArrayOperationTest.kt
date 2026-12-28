package org.jetbrains.bio.viktor

import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import kotlin.test.assertNotEquals

class F64FixedArrayOperationTest {

    @Before
    fun setup() {
        System.setProperty(FORCE_VECTOR_API, "true")
    }

    @After()
    fun tearDown() {
        System.clearProperty(FORCE_VECTOR_API)
    }

    @Test fun equals() {
        val m = F64Array(2, 3, 4) { i, j, k -> 1.0 * i + 2 * j + 3 * k }

        Assert.assertEquals(m, m)
        Assert.assertEquals(m, m.copy())
        assertNotEquals(m, m.exp())
        assertNotEquals(m.toArray(), m)
        assertNotEquals(m, m.flatten())
    }

    @Test fun toString2() {
        Assert.assertEquals("[[0], [0]]", F64Array(2, 1).toString())
        Assert.assertEquals("[[0, 0]]", F64Array(1, 2).toString())
    }

    @Test fun toString2Large() {
        val v = F64Array(1024) { it.toDouble() }
        Assert.assertEquals(
            "[[0, 1], [2, 3], ..., [1020, 1021], [1022, 1023]]",
            v.reshape(512, 2).toString(4)
        )
        Assert.assertEquals(
            "[[0, 1, ..., 510, 511], [512, 513, ..., 1022, 1023]]",
            v.reshape(2, 512).toString(4)
        )
    }

    @Test fun toString3() {
        Assert.assertEquals("[[[0]]]", F64Array(1, 1, 1).toString())
        Assert.assertEquals(
            "[[[0], [0]], [[0], [0]], [[0], [0]]]",
            F64Array(3, 2, 1).toString()
        )
    }

    @Test fun toStringNormal() {
        Assert.assertEquals("[42]", F64Array.of(42.0).toString())
        Assert.assertEquals("[0, 1, 2, 3]", gappedArray(0..3).toString())
    }

    @Test fun toStringLarge() {
        val v = gappedArray(0..1023)
        Assert.assertEquals("[0, ..., 1023]", v.toString(2))
        Assert.assertEquals("[0, ..., 1022, 1023]", v.toString(3))
        Assert.assertEquals("[0, 1, ..., 1022, 1023]", v.toString(4))
    }

    @Test fun toStringNanInf() {
        val v = F64Array.of(
            Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 42.0
        )
        Assert.assertEquals("[nan, inf, -inf, 42]", v.toString())
    }

    @Test fun logAddExpSpecialValues() {
        // Large enough for F64LargeDenseArray, length not a multiple of any
        // SIMD species, special values in both vectorized body and scalar tail
        val n = 259
        val a = F64Array(n) { it * 0.1 - 12.0 }
        val b = F64Array(n) { 6.0 - it * 0.1 }
        for (pos in intArrayOf(0, 1, 2, 3, 4, 5, n - 3, n - 2, n - 1)) {
            a[pos] = Double.NEGATIVE_INFINITY
            b[pos] = Double.NEGATIVE_INFINITY
        }
        a[6] = Double.NEGATIVE_INFINITY            // one zero probability
        b[7] = Double.NEGATIVE_INFINITY
        a[8] = Double.POSITIVE_INFINITY
        b[9] = Double.POSITIVE_INFINITY
        a[10] = Double.NaN
        b[11] = Double.NaN

        val expected = DoubleArray(n) { a[it] logAddExp b[it] }

        val copied = a logAddExp b
        val assigned = a.copy().apply { logAddExpAssign(b) }
        for (i in 0 until n) {
            Assert.assertEquals("logAddExp at $i", expected[i], copied[i], 1e-12)
            Assert.assertEquals("logAddExpAssign at $i", expected[i], assigned[i], 1e-12)
        }
    }

}
