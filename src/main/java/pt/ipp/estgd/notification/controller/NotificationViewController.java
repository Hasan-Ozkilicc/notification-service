package pt.ipp.estgd.notification.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pt.ipp.estgd.notification.domain.Notification;
import pt.ipp.estgd.notification.dto.CreateNotificationRequest;
import pt.ipp.estgd.notification.dto.NotificationForm;
import pt.ipp.estgd.notification.dto.NotificationResponse;
import pt.ipp.estgd.notification.exception.NotificationAlreadySentException;
import pt.ipp.estgd.notification.exception.NotificationNotFoundException;
import pt.ipp.estgd.notification.service.NotificationService;

@Controller
@RequestMapping("/notifications")
public class NotificationViewController {

    private final NotificationService notificationService;

    public NotificationViewController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public String listNotifications(Model model) {
        model.addAttribute("notifications", NotificationResponse.fromEntities(notificationService.getAllNotifications()));
        return "notifications/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("form", new NotificationForm());
        return "notifications/create";
    }

    @PostMapping
    public String createNotification(@Valid @ModelAttribute("form") NotificationForm form, BindingResult bindingResult) {
        CreateNotificationRequest request = form.toRequest();
        if (request.getRecipients().isEmpty()) {
            bindingResult.reject("recipients", "At least one recipient (To, Cc or Bcc) is required");
        }
        if (bindingResult.hasErrors()) {
            return "notifications/create";
        }

        Notification notification = notificationService.createNotification(request);
        return "redirect:/notifications/" + notification.getId();
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable Long id, Model model) {
        model.addAttribute("notification", NotificationResponse.fromEntity(notificationService.getNotification(id)));
        return "notifications/details";
    }

    @PostMapping("/{id}/send")
    public String sendNotification(@PathVariable Long id) {
        notificationService.sendNotification(id);
        return "redirect:/notifications/" + id;
    }

    @ExceptionHandler({NotificationNotFoundException.class, NotificationAlreadySentException.class})
    public String handleError(RuntimeException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "notifications/error";
    }
}
