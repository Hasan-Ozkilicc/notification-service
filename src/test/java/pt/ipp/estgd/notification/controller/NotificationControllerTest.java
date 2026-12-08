package pt.ipp.estgd.notification.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pt.ipp.estgd.notification.domain.Notification;
import pt.ipp.estgd.notification.domain.Recipient;
import pt.ipp.estgd.notification.domain.RecipientType;
import pt.ipp.estgd.notification.dto.CreateNotificationRequest;
import pt.ipp.estgd.notification.exception.NotificationAlreadySentException;
import pt.ipp.estgd.notification.exception.NotificationNotFoundException;
import pt.ipp.estgd.notification.service.NotificationService;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    @Test
    void createNotificationReturnsCreated() throws Exception {
        when(notificationService.createNotification(any(CreateNotificationRequest.class)))
                .thenReturn(createNotification(1L));

        String json = """
                {
                  "subject": "Test subject",
                  "content": "Hello",
                  "recipients": [
                    { "address": "to@example.com", "type": "TO" }
                  ]
                }
                """;

        mockMvc.perform(post("/api/notifications").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.subject").value("Test subject"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.recipients[0].address").value("to@example.com"))
                .andExpect(jsonPath("$.recipients[0].type").value("TO"));
    }

    @Test
    void createNotificationWithoutSubjectAndRecipientsReturnsBadRequest() throws Exception {
        String json = """
                {
                  "content": "Hello",
                  "recipients": []
                }
                """;

        mockMvc.perform(post("/api/notifications").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(notificationService, never()).createNotification(any());
    }

    @Test
    void createNotificationWithInvalidRecipientTypeReturnsBadRequest() throws Exception {
        String json = """
                {
                  "subject": "Test subject",
                  "content": "Hello",
                  "recipients": [
                    { "address": "to@example.com", "type": "FAX" }
                  ]
                }
                """;

        mockMvc.perform(post("/api/notifications").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sendNotificationReturnsNotification() throws Exception {
        Notification notification = createNotification(1L);
        notification.markAsSent();
        when(notificationService.sendNotification(1L)).thenReturn(notification);

        mockMvc.perform(post("/api/notifications/1/send"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SENT"));
    }

    @Test
    void sendNotificationAlreadySentReturnsConflict() throws Exception {
        when(notificationService.sendNotification(1L)).thenThrow(new NotificationAlreadySentException(1L));

        mockMvc.perform(post("/api/notifications/1/send"))
                .andExpect(status().isConflict());
    }

    @Test
    void getAllNotificationsReturnsList() throws Exception {
        List<Notification> notifications = new ArrayList<>();
        notifications.add(createNotification(1L));
        notifications.add(createNotification(2L));
        when(notificationService.getAllNotifications()).thenReturn(notifications);

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void getNotificationReturnsNotFoundWhenMissing() throws Exception {
        when(notificationService.getNotification(99L)).thenThrow(new NotificationNotFoundException(99L));

        mockMvc.perform(get("/api/notifications/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Notification with id 99 was not found"));
    }

    private Notification createNotification(Long id) {
        List<Recipient> recipients = new ArrayList<>();
        recipients.add(new Recipient("to@example.com", RecipientType.TO));
        Notification notification = new Notification("Test subject", "Hello", recipients);
        notification.setId(id);
        return notification;
    }
}
