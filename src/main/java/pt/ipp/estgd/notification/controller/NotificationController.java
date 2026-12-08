package pt.ipp.estgd.notification.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.ipp.estgd.notification.domain.Notification;
import pt.ipp.estgd.notification.dto.CreateNotificationRequest;
import pt.ipp.estgd.notification.dto.NotificationResponse;
import pt.ipp.estgd.notification.service.NotificationService;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(@Valid @RequestBody CreateNotificationRequest request) {
        Notification notification = notificationService.createNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(NotificationResponse.fromEntity(notification));
    }

    @PostMapping("/{id}/send")
    public NotificationResponse sendNotification(@PathVariable Long id) {
        Notification notification = notificationService.sendNotification(id);
        return NotificationResponse.fromEntity(notification);
    }

    @GetMapping
    public List<NotificationResponse> getAllNotifications() {
        return NotificationResponse.fromEntities(notificationService.getAllNotifications());
    }

    @GetMapping("/{id}")
    public NotificationResponse getNotification(@PathVariable Long id) {
        return NotificationResponse.fromEntity(notificationService.getNotification(id));
    }
}
