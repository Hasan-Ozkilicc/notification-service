package pt.ipp.estgd.notification.sender;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import pt.ipp.estgd.notification.domain.Notification;
import pt.ipp.estgd.notification.domain.Recipient;
import pt.ipp.estgd.notification.domain.RecipientType;
import pt.ipp.estgd.notification.exception.NotificationSendException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailNotificationSenderTest {

    @Mock
    private JavaMailSender mailSender;

    private EmailNotificationSender emailSender;

    @BeforeEach
    void setUp() {
        emailSender = new EmailNotificationSender(mailSender, "sender@gmail.com");
    }

    @Test
    void sendPutsRecipientsInToCcAndBcc() {
        List<Recipient> recipients = new ArrayList<>();
        recipients.add(new Recipient("to1@example.com", RecipientType.TO));
        recipients.add(new Recipient("cc@example.com", RecipientType.CC));
        recipients.add(new Recipient("to2@example.com", RecipientType.TO));
        recipients.add(new Recipient("bcc@example.com", RecipientType.BCC));
        Notification notification = new Notification("Test subject", "Hello", recipients);

        emailSender.send(notification);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        SimpleMailMessage message = captor.getValue();
        assertEquals("sender@gmail.com", message.getFrom());
        assertArrayEquals(new String[]{"to1@example.com", "to2@example.com"}, message.getTo());
        assertArrayEquals(new String[]{"cc@example.com"}, message.getCc());
        assertArrayEquals(new String[]{"bcc@example.com"}, message.getBcc());
        assertEquals("Test subject", message.getSubject());
        assertEquals("Hello", message.getText());
    }

    @Test
    void sendLeavesEmptyFieldsUnset() {
        List<Recipient> recipients = new ArrayList<>();
        recipients.add(new Recipient("bcc@example.com", RecipientType.BCC));
        Notification notification = new Notification("Test subject", "Hello", recipients);

        emailSender.send(notification);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        assertNull(captor.getValue().getTo());
        assertNull(captor.getValue().getCc());
        assertArrayEquals(new String[]{"bcc@example.com"}, captor.getValue().getBcc());
    }

    @Test
    void sendThrowsNotificationSendExceptionWhenMailFails() {
        List<Recipient> recipients = new ArrayList<>();
        recipients.add(new Recipient("to@example.com", RecipientType.TO));
        Notification notification = new Notification("Test subject", "Hello", recipients);
        doThrow(new MailSendException("SMTP error")).when(mailSender).send(any(SimpleMailMessage.class));

        assertThrows(NotificationSendException.class, () -> emailSender.send(notification));
    }
}
