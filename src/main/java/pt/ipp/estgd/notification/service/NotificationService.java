package pt.ipp.estgd.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pt.ipp.estgd.notification.domain.Notification;
import pt.ipp.estgd.notification.domain.NotificationStatus;
import pt.ipp.estgd.notification.domain.Recipient;
import pt.ipp.estgd.notification.dto.CreateNotificationRequest;
import pt.ipp.estgd.notification.dto.RecipientDto;
import pt.ipp.estgd.notification.exception.NotificationAlreadySentException;
import pt.ipp.estgd.notification.exception.NotificationNotFoundException;
import pt.ipp.estgd.notification.exception.NotificationSendException;
import pt.ipp.estgd.notification.repository.NotificationRepository;
import pt.ipp.estgd.notification.sender.NotificationSender;

import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final NotificationSender notificationSender;

    public NotificationService(NotificationRepository notificationRepository, NotificationSender notificationSender) {
        this.notificationRepository = notificationRepository;
        this.notificationSender = notificationSender;
    }

    public Notification createNotification(CreateNotificationRequest request) {
        List<Recipient> recipients = new ArrayList<>();
        for (RecipientDto recipientDto : request.getRecipients()) {
            recipients.add(new Recipient(recipientDto.getAddress().trim(), recipientDto.getType()));
        }

        Notification notification = new Notification(request.getSubject(), request.getContent(), recipients);
        return notificationRepository.save(notification);
    }

    public Notification sendNotification(Long id) {
        Notification notification = getNotification(id);
        if (notification.getStatus() == NotificationStatus.SENT) {
            throw new NotificationAlreadySentException(id);
        }

        // Phase 2: failure handling and retries will be added here
        try {
            notificationSender.send(notification);
            notification.markAsSent();
        } catch (NotificationSendException e) {
            log.error("Sending notification {} failed", id, e);
            notification.markAsFailed();
        }
        return notificationRepository.save(notification);
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAllByOrderByCreatedAtDesc();
    }

    public Notification getNotification(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException(id));
    }
}
