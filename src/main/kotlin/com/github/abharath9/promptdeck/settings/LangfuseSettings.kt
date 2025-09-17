package com.github.abharath9.promptdeck.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.xmlb.XmlSerializerUtil

@State(
    name = "LangfuseSettings",
    storages = [Storage("langfuse-settings.xml")]
)
@Service
class LangfuseSettings : PersistentStateComponent<LangfuseSettings> {

    var langfuseUrl: String = ""
    var publicKey: String = ""
    var secretKey: String = ""
    var isConfigured: Boolean = false

    override fun getState(): LangfuseSettings = this

    override fun loadState(state: LangfuseSettings) {
        XmlSerializerUtil.copyBean(state, this)
    }

    companion object {
        fun getInstance(): LangfuseSettings {
            return ApplicationManager.getApplication().getService(LangfuseSettings::class.java)
        }
    }

    fun isValidConfiguration(): Boolean {
        return langfuseUrl.isNotBlank() &&
               publicKey.isNotBlank() &&
               secretKey.isNotBlank() &&
               isConfigured
    }

    fun clearConfiguration() {
        langfuseUrl = ""
        publicKey = ""
        secretKey = ""
        isConfigured = false
    }
}
