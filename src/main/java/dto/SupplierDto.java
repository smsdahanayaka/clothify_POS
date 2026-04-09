package dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class SupplierDto {
    private String title;
    private String supplierName;
    private String contact;
    private String company;
    private String email;
}
