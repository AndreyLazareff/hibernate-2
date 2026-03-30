package org.example.service;

import org.example.HibernateUtil;
import org.example.entity.Address;
import org.example.entity.City;
import org.example.entity.Customer;
import org.example.entity.Store;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class CustomerService {

    public void createCustomer() {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            City city = session.get(City.class, 1);
            Store store = session.get(Store.class, 1);

            if (city == null || store == null) {
                throw new RuntimeException("City or Store not found");
            }

            //Create address
            Address address = new Address();
            address.setAddress("JavaRush street 10");
            address.setCity(city);

            session.persist(address);

            //Create customer
            Customer customer = new Customer();
            customer.setFirstName("Ivan");
            customer.setLastName("Petrov");
            customer.setAddress(address);
            customer.setStore(store);

            session.persist(customer);

            tx.commit();

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }
}