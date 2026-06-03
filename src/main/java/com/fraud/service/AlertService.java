package com.fraud.service;

import com.fraud.event.FraudEvaluatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter.SseEventBuilder;

@Service
@Slf4j
public class AlertService {

    private final Set<SseEmitter> clients = new CopyOnWriteArraySet<>();

    public SseEmitter registerClient() {
        SseEmitter emitter = new SseEmitter(0L);
        clients.add(emitter);
        emitter.onCompletion(() -> clients.remove(emitter));
        emitter.onTimeout(() -> clients.remove(emitter));
        try {
            SseEventBuilder event = SseEmitter.event().name("connection").data("connected");
            emitter.send(event);
        } catch (IOException e) {
            // ignore
        }
        return emitter;
    }

    public void broadcast(FraudEvaluatedEvent event) {
        clients.forEach(emitter -> {
            try {
                SseEventBuilder ev = SseEmitter.event()
                        .id(event.getTransactionId())
                        .name("fraud-alert")
                        .data(event);
                emitter.send(ev);
            } catch (IOException e) {
                clients.remove(emitter);
                log.debug("Removed emitter due to IO error", e);
            }
        });
    }
}
