package service.custom;

import dto.EmployeeDto;
import dto.item.EmployeeTM;
import javafx.collections.ObservableList;
import service.SuperService;

import java.sql.SQLException;

public interface EmployeeService extends SuperService {
    boolean save(EmployeeDto dto) throws SQLException, ClassNotFoundException;
    boolean update(EmployeeDto dto, Integer id) throws SQLException, ClassNotFoundException;
    boolean delete(Integer id) throws SQLException, ClassNotFoundException;
    EmployeeDto find(Integer id) throws SQLException, ClassNotFoundException;
    ObservableList<EmployeeTM> findAll() throws SQLException, ClassNotFoundException;
}
