package com.alanyaholidays.edu.platform.service;

import com.alanyaholidays.edu.platform.dto.ExecutionProgressMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ExecutionProgressServiceTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private ExecutionProgressService progressService;

    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
    }

    @Test
    void sendProgress_shouldSendToCorrectDestination() {
        ExecutionProgressMessage message = ExecutionProgressMessage.started("assignment-1", 3);

        progressService.sendProgress(userId, message);

        ArgumentCaptor<String> destinationCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<ExecutionProgressMessage> messageCaptor = ArgumentCaptor.forClass(ExecutionProgressMessage.class);
        verify(messagingTemplate).convertAndSend(destinationCaptor.capture(), messageCaptor.capture());

        assertThat(destinationCaptor.getValue()).isEqualTo("/topic/execution/" + userId);
        assertThat(messageCaptor.getValue().type()).isEqualTo("STARTED");
    }

    @Test
    void sendProgress_shouldSendTestCompleted() {
        ExecutionProgressMessage message = ExecutionProgressMessage.testCompleted(
            "assignment-1", 1, 3, "Test 1", true, "output", "", 100L
        );

        progressService.sendProgress(userId, message);

        ArgumentCaptor<ExecutionProgressMessage> captor = ArgumentCaptor.forClass(ExecutionProgressMessage.class);
        verify(messagingTemplate).convertAndSend(anyString(), captor.capture());

        assertThat(captor.getValue().type()).isEqualTo("TEST_COMPLETED");
        assertThat(captor.getValue().passed()).isTrue();
    }

    @Test
    void sendProgress_shouldSendFinished() {
        ExecutionProgressMessage message = ExecutionProgressMessage.finished("assignment-1", 3, 3, "All passed");

        progressService.sendProgress(userId, message);

        ArgumentCaptor<ExecutionProgressMessage> captor = ArgumentCaptor.forClass(ExecutionProgressMessage.class);
        verify(messagingTemplate).convertAndSend(anyString(), captor.capture());

        assertThat(captor.getValue().type()).isEqualTo("FINISHED");
        assertThat(captor.getValue().passed()).isTrue();
    }
}
