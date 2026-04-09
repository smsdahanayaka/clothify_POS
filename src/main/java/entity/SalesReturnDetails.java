package entity;

import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Entity
@Table(name = "sales_return_details")
public class SalesReturnDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private Integer returnId;
    private Integer itemCode;
    private int qty;
    private double discount;
    private double unitPrice;
    private double amount;
}
