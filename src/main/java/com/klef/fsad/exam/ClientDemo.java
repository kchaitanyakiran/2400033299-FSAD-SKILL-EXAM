package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class ClientDemo {
    private static SessionFactory factory;

    static {
        try {
            factory = new Configuration().configure().addAnnotatedClass(Payment.class).buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("Failed to create sessionFactory object." + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static void main(String[] args) {
        ClientDemo demo = new ClientDemo();

        // insert a record
        demo.addPayment(new Payment("Test", new java.util.Date(), "Pending"));

        // delete by id using HQL named parameter
        demo.deletePayment(1);

        factory.close();
    }

    public Integer addPayment(Payment p) {
        Session session = factory.openSession();
        Transaction tx = null;
        Integer paymentID = null;
        try {
            tx = session.beginTransaction();
            paymentID = (Integer) session.save(p);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
        return paymentID;
    }

    public void deletePayment(int id) {
        Session session = factory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            String hql = "delete from Payment where id = :payment_id";
            int deleted = session.createQuery(hql)
                    .setParameter("payment_id", id)
                    .executeUpdate();
            tx.commit();
            System.out.println("Deleted records: " + deleted);
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
}
