package com.github.drackthor.ysortjetbrains.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.xmlb.XmlSerializerUtil

@Service(Service.Level.APP)
@State(
    name = "com.github.drackthor.ysortjetbrains.settings.YsortSettings",
    storages = [Storage("YsortSettings.xml")]
)
class YsortSettings : PersistentStateComponent<YsortSettings> {

    var ysortExecutablePath: String = "ysort"
    var ysortConfigPath: String = ""

    override fun getState(): YsortSettings = this

    override fun loadState(state: YsortSettings) {
        XmlSerializerUtil.copyBean(state, this)
    }

    companion object {
        fun getInstance(): YsortSettings =
            ApplicationManager.getApplication().getService(YsortSettings::class.java)
    }
}
