package repository.custom.impl;

import dto.SupplierDto;
import dto.item.SupplierTM;
import entity.Supplier;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;
import repository.custom.SupplierDao;
import utill.HibernateUtil;

import java.sql.SQLException;
import java.util.List;

public class SupplierDaoImpl implements SupplierDao {

    @Override
    public boolean save(SupplierDto dto) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            session.persist(new ModelMapper().map(dto, Supplier.class));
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
    public boolean update(SupplierDto dto, Integer id) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            Supplier supplier = session.get(Supplier.class, id);
            if (supplier != null) {
                supplier.setTitle(dto.getTitle());
                supplier.setSupplierName(dto.getSupplierName());
                supplier.setContact(dto.getContact());
                supplier.setCompany(dto.getCompany());
                supplier.setEmail(dto.getEmail());
                session.merge(supplier);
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
            Supplier supplier = session.get(Supplier.class, id);
            if (supplier != null) {
                session.remove(supplier);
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
    public ObservableList<SupplierTM> findAll() throws SQLException, ClassNotFoundException {
        ObservableList<SupplierTM> list = FXCollections.observableArrayList();
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            List<Supplier> suppliers = session.createQuery("from Supplier", Supplier.class).getResultList();
            session.getTransaction().commit();
            ModelMapper modelMapper = new ModelMapper();
            suppliers.forEach(s -> list.add(modelMapper.map(s, SupplierTM.class)));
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
        return null;
    }

    @Override
    public SupplierDto find(Integer id) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            Supplier supplier = session.get(Supplier.class, id);
            session.getTransaction().commit();
            if (supplier != null) {
                return new ModelMapper().map(supplier, SupplierDto.class);
            }
            return null;
        } finally {
            session.close();
        }
    }
}
