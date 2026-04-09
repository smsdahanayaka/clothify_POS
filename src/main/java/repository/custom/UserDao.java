package repository.custom;

import dto.UserDto;
import repository.SuperDao;

import java.sql.SQLException;

public interface UserDao extends SuperDao {
    boolean save(UserDto dto) throws SQLException, ClassNotFoundException;
    UserDto findByEmail(String email) throws SQLException, ClassNotFoundException;
    boolean updatePassword(String email, String hashedPassword) throws SQLException, ClassNotFoundException;
}
