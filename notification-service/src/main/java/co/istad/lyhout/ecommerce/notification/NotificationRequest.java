package co.istad.lyhout.ecommerce.notification;

import java.util.UUID;

public record NotificationRequest(
        UUID id,
        String message
) { }
