package service;

import service.custom.impl.*;

public class ServiceFactory {
    private static ServiceFactory serviceFactory;

    private ServiceFactory() {
    }

    public static ServiceFactory getServiceFactory() {
        return serviceFactory != null ? serviceFactory : (serviceFactory = new ServiceFactory());
    }

    public enum ServiceType {
        EMPLOYEE, ITEM, SUPPLIER, ORDER, USER
    }

    public <T extends SuperService> T getServiceType(ServiceType type) {
        switch (type) {
            case EMPLOYEE: return (T) new EmployeeServiceImpl();
            case ITEM: return (T) new ItemServiceImpl();
            case SUPPLIER: return (T) new SupplierServiceImpl();
            case ORDER: return (T) new OrderServiceImpl();
            case USER: return (T) new UserServiceImpl();
            default: return null;
        }
    }
}
