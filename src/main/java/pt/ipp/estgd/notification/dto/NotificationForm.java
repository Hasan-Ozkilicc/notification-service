package pt.ipp.estgd.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pt.ipp.estgd.notification.domain.RecipientType;

import java.util.ArrayList;
import java.util.List;

// Used only by the HTML form. Recipients are typed as comma separated text.
public class NotificationForm {

    private String to;
    private String cc;
    private String bcc;

    @NotBlank(message = "Subject is required")
    @Size(max = 255, message = "Subject must have at most 255 characters")
    private String subject;

    @NotBlank(message = "Content is required")
    private String content;

    public CreateNotificationRequest toRequest() {
        List<RecipientDto> recipients = new ArrayList<>();
        addRecipients(recipients, to, RecipientType.TO);
        addRecipients(recipients, cc, RecipientType.CC);
        addRecipients(recipients, bcc, RecipientType.BCC);
        return new CreateNotificationRequest(subject, content, recipients);
    }

    private void addRecipients(List<RecipientDto> recipients, String addresses, RecipientType type) {
        if (addresses == null) {
            return;
        }
        for (String address : addresses.split(",")) {
            if (!address.isBlank()) {
                recipients.add(new RecipientDto(address.trim(), type));
            }
        }
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getCc() {
        return cc;
    }

    public void setCc(String cc) {
        this.cc = cc;
    }

    public String getBcc() {
        return bcc;
    }

    public void setBcc(String bcc) {
        this.bcc = bcc;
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
}
