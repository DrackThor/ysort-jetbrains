package com.github.drackthor.ysortjetbrains

import com.github.drackthor.ysortjetbrains.settings.YsortSettings
import com.intellij.openapi.application.ApplicationManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class MyPluginTest : BasePlatformTestCase() {

    fun testSettingsDefaults() {
        val settings = ApplicationManager.getApplication().getService(YsortSettings::class.java)
        assertNotNull(settings)
        assertEquals("ysort", settings.ysortExecutablePath)
        assertEquals("", settings.ysortConfigPath)
    }
}
