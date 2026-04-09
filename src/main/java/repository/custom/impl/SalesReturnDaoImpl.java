package repository.custom.impl;

import dto.SalesReturnDetailsDto;
import dto.SalesReturnDto;
import entity.Item;
import entity.SalesReturn;
import entity.SalesReturnDetails;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;
import repository.custom.SalesReturnDao;
import utill.HibernateUtil;

import java.sql.SQLException;
import java.util.List;

public class SalesReturnDaoImpl implements SalesReturnDao {

    @Override
    public boolean placeReturn(SalesReturnDto returnDto, List<SalesReturnDetailsDto> details) throws SQLException, ClassNotFoundException {
        Session session = HibernateUtil.getSession();
        try {
            session.beginTransaction();
            ModelMapper modelMapper = new ModelMapper();

            // save return record
            SalesReturn salesReturn = modelMapper.map(returnDto, SalesReturn.class);
            session.persist(salesReturn);

            // save return details and update stock
            for (SalesReturnDetailsDto detailDto : details) {
                SalesReturnDetails detail = modelMapper.map(detailDto, SalesReturnDetails.class);
                detail.setReturnId(salesReturn.getReturnId());
                session.persist(detail);

                // add stock back to item
                Item item = session.get(Item.class, detailDto.getItemCode());
                if (item != null) {
                    item.setQuantity(item.getQuantity() + detailDto.getQty());
                    session.merge(item);
                }
            }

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
}
