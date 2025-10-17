package com.quarterwit.scrabbleplusbackend.shared.config;

import org.springframework.context.ApplicationListener;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.AbstractSubProtocolEvent;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

@Component
public class StompEventsLogger implements ApplicationListener<AbstractSubProtocolEvent> {

    @Override
    public void onApplicationEvent(AbstractSubProtocolEvent event) {
        Message<?> msg = event.getMessage();
        StompHeaderAccessor h = StompHeaderAccessor.wrap(msg);
        String sid = h.getSessionId();
        String dest = h.getDestination();

        if (event instanceof SessionConnectedEvent) {
            System.out.println("🟢 CONNECTED sid=" + sid);
        } else if (event instanceof SessionSubscribeEvent) {
            System.out.println("🟢 SUBSCRIBE dest=" + dest + " sid=" + sid);
        } else if (event instanceof SessionDisconnectEvent) {
            System.out.println("🔴 DISCONNECT sid=" + sid);
        } else {
            System.out.println("ℹ️ " + event.getClass().getSimpleName() + " dest=" + dest + " sid=" + sid);
        }
    }
}
