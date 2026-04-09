package service.custom;

import dto.OrderDetailDto;
import dto.OrderDto;
import dto.PaymentDto;
import dto.item.OrderDetailTM;
import dto.item.OrderTM;
import javafx.collections.ObservableList;
import service.SuperService;

import java.sql.SQLException;
import java.util.List;

public interface OrderService extends SuperService {
    boolean placeOrder(OrderDto orderDto, List<OrderDetailDto> orderDetails, PaymentDto paymentDto) throws SQLException, ClassNotFoundException;
    ObservableList<OrderTM> findAll() throws SQLException, ClassNotFoundException;
    ObservableList<OrderDetailTM> findOrderDetails(Integer orderId) throws SQLException, ClassNotFoundException;
    OrderDto find(Integer id) throws SQLException, ClassNotFoundException;
}
