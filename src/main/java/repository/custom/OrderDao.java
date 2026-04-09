package repository.custom;

import repository.CrudDao;
import dto.OrderDto;
import dto.item.OrderTM;

import javafx.collections.ObservableList;
import java.sql.SQLException;

public interface OrderDao extends CrudDao<OrderDto,Integer> {
    ObservableList<OrderTM> findAll() throws SQLException, ClassNotFoundException;
}
