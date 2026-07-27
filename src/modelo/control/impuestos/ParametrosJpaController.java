/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.control.impuestos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Query;
import javax.persistence.EntityNotFoundException;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import modelo.clases.impuestos.Parametros;
import modelo.clases.impuestos.exceptions.NonexistentEntityException;
import modelo.clases.impuestos.exceptions.PreexistingEntityException;
import recursos.Util;

/**
 *
 * @author Dell
 */
public class ParametrosJpaController implements Serializable {

    public ParametrosJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Parametros parametros) throws PreexistingEntityException, Exception {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            em.persist(parametros);
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (findParametros(parametros.getId()) != null) {
                throw new PreexistingEntityException("Parametros " + parametros + " already exists.", ex);
            }
            throw ex;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void edit(Parametros parametros) throws NonexistentEntityException, Exception {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            parametros = em.merge(parametros);
            em.getTransaction().commit();
        } catch (Exception ex) {
            String msg = ex.getLocalizedMessage();
            if (msg == null || msg.length() == 0) {
                String id = parametros.getId();
                if (findParametros(id) == null) {
                    throw new NonexistentEntityException("The parametros with id " + id + " no longer exists.");
                }
            }
            throw ex;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void destroy(String id) throws NonexistentEntityException {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Parametros parametros;
            try {
                parametros = em.getReference(Parametros.class, id);
                parametros.getId();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The parametros with id " + id + " no longer exists.", enfe);
            }
            em.remove(parametros);
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<Parametros> findParametrosEntities() {
        return findParametrosEntities(true, -1, -1);
    }

    public List<Parametros> findParametrosEntities(int maxResults, int firstResult) {
        return findParametrosEntities(false, maxResults, firstResult);
    }

    private List<Parametros> findParametrosEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Parametros.class));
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

    public Parametros findParametros(String id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Parametros.class, id);
        } finally {
            em.close();
        }
    }

    public int getParametrosCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Parametros> rt = cq.from(Parametros.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    //-------------------------------------------------------------------------

    public List<Parametros> listar() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from _parametros  order by id asc", Parametros.class);

            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar productos cocina..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    //no se actualiza los campos de fecha nulos!
    public boolean actualizar(Parametros param) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE _parametros\n"
                    + "   SET valor=?, vigencia=null, descripcion=?\n"
                    + " WHERE id=?;");
            q.setParameter(1, param.getValor().trim());
            q.setParameter(2, param.getVigencia() == null ? null : new java.sql.Timestamp(param.getVigencia().getTime()));
//            q.setParameter(3, param.getDescripcion().trim() == null ? "" : param.getDescripcion().trim());
            q.setParameter(3, param.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar Parametros..." + e.toString());
        } finally {
            em.close();
        }
        return ret;
    }

    public boolean editar(Parametros parametros) throws NonexistentEntityException, Exception {
        EntityManager em = null;
        boolean ret = false;
        try {
            parametros.setValor(parametros.getValor().trim());
            parametros.setDescripcion(parametros.getDescripcion()!=null?parametros.getDescripcion().trim():"");
            
            em = getEntityManager();
            em.getTransaction().begin();
            parametros = em.merge(parametros);
            em.getTransaction().commit();
            ret=true;
        } catch (Exception ex) {
            String msg = ex.getLocalizedMessage();
            if (msg == null || msg.length() == 0) {
                String id = parametros.getId();
                if (findParametros(id) == null) {
                    throw new NonexistentEntityException("The parametros with id " + id + " no longer exists.");
                }
            }
            Util.error(ex, "Error al editar parametros!");
            throw ex;      
        } finally {
            if (em != null) {
                em.close();
            }
        }
        return ret;
    }

    public boolean setNull(Parametros p) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            String valores_nulos = p.getValor() == null ? "valor=null" : "" + p.getVigencia() == null ? "vigencia=null" : "" + p.getDescripcion() == null ? "vigencia=null" : "";
            if (valores_nulos.trim().isEmpty()) {
                Util.log("no hay valores nulos para actualizar en el parametro " + p.toString());
                return false;
            }
            Query q = em.createNativeQuery("UPDATE _parametros\n"
                    + "   SET " + valores_nulos + "\n"
                    + " WHERE id=?;");
            q.setParameter(3, p.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar a nulos Parametros..." + e.toString());
        } finally {
            em.close();
        }
        return ret;
    }

    public Parametros get(String nombre) {
        return findParametros(nombre);
    }
}
