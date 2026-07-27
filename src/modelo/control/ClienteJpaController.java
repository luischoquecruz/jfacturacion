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
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Root;
import modelo.clases.Cliente;
import recursos.Util;

/**
 *
 * @author Luis
 */
public class ClienteJpaController implements Serializable {

    public ClienteJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

   
    public List<Cliente> findClienteEntities() {
        return findClienteEntities(true, -1, -1);
    }

    public List<Cliente> findClienteEntities(int maxResults, int firstResult) {
        return findClienteEntities(false, maxResults, firstResult);
    }

    private List<Cliente> findClienteEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {

            CriteriaBuilder cb = em.getCriteriaBuilder();

            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Cliente.class));
            Root<Cliente> cliente = cq.from(Cliente.class);

            Expression<Date> fecha = cliente.get("fechaRegistro");
            cq.orderBy(cb.desc(fecha));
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

    public Cliente findCliente(String id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Cliente.class, id);
        } finally {
            em.close();
        }
    }

    public int getClienteCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Cliente> rt = cq.from(Cliente.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    //-----------------------------------------------------------------------------------------
    public boolean agregar_Visita(Cliente cliente) {
        EntityManager em = getEntityManager();
        boolean ret = false;
        try {
            Query q = em.createNativeQuery("UPDATE CLIENTE SET visitas=visitas+1  WHERE ci=?");
            q.setParameter(1, cliente.getCi());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception ex) {
            Util.error(ex, "Error al agregar visita del cliente...");
        }
        em.close();

        return ret;
    }

    public boolean restablecer_Visitas(Cliente cliente) {
        EntityManager em = getEntityManager();
        boolean ret = false;
        try {
            Query q = em.createNativeQuery("UPDATE CLIENTE SET visitas=0  WHERE ci=?");
            q.setParameter(1, cliente.getCi());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception ex) {
            Util.error(ex, "Error al restablecer las visitas del cliente...");
        }
        em.close();

        return ret;
    }

    public boolean existeCI(String id) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(u.*)::INTEGER  from CLIENTE  u where upper(ci)=?");
            q.setParameter(1, id.trim().toUpperCase());
            Util.log("verificando el ci del CLIENTE..." + q.toString());
            return (Integer) q.getSingleResult() != 0;
        } catch (Exception e) {
            Util.error("error al verificar si existe el ci del cliente..." + e.toString());
            return false;
        } finally {
            em.close();
        }
    }
    //verificando si el nuevo CI existe 

    public boolean validoCI(String ci_actual, String ci_nuevo) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(u.*)::INTEGER  from CLIENTE  u where upper(ci)=? and upper(ci)<>?");
            q.setParameter(1, ci_nuevo.trim().toUpperCase());
            q.setParameter(2, ci_actual.trim().toUpperCase());
            Util.log("verificando el CI del cliente para actualizar..." + q.toString());
            return ((Integer) q.getSingleResult()) == 0;
        } catch (Exception e) {
            Util.error("error al verificar si existe el ci del cliente  para actualizar ci..." + e.toString());
            return false;
        } finally {
            em.close();
        }
    }

    public boolean nuevo(Cliente cliente) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO cliente(\n"
                    + "            ci, nombre, telefono, direccion,observacion)\n"
                    + "    VALUES (?, ?, ?, ?,?);");

            q.setParameter(1, cliente.getCi().trim());
            q.setParameter(2, cliente.getNombre().toUpperCase().trim());
            q.setParameter(3, cliente.getTelefono() == null ? "" : cliente.getTelefono());
            q.setParameter(4, cliente.getDireccion() == null ? "" : cliente.getDireccion().trim().toUpperCase());
            q.setParameter(5, cliente.getObservacion() == null ? "" : cliente.getObservacion().trim().toUpperCase());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al crear nuevo cliente..." + e.toString());
        }
        em.close();

        return ret;
    }

    public boolean actualizar(Cliente cliente) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE cliente\n"
                    + "   SET  nombre=?, telefono=?,observacion=?\n"
                    + " WHERE ci=?;");

//            q.setParameter(1, cliente.getCi().trim());
            q.setParameter(1, cliente.getNombre().toUpperCase().trim());
            q.setParameter(2, cliente.getTelefono() == null ? "" : cliente.getTelefono().trim());
            q.setParameter(3, cliente.getObservacion() == null ? "" : cliente.getObservacion().trim().toUpperCase());
            q.setParameter(4, cliente.getCi());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al actualizar los datos parciales del cliente..." + e.toString());
        }
        em.close();

        return ret;
    }

    public boolean actualizar(Cliente cliente_actual, Cliente cliente_nuevo) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE cliente\n"
                    + "   SET ci=?, nombre=?, telefono=?, direccion=?,observacion=?\n"
                    + " WHERE ci=?;");

            q.setParameter(1, cliente_nuevo.getCi().trim());
            q.setParameter(2, cliente_nuevo.getNombre().toUpperCase().trim());
            q.setParameter(3, cliente_nuevo.getTelefono() == null ? "" : cliente_nuevo.getTelefono());
            q.setParameter(4, cliente_nuevo.getDireccion() == null ? "" : cliente_nuevo.getDireccion().trim().toUpperCase());
            q.setParameter(5, cliente_nuevo.getObservacion() == null ? "" : cliente_nuevo.getObservacion().trim().toUpperCase());
            q.setParameter(6, cliente_actual.getCi());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al actualizar los datos del cliente..." + e.toString());
        } finally {
            em.close();
        }

        return ret;
    }

    public List<Cliente> buscar(String buscar) {
        List<Cliente> ret = new ArrayList<>();

        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from CLIENTE  where upper(ci) like ? or upper(nombre) like ?", Cliente.class);
            q.setParameter(1, "%" + buscar.trim().toUpperCase() + "%");
            q.setParameter(2, "%" + buscar.trim().toUpperCase() + "%");
            ret = q.getResultList();
        } catch (Exception e) {
            Util.error("error al buscar usuarios..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();

        }
        return ret;
    }

    public List<Cliente> listar(int verCantRegistros, int desdeFila) {
        List<Cliente> ret = new ArrayList<>();

        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from CLIENTE order by fecha_registro desc limit ? offset ?", Cliente.class);
            q.setParameter(1, verCantRegistros);
            q.setParameter(2, desdeFila);
            ret = q.getResultList();
        } catch (Exception e) {
            Util.error("error al buscar usuarios..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();

        }
        return ret;
    }
}
