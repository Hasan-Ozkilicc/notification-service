package pt.ipp.estgd.notification.sender;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import pt.ipp.estgd.notification.domain.Notification;
import pt.ipp.estgd.notification.domain.Recipient;
import pt.ipp.estgd.notification.domain.RecipientType;
import pt.ipp.estgd.notification.exception.NotificationSendException;

import java.util.ArrayList;
import java.util.List;

@Component
public class EmailNotificationSender implements NotificationSender {

    private final JavaMailSender mailSender;
    private final String from;

    public EmailNotificationSender(JavaMailSender mailSender, @Value("${spring.mail.username}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    @Override
    public void send(Notification notification) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setSubject(notification.getSubject());
        message.setText(notification.getContent());

        String[] to = getAddresses(notification, RecipientType.TO);
        String[] cc = getAddresses(notification, RecipientType.CC);
        String[] bcc = getAddresses(notification, RecipientType.BCC);
        if (to.length > 0) {
            message.setTo(to);
        }
        if (cc.length > 0) {
            message.setCc(cc);
        }
        if (bcc.length > 0) {
            message.setBcc(bcc);
        }

        try {
            mailSender.send(message);
        } catch (MailException e) {
            throw new NotificationSendException("Could not send email for notification " + notification.getId(), e);
        }
    }

    private String[] getAddresses(Notification notification, RecipientType type) {
        List<String> addresses = new ArrayList<>();
        for (Recipient recipient : notification.getRecipients()) {
            if (recipient.getType() == type) {
                addresses.add(recipient.getAddress());
            }
        }
        return addresses.toArray(new String[0]);
    }
}
