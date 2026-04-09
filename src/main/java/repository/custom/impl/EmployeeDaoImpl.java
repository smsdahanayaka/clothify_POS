package repository.custom.impl;

import repository.custom.EmployeeDao;
import dto.item.EmployeeTM;
import dto.EmployeeDto;
import entity.Employee;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import utill.HibernateUtil;

import java.sql.SQLException;
import java.util.List;

public class EmployeeDaoImpl implements EmployeeDao {

    @Override
    public boolean save(EmployeeDto employee) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            session.persist(new ModelMapper().map(employee, Employee.class));
            session.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (session.getTransaction() != null) session.getTransaction().rollback();
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public boolean update(EmployeeDto employee, Integer id) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            Employee emp = session.get(Employee.class, id);
            if (emp != null) {
                emp.setTitle(employee.getTitle());
                emp.setName(employee.getName());
                emp.setNic(employee.getNic());
                emp.setDob(employee.getDob());
                emp.setAddress(employee.getAddress());
                emp.setContact(employee.getContact());
                emp.setBankAccountNo(employee.getBankAccountNo());
                emp.setBankBranch(employee.getBankBranch());
                session.merge(emp);
                session.getTransaction().commit();
                return true;
            }
            return false;
        } catch (Exception e) {
            if (session.getTransaction() != null) session.getTransaction().rollback();
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            Employee employee = session.get(Employee.class, id);
            if (employee != null) {
                session.remove(employee);
                session.getTransaction().commit();
                return true;
            } else {
                System.out.println("Employee with ID " + id + " not found.");
                return false;
            }
        } catch (Exception e) {
            if (session.getTransaction() != null) session.getTransaction().rollback();
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public ObservableList<EmployeeTM> findAll() throws SQLException, ClassNotFoundException {
        ObservableList<EmployeeTM> list = FXCollections.observableArrayList();
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            List<Employee> employeeList = session.createQuery("from Employee", Employee.class).getResultList();
            session.getTransaction().commit();

            ModelMapper modelMapper = new ModelMapper();
            employeeList.forEach(employee -> {
                list.add(modelMapper.map(employee, EmployeeTM.class));
            });
        } catch (Exception e) {
            if (session.getTransaction() != null) session.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
        return list;
    }

    @Override
    public Integer findLastId() throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            Object result = session.createQuery("select max(empId) from Employee").uniqueResult();
            session.getTransaction().commit();
            return result != null ? (Integer) result : null;
        } finally {
            session.close();
        }
    }

    @Override
    public EmployeeDto find(Integer id) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            Employee employee = session.get(Employee.class, id);
            session.getTransaction().commit();
            if (employee != null) {
                return new ModelMapper().map(employee, EmployeeDto.class);
            }
            return null;
        } finally {
            session.close();
        }
    }
}
