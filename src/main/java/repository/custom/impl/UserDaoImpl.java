package repository.custom.impl;

import dto.UserDto;
import entity.User;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;
import repository.custom.UserDao;
import utill.HibernateUtil;

import java.sql.SQLException;
import java.util.List;

public class UserDaoImpl implements UserDao {

    @Override
    public boolean save(UserDto dto) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            session.persist(new ModelMapper().map(dto, User.class));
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
    public UserDto findByEmail(String email) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        session.beginTransaction();
        List<User> users = session.createQuery("from User where email = :email", User.class)
                .setParameter("email", email)
                .getResultList();
        session.getTransaction().commit();
        session.close();
        if (!users.isEmpty()) {
            return new ModelMapper().map(users.get(0), UserDto.class);
        }
        return null;
    }

    @Override
    public boolean updatePassword(String email, String hashedPassword) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            int updated = session.createQuery("update User set password = :password where email = :email")
                    .setParameter("password", hashedPassword)
                    .setParameter("email", email)
                    .executeUpdate();
            session.getTransaction().commit();
            return updated > 0;
        } catch (Exception e) {
            if (session.getTransaction() != null) session.getTransaction().rollback();
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }
}
