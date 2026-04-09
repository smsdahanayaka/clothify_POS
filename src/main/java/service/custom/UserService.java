package service.custom;

import dto.UserDto;
import service.SuperService;

import java.sql.SQLException;

public interface UserService extends SuperService {
    boolean save(UserDto dto) throws SQLException, ClassNotFoundException;
    UserDto findByEmail(String email) throws SQLException, ClassNotFoundException;
    boolean updatePassword(String email, String hashedPassword) throws SQLException, ClassNotFoundException;
}
