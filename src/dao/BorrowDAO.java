/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.JPAUtil;
import models.Borrow;
import java.util.List;
import javax.persistence.EntityManager;

public class BorrowDAO {

    public void save(Borrow borrow) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            
            if (borrow.getBook() != null) {
                borrow.setBook(em.merge(borrow.getBook()));
            }
            if (borrow.getStudent() != null) {
                borrow.setStudent(em.merge(borrow.getStudent()));
            }
            
            em.persist(borrow);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public List<Borrow> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT br FROM Borrow br JOIN FETCH br.book JOIN FETCH br.student", Borrow.class).getResultList();
        } finally {
            em.close();
        }
    }
} 