package pt.ipp.estgd.notification.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

// The address is a plain string on purpose: today it is an email,
// but in the next phases it can be a phone number or another channel address.
@Embeddable
public class Recipient {

    @Column(name = "address", nullable = false)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "recipient_type", nullable = false, columnDefinition = "VARCHAR(20)")
    private RecipientType type;

    public Recipient() {
    }

    public Recipient(String address, RecipientType type) {
        this.address = address;
        this.type = type;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public RecipientType getType() {
        return type;
    }

    public void setType(RecipientType type) {
        this.type = type;
    }
}
