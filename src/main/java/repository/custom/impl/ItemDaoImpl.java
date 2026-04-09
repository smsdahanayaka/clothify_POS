package repository.custom.impl;

import repository.custom.ItemDao;
import dto.ItemDto;
import dto.item.ItemTM;
import entity.Item;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;
import utill.HibernateUtil;

import java.sql.SQLException;
import java.util.List;

public class ItemDaoImpl implements ItemDao {

    @Override
    public boolean save(ItemDto dto) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            session.persist(new ModelMapper().map(dto, Item.class));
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
    public boolean update(ItemDto dto, Integer id) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            Item item = session.get(Item.class, id);
            if (item != null) {
                item.setDescription(dto.getDescription());
                item.setQuantity(dto.getQuantity());
                item.setSellingPrice(dto.getSellingPrice());
                item.setBuyingPrice(dto.getBuyingPrice());
                item.setType(dto.getType());
                item.setSize(dto.getSize());
                item.setSupplierId(dto.getSupplierId());
                session.merge(item);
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
            Item item = session.get(Item.class, id);
            if (item != null) {
                session.remove(item);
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
    public ObservableList<ItemTM> findAll() throws SQLException, ClassNotFoundException {
        ObservableList<ItemTM> list = FXCollections.observableArrayList();
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            List<Item> items = session.createQuery("from Item", Item.class).getResultList();
            session.getTransaction().commit();
            ModelMapper modelMapper = new ModelMapper();
            items.forEach(item -> list.add(modelMapper.map(item, ItemTM.class)));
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
            Object result = session.createQuery("select max(itemCode) from Item").uniqueResult();
            session.getTransaction().commit();
            return result != null ? (Integer) result : null;
        } finally {
            session.close();
        }
    }

    @Override
    public ItemDto find(Integer id) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            Item item = session.get(Item.class, id);
            session.getTransaction().commit();
            if (item != null) {
                return new ModelMapper().map(item, ItemDto.class);
            }
            return null;
        } finally {
            session.close();
        }
    }
}
