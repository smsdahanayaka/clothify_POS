package repository.custom;

import repository.CrudDao;
import dto.SupplierDto;
import dto.item.SupplierTM;
import javafx.collections.ObservableList;

import java.sql.SQLException;

public interface SupplierDao extends CrudDao<SupplierDto,Integer> {
    ObservableList<SupplierTM> findAll() throws SQLException, ClassNotFoundException;
}
