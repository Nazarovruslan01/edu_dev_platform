package com.alanyaholidays.edu.plugin.config;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.*;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Service
@State(
    name = "EduSettingsState",
    storages = @Storage("EduPlatformSettings.xml")
)
public final class EduSettingsState implements PersistentStateComponent<EduSettingsState> {

    private String apiUrl = "http://localhost:8080/api";
    private String authToken = "";

    public static EduSettingsState getInstance() {
        return ApplicationManager.getApplication().getService(EduSettingsState.class);
    }

    @Override
    public @Nullable EduSettingsState getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull EduSettingsState state) {
        XmlSerializerUtil.copyBean(state, this);
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getAuthToken() {
        return authToken;
    }

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    public boolean isAuthenticated() {
        return authToken != null && !authToken.isBlank();
    }
}
