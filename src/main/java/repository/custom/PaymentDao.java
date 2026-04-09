package repository.custom;

import repository.CrudDao;
import dto.PaymentDto;

import java.sql.SQLException;

public interface PaymentDao extends CrudDao<PaymentDto,Integer> {
}
