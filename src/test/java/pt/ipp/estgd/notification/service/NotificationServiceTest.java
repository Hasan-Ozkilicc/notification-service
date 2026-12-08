package pt.ipp.estgd.notification.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.ipp.estgd.notification.domain.Notification;
import pt.ipp.estgd.notification.domain.NotificationStatus;
import pt.ipp.estgd.notification.domain.Recipient;
import pt.ipp.estgd.notification.domain.RecipientType;
import pt.ipp.estgd.notification.dto.CreateNotificationRequest;
import pt.ipp.estgd.notification.dto.RecipientDto;
import pt.ipp.estgd.notification.exception.NotificationAlreadySentException;
import pt.ipp.estgd.notification.exception.NotificationNotFoundException;
import pt.ipp.estgd.notification.exception.NotificationSendException;
import pt.ipp.estgd.notification.repository.NotificationRepository;
import pt.ipp.estgd.notification.sender.NotificationSender;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationSender notificationSender;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void createNotificationSavesItAsPending() {
        List<RecipientDto> recipients = new ArrayList<>();
        recipients.add(new RecipientDto("to@example.com", RecipientType.TO));
        recipients.add(new RecipientDto("cc@example.com", RecipientType.CC));
        CreateNotificationRequest request = new CreateNotificationRequest("Test subject", "Hello", recipients);
        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Notification result = notificationService.createNotification(request);

        assertEquals("Test subject", result.getSubject());
        assertEquals("Hello", result.getContent());
        assertEquals(2, result.getRecipients().size());
        assertEquals(RecipientType.CC, result.getRecipients().get(1).getType());
        assertEquals(NotificationStatus.PENDING, result.getStatus());
        assertNotNull(result.getCreatedAt());
        assertNull(result.getSentAt());
        verify(notificationSender, never()).send(any());
    }

    @Test
    void sendNotificationMarksItAsSent() {
        Notification notification = createPendingNotification();
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(notification)).thenReturn(notification);

        Notification result = notificationService.sendNotification(1L);

        verify(notificationSender).send(notification);
        assertEquals(NotificationStatus.SENT, result.getStatus());
        assertNotNull(result.getSentAt());
    }

    @Test
    void sendNotificationMarksItAsFailedWhenSenderFails() {
        Notification notification = createPendingNotification();
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(notification)).thenReturn(notification);
        doThrow(new NotificationSendException("SMTP error", null)).when(notificationSender).send(notification);

        Notification result = notificationService.sendNotification(1L);

        assertEquals(NotificationStatus.FAILED, result.getStatus());
        assertNull(result.getSentAt());
    }

    @Test
    void sendNotificationThrowsWhenAlreadySent() {
        Notification notification = createPendingNotification();
        notification.markAsSent();
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));

        assertThrows(NotificationAlreadySentException.class, () -> notificationService.sendNotification(1L));
        verify(notificationSender, never()).send(any());
    }

    @Test
    void getNotificationThrowsWhenNotFound() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotificationNotFoundException.class, () -> notificationService.getNotification(99L));
    }

    private Notification createPendingNotification() {
        List<Recipient> recipients = new ArrayList<>();
        recipients.add(new Recipient("to@example.com", RecipientType.TO));
        Notification notification = new Notification("Test subject", "Hello", recipients);
        notification.setId(1L);
        return notification;
    }
}
