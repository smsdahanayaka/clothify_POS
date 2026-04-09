package service.custom;

import dto.ItemDto;
import dto.item.ItemTM;
import javafx.collections.ObservableList;
import service.SuperService;

import java.sql.SQLException;

public interface ItemService extends SuperService {
    boolean save(ItemDto dto) throws SQLException, ClassNotFoundException;
    boolean update(ItemDto dto, Integer id) throws SQLException, ClassNotFoundException;
    boolean delete(Integer id) throws SQLException, ClassNotFoundException;
    ItemDto find(Integer id) throws SQLException, ClassNotFoundException;
    Integer findLastId() throws SQLException, ClassNotFoundException;
    ObservableList<ItemTM> findAll() throws SQLException, ClassNotFoundException;
}
