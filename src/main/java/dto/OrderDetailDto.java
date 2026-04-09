package dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class OrderDetailDto {
    private Integer orderId;
    private Integer itemCode;
    private int qty;
    private double unitPrice;
    private double totalProfit;
    private double discount;
}
