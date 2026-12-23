package com.example.booking_service.service;

import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

@Component
public class BookingExpirationListener extends KeyExpirationEventMessageListener {

    private final BookingService bookingService;

    public BookingExpirationListener(RedisMessageListenerContainer listenerContainer, BookingService bookingService) {
        super(listenerContainer);
        this.bookingService = bookingService;
    }


    @Override
    public void onMessage(Message message, byte @Nullable [] pattern) {
        String expireKey = message.toString();
        if (!expireKey.startsWith("booking:expiration:")) {
            return;
        }
        Long bookingId = Long.parseLong(expireKey.substring("booking:expiration:".length()));
        bookingService.cancelExpiredBooking(bookingId);
    }
}
