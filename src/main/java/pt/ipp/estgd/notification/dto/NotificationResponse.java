package pt.ipp.estgd.notification.dto;

import pt.ipp.estgd.notification.domain.Notification;
import pt.ipp.estgd.notification.domain.NotificationStatus;
import pt.ipp.estgd.notification.domain.Recipient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationResponse {

    private Long id;
    private String subject;
    private String content;
    private List<RecipientDto> recipients;
    private NotificationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;

    public static NotificationResponse fromEntity(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.id = notification.getId();
        response.subject = notification.getSubject();
        response.content = notification.getContent();
        response.status = notification.getStatus();
        response.createdAt = notification.getCreatedAt();
        response.sentAt = notification.getSentAt();

        response.recipients = new ArrayList<>();
        for (Recipient recipient : notification.getRecipients()) {
            response.recipients.add(new RecipientDto(recipient.getAddress(), recipient.getType()));
        }
        return response;
    }

    public static List<NotificationResponse> fromEntities(List<Notification> notifications) {
        List<NotificationResponse> responses = new ArrayList<>();
        for (Notification notification : notifications) {
            responses.add(fromEntity(notification));
        }
        return responses;
    }

    public Long getId() {
        return id;
    }

    public String getSubject() {
        return subject;
    }

    public String getContent() {
        return content;
    }

    public List<RecipientDto> getRecipients() {
        return recipients;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }
}
