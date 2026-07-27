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
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import modelo.clases.AlimentoCocina;
import modelo.clases.Inversion;

import modulos.inicio.Instancias;
import recursos.Util;

/**
 *
 * @author Luis
 */
public class AlimentoCocinaJpaController implements Serializable {

    public AlimentoCocinaJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

   
    public List<AlimentoCocina> findAlimentoCocinaEntities() {
        return findAlimentoCocinaEntities(true, -1, -1);
    }

    public List<AlimentoCocina> findAlimentoCocinaEntities(int maxResults, int firstResult) {
        return findAlimentoCocinaEntities(false, maxResults, firstResult);
    }

    private List<AlimentoCocina> findAlimentoCocinaEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(AlimentoCocina.class));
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

    public AlimentoCocina findAlimentoCocina(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(AlimentoCocina.class, id);
        } finally {
            em.close();
        }
    }

    public int getAlimentoCocinaCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<AlimentoCocina> rt = cq.from(AlimentoCocina.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    //---------------------------------------------------------------
    public List<AlimentoCocina> listar_todos() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from Alimento_Cocina  order by nombre asc", AlimentoCocina.class);

            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar productos cocina..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public List<AlimentoCocina> listar_habilitados() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from Alimento_Cocina where habilitado=true order by nombre asc", AlimentoCocina.class);

            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar productos cocina..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public List<AlimentoCocina> listar(String categoria) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from Alimento_Cocina where upper(categoria)=? order by nombre asc", AlimentoCocina.class);
            q.setParameter(1, categoria.trim().toUpperCase());
            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar productos cocina por categoria x..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public boolean existe_Producto(String nombre) {

        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(u.*)::INTEGER  from alimento_cocina  u where upper(nombre)=?");
            q.setParameter(1, nombre.trim().toUpperCase());
            Util.log("verificando el nombre del producto en la cocina..." + q.toString());
            return (Integer) q.getSingleResult() != 0;
        } catch (Exception e) {
            Util.error(e, "error al verificar si existe el producto cocina..." + e.toString());
            return false;
        } finally {
            em.close();
        }

    }

    public boolean nuevo(AlimentoCocina producto) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO alimento_cocina(\n"
                    + "             nombre, descripcion,categoria,habilitado, precio )\n"
                    + "    VALUES ( ?, ?, ?, ?, ?);;");
            q.setParameter(1, producto.getNombre().trim().toUpperCase());
            q.setParameter(2, producto.getDescripcion() == null ? "" : producto.getDescripcion().trim());
            q.setParameter(3, producto.getCategoria().trim().toUpperCase());
            q.setParameter(4, producto.getHabilitado() == null ? false : producto.getHabilitado());
            q.setParameter(5, producto.getPrecio() == null ? 0f : producto.getPrecio());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al crear nuevo producto cocina..." + e.toString());
        } finally {
            em.close();
        }

        return ret;
    }

    public boolean actualizar(AlimentoCocina producto) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE alimento_cocina\n"
                    + "   SET  nombre=?, descripcion=?,  categoria=?,precio=?, habilitado=?\n"
                    + " WHERE id=?;");
            q.setParameter(1, producto.getNombre().trim().toUpperCase());
            q.setParameter(2, producto.getDescripcion().trim());
            q.setParameter(3, producto.getCategoria().trim().toUpperCase());
            q.setParameter(4, producto.getPrecio());
            q.setParameter(5, producto.getHabilitado() == null ? false : producto.getHabilitado());
            q.setParameter(6, producto.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar  producto cocina..." + e.toString());
        } finally {
            em.close();
        }
        return ret;
    }

    public boolean existe_Nombre_Producto(String nomb_actual, String nomb_nuevo) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(u.*)::INTEGER  from alimento_cocina  u where upper(nombre)=? and upper(nombre)<>?");
            q.setParameter(1, nomb_nuevo.trim().toUpperCase());
            q.setParameter(2, nomb_actual.trim().toUpperCase());
            Util.log("verificando el nombre del producto cocina para actualizar..." + q.toString());
            return ((Integer) q.getSingleResult()) == 0;
        } catch (Exception e) {
            Util.error(e, "error al verificar si existe el nombre del producto cocina para actualizar id..." + e.toString());
            return false;
        } finally {
            em.close();
        }
    }

    public List<String> Listar_categorias() {
        List<String> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT distinct(categoria) FROM alimento_cocina order by categoria");

            em.getTransaction().begin();
            ret = q.getResultList();
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al listar las categorias producto cocina..." + e.toString());
        }
        em.close();

        return ret;
    }

    public int total_categoria(String categoria) {
        int ret = 0;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(p.*)  from alimento_cocina  p where upper(categoria)=?");
            q.setParameter(1, categoria.trim().toUpperCase());
            Util.log("obteniendo la cantidad de productos en la categoria xx..." + q.toString());
            return ((Long) q.getSingleResult()).intValue();
        } catch (Exception e) {
            Util.error(e, "Error al get total categoria cocina..." + e.toString());
        }
        em.close();
        return ret;
    }

    //-----------------------------------------------------------INVERSIONES 
    public boolean nuevo_Inversion(Inversion inv) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO inversion(\n"
                    + "             fecha, monto, concepto, disponible, id_usuario)\n"
                    + "    VALUES ( ?, ?, ?, ?, ?);");
            q.setParameter(1, new java.sql.Timestamp(Util.get_Fecha_Server().getTime()));
            q.setParameter(2, inv.getMonto());
            q.setParameter(3, inv.getConcepto() == null ? "" : inv.getConcepto());
            q.setParameter(4, true);
            q.setParameter(5, Instancias.usuario);

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error registrar nueva inversion..." + e.toString());
        } finally {
            em.close();
        }
        return ret;
    }

    public boolean finalizar_Inversion(Inversion inv) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE inversion\n"
                    + "   SET  fecha_cierre=?, disponible=? \n"
                    + " WHERE id=?;");
            q.setParameter(1, new java.sql.Timestamp(Util.get_Fecha_Server().getTime()));
            q.setParameter(2, false);
            q.setParameter(3, inv.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error finalizar inversion..." + e.toString());
        } finally {
            em.close();
        }
        return ret;
    }

    public boolean eliminar_Inversion(Inversion inv) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("DELETE from Inversion where id=?;");
            q.setParameter(1, inv.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error eliminar la inversion..." + e.toString());
        } finally {
            em.close();
        }
        return ret;
    }

    public List<AlimentoCocina> listar_Inversiones() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT id, fecha, monto, concepto, fecha_cierre, disponible, id_usuario\n"
                    + "  FROM inversion order by fecha;", Inversion.class);

            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar inversiones..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public List<AlimentoCocina> listar_Inversiones(boolean disponibles) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT id, fecha, monto, concepto, fecha_cierre, disponible, id_usuario\n"
                    + "  FROM inversion where disponible=? order by fecha;", Inversion.class);
            q.setParameter(1, disponibles);
            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar inversiones disponibles ..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public List<AlimentoCocina> listar_Inversiones(Date fechaini, Date fechafin, boolean disponible) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT id, fecha, monto, concepto, fecha_cierre, disponible, id_usuario\n"
                    + "  FROM inversion where fecha>=? and fecha<=? and disponible=? order by fecha;", Inversion.class);
            q.setParameter(1, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 0, 0, 0).getTime()));
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 23, 59, 59).getTime()));
            q.setParameter(3, disponible);

            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar inversiones por fecha..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

}
