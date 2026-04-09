package service.custom.impl;

import dto.ItemDto;
import dto.item.ItemTM;
import javafx.collections.ObservableList;
import repository.DaoFactory;
import repository.custom.ItemDao;
import service.custom.ItemService;

import java.sql.SQLException;

public class ItemServiceImpl implements ItemService {

    ItemDao itemDao = DaoFactory.getDaoFactory().getDaoType(DaoFactory.DaoType.ITEM);

    @Override
    public boolean save(ItemDto dto) throws SQLException, ClassNotFoundException {
        return itemDao.save(dto);
    }

    @Override
    public boolean update(ItemDto dto, Integer id) throws SQLException, ClassNotFoundException {
        return itemDao.update(dto, id);
    }

    @Override
    public boolean delete(Integer id) throws SQLException, ClassNotFoundException {
        return itemDao.delete(id);
    }

    @Override
    public ItemDto find(Integer id) throws SQLException, ClassNotFoundException {
        return itemDao.find(id);
    }

    @Override
    public Integer findLastId() throws SQLException, ClassNotFoundException {
        return itemDao.findLastId();
    }

    @Override
    public ObservableList<ItemTM> findAll() throws SQLException, ClassNotFoundException {
        return itemDao.findAll();
    }
}
