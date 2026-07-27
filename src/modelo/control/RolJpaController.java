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
import modelo.clases.Usuario;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import modelo.clases.Rol;
import recursos.Util;

/**
 *
 * @author Luis
 */
public class RolJpaController implements Serializable {

    public RolJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

   
    public List<Rol> findRolEntities() {
        return findRolEntities(true, -1, -1);
    }

    public List<Rol> findRolEntities(int maxResults, int firstResult) {
        return findRolEntities(false, maxResults, firstResult);
    }

    private List<Rol> findRolEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Rol.class));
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

    public Rol findRol(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Rol.class, id);
        } finally {
            em.close();
        }
    }

    public int getRolCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Rol> rt = cq.from(Rol.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    //--------------------------------------------------------------------------
    public List<Rol> listar() {
        List<Rol> ret = new ArrayList<>();
        EntityManager em = getEntityManager();

        try {
            Query q = em.createNativeQuery("SELECT id, nombre	FROM rol order by nombre ", Rol.class);
            em.getTransaction().begin();
            ret = q.getResultList();
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al listar roles");
        } 
            em.close();
            Util.log("Total roles "+ret.size() +" elementos:"+ret.toString());
        
        return ret;
    }

    public List<Rol> listar(Usuario u) {
        List<Rol> ret = new ArrayList<>();
        EntityManager em = getEntityManager();

        try {
            Query q = em.createNativeQuery("SELECT r.id, r.nombre FROM rol as r, permisos as f"
                    + " where r.id=f.id_rol and f.id_usuario=?"
                    + " order by r.nombre ", Rol.class);
            q.setParameter(1, u.getId());
            em.getTransaction().begin();
            ret = q.getResultList();
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al listar roles del usuario " + u.toString());
        } finally {
            em.close();
        }
        return ret;
    }

    public boolean asignar(Usuario u) {
        boolean ret = false;

        List<Rol> roles = u.getRolList();
        if (roles == null) {
            return false;
        } else if (roles.isEmpty()) {
            return false;
        }
        EntityManager em = getEntityManager();
        try {
            eliminar(u);//se limpia todas las asignaciones para volver a actualizar
            String sql = "INSERT INTO permisos(id_usuario, id_rol) VALUES ";
            for (Rol r : roles) {
                sql += " (?,?) ,";
            }
            sql = sql.substring(0, sql.length() - 1);
            Query q = em.createNativeQuery(sql);
            int k = 0;
            for (Rol r : roles) {
                k++;
                q.setParameter(k, u.getId());
                k++;
                q.setParameter(k, r.getId());
            }
            Util.log(q.toString());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al registrar roles del usuario " + u.toString());
        } finally {
            em.close();
        }

        return ret;
    }

    private boolean eliminar(Usuario u) {

        boolean ret = false;
        EntityManager em = getEntityManager();

        try {
            Query q = em.createNativeQuery("Delete from permisos where id_usuario=?");
            q.setParameter(1, u.getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al eliminar todos los roles asignados al usuario " + u.toString());
        }
        em.close();

        return ret;

    }
    
}
