package com.example.pdftron

import com.example.pdftron.core.state.AppStateManager
import com.example.pdftron.data.model.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppStateManagerTest {

    @Before
    fun setUp() {
        AppStateManager.logout()
    }

    @Test
    fun initialState_isLoggedOut() {
        assertFalse(AppStateManager.isLoggedIn)
        assertNull(AppStateManager.currentUser)
        assertNull(AppStateManager.appState.value.token)
    }

    @Test
    fun setLoggedIn_updatesState() {
        val user = User(studentId = "STU123", name = "Test User")
        AppStateManager.setLoggedIn(isLoggedIn = true, user = user, token = "token_abc")

        assertTrue(AppStateManager.isLoggedIn)
        assertEquals("STU123", AppStateManager.currentUser?.studentId)
        assertEquals("token_abc", AppStateManager.appState.value.token)
    }

    @Test
    fun logout_clearsState() {
        val user = User(studentId = "STU123")
        AppStateManager.setLoggedIn(isLoggedIn = true, user = user, token = "token_abc")
        AppStateManager.logout()

        assertFalse(AppStateManager.isLoggedIn)
        assertNull(AppStateManager.currentUser)
        assertNull(AppStateManager.appState.value.token)
    }
}
