/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.control;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Query;

import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import modelo.clases.Inversion;

import modulos.inicio.Instancias;
import recursos.Util;

/**
 *
 * @author Dell
 */
public class InversionJpaController implements Serializable {

    public InversionJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public List<Inversion> findInversionEntities() {
        return findInversionEntities(true, -1, -1);
    }

    public List<Inversion> findInversionEntities(int maxResults, int firstResult) {
        return findInversionEntities(false, maxResults, firstResult);
    }

    private List<Inversion> findInversionEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Inversion.class));
            Query q = em.createQuery(cq);
            if (!all) {
                q.setMaxResults(maxResults);
                q.setFirstResult(firstResult);
            }
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public Inversion findInversion(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Inversion.class, id);
        } finally {
            em.close();
        }
    }

    public int getInversionCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Inversion> rt = cq.from(Inversion.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    //-------------------------------------------------------------------

    public List<Inversion> listar(Date fecha_inicio, Date fecha_final) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from inversion where (fecha>=?  and fecha_cierre<=?) or (fecha>=? and fecha_cierre is null) order by fecha asc", Inversion.class);

            fecha_inicio = Util.setHora(fecha_inicio, 0, 0, 0);
            fecha_final = Util.setHora(fecha_final, 23, 59, 59);
            q.setParameter(1, new java.sql.Timestamp(fecha_inicio.getTime()));
            q.setParameter(2, new java.sql.Timestamp(fecha_final.getTime()));
            q.setParameter(3, new java.sql.Timestamp(fecha_inicio.getTime()));

            return q.getResultList();
        } catch (Exception e) {
            Util.error("error al listar inversiones entre fechas..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public boolean nuevo(Inversion u) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO inversion(\n"
                    + "             fecha, monto, concepto, disponible, id_usuario)\n"
                    + "    VALUES (?, ?, ?, ?, ?);");

            q.setParameter(1, new java.sql.Timestamp(u.getFecha() != null ? u.getFecha().getTime() : Util.get_Fecha_Server().getTime()));
            q.setParameter(2, u.getMonto());
            q.setParameter(3, u.getConcepto().toUpperCase().trim());
            q.setParameter(4, true);
            q.setParameter(5, Instancias.usuario.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error("Error al crear nuevo inversion..." + e.toString());
        }
        em.close();
        return ret;
    }

    public boolean actualizar(Inversion u) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE inversion\n"
                    + "   SET fecha=?, monto=?, concepto=?, disponible=? \n"
                    + " WHERE id=?");

            q.setParameter(1, new java.sql.Timestamp(u.getFecha().getTime()));
            q.setParameter(2, u.getMonto());
            q.setParameter(3, u.getConcepto().toUpperCase().trim());
            q.setParameter(4, u.getDisponible());
            q.setParameter(5, u.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error("Error al actualizar inversion..." + e.toString());
        }
        em.close();
        return ret;
    }

    public boolean finalizar_inversion(Inversion u) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE inversion\n"
                    + "   SET fecha_cierre=?,  disponible=? \n"
                    + " WHERE id=?");

            q.setParameter(1, new java.sql.Timestamp(Util.get_Fecha_Server().getTime()));
            q.setParameter(2, false);
            q.setParameter(3, u.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error("Error al finalizar inversion..." + e.toString());
        }
        em.close();
        return ret;
    }
}
