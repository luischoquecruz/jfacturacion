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
import modelo.clases.Pagos;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import modelo.clases.Asistencia;
import modelo.clases.Cliente;
import modelo.clases.Curso;
import modelo.clases.PagosPK;
import modelo.clases.Participantes;
import modulos.informes.Reportes;
import recursos.Util;

/**
 *
 * @author Luis
 */
public class CursoJpaController implements Serializable {

    public CursoJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

   
    public List<Curso> findCursoEntities() {
        return findCursoEntities(true, -1, -1);
    }

    public List<Curso> findCursoEntities(int maxResults, int firstResult) {
        return findCursoEntities(false, maxResults, firstResult);
    }

    private List<Curso> findCursoEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Curso.class));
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

    public Curso findCurso(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Curso.class, id);
        } finally {
            em.close();
        }
    }

    public int getCursoCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Curso> rt = cq.from(Curso.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    //-------------------------------------------------------------------------------------------------------------
    public boolean nuevo(Curso c) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("INSERT INTO curso(\n"
                    + "             nombre, duracion, costo, habilitado, profesor)\n"
                    + "    VALUES ( ?, ?, ?, ?, ?);");
            q.setParameter(1, c.getNombre().trim().toUpperCase());
            q.setParameter(2, c.getDuracion() == null ? 0 : c.getDuracion());
            q.setParameter(3, c.getCosto() == null ? 0f : c.getCosto());
            q.setParameter(4, c.getHabilitado() == null ? false : c.getHabilitado());
            q.setParameter(5, c.getProfesor().trim().toUpperCase());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Eerror al registrar nuevo curso");
        }
        em.close();
        return ret;
    }

    public boolean actualizar(Curso c) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("UPDATE curso\n"
                    + "   SET  nombre=?, duracion=?, costo=?, habilitado=?, profesor=?\n"
                    + " WHERE id=?;");
            q.setParameter(1, c.getNombre().trim().toUpperCase());
            q.setParameter(2, c.getDuracion());
            q.setParameter(3, c.getCosto());
            q.setParameter(4, c.getHabilitado() == null ? false : c.getHabilitado());
            q.setParameter(5, c.getProfesor().trim().toUpperCase());
            q.setParameter(6, c.getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Eerror al actualizar curso");
        }
        em.close();
        return ret;
    }

    public List<Curso> listar_todos() {
        List<Curso> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT id, nombre, duracion, costo, habilitado, profesor\n"
                    + "  FROM curso order by id desc", Curso.class);
            ret = q.getResultList();

        } catch (Exception e) {
            Util.error(e, "Eerror al listar todos los cursos");
        }
        em.close();
        return ret;
    }

    public List<Curso> listar(boolean disponibles) {
        List<Curso> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT id, nombre, duracion, costo, habilitado, profesor\n"
                    + "  FROM curso  where habilitado=? order by id desc", Curso.class);
            q.setParameter(1, disponibles);
            ret = q.getResultList();

        } catch (Exception e) {
            Util.error(e, "Eerror al listar cursos " + disponibles);
        }
        em.close();
        return ret;
    }

    public boolean existe_participante(Curso curso, Cliente cl) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(u.*)::INTEGER  from participantes  u where   ci_cliente=? and id_curso=? ");
            q.setParameter(1, cl.getCi());
            q.setParameter(2, curso.getId());
            Util.log("Verificando si esta programado..." + q.toString());
            return (Integer) q.getSingleResult() != 0;
        } catch (Exception e) {
            Util.error("error al verificar si existe cliente participante en curso.." + e.toString());
            return false;
        } finally {
            em.close();
        }
    }

    public boolean establecer_notificacion(Cliente cli, Curso c, Date fecha_notificacion) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("UPDATE participantes set notificacion=? \n"
                    + "            WHERE ci_cliente=? and id_curso=? ;");
            q.setParameter(1, new java.sql.Timestamp(fecha_notificacion.getTime()));
            q.setParameter(2, cli.getCi());
            q.setParameter(3, c.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error modificar la fecha de notificación, revise si esta matriculado en el curso en cuestion...");
        }
        em.close();
        return ret;
    }

    public boolean agregar_participante(Cliente cli, Curso c) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("INSERT INTO participantes(\n"
                    + "            ci_cliente, id_curso, fecha_registro, baja,notificacion)\n"
                    + "    VALUES (?, ?, ?, ?,?);");
            q.setParameter(1, cli.getCi());
            q.setParameter(2, c.getId());
            q.setParameter(3, new java.sql.Timestamp(Util.get_Fecha_Server().getTime()));
            q.setParameter(4, false);
            q.setParameter(5, new java.sql.Timestamp(Util.fecha_add_Meses(Util.get_Fecha_Server(), 1).getTime()));// se agrega 1 mes para la proxima notificación

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al agregar participante al curso");
        }
        em.close();
        return ret;
    }

    public boolean eliminar_participante(Cliente cli, Curso c) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("DELETE FROM participantes\n"
                    + " WHERE ci_cliente=? and id_curso=?;");
            q.setParameter(1, cli.getCi());
            q.setParameter(2, c.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al eliminar participante al curso");
        }
        em.close();
        return ret;
    }

    public boolean Habilitar_participante(Cliente cli, Curso c, boolean estado) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("UPDATE participantes\n"
                    + "   SET baja=?\n"
                    + " WHERE ci_cliente=? and id_curso=?;");
            q.setParameter(1, estado);
            q.setParameter(2, cli.getCi());
            q.setParameter(3, c.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar estado participante del curso");
        }
        em.close();
        return ret;
    }

    public List<Participantes> get_Participantes(Curso c) {
        List<Participantes> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT  p.* FROM participantes as p, cliente as cl WHERE p.ci_cliente=cl.ci and id_curso=? ORDER BY cl.nombre ", Participantes.class);
            q.setParameter(1, c.getId());
            ret = q.getResultList();

        } catch (Exception e) {
            Util.error(e, "Error al listar participantes del curso ");
        }
        em.close();
        return ret;
    }

    public List<Participantes> get_Participantes(Curso c, boolean baja) {
        List<Participantes> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT  p.* FROM participantes as p, cliente as cl WHERE p.ci_cliente=cl.ci and id_curso=? and baja=? ORDER BY cl.nombre ",
                    Participantes.class);
            q.setParameter(1, c.getId());
            q.setParameter(2, baja);
            ret = q.getResultList();

        } catch (Exception e) {
            Util.error(e, "Error al listar participantes del curso ");
        }
        em.close();
        return ret;
    }

    public Participantes get_Participante(Curso c, Cliente cliente) {
        Participantes ret = null;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT  p.* FROM participantes as p WHERE p.ci_cliente=? and id_curso=?  ", Participantes.class);
            q.setParameter(1, cliente.getCi());
            q.setParameter(2, c.getId());
            ret = (Participantes) q.getSingleResult();

        } catch (Exception e) {
            Util.error(e, "Error obtener el participante del curso de un cliente x ");
        }
        em.close();
        return ret;
    }

    public boolean registrar_pago(Pagos p) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("INSERT INTO pagos(\n"
                    + "            fecha, ci_cliente, id_curso, concepto,monto,id_usuario)\n"
                    + "    VALUES (?, ?, ?, ?,?,?);");
            Date fecha = Util.get_Fecha_Server();
            q.setParameter(1, new java.sql.Timestamp(fecha.getTime()));
            q.setParameter(2, p.getCliente().getCi());
            q.setParameter(3, p.getCurso().getId());
            q.setParameter(4, p.getConcepto().trim());
            q.setParameter(5, p.getMonto());
            q.setParameter(6, p.getUsuario().getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            if (ret) {// actualizar la fecha de notificación agregando 1 mes a la fecha del ultimo pago!
                Participantes part = get_Participante(p.getCurso(), p.getCliente());
                establecer_notificacion(p.getCliente(), p.getCurso(), Util.fecha_add_Meses(part.getNotificacion(), 1));
                p.setPagosPK(new PagosPK(fecha, p.getCliente().getCi(), p.getCurso().getId()));
                new Reportes().Mostrar_Recibo(p);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al registrar pago ");
        }
        em.close();
        return ret;
    }

    public List<Pagos> listar_Pagos(Cliente cli, Curso c) {
        List<Pagos> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT  * FROM PAGOS WHERE ci_cliente=? and  id_curso=? order by fecha desc", Pagos.class);
            q.setParameter(1, cli.getCi());
            q.setParameter(2, c.getId());
            ret = q.getResultList();

        } catch (Exception e) {
            Util.error(e, "Eerror al listar pagos del cliente en un curso ");
        }
        em.close();
        return ret;
    }

    public Pagos get_ultimoPago(Cliente cli, Curso c) {
        Pagos ret = null;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT  *  FROM PAGOS WHERE ci_cliente=? and  id_curso=? order by fecha desc limit 1 ", Pagos.class);
            q.setParameter(1, cli.getCi());
            q.setParameter(2, c.getId());
            ret = (Pagos) q.getSingleResult();

        } catch (Exception e) {
            Util.log("Eerror al listar el ultimo pago del cliente en un curso ");
        }
        em.close();
        return ret;
    }

    public String get_Notificacion() {
        String ret = "";
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT * FROM participantes where notificacion<=? and baja=false", Participantes.class);
            q.setParameter(1, new java.sql.Timestamp(Util.setHora(Util.fecha_add(2), 23, 59, 59).getTime()));//FECHA ACTUAL se le aumenta 2 dias mas para adelantar la notificacion 2 dias mas

            List<Participantes> op = q.getResultList();
            if (op != null) {
                if (!op.isEmpty()) {
                    for (Participantes p : op) {
                        ret += p.getCliente().getNombre() + " - " + Util.formato(p.getNotificacion(), 0) + "\n";
                    }
                }
            }

        } catch (Exception e) {
            Util.error(e, "Error al verificar las notificaciones de pago");
        }
        em.close();
        return ret;
    }

    public List<String> listar_profesores() {
        List<String> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT  distinct(profesor) FROM CURSO ORDER BY profesor");

            ret = q.getResultList();
        } catch (Exception e) {
            Util.error(e, "Error al listar los profesores");
        }
        return ret;
    }

    public List<Curso> listar(Cliente cli, boolean baja) {
        List<Curso> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT c.id, c.nombre, c.duracion, c.costo, c.habilitado, c.profesor\n"
                    + "  FROM curso as c where c.id in(select p.id_curso from participantes as p where p.ci_cliente=? and p.baja=?) order by id desc", Curso.class);
            q.setParameter(1, cli.getCi());
            q.setParameter(2, baja);
            ret = q.getResultList();

        } catch (Exception e) {
            Util.error(e, "Error al listar cursos del cliente ...");
        }
        em.close();
        return ret;
    }

    //------------------------------------------------------------------------------------
    public boolean registrar_Asistencia(Asistencia asis) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("INSERT INTO asistencia(\n"
                    + "            fecha, id_curso, ci_cliente, estado, observacion)\n"
                    + "    VALUES (?, ?, ?, ?, ?);");
            q.setParameter(1, new java.sql.Timestamp(asis.getAsistenciaPK().getFecha().getTime()));
            q.setParameter(2, asis.getCurso().getId());
            q.setParameter(3, asis.getCliente().getCi());
            q.setParameter(4, asis.getEstado());
            q.setParameter(5, asis.getObservacion());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al registrar asistencia ");
        }
        em.close();
        return ret;
    }

    public boolean actualizar_Asistencia(Asistencia asis) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("UPDATE asistencia\n"
                    + "   SET estado=?, observacion=?\n"
                    + " WHERE fecha=? and id_curso=? and ci_cliente=?;");
            q.setParameter(1, asis.getEstado());
            q.setParameter(2, asis.getObservacion());
            q.setParameter(3, new java.sql.Date(asis.getAsistenciaPK().getFecha().getTime()));
            q.setParameter(4, asis.getCurso().getId());
            q.setParameter(5, asis.getCliente().getCi());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar asistencia ");
        }
        em.close();
        return ret;
    }

    public List<Asistencia> get_Asistencia(Curso c, Date fecha) {
        List<Asistencia> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("SELECT fecha, id_curso, ci_cliente, estado, observacion\n"
                    + "  FROM asistencia  where id_curso=? and fecha =?", Asistencia.class);
            q.setParameter(1, c.getId());
            q.setParameter(2, new java.sql.Date(fecha.getTime()));
            Util.log(q.toString());

            ret = q.getResultList();

        } catch (Exception e) {
            Util.error(e, "Error al listar asistencia de un curso ...");
        }
        Util.log(ret.toString());
        em.close();
        return ret;
    }
}
