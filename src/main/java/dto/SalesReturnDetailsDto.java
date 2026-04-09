package dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class SalesReturnDetailsDto {
    private Integer returnId;
    private Integer itemCode;
    private int qty;
    private double discount;
    private double unitPrice;
    private double amount;
}
