package service.custom.impl;

import dto.SupplierDto;
import dto.item.SupplierTM;
import javafx.collections.ObservableList;
import repository.DaoFactory;
import repository.custom.SupplierDao;
import service.custom.SupplierService;

import java.sql.SQLException;

public class SupplierServiceImpl implements SupplierService {

    SupplierDao supplierDao = DaoFactory.getDaoFactory().getDaoType(DaoFactory.DaoType.SUPPLIER);

    @Override
    public boolean save(SupplierDto dto) throws SQLException, ClassNotFoundException {
        return supplierDao.save(dto);
    }

    @Override
    public boolean update(SupplierDto dto, Integer id) throws SQLException, ClassNotFoundException {
        return supplierDao.update(dto, id);
    }

    @Override
    public boolean delete(Integer id) throws SQLException, ClassNotFoundException {
        return supplierDao.delete(id);
    }

    @Override
    public SupplierDto find(Integer id) throws SQLException, ClassNotFoundException {
        return supplierDao.find(id);
    }

    @Override
    public ObservableList<SupplierTM> findAll() throws SQLException, ClassNotFoundException {
        return supplierDao.findAll();
    }
}
