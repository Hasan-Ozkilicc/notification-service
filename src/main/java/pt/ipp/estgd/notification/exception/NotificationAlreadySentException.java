package pt.ipp.estgd.notification.exception;

public class NotificationAlreadySentException extends RuntimeException {

    public NotificationAlreadySentException(Long id) {
        super("Notification with id " + id + " was already sent");
    }
}
