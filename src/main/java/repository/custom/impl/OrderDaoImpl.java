package repository.custom.impl;

import repository.custom.OrderDao;
import dto.OrderDto;
import dto.item.OrderTM;
import entity.Order;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;
import utill.HibernateUtil;

import java.sql.SQLException;
import java.util.List;

public class OrderDaoImpl implements OrderDao {

    @Override
    public boolean save(OrderDto dto) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            session.persist(new ModelMapper().map(dto, Order.class));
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
    public boolean update(OrderDto dto, Integer id) throws SQLException, ClassNotFoundException {
        return false;
    }

    @Override
    public boolean delete(Integer id) throws SQLException, ClassNotFoundException {
        return false;
    }

    @Override
    public ObservableList<OrderTM> findAll() throws SQLException, ClassNotFoundException {
        ObservableList<OrderTM> list = FXCollections.observableArrayList();
        Session session = HibernateUtil.getSession();
        session.beginTransaction();
        List<Order> orders = session.createQuery("from Order", Order.class).getResultList();
        session.getTransaction().commit();
        session.close();

        ModelMapper modelMapper = new ModelMapper();
        orders.forEach(order -> list.add(modelMapper.map(order, OrderTM.class)));
        return list;
    }

    @Override
    public Integer findLastId() throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            Object result = session.createQuery("select max(orderId) from Order").uniqueResult();
            session.getTransaction().commit();
            return result != null ? (Integer) result : null;
        } finally {
            session.close();
        }
    }

    @Override
    public OrderDto find(Integer id) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        session.beginTransaction();
        Order order = session.get(Order.class, id);
        session.getTransaction().commit();
        session.close();
        if (order != null) {
            return new ModelMapper().map(order, OrderDto.class);
        }
        return null;
    }
}
