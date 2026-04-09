package repository.custom;

import repository.CrudDao;
import dto.OrderDetailDto;
import dto.item.OrderDetailTM;

import javafx.collections.ObservableList;
import java.sql.SQLException;

public interface OrderDetailDao extends CrudDao<OrderDetailDto,Integer> {
    ObservableList<OrderDetailTM> findAll() throws SQLException, ClassNotFoundException;
    ObservableList<OrderDetailTM> findByOrderId(Integer orderId) throws SQLException, ClassNotFoundException;
}
