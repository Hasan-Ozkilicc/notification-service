package pt.ipp.estgd.notification.sender;

import pt.ipp.estgd.notification.domain.Notification;

public interface NotificationSender {

    // Throws NotificationSendException if the notification could not be delivered
    void send(Notification notification);
}
