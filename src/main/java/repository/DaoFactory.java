package repository;

import repository.custom.impl.*;

public class DaoFactory {
    private static DaoFactory daoFactory;
    private DaoFactory(){

    }
    public static DaoFactory getDaoFactory(){
        return daoFactory!=null?daoFactory:(daoFactory=new DaoFactory());
    }
    public enum DaoType{
        ITEM,EMPLOYEE,SUPPLIER,ORDER,ORDER_DETAIL,USER,PAYMENT,SALES_RETURN
    }
    public <T extends SuperDao>T getDaoType(DaoType type){
        switch (type){
            case ITEM:return (T)new ItemDaoImpl();
            case EMPLOYEE:return (T) new EmployeeDaoImpl();
            case SUPPLIER:return (T) new SupplierDaoImpl();
            case ORDER:return (T) new OrderDaoImpl();
            case ORDER_DETAIL:return (T) new OrderDetailDaoImpl();
            case USER:return (T) new UserDaoImpl();
            case PAYMENT:return (T) new PaymentDaoImpl();
            case SALES_RETURN:return (T) new SalesReturnDaoImpl();
            default:return null;
        }
    }
}
