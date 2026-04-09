package dto.item;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OrderDetailTM {
    private Integer id;
    private Integer orderId;
    private Integer itemCode;
    private int qty;
    private double unitPrice;
    private double totalProfit;
    private double discount;
    private String description;
    private String type;
    private String size;
}
