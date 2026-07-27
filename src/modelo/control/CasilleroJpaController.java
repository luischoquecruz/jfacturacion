/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.control;

import java.io.Serializable;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import modelo.clases.Casillero;

import recursos.Util;

/**
 *
 * @author Luis
 */
public class CasilleroJpaController implements Serializable {

    public CasilleroJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    

    public List<Casillero> findCasilleroEntities() {
        return findCasilleroEntities(true, -1, -1);
    }

    public List<Casillero> findCasilleroEntities(int maxResults, int firstResult) {
        return findCasilleroEntities(false, maxResults, firstResult);
    }

    private List<Casillero> findCasilleroEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Casillero.class));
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

    public Casillero findCasillero(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Casillero.class, id);
        } finally {
            em.close();
        }
    }

    public int getCasilleroCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Casillero> rt = cq.from(Casillero.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    //-----------------------------------------------------------------------------

    public List<Casillero> listar_todos() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from Casillero  order by id asc", Casillero.class);

            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar casillero..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public List<Casillero> listar_disponibles() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from casillero where disponible=true order by id asc", Casillero.class);

            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar casillero disponibles..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public boolean disponible(Casillero casillero) {

        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(*)::INTEGER  from casillero  u where upper(id)=? and disponible=true");
            q.setParameter(1, casillero.getId());
            Util.log("verificando si esta disponible el casillero..." + q.toString());
            return (Integer) q.getSingleResult() != 0;
        } catch (Exception e) {
            Util.error(e, "error al verificar si está disponible el casillero.." + e.toString());
            return false;
        } finally {
            em.close();
        }

    }

    public boolean nuevo(Casillero producto) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO casillero(\n"
                    + "             disponible, asignado)\n"
                    + "    VALUES ( ?, ?);");

            q.setParameter(1, producto.getDisponible() == null ? false : producto.getDisponible());
            q.setParameter(2, "");

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al crear nuevo casillero..." + e.toString());
        } finally {
            em.close();
        }

        return ret;
    }

    public boolean actualizar(Casillero producto) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE casillero\n"
                    + "   SET  disponible=?, asignado=?\n"
                    + " WHERE id=?;");

            q.setParameter(1, producto.getDisponible() == null ? false : producto.getDisponible());
            q.setParameter(2, producto.getAsignado().trim().toUpperCase());

            q.setParameter(3, producto.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar  casillero..." + e.toString());
        } finally {
            em.close();
        }
        return ret;
    }

    public boolean set_Estado(Casillero casi, boolean disponible, String detalle) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE casillero\n"
                    + "   SET  disponible=?, asignado=?\n"
                    + " WHERE id=?;");

            q.setParameter(1, disponible);
            q.setParameter(2, detalle);

            q.setParameter(3, casi.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar estado  casillero..." + e.toString());
        } finally {
            em.close();
        }
        return ret;
    }

     public boolean restablecer_Estados() {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE casillero\n"
                    + "   SET  disponible=?, asignado=?\n");

            q.setParameter(1, true);
            q.setParameter(2, "");


            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar todos los estados de casilleros..." + e.toString());
        } finally {
            em.close();
        }
        return ret;
    }

    
}
