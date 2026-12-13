package com.vijay.rickmorty.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.vijay.rickmorty.domain.model.ThemeMode
import com.vijay.rickmorty.domain.model.UserPreferences
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * DataStore runs on the plain JVM, so we test the REAL implementation against a temp file.
 * No fake needed. TemporaryFolder deletes the file after each test.
 */
class UserPreferencesRepositoryImplTest {

    @get:Rule
    val tmpFolder: TemporaryFolder = TemporaryFolder.builder().assureDeletion().build()

    private fun kotlinx.coroutines.test.TestScope.createRepository() = UserPreferencesRepositoryImpl(
        PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(tmpFolder.root, "test.preferences_pb") },
        ),
    )

    @Test
    fun `defaults when nothing was saved`() = runTest {
        val repository = createRepository()

        assertEquals(UserPreferences(), repository.userPreferences.first())
    }

    @Test
    fun `saved values are read back`() = runTest {
        val repository = createRepository()

        repository.setThemeMode(ThemeMode.DARK)
        repository.setUseDynamicColor(true)

        assertEquals(
            UserPreferences(themeMode = ThemeMode.DARK, useDynamicColor = true),
            repository.userPreferences.first(),
        )
    }
}
