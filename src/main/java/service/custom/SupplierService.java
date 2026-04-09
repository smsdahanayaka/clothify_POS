package service.custom;

import dto.SupplierDto;
import dto.item.SupplierTM;
import javafx.collections.ObservableList;
import service.SuperService;

import java.sql.SQLException;

public interface SupplierService extends SuperService {
    boolean save(SupplierDto dto) throws SQLException, ClassNotFoundException;
    boolean update(SupplierDto dto, Integer id) throws SQLException, ClassNotFoundException;
    boolean delete(Integer id) throws SQLException, ClassNotFoundException;
    SupplierDto find(Integer id) throws SQLException, ClassNotFoundException;
    ObservableList<SupplierTM> findAll() throws SQLException, ClassNotFoundException;
}
