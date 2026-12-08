package pt.ipp.estgd.notification.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public class CreateNotificationRequest {

    @NotBlank(message = "Subject is required")
    @Size(max = 255, message = "Subject must have at most 255 characters")
    private String subject;

    @NotBlank(message = "Content is required")
    private String content;

    @NotEmpty(message = "At least one recipient is required")
    private List<@Valid RecipientDto> recipients;

    public CreateNotificationRequest() {
    }

    public CreateNotificationRequest(String subject, String content, List<RecipientDto> recipients) {
        this.subject = subject;
        this.content = content;
        this.recipients = recipients;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<RecipientDto> getRecipients() {
        return recipients;
    }

    public void setRecipients(List<RecipientDto> recipients) {
        this.recipients = recipients;
    }
}
