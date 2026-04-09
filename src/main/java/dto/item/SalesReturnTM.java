package dto.item;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SalesReturnTM {
    private Integer itemCode;
    private int qty;
    private double unitPrice;
    private double discount;
    private double amount;
    private int returnQty;
}
