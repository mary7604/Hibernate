package dao;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import bo.Commande;
import bo.Ligne_Commande;

import java.util.ArrayList;
import java.util.List;

public class CommandeDAO {

    public void create(Commande commande) {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.save(commande);
            for (Ligne_Commande l : commande.getLignes()) {
                l.setCommande(commande);
                session.saveOrUpdate(l);
            }
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public List<Commande> findAll() {
        Transaction tx = null;
        List<Commande> result = new ArrayList<>();
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            Query<Commande> query = session.createQuery(
                "SELECT DISTINCT c FROM Commande c LEFT JOIN FETCH c.client LEFT JOIN FETCH c.lignes ORDER BY c.idcmd DESC", Commande.class);
            result = query.getResultList();
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
        return result;
    }

    public List<Commande> findByClientNom(String nom) {
        Transaction tx = null;
        List<Commande> result = new ArrayList<>();
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            Query<Commande> query = session.createQuery(
                "SELECT DISTINCT c FROM Commande c LEFT JOIN FETCH c.client cl LEFT JOIN FETCH c.lignes " +
                "WHERE LOWER(cl.nom) LIKE :nom ORDER BY c.idcmd DESC", Commande.class);
            query.setParameter("nom", "%" + nom.toLowerCase() + "%");
            result = query.getResultList();
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
        return result;
    }

    public long countCommandes() {
        Transaction tx = null;
        long count = 0;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            count = (long) session.createQuery("SELECT COUNT(c) FROM Commande c").uniqueResult();
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
        return count;
    }

    public double getTotalChiffreAffaires() {
        Transaction tx = null;
        double total = 0;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            Object result = session.createQuery(
                "SELECT SUM(l.quantite * l.produit.prix) FROM Ligne_Commande l").uniqueResult();
            if (result != null) total = ((Number) result).doubleValue();
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
        return total;
    }

    public long countClientsActifs() {
        Transaction tx = null;
        long count = 0;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            count = (long) session.createQuery(
                "SELECT COUNT(DISTINCT c.client) FROM Commande c").uniqueResult();
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
        return count;
    }

    public List<Commande> findRecentes(int limit) {
        Transaction tx = null;
        List<Commande> result = new ArrayList<>();
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            Query<Commande> query = session.createQuery(
                "SELECT DISTINCT c FROM Commande c LEFT JOIN FETCH c.client LEFT JOIN FETCH c.lignes ORDER BY c.idcmd DESC",
                Commande.class);
            query.setMaxResults(limit);
            result = query.getResultList();
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
        return result;
    }
}
