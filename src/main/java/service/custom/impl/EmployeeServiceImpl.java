package service.custom.impl;

import dto.EmployeeDto;
import dto.item.EmployeeTM;
import javafx.collections.ObservableList;
import repository.DaoFactory;
import repository.custom.EmployeeDao;
import service.custom.EmployeeService;

import java.sql.SQLException;

public class EmployeeServiceImpl implements EmployeeService {

    EmployeeDao employeeDao = DaoFactory.getDaoFactory().getDaoType(DaoFactory.DaoType.EMPLOYEE);

    @Override
    public boolean save(EmployeeDto dto) throws SQLException, ClassNotFoundException {
        return employeeDao.save(dto);
    }

    @Override
    public boolean update(EmployeeDto dto, Integer id) throws SQLException, ClassNotFoundException {
        return employeeDao.update(dto, id);
    }

    @Override
    public boolean delete(Integer id) throws SQLException, ClassNotFoundException {
        return employeeDao.delete(id);
    }

    @Override
    public EmployeeDto find(Integer id) throws SQLException, ClassNotFoundException {
        return employeeDao.find(id);
    }

    @Override
    public ObservableList<EmployeeTM> findAll() throws SQLException, ClassNotFoundException {
        return employeeDao.findAll();
    }
}
