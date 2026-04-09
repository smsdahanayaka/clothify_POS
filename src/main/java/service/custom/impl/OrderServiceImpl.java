package service.custom.impl;

import dto.OrderDetailDto;
import dto.OrderDto;
import dto.PaymentDto;
import dto.item.OrderDetailTM;
import dto.item.OrderTM;
import entity.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;
import service.custom.OrderService;
import utill.HibernateUtil;

import java.sql.SQLException;
import java.util.List;

public class OrderServiceImpl implements OrderService {

    @Override
    public boolean placeOrder(OrderDto orderDto, List<OrderDetailDto> orderDetails, PaymentDto paymentDto) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            ModelMapper modelMapper = new ModelMapper();

            // save order - set fields manually to avoid ModelMapper null ID issues
            Order order = new Order();
            order.setDate(orderDto.getDate());
            order.setTotalDiscount(orderDto.getTotalDiscount());
            order.setTotal(orderDto.getTotal());
            order.setEmpId(orderDto.getEmpId());
            order.setCustomerName(orderDto.getCustomerName());
            order.setCustomerEmail(orderDto.getCustomerEmail());
            order.setCustomerContact(orderDto.getCustomerContact());
            session.persist(order);
            session.flush();

            // save each order detail and update item stock
            for (OrderDetailDto detailDto : orderDetails) {
                OrderDetail detail = modelMapper.map(detailDto, OrderDetail.class);
                detail.setOrderId(order.getOrderId());
                session.persist(detail);

                // reduce item stock
                Item item = session.get(Item.class, detailDto.getItemCode());
                if (item != null) {
                    item.setQuantity(item.getQuantity() - detailDto.getQty());
                    session.merge(item);
                }
            }

            // save payment
            Payment payment = modelMapper.map(paymentDto, Payment.class);
            payment.setOrderId(order.getOrderId());
            session.persist(payment);

            session.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (session.getTransaction() != null) {
                session.getTransaction().rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public ObservableList<OrderTM> findAll() throws SQLException, ClassNotFoundException {
        ObservableList<OrderTM> list = FXCollections.observableArrayList();
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            List<Order> orders = session.createQuery("from Order", Order.class).getResultList();
            session.getTransaction().commit();
            ModelMapper modelMapper = new ModelMapper();
            orders.forEach(order -> list.add(modelMapper.map(order, OrderTM.class)));
        } catch (Exception e) {
            if (session.getTransaction() != null) session.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
        return list;
    }

    @Override
    public ObservableList<OrderDetailTM> findOrderDetails(Integer orderId) throws SQLException, ClassNotFoundException {
        ObservableList<OrderDetailTM> list = FXCollections.observableArrayList();
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            List<OrderDetail> details = session.createQuery("from OrderDetail where orderId = :orderId", OrderDetail.class)
                    .setParameter("orderId", orderId)
                    .getResultList();
            session.getTransaction().commit();
            ModelMapper modelMapper = new ModelMapper();
            details.forEach(detail -> list.add(modelMapper.map(detail, OrderDetailTM.class)));
        } catch (Exception e) {
            if (session.getTransaction() != null) session.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
        return list;
    }

    @Override
    public OrderDto find(Integer id) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            Order order = session.get(Order.class, id);
            session.getTransaction().commit();
            if (order != null) {
                return new ModelMapper().map(order, OrderDto.class);
            }
            return null;
        } finally {
            session.close();
        }
    }
}
