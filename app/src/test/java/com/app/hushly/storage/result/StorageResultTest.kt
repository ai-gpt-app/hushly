package com.app.hushly.storage.result

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class StorageResultTest {

    @Test
    fun `andThen passes the value of a success to the next step`() {
        val result = StorageResult.Success(2).andThen { StorageResult.Success(it * 10) }
        assertEquals(StorageResult.Success(20), result)
    }

    @Test
    fun `andThen skips the next step after NotFound`() {
        var wasCalled = false
        val missing: StorageResult<Int> = StorageResult.NotFound
        val result: StorageResult<Int> = missing.andThen {
            wasCalled = true
            StorageResult.Success(1)
        }
        assertEquals(StorageResult.NotFound, result)
        assertFalse(wasCalled)
    }

    @Test
    fun `andThen skips the next step after a failure`() {
        var wasCalled = false
        val failed: StorageResult<Int> = StorageResult.Failure
        val result: StorageResult<Int> = failed.andThen {
            wasCalled = true
            StorageResult.Success(1)
        }
        assertEquals(StorageResult.Failure, result)
        assertFalse(wasCalled)
    }

    @Test
    fun `the next step may turn a success into a failure`() {
        val result: StorageResult<Int> = StorageResult.Success(1).andThen { StorageResult.Failure }
        assertEquals(StorageResult.Failure, result)
    }

    @Test
    fun `the next step may turn a success into NotFound`() {
        val result: StorageResult<Int> = StorageResult.Success(1).andThen { StorageResult.NotFound }
        assertEquals(StorageResult.NotFound, result)
    }
}