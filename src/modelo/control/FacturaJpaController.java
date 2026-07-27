package modelo.control;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import modelo.clases.Factura;
import modelo.clases.FacturaDetalle;
import modelo.clases.Pedido;
import recursos.Util;

public class FacturaJpaController implements Serializable {

    private EntityManagerFactory emf = null;

    public FacturaJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public boolean create(Factura factura) {
        EntityManager em = null;
        boolean ret = false;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            em.persist(factura);
            em.getTransaction().commit();
            ret = factura.getId() != null;
        } catch (Exception e) {
            Util.error(e, "Error al crear factura");
        } finally {
            if (em != null) em.close();
        }
        return ret;
    }

    public boolean edit(Factura factura) {
        EntityManager em = null;
        boolean ret = false;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            em.merge(factura);
            em.getTransaction().commit();
            ret = true;
        } catch (Exception e) {
            Util.error(e, "Error al editar factura");
        } finally {
            if (em != null) em.close();
        }
        return ret;
    }

    public boolean destroy(Integer id) {
        EntityManager em = null;
        boolean ret = false;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Factura factura = em.find(Factura.class, id);
            if (factura != null) {
                em.remove(factura);
                ret = true;
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al eliminar factura");
        } finally {
            if (em != null) em.close();
        }
        return ret;
    }

    public List<Factura> findFacturaEntities() {
        return findFacturaEntities(true, -1, -1);
    }

    public List<Factura> findFacturaEntities(int maxResults, int firstResult) {
        return findFacturaEntities(false, maxResults, firstResult);
    }

    private List<Factura> findFacturaEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Factura.class));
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

    public Factura findFactura(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Factura.class, id);
        } finally {
            em.close();
        }
    }

    public int getFacturaCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Factura> rt = cq.from(Factura.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    public Factura findByIdPedido(Integer idPedido) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNamedQuery("Factura.findByIdPedido");
            q.setParameter("idPedido", idPedido);
            List<Factura> list = q.getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    public List<Factura> findByFechaEmisionBetween(Date desde, Date hasta) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNamedQuery("Factura.findByFechaEmisionBetween");
            q.setParameter("desde", desde);
            q.setParameter("hasta", hasta);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Factura> findFacturasPendientes() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery(
                "SELECT f.* FROM factura f WHERE f.estado = 'VALIDA' ORDER BY f.fecha_emision DESC",
                Factura.class
            );
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public Integer getSiguienteNumeroFactura() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT COALESCE(MAX(numero_factura), 0) + 1 FROM factura");
            return ((Number) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    public boolean anularFactura(Integer idFactura) {
        EntityManager em = getEntityManager();
        boolean ret = false;
        try {
            Factura f = em.find(Factura.class, idFactura);
            if (f != null && "VALIDA".equals(f.getEstado())) {
                em.getTransaction().begin();
                f.setEstado("ANULADA");
                em.merge(f);
                em.getTransaction().commit();
                ret = true;
            }
        } catch (Exception e) {
            Util.error(e, "Error al anular factura");
        } finally {
            em.close();
        }
        return ret;
    }
}
