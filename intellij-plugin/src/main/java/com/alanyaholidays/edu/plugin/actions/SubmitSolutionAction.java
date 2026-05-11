package com.alanyaholidays.edu.plugin.actions;

import com.alanyaholidays.edu.plugin.api.PlatformApiClient;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

public class SubmitSolutionAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        Editor editor = e.getData(CommonDataKeys.EDITOR);

        if (project == null || editor == null) {
            Messages.showWarningDialog("Open a file in editor first", "No Editor");
            return;
        }

        String code = editor.getDocument().getText();

        String assignmentId = Messages.showInputDialog(
            project,
            "Enter Assignment ID:",
            "Submit Solution",
            Messages.getQuestionIcon()
        );

        if (assignmentId == null || assignmentId.isBlank()) {
            return;
        }

        ProgressManager.getInstance().run(new Task.Backgroundable(project, "Submitting Solution", false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                indicator.setIndeterminate(true);
                try {
                    PlatformApiClient client = new PlatformApiClient();
                    PlatformApiClient.SubmissionResult result = client.submitSolution(assignmentId, code);

                    Messages.showInfoMessage(
                        String.format("Status: %s\nScore: %d\nFeedback: %s", result.status(), result.score(), result.feedback()),
                        "Submission Result"
                    );
                } catch (IOException ex) {
                    Messages.showErrorDialog("Submission failed: " + ex.getMessage(), "Error");
                }
            }
        });
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        Editor editor = e.getData(CommonDataKeys.EDITOR);
        e.getPresentation().setEnabled(editor != null);
    }
}
