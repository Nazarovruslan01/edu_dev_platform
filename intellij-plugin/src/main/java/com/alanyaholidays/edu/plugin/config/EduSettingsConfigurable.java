package com.alanyaholidays.edu.plugin.config;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.FormBuilder;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public class EduSettingsConfigurable implements Configurable {

    private JPanel panel;
    private JBTextField apiUrlField;
    private JBTextField authTokenField;

    @Override
    public @Nls(capitalization = Nls.Capitalization.Title) String getDisplayName() {
        return "Java Edu Platform";
    }

    @Override
    public @Nullable JComponent createComponent() {
        apiUrlField = new JBTextField();
        authTokenField = new JBTextField();

        panel = FormBuilder.createFormBuilder()
            .addLabeledComponent("API URL:", apiUrlField)
            .addLabeledComponent("Auth Token:", authTokenField)
            .addComponentFillVertically(new JPanel(), 0)
            .getPanel();

        reset();
        return panel;
    }

    @Override
    public boolean isModified() {
        EduSettingsState state = EduSettingsState.getInstance();
        return !apiUrlField.getText().equals(state.getApiUrl())
            || !authTokenField.getText().equals(state.getAuthToken());
    }

    @Override
    public void apply() throws ConfigurationException {
        EduSettingsState state = EduSettingsState.getInstance();
        state.setApiUrl(apiUrlField.getText());
        state.setAuthToken(authTokenField.getText());
    }

    @Override
    public void reset() {
        EduSettingsState state = EduSettingsState.getInstance();
        apiUrlField.setText(state.getApiUrl());
        authTokenField.setText(state.getAuthToken());
    }
}
