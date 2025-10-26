package repository.custom;

import repository.CrudDao;
import dto.OrderDetailDto;
import dto.item.OrderDetailTM;

import java.sql.SQLException;
import java.util.List;

public interface OrderDetailDao extends CrudDao<OrderDetailDto,Integer> {
    List<OrderDetailTM> findAll() throws SQLException, ClassNotFoundException;
}
