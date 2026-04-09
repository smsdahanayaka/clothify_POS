package repository.custom.impl;

import dto.PaymentDto;
import entity.Payment;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;
import repository.custom.PaymentDao;
import utill.HibernateUtil;

import java.sql.SQLException;

public class PaymentDaoImpl implements PaymentDao {

    @Override
    public boolean save(PaymentDto dto) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            session.persist(new ModelMapper().map(dto, Payment.class));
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
    public boolean update(PaymentDto dto, Integer id) throws SQLException, ClassNotFoundException {
        return false;
    }

    @Override
    public boolean delete(Integer id) throws SQLException, ClassNotFoundException {
        return false;
    }

    @Override
    public Integer findLastId() throws SQLException, ClassNotFoundException {
        return null;
    }

    @Override
    public PaymentDto find(Integer id) throws SQLException, ClassNotFoundException {
        return null;
    }
}
