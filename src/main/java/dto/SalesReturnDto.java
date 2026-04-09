package dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class SalesReturnDto {
    private Integer orderId;
    private double total;
    private String date;
}
