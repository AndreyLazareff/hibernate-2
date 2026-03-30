package org.example.service;

import org.example.HibernateUtil;
import org.example.entity.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RentalService {

    public void returnFilm() {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            Rental rental = session.createQuery(
                            "FROM Rental WHERE returnDate IS NULL",
                            Rental.class
                    )
                    .setMaxResults(1)
                    .uniqueResult();

            if (rental == null) {
                throw new RuntimeException("No active rentals found");
            }

            rental.setReturnDate(LocalDateTime.now());

            tx.commit();

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }

    public void rentFilm() {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            // Find available inventory (not currently rented)
            Inventory inventory = session.createQuery(
                            """
                            SELECT i FROM Inventory i
                            WHERE i.id NOT IN (
                                SELECT r.inventory.id FROM Rental r
                                WHERE r.returnDate IS NULL
                            )
                            """,
                            Inventory.class
                    )
                    .setMaxResults(1)
                    .uniqueResult();

            if (inventory == null) {
                throw new RuntimeException("No available inventory found");
            }

            // Get existing customer and staff
            Customer customer = session.get(Customer.class, 1);
            Staff staff = session.get(Staff.class, 1);

            if (customer == null || staff == null) {
                throw new RuntimeException("Customer or Staff not found");
            }

            // Create rental
            Rental rental = new Rental();
            rental.setRentalDate(LocalDateTime.now());
            rental.setInventory(inventory);
            rental.setCustomer(customer);
            rental.setStaff(staff);

            session.persist(rental);

            // Create payment
            Payment payment = new Payment();
            payment.setAmount(BigDecimal.valueOf(5.99));
            payment.setPaymentDate(LocalDateTime.now());
            payment.setCustomer(customer);
            payment.setStaff(staff);
            payment.setRental(rental);

            session.persist(payment);

            tx.commit();

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }
}