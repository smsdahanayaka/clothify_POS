package dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class PaymentDto {
    private double cash;
    private double balance;
    private String date;
    private boolean isPayByCash;
    private Integer orderId;
}
