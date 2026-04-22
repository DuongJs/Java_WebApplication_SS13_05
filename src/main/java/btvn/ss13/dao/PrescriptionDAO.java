package btvn.ss13.dao;
import btvn.ss13.model.entity.Prescription;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Hibernate;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.function.Consumer;

@Repository
public class PrescriptionDAO {

    @Autowired
    private SessionFactory sessionFactory;

    public List<Prescription> findAll() {
        try (var session = sessionFactory.openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Prescription> cq = cb.createQuery(Prescription.class);
            Root<Prescription> root = cq.from(Prescription.class);
            cq.select(root);
            List<Prescription> results = session.createQuery(cq).getResultList();
            initializeMedicines(results);
            return results;
        }
    }

    public Prescription findById(Integer id) {
        try (var session = sessionFactory.openSession()) {
            Prescription prescription = session.get(Prescription.class, id);
            initializeMedicines(prescription);
            return prescription;
        }
    }


    public List<Prescription> findByPatientId(Integer patientId) {
        try (var session = sessionFactory.openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Prescription> cq = cb.createQuery(Prescription.class);
            Root<Prescription> root = cq.from(Prescription.class);
            cq.where(cb.equal(root.get("patientId"), patientId));
            List<Prescription> results = session.createQuery(cq).getResultList();
            initializeMedicines(results);
            return results;
        }
    }

    public void save(Prescription prescription) {
        executeInTransaction(session -> {
            session.saveOrUpdate(prescription);
        });
    }

    public void delete(Integer id) {
        executeInTransaction(session -> {
            Prescription prescription = session.get(Prescription.class, id);
            if (prescription != null) {
                session.delete(prescription);
            }
        });
    }

    private void executeInTransaction(Consumer<Session> action) {
        Transaction transaction = null;
        try (var session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            action.accept(session);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    private void initializeMedicines(List<Prescription> prescriptions) {
        for (Prescription prescription : prescriptions) {
            initializeMedicines(prescription);
        }
    }

    private void initializeMedicines(Prescription prescription) {
        if (prescription != null) {
            Hibernate.initialize(prescription.getMedicines());
        }
    }
}