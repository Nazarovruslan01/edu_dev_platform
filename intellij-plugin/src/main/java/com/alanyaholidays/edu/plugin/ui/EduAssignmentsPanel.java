package com.alanyaholidays.edu.plugin.ui;

import com.alanyaholidays.edu.plugin.api.PlatformApiClient;
import com.alanyaholidays.edu.plugin.config.EduSettingsState;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.EditorFactory;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBList;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextArea;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class EduAssignmentsPanel extends JPanel {

    private final Project project;
    private final PlatformApiClient apiClient;
    private final DefaultListModel<PlatformApiClient.Assignment> listModel;
    private final JBList<PlatformApiClient.Assignment> assignmentsList;
    private final JBTextArea detailsArea;
    private final JBLabel statusLabel;

    private String currentCourseId = "00000000-0000-0000-0000-000000000001"; // Default demo course

    public EduAssignmentsPanel(Project project) {
        super(new BorderLayout());
        this.project = project;
        this.apiClient = new PlatformApiClient();

        // Top: status + controls
        JPanel topPanel = new JPanel(new BorderLayout());
        statusLabel = new JBLabel("Not authenticated");
        JButton loadButton = new JButton("Load Assignments");
        loadButton.addActionListener(e -> loadAssignments());
        topPanel.add(statusLabel, BorderLayout.WEST);
        topPanel.add(loadButton, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Center: split pane with list and details
        listModel = new DefaultListModel<>();
        assignmentsList = new JBList<>(listModel);
        assignmentsList.setCellRenderer(new AssignmentRenderer());
        assignmentsList.addListSelectionListener(e -> showDetails());

        detailsArea = new JBTextArea(10, 40);
        detailsArea.setEditable(false);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setLineWrap(true);

        JSplitPane splitPane = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            new JBScrollPane(assignmentsList),
            new JBScrollPane(detailsArea)
        );
        splitPane.setResizeWeight(0.5);
        add(splitPane, BorderLayout.CENTER);

        // Bottom: action buttons
        JPanel bottomPanel = new JPanel(new FlowLayout());
        JButton openButton = new JButton("Open in Editor");
        openButton.addActionListener(e -> openInEditor());
        JButton submitButton = new JButton("Submit Solution");
        submitButton.addActionListener(e -> submitSolution());
        bottomPanel.add(openButton);
        bottomPanel.add(submitButton);
        add(bottomPanel, BorderLayout.SOUTH);

        updateAuthStatus();
    }

    private void updateAuthStatus() {
        if (EduSettingsState.getInstance().isAuthenticated()) {
            statusLabel.setText("Authenticated");
            statusLabel.setForeground(new Color(0x16a34a));
        } else {
            statusLabel.setText("Not authenticated - set token in Settings");
            statusLabel.setForeground(new Color(0xdc2626));
        }
    }

    private void loadAssignments() {
        updateAuthStatus();

        ApplicationManager.getApplication().executeOnPooledThread(() -> {
            try {
                List<PlatformApiClient.Assignment> assignments = apiClient.getAssignments(currentCourseId);
                ApplicationManager.getApplication().invokeLater(() -> {
                    listModel.clear();
                    assignments.forEach(listModel::addElement);
                    if (assignments.isEmpty()) {
                        detailsArea.setText("No assignments found for this course.");
                    }
                });
            } catch (IOException e) {
                ApplicationManager.getApplication().invokeLater(() ->
                    Messages.showErrorDialog("Failed to load assignments: " + e.getMessage(), "Error")
                );
            }
        });
    }

    private void showDetails() {
        PlatformApiClient.Assignment selected = assignmentsList.getSelectedValue();
        if (selected == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("Title: ").append(selected.title()).append("\n\n");
        sb.append("Description: ").append(selected.description()).append("\n\n");
        sb.append("Instructions: ").append(selected.instructions()).append("\n\n");
        sb.append("Attempts: ").append(selected.attemptsUsed()).append(" / ").append(selected.maxAttempts()).append("\n");
        sb.append("Status: ").append(selected.lastStatus()).append("\n");
        sb.append("Time Limit: ").append(selected.timeLimitMinutes()).append(" minutes\n");
        if (selected.starterCode() != null && !selected.starterCode().isBlank()) {
            sb.append("\n--- Starter Code ---\n").append(selected.starterCode());
        }
        detailsArea.setText(sb.toString());
    }

    private void openInEditor() {
        PlatformApiClient.Assignment selected = assignmentsList.getSelectedValue();
        if (selected == null) {
            Messages.showWarningDialog("Select an assignment first", "No Selection");
            return;
        }

        ApplicationManager.getApplication().invokeLater(() -> {
            try {
                String fileName = "Assignment_" + selected.id().substring(0, 8) + ".java";
                File tempFile = new File(System.getProperty("java.io.tmpdir"), fileName);
                String code = selected.starterCode() != null ? selected.starterCode() : "public class Main {\n    public static void main(String[] args) {\n        \n    }\n}";
                java.nio.file.Files.writeString(tempFile.toPath(), code);

                VirtualFile virtualFile = LocalFileSystem.getInstance().refreshAndFindFileByIoFile(tempFile);
                if (virtualFile != null) {
                    FileEditorManager.getInstance(project).openFile(virtualFile, true);
                }
            } catch (IOException e) {
                Messages.showErrorDialog("Failed to open file: " + e.getMessage(), "Error");
            }
        });
    }

    private void submitSolution() {
        PlatformApiClient.Assignment selected = assignmentsList.getSelectedValue();
        if (selected == null) {
            Messages.showWarningDialog("Select an assignment first", "No Selection");
            return;
        }

        Editor editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
        if (editor == null) {
            Messages.showWarningDialog("Open a file in editor first", "No Editor");
            return;
        }

        String code = editor.getDocument().getText();

        ApplicationManager.getApplication().executeOnPooledThread(() -> {
            try {
                PlatformApiClient.SubmissionResult result = apiClient.submitSolution(selected.id(), code);
                ApplicationManager.getApplication().invokeLater(() -> {
                    String message = String.format(
                        "Status: %s\nScore: %d\nFeedback: %s",
                        result.status(), result.score(), result.feedback()
                    );
                    Messages.showInfoMessage(message, "Submission Result");
                });
            } catch (IOException e) {
                ApplicationManager.getApplication().invokeLater(() ->
                    Messages.showErrorDialog("Submit failed: " + e.getMessage(), "Error")
                );
            }
        });
    }

    private static class AssignmentRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
            JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus
        ) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof PlatformApiClient.Assignment assignment) {
                setText(assignment.title() + " (" + assignment.lastStatus() + ")");
            }
            return this;
        }
    }
}
