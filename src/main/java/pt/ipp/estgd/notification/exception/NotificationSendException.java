package pt.ipp.estgd.notification.exception;

// Thrown by any NotificationSender when the delivery fails,
// so the service does not depend on mail specific exceptions.
public class NotificationSendException extends RuntimeException {

    public NotificationSendException(String message, Throwable cause) {
        super(message, cause);
    }
}
