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
import modelo.clases.Recaudacion;
import modelo.clases.Usuario;
import modulos.inicio.Instancias;
import recursos.Util;

/**
 *
 * @author Cepi
 */
public class RecaudacionJpaController implements Serializable {

    public RecaudacionJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public List<Recaudacion> findRecaudacionEntities() {
        return findRecaudacionEntities(true, -1, -1);
    }

    public List<Recaudacion> findRecaudacionEntities(int maxResults, int firstResult) {
        return findRecaudacionEntities(false, maxResults, firstResult);
    }

    private List<Recaudacion> findRecaudacionEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Recaudacion.class));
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

    public Recaudacion findRecaudacion(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Recaudacion.class, id);
        } finally {
            em.close();
        }
    }

    public int getRecaudacionCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Recaudacion> rt = cq.from(Recaudacion.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    //----------------------------------------------------------

    public boolean nuevo(Recaudacion c) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("INSERT INTO recaudacion(\n"
                    + "             monto, fecha, descripcion, id_usuario, referencia)\n"
                    + "    VALUES ( ?, ?, ?, ?, ?);");
            q.setParameter(1, c.getMonto());
            q.setParameter(2, new java.sql.Timestamp(Util.get_Fecha_Server().getTime()));
            q.setParameter(3, c.getDescripcion() == null ? "" : c.getDescripcion().trim());
            q.setParameter(4, c.getUsuario().getId());// usuario que entrega la recaudación ---- tomar el control en caso de ser admin
            q.setParameter(5, Instancias.usuario.getId());// referencia usuario que registra!

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al registrar nueva recaudacion");
        }
        em.close();
        return ret;
    }

    public boolean actualizar(Recaudacion c) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("UPDATE recaudacion\n"
                    + "   SET  monto=?,  descripcion=?, id_usuario=?\n"
                    + " WHERE id=?;");
            q.setParameter(1, c.getMonto());
            q.setParameter(2, c.getDescripcion() == null ? "" : c.getDescripcion().trim());
            q.setParameter(3, c.getUsuario().getId());// usuario que entrega la recaudación ---- tomar el control en caso de ser admin
            q.setParameter(4, c.getId());// referencia usuario que registra!

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar  recaudacion");
        }
        em.close();
        return ret;
    }

    public List<Recaudacion> listar_todos() {
        List<Recaudacion> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT id, monto, fecha, descripcion, id_usuario, referencia\n"
                    + "  FROM recaudacion order by fecha desc;", Recaudacion.class);
            ret = q.getResultList();

        } catch (Exception e) {
            Util.error(e, "Eerror al listar todas las recaudaciones");
        }
        em.close();
        return ret;
    }

    public List<Recaudacion> listar(Usuario usuario,int cantidad) {

        List<Recaudacion> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            if (usuario == null) {
                return ret;
            } else if (usuario.getId() == null) {
                return ret;
            } else {

                Query q = em.createNativeQuery("SELECT id, monto, fecha, descripcion, id_usuario, referencia\n"
                        + "  FROM recaudacion Where id_usuario=?  order by fecha desc limit ?", Recaudacion.class);
                q.setParameter(1, usuario.getId());
                q.setParameter(2, cantidad);
                ret = q.getResultList();

            }
        } catch (Exception e) {
            Util.error(e, "Eerror al listar  recaudaciones del usuario " + usuario.toString());
        }
        em.close();
        return ret;
    }

    public List<Recaudacion> listar_todos(Date desde, Date hasta) {
        List<Recaudacion> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT id, monto, fecha, descripcion, id_usuario, referencia\n"
                    + "  FROM recaudacion WHERE fecha between ? and ? order by fecha desc;", Recaudacion.class);
            q.setParameter(1, new java.sql.Timestamp(Util.setHora(desde, 0, 0, 0).getTime()));
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(hasta, 23, 59, 59).getTime()));
            ret = q.getResultList();

        } catch (Exception e) {
            Util.error(e, "Error al listar todas las recaudaciones en fecha seleccionada");
        }
        em.close();
        return ret;
    }
}
