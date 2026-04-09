package repository.custom.impl;

import repository.custom.OrderDetailDao;
import dto.OrderDetailDto;
import dto.item.OrderDetailTM;
import entity.OrderDetail;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;
import utill.HibernateUtil;

import java.sql.SQLException;
import java.util.List;

public class OrderDetailDaoImpl implements OrderDetailDao {

    @Override
    public boolean save(OrderDetailDto dto) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            session.persist(new ModelMapper().map(dto, OrderDetail.class));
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
    public boolean update(OrderDetailDto dto, Integer id) throws SQLException, ClassNotFoundException {
        return false;
    }

    @Override
    public boolean delete(Integer id) throws SQLException, ClassNotFoundException {
        return false;
    }

    @Override
    public ObservableList<OrderDetailTM> findAll() throws SQLException, ClassNotFoundException {
        ObservableList<OrderDetailTM> list = FXCollections.observableArrayList();
        Session session = HibernateUtil.getSession();
        session.beginTransaction();
        List<OrderDetail> details = session.createQuery("from OrderDetail", OrderDetail.class).getResultList();
        session.getTransaction().commit();
        session.close();

        ModelMapper modelMapper = new ModelMapper();
        details.forEach(d -> list.add(modelMapper.map(d, OrderDetailTM.class)));
        return list;
    }

    @Override
    public ObservableList<OrderDetailTM> findByOrderId(Integer orderId) throws SQLException, ClassNotFoundException {
        ObservableList<OrderDetailTM> list = FXCollections.observableArrayList();
        Session session = HibernateUtil.getSession();
        session.beginTransaction();
        List<OrderDetail> details = session.createQuery("from OrderDetail where orderId = :orderId", OrderDetail.class)
                .setParameter("orderId", orderId)
                .getResultList();
        session.getTransaction().commit();
        session.close();

        ModelMapper modelMapper = new ModelMapper();
        details.forEach(d -> list.add(modelMapper.map(d, OrderDetailTM.class)));
        return list;
    }

    @Override
    public Integer findLastId() throws SQLException, ClassNotFoundException {
        return null;
    }

    @Override
    public OrderDetailDto find(Integer id) throws SQLException, ClassNotFoundException {
        return null;
    }
}
