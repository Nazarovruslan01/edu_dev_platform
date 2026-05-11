package com.alanyaholidays.edu.platform.config;

import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;

import static org.mockito.Mockito.*;

class WebSocketConfigTest {

    @Test
    void configureMessageBroker_shouldSetPrefixes() {
        WebSocketConfig config = new WebSocketConfig();
        MessageBrokerRegistry registry = mock(MessageBrokerRegistry.class);

        config.configureMessageBroker(registry);

        verify(registry).enableSimpleBroker("/topic");
        verify(registry).setApplicationDestinationPrefixes("/app");
    }

    @Test
    void registerStompEndpoints_shouldAddEndpoint() {
        WebSocketConfig config = new WebSocketConfig();
        StompEndpointRegistry registry = mock(StompEndpointRegistry.class);
        var builder = mock(org.springframework.web.socket.config.annotation.StompWebSocketEndpointRegistration.class);
        when(registry.addEndpoint("/ws")).thenReturn(builder);

        config.registerStompEndpoints(registry);

        verify(registry).addEndpoint("/ws");
        verify(builder).setAllowedOriginPatterns("*");
    }
}
