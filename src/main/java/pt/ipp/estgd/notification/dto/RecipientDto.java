package pt.ipp.estgd.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pt.ipp.estgd.notification.domain.RecipientType;

public class RecipientDto {

    @NotBlank(message = "Recipient address is required")
    private String address;

    @NotNull(message = "Recipient type is required (TO, CC or BCC)")
    private RecipientType type;

    public RecipientDto() {
    }

    public RecipientDto(String address, RecipientType type) {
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
