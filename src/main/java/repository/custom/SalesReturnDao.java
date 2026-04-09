package repository.custom;

import repository.SuperDao;
import dto.SalesReturnDto;
import dto.SalesReturnDetailsDto;

import java.sql.SQLException;
import java.util.List;

public interface SalesReturnDao extends SuperDao {
    boolean placeReturn(SalesReturnDto returnDto, List<SalesReturnDetailsDto> details) throws SQLException, ClassNotFoundException;
}
