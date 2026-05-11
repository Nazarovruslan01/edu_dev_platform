package com.alanyaholidays.edu.platform.service;

import com.alanyaholidays.edu.platform.dto.ExecutionProgressMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExecutionProgressService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendProgress(UUID userId, ExecutionProgressMessage message) {
        String destination = "/topic/execution/" + userId;
        log.debug("Sending progress to {}: {}", destination, message);
        messagingTemplate.convertAndSend(destination, message);
    }
}
