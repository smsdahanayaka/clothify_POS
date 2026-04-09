package repository.custom;

import repository.CrudDao;
import dto.ItemDto;
import dto.item.ItemTM;

import javafx.collections.ObservableList;
import java.sql.SQLException;

public interface ItemDao extends CrudDao<ItemDto,Integer> {
    ObservableList<ItemTM> findAll() throws SQLException, ClassNotFoundException;
}
