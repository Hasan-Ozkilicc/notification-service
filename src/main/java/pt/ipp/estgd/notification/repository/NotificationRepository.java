package pt.ipp.estgd.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.ipp.estgd.notification.domain.Notification;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findAllByOrderByCreatedAtDesc();
}
