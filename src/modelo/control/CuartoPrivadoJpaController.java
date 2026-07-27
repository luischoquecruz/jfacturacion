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
import javax.swing.SwingWorker;
import modelo.clases.CuartoPrivado;
import modelo.clases.Reserva;

import modulos.inicio.Instancias;
import recursos.Util;

/**
 *
 * @author Luis
 */
public class CuartoPrivadoJpaController implements Serializable {

    public CuartoPrivadoJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

   
    public List<CuartoPrivado> findCuartoPrivadoEntities() {
        return findCuartoPrivadoEntities(true, -1, -1);
    }

    public List<CuartoPrivado> findCuartoPrivadoEntities(int maxResults, int firstResult) {
        return findCuartoPrivadoEntities(false, maxResults, firstResult);
    }

    private List<CuartoPrivado> findCuartoPrivadoEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(CuartoPrivado.class));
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

    public CuartoPrivado findCuartoPrivado(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(CuartoPrivado.class, id);
        } finally {
            em.close();
        }
    }

    public int getCuartoPrivadoCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<CuartoPrivado> rt = cq.from(CuartoPrivado.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    //--------------------------------------------------------------------------
    public List<CuartoPrivado> listar_todos() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from cuarto_privado  order by id asc", CuartoPrivado.class);

            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar cuartos privados..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public List<CuartoPrivado> listar_disponibles() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from cuarto_privado where disponible=true order by id asc", CuartoPrivado.class);

            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar casillero disponibles..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public boolean disponible(CuartoPrivado cuarto) {

        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(*)::INTEGER  from CuartoPrivado  u where upper(id)=? and disponible=true");
            q.setParameter(1, cuarto.getId());
            Util.log("verificando si esta disponible el cuarto..." + q.toString());
            return (Integer) q.getSingleResult() != 0;
        } catch (Exception e) {
            Util.error(e, "error al verificar si está disponible el cuarto.." + e.toString());
            return false;
        } finally {
            em.close();
        }
    }

    public CuartoPrivado getCuarto(Integer id) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from cuarto_privado where id=?;", CuartoPrivado.class);
            q.setParameter(1, id);
            return (CuartoPrivado) q.getSingleResult();
        } catch (Exception e) {
            Util.error(e, "error al get cuarto.." + e.toString());
            return null;
        } finally {
            em.close();
        }
    }

    public boolean nuevo(CuartoPrivado producto) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO cuarto_privado(\n"
                    + "             disponible, asignado, descripcion)\n"
                    + "    VALUES ( ?,  ?, ?);");

            q.setParameter(1, producto.getDisponible() == null ? false : producto.getDisponible());

            q.setParameter(2, "");
            q.setParameter(3, producto.getDescripcion() == null ? "" : producto.getDescripcion());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al crear nuevo cuarto privado..." + e.toString());
        } finally {
            em.close();
        }

        return ret;
    }

    public boolean actualizar(CuartoPrivado producto) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE cuarto_privado\n"
                    + "   SET  disponible=?,  asignado=?, descripcion=?,precio=?\n"
                    + " WHERE id=? ;");

            q.setParameter(1, producto.getDisponible() == null ? false : producto.getDisponible());

            q.setParameter(2, producto.getAsignado().trim().toUpperCase());
            q.setParameter(3, producto.getDescripcion());
            q.setParameter(4, producto.getPrecio());
            q.setParameter(5, producto.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar  cuarto privado..." + e.toString());
        } finally {
            em.close();
        }
        return ret;
    }

    public boolean set_Estado(CuartoPrivado producto, boolean disponible, Date hora_dispo, String asignado) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE cuarto_privado\n"
                    + "   SET  disponible=?, hora_disponible=?, asignado=? \n"
                    + " WHERE id=? ;");

            q.setParameter(1, disponible);
            q.setParameter(2, new java.sql.Timestamp(hora_dispo.getTime()));
            q.setParameter(3, asignado);
            q.setParameter(4, producto.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar  estado cuarto privado..." + e.toString());
        } finally {
            em.close();
        }
        return ret;
    }

    //-------------------------------------------------------------------------
    public List<Reserva> listar_Reservas(Date fecha) {
        List<Reserva> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            String sql = "SELECT fecha, id_cuarto, id_cliente, hr_inicio, hr_final, horas, observacion, \n"
                    + "       id_usuario, id_pedido\n"
                    + "  FROM reserva WHERE fecha=? order by id_cuarto asc";
            Query q = em.createNativeQuery(sql, Reserva.class);
            q.setParameter(1, new java.sql.Date(fecha.getTime()));
            Util.log("listando reservas..." + q.toString());
            ret = q.getResultList();
        } catch (Exception e) {
            Util.error(e, "Error al listar reservas." + e.toString());
        }
        em.close();

        return ret;
    }

    public boolean registrar_Reserva(Reserva re, Date fecha) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO reserva(\n"
                    + "            fecha, id_cuarto, id_cliente, hr_inicio, hr_final, horas, observacion, \n"
                    + "            id_usuario, id_pedido)\n"
                    + "    VALUES (?, ?, ?, ?, ?, ?, ?, \n"
                    + "            ?, ?);");
            q.setParameter(1, new java.sql.Date(fecha.getTime()));
            q.setParameter(2, re.getCuartoPrivado().getId());
            q.setParameter(3, re.getCliente().getCi());
            q.setParameter(4, new java.sql.Timestamp(re.getReservaPK().getHrInicio().getTime()));
            q.setParameter(5, new java.sql.Timestamp(re.getHrFinal().getTime()));
            q.setParameter(6, re.getHoras());
            q.setParameter(7, Util.formato(Util.get_Fecha_Server(), 0) + re.getObservacion());
            q.setParameter(8, Instancias.usuario.getId());
            q.setParameter(9, re.getIdPedido() != null ? re.getIdPedido() : -1);

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al registrar reserva cuarto privado..." + e.toString());
        }
        em.close();

        return ret;
    }

    public List<Reserva> listar_Reservas(Date fecha, CuartoPrivado cuarto) {

        EntityManager em = getEntityManager();
        try {
            String sql = "UPDATE reserva\n"
                    + "   SET fecha=?, id_cuarto=?, id_cliente=?, hr_inicio=?, hr_final=?, \n"
                    + "       horas=?, observacion=?, id_usuario=?, id_pedido=?\n"
                    + " WHERE id_cuarto=? and fecha=?";
            Query q = em.createNativeQuery(sql, Reserva.class);
            q.setParameter(1, new java.sql.Date(fecha.getTime()));
            q.setParameter(2, cuarto.getId());
            Util.log("listando reservas de un cuarto privado..." + q.toString());
            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "Error al listar reservas de un cuarto privado." + e.toString());
            return new ArrayList<Reserva>();
        } finally {
            em.close();
        }
    }

    public boolean set_Pedido_Reserva(Reserva re, Integer id_Pedido) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE reserva\n"
                    + "   SET  id_pedido=?\n"
                    + " WHERE fecha=?,id_cuarto=?,id_cliente=?;");
            q.setParameter(1, id_Pedido);
            q.setParameter(2, new java.sql.Date(re.getReservaPK().getFecha().getTime()));
            q.setParameter(3, re.getCuartoPrivado().getId());
            q.setParameter(4, re.getCliente().getCi());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al asignar pedio a la reserva..." + e.toString());
        }
        em.close();

        return ret;
    }

    public boolean eliminar_Reserva(Reserva re) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("DELETE FROM reserva\n"
                    + " WHERE fecha=? and id_cuarto=? and hr_inicio=?;");
            q.setParameter(1, new java.sql.Date(re.getReservaPK().getFecha().getTime()));
            q.setParameter(2, re.getCuartoPrivado().getId());
            q.setParameter(3, new java.sql.Timestamp(re.getReservaPK().getHrInicio().getTime()));
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al ELIMINAR reserva..." + e.toString());
        }
        em.close();

        return ret;
    }

    public boolean actualizar_Reserva(Reserva actual, Reserva nueva) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE reserva\n"
                    + "   SET  id_cuarto=?, id_cliente=?, hr_inicio=?, hr_final=?, \n"
                    + "       horas=?, observacion=?, id_usuario=?, id_pedido=?\n"
                    + " WHERE fecha=? and id_cuarto=? and hr_inicio=?;");
            q.setParameter(1, nueva.getCuartoPrivado().getId());
            q.setParameter(2, nueva.getCliente().getCi());
            q.setParameter(3, new java.sql.Timestamp(nueva.getReservaPK().getHrInicio().getTime()));
            q.setParameter(4, new java.sql.Timestamp(nueva.getHrFinal().getTime()));
            q.setParameter(5, nueva.getHoras());
            q.setParameter(6, Util.formato(Util.get_Fecha_Server(), 0) + nueva.getObservacion());
            q.setParameter(7, Instancias.usuario.getId());
            q.setParameter(8, nueva.getIdPedido() != null ? nueva.getIdPedido() : -1);

            q.setParameter(9, new java.sql.Date(actual.getReservaPK().getFecha().getTime()));
            q.setParameter(10, actual.getCuartoPrivado().getId());
            q.setParameter(11, new java.sql.Timestamp(actual.getReservaPK().getHrInicio().getTime()));

            em.getTransaction().begin();
            Util.log(q.toString());

            ret = q.executeUpdate() != 0;
            Util.log("Se actualizo la reserva :" + ret);
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al ACTUALIZAR reserva cuarto privado..." + e.toString());
        }
        em.close();

        return ret;
    }

    public Reserva get_Reserva(Date fecha, Integer id_cuarto, Date hora_inicio) {
        Reserva ret = null;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT * FROM reserva"
                    + " WHERE fecha=? and id_cuarto=? and hr_inicio=?;", Reserva.class);

            q.setParameter(1, new java.sql.Date(fecha.getTime()));
            q.setParameter(2, id_cuarto);
            q.setParameter(3, new java.sql.Timestamp(hora_inicio.getTime()));

            em.getTransaction().begin();
            ret = (Reserva) q.getSingleResult();
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al get reserva cuarto privado..." + e.toString());
        }
        em.close();

        return ret;
    }

    public Reserva get_Reserva(Integer id_pedido, Integer id_cuarto) {
        Reserva ret = null;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT * FROM reserva"
                    + " WHERE id_pedido=? and id_cuarto=?;", Reserva.class);

            q.setParameter(1, id_pedido);
            q.setParameter(2, id_cuarto);
            em.getTransaction().begin();
            ret = (Reserva) q.getSingleResult();
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al get reserva id pedido cuarto privado..." + e.toString());
        }
        em.close();

        return ret;
    }
    
    public void refrescar_estado(){
        SwingWorker tarea=new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                
                
                return null;
            }
        };
        tarea.execute();
    }
    
    
}
