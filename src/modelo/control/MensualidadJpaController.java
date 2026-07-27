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
import modelo.clases.Cliente;
import modelo.clases.Mensualidad;
import modelo.clases.PagosClientes;
import modulos.informes.Reportes;
import modulos.inicio.Instancias;
import recursos.Util;

/**
 *
 * @author Cepi
 */
public class MensualidadJpaController implements Serializable {

    public MensualidadJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public List<Mensualidad> findMensualidadEntities() {
        return findMensualidadEntities(true, -1, -1);
    }

    public List<Mensualidad> findMensualidadEntities(int maxResults, int firstResult) {
        return findMensualidadEntities(false, maxResults, firstResult);
    }

    private List<Mensualidad> findMensualidadEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Mensualidad.class));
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

    public Mensualidad findMensualidad(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Mensualidad.class, id);
        } finally {
            em.close();
        }
    }

    public int getMensualidadCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Mensualidad> rt = cq.from(Mensualidad.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    //-----------------------------------------------------------------

    public Mensualidad get_Mensualidad(Cliente cl) {
        Mensualidad ret = null;

        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT id, ci_cliente, id_usuario, fecha, observacion, baja, notificacion,costo\n"
                    + "  FROM mensualidad WHERE ci_cliente=?;", Mensualidad.class);
            q.setParameter(1, cl.getCi());

            ret = (q.getSingleResult() == null) ? null : (Mensualidad) q.getSingleResult();
        } catch (Exception e) {
//            Util.error(e, "Error al obtener la mensualidad del cliente " + cl.toString());
        }
        em.close();
        return ret;
    }

    public boolean nuevo(Mensualidad men) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("INSERT INTO mensualidad(\n"
                    + "             ci_cliente, id_usuario, fecha, observacion, baja, notificacion,costo)\n"
                    + "    VALUES ( ?, ?, ?, ?, ?, ?,?);");
            q.setParameter(1, men.getCliente().getCi());
            q.setParameter(2, Instancias.usuario.getId());
            q.setParameter(3, new java.sql.Timestamp(Util.get_Fecha_Server().getTime()));
            q.setParameter(4, men.getObservacion() == null ? "" : men.getObservacion().trim());
            q.setParameter(5, men.getBaja() == null ? false : men.getBaja());
            q.setParameter(6, new java.sql.Timestamp(men.getNotificacion().getTime()));// se agrega 1 mes para la proxima notificación
            q.setParameter(7, men.getCosto() == null ? 0f : men.getCosto());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al crear pago mensual para el cliente!");
        }
        em.close();
        return ret;
    }

    public boolean actualizar(Mensualidad men) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("UPDATE mensualidad\n"
                    + "   SET ci_cliente=?,   observacion=?, baja=?, \n"
                    + "       notificacion=?,costo=?\n"
                    + " WHERE id=?;");
            q.setParameter(1, men.getCliente().getCi());
            q.setParameter(2, men.getObservacion() == null ? "" : men.getObservacion().trim());
            q.setParameter(3, men.getBaja() == null ? false : men.getBaja());
            q.setParameter(4, new java.sql.Timestamp(men.getNotificacion().getTime()));// se agrega 1 mes para la proxima notificación
            q.setParameter(5, men.getCosto());
            q.setParameter(6, men.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar pago mensual para el cliente!");
        }
        em.close();
        return ret;
    }

    public boolean establecer_notificacion(Mensualidad men, Date fecha_notificacion) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("UPDATE mensualidad set notificacion=? \n"
                    + "            WHERE id=? and ci_cliente=? ;");

            q.setParameter(1, new java.sql.Timestamp(fecha_notificacion.getTime()));
            q.setParameter(2, men.getId());
            q.setParameter(3, men.getCliente().getCi());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error modificar la fecha de notificación de la mensualidad...");
        }
        em.close();
        return ret;
    }

    public List<Mensualidad> listar() {
        List<Mensualidad> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT id, ci_cliente, id_usuario, fecha, observacion, baja, notificacion,costo\n"
                    + "  FROM mensualidad order by fecha desc;", Mensualidad.class);
            ret = q.getResultList();

        } catch (Exception e) {
            Util.error(e, "Eerror al listar todos los registros mensuales con clientes");
        }
        em.close();
        return ret;
    }

    //-------------------------------------------------------------
    public List<PagosClientes> listar_pagos(Date desde, Date hasta) {
        List<PagosClientes> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT id, fecha, concepto, ci_cliente, id_usuario,monto,anulado,observacion\n"
                    + "  FROM pagos_clientes order by fecha desc;", PagosClientes.class);
            ret = q.getResultList();

        } catch (Exception e) {
            Util.error(e, "Eerror al listar pagos de clientes  en fecha seleccionada");
        }
        em.close();
        return ret;
    }

    public List<PagosClientes> historial_pagos(Cliente cl) {
        List<PagosClientes> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT id, fecha, concepto, ci_cliente, id_usuario,monto,anulado,observacion\n"
                    + "  FROM pagos_clientes WHERE ci_cliente=? order by fecha desc;", PagosClientes.class);
            q.setParameter(1, cl.getCi());
            ret = q.getResultList();

        } catch (Exception e) {
            Util.error(e, "Eerror al listar pagos de clientes  en fecha seleccionada");
        }
        em.close();
        return ret;
    }

    public boolean nuevo_pago(PagosClientes pago) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

//            Query q = em.createNativeQuery("INSERT INTO pagos_clientes(\n"
//                    + "             fecha, concepto, ci_cliente, id_usuario,monto)\n"
//                    + "    VALUES ( ?, ?, ?, ?,?);");
//            q.setParameter(1, new java.sql.Timestamp(Util.get_Fecha_Server().getTime()));
//            q.setParameter(2, pago.getConcepto() == null ? "" : pago.getConcepto().trim());
//            q.setParameter(3, pago.getCliente().getCi());
//            q.setParameter(4, Instancias.usuario.getId());
//            q.setParameter(5, pago.getMonto());
//            
            pago.setFecha(new java.sql.Timestamp(Util.get_Fecha_Server().getTime()));
            pago.setConcepto(pago.getConcepto() == null ? "" : pago.getConcepto().trim());
            pago.setUsuario(Instancias.usuario);

            em.getTransaction().begin();
//            ret = q.executeUpdate() != 0;
            // Mostrar recibo agregar tiquete de pago ------------------------------------
            em.persist(pago);
            em.getTransaction().commit();
            ret = pago.getId() != null;
            if (ret) {
                new Reportes().Mostrar_Recibo(pago);
                // modificar la notificacion  del cliente!
            }
        } catch (Exception e) {
            Util.error(e, "Error al crear pago cliente mensual !");
        }
        em.close();
        return ret;
    }

    public PagosClientes get_ultimoPago(Cliente cli) {
        PagosClientes ret = null;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT  *  FROM pagos_clientes WHERE ci_cliente=? and   order by fecha desc limit 1 ", PagosClientes.class);
            q.setParameter(1, cli.getCi());

            ret = q.getSingleResult() == null ? null : (PagosClientes) q.getSingleResult();

        } catch (Exception e) {
            Util.log("Eerror al listar el ultimo pago mensual del cliente " + cli.toString());
        }
        em.close();
        return ret;
    }

    public String get_Notificacion() {
        String ret = "";
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT * FROM mensualidad where notificacion<=? and baja=false", Mensualidad.class);
            q.setParameter(1, new java.sql.Timestamp(Util.setHora(Util.fecha_add(2), 23, 59, 59).getTime()));
            //FECHA ACTUAL se le aumenta 2 dias mas para adelantar la notificacion 2 dias mas

            List<Mensualidad> op = q.getResultList();
            if (op != null) {
                if (!op.isEmpty()) {
                    for (Mensualidad p : op) {
                        ret += p.getCliente().getNombre() + " - " + Util.formato(p.getNotificacion(), 0) + "\n";
                    }
                }
            }

        } catch (Exception e) {
            Util.error(e, "Error al verificar las notificaciones de pago mensual");
        }
        em.close();
        return ret;
    }

    public boolean anular_deposito(PagosClientes pago) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("UPDATE pagos_clientes\n"
                    + "   SET \n"
                    + "       anulado=TRUE\n, observacion=?"
                    + " WHERE id=?;");

            q.setParameter(1, pago.getObservacion().trim() + " : usr-" + Instancias.usuario.toString() + " : fecha - " + Util.formato(Util.get_Fecha_Server(), 10));
            q.setParameter(2, pago.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            // Mostrar recibo agregar tiquete de pago ------------------------------------
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al anular pago mensual cliente !");
        }
        em.close();
        return ret;
    }

}
