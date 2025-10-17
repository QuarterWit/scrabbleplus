package com.quarterwit.scrabbleplusbackend.chat;

import com.quarterwit.scrabbleplusbackend.chat.dto.ChatMessageDTO;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import static org.assertj.core.api.Assertions.assertThat;

import org.springframework.messaging.converter.StringMessageConverter;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChatWsTest {

    private static final String WS_ENDPOINT = "/ws";
    private static final String SEND_DEST   = "/app/chat/global/send";
    private static final String SUB_TOPIC   = "/topic/chat/global";

    @LocalServerPort int port;
    WebSocketStompClient client;

    @BeforeEach
    void setup() {
        client = new WebSocketStompClient(new StandardWebSocketClient());

        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());

        MappingJackson2MessageConverter conv = new MappingJackson2MessageConverter();
        conv.setObjectMapper(om);
        conv.setStrictContentTypeMatch(false);   // <-- let it parse even if content-type is missing/odd

        client.setMessageConverter(conv);
    }

    @AfterEach
    void tearDown() { if (client != null) client.stop(); }

    @Test
    void diagnose_json_vs_routing() throws Exception {
        StompSession session = connect();

        // two subscribers: DTO (json) + RAW (bytes)
        var dtoInbox = new LinkedBlockingQueue<ChatMessageDTO>();
        var rawInbox = new LinkedBlockingQueue<byte[]>();

        session.subscribe(SUB_TOPIC, new StompFrameHandler() {
            public java.lang.reflect.Type getPayloadType(StompHeaders h) { return ChatMessageDTO.class; }
            public void handleFrame(StompHeaders h, Object p) { dtoInbox.offer((ChatMessageDTO) p); }
        });

        session.subscribe(SUB_TOPIC, new StompFrameHandler() {
            public java.lang.reflect.Type getPayloadType(StompHeaders h) { return byte[].class; }
            public void handleFrame(StompHeaders h, Object p) { rawInbox.offer((byte[]) p); }
        });

        Thread.sleep(300); // tiny settle

        var outgoing = new ChatMessageDTO(null, "alice", "hi", null);
        session.send(SEND_DEST, outgoing);

        // wait up to 5s for either subscriber to receive
        ChatMessageDTO dtoMsg = dtoInbox.poll(5, TimeUnit.SECONDS);
        byte[] rawMsg = rawInbox.poll(5, TimeUnit.SECONDS);

        // Print raw (if any) to help debugging
        if (rawMsg != null) {
            System.out.println("RAW payload on " + SUB_TOPIC + ": " + new String(rawMsg, StandardCharsets.UTF_8));
        } else {
            System.out.println("No RAW payload received on " + SUB_TOPIC);
        }

        // Decision matrix
        if (dtoMsg != null) {
            // ✅ JSON mapped successfully end-to-end
            assertThat(dtoMsg.sender()).isEqualTo("alice");
            assertThat(dtoMsg.content()).isEqualTo("hi");
        } else if (rawMsg != null) {
            // ✅ Routing worked, ❌ DTO conversion failed → JSON/config mismatch
            Assertions.fail("Received RAW payload but DTO mapping failed. See RAW log above. " +
                    "Fix: ensure server sets JSON content-type and has MappingJackson2MessageConverter; " +
                    "client already uses MappingJackson2MessageConverter.");
        } else {
            // ❌ Nothing arrived → subscription/routing problem (but your logger showed SUBSCRIBE + handler ran)
            Assertions.fail("No message received on " + SUB_TOPIC + " (neither RAW nor DTO).");
        }

        session.disconnect();
    }

    // ---- helpers ----

    private StompSession connect() throws Exception {
        String url = "ws://localhost:" + port + WS_ENDPOINT;
        var f = new CompletableFuture<StompSession>();
        client.connect(url, new StompSessionHandlerAdapter() {
            public void afterConnected(StompSession s, StompHeaders h) { f.complete(s); }
            public void handleTransportError(StompSession s, Throwable ex) { f.completeExceptionally(ex); }
        });
        return f.get(7, TimeUnit.SECONDS);
    }
}


// src/test/java/.../chat/EchoWsTest.java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EchoWsTest {
    @LocalServerPort int port;
    WebSocketStompClient client;



    @BeforeEach
    void setup() {
        client = new WebSocketStompClient(new StandardWebSocketClient());
        client.setMessageConverter(new StringMessageConverter()); // 👈 add this
    }

    @AfterEach void down() { if (client != null) client.stop(); }

    @Test void echo_roundtrip() throws Exception {
        var session = connect("ws://localhost:"+port+"/ws");
        var inbox = new java.util.concurrent.LinkedBlockingQueue<String>();

        session.subscribe("/topic/echo", new StompFrameHandler() {
            public java.lang.reflect.Type getPayloadType(StompHeaders h) { return String.class; }
            public void handleFrame(StompHeaders h, Object payload) { inbox.offer((String) payload); }
        });


        Thread.sleep(200); // tiny settle
        session.send("/app/echo", "ping");

        String msg = inbox.poll(5, java.util.concurrent.TimeUnit.SECONDS);
        if (msg==null) throw new AssertionError("No echo");
        org.assertj.core.api.Assertions.assertThat(msg).isEqualTo("echo:ping");

        session.disconnect();
    }

    private StompSession connect(String url) throws Exception {
        var f = new java.util.concurrent.CompletableFuture<StompSession>();
        client.connect(url, new StompSessionHandlerAdapter(){
            public void afterConnected(StompSession s, StompHeaders h){ f.complete(s); }
            public void handleTransportError(StompSession s, Throwable ex){ f.completeExceptionally(ex); }
        });
        return f.get(7, java.util.concurrent.TimeUnit.SECONDS);
    }
}
