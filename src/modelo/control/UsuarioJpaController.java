/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.control;

import ds.desktop.notify.DesktopNotify;
import java.io.Serializable;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import modelo.clases.Rol;
import modelo.clases.Usuario;
import recursos.Util;

/**
 *
 * @author Luis
 */
public class UsuarioJpaController implements Serializable {

    public UsuarioJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public List<Usuario> findUsuarioEntities(int maxResults, int firstResult) {
        return findUsuarioEntities(false, maxResults, firstResult);
    }

    private List<Usuario> findUsuarioEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Usuario.class));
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

    public Usuario findUsuario(String id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Usuario.class, id);
        } finally {
            em.close();
        }
    }

    public int getUsuarioCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Usuario> rt = cq.from(Usuario.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    //--------------------------------------------------------------------------------------------------
    public List<Usuario> listar() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from usuario  order by nombre asc", Usuario.class);

            return q.getResultList();
        } catch (Exception e) {
            Util.error("error al listar usuarios..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public boolean nuevo(Usuario u) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO usuario(\n"
                    + "	id, clave, nombre, permiso, cargo)\n"
                    + "	VALUES (?, ?, ?, ?, ?);");
            q.setParameter(1, u.getId().trim());
            q.setParameter(2, u.getClave().trim());
            q.setParameter(3, u.getNombre().trim().toUpperCase());
            q.setParameter(4, u.getPermiso() == null ? false : u.getPermiso());
            q.setParameter(5, u.getCargo());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            if (ret) {//registrar los permisos
                new RolJpaController(emf).asignar(u);
            }

        } catch (Exception e) {
            Util.error("Error al crear nuevo usuario..." + e.toString());
        }
        em.close();
        return ret;
    }

    public boolean actualizar(Usuario u, String id_actual) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE usuario\n"
                    + "	SET id=?, clave=?, nombre=?, permiso=?, cargo=?\n"
                    + "	WHERE id=?");
            q.setParameter(1, u.getId().trim());
            q.setParameter(2, u.getClave().trim());
            q.setParameter(3, u.getNombre().trim().toUpperCase());
            q.setParameter(4, u.getPermiso());
            q.setParameter(5, u.getCargo());
            q.setParameter(6, id_actual);

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            if (ret) {//actualizando los permisos
                new RolJpaController(emf).asignar(u);
            }

        } catch (Exception e) {
            Util.error(e, "Error al actualizar usuario..." + e.toString());
        }
        em.close();
        return ret;
    }

    public boolean actualizar_clave(Usuario u) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE usuario\n"
                    + "   SET  clave=?"
                    + " WHERE id=?");

            q.setParameter(1, u.getClave().trim());
            q.setParameter(2, u.getId().trim());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error("Error al actualizar clave usuario..." + e.toString());
        }
        em.close();
        return ret;
    }

    public boolean existeIDUsuario(String id) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(u.*)::INTEGER  from usuario  u where upper(id)=?");
            q.setParameter(1, id.trim().toUpperCase());
            Util.log("verificando el id del usuario..." + q.toString());
            return (Integer) q.getSingleResult() != 0;
        } catch (Exception e) {
            Util.error("error al verificar si existe el usuario..." + e.toString());
            return false;
        } finally {
            em.close();
        }
    }
    //verificando si el nuevo id existe 

    public boolean validoIDUsuario(String id_actual, String id_nuevo) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(u.*)::INTEGER  from usuario  u where upper(id)=? and upper(id)<>?");
            q.setParameter(1, id_nuevo.trim().toUpperCase());
            q.setParameter(2, id_actual.trim().toUpperCase());
            Util.log("verificando el id del usuario..." + q.toString());
            return ((Integer) q.getSingleResult()) == 0;
        } catch (Exception e) {
            Util.error("error al verificar si existe el usuario para actualizar id..." + e.toString());
            return false;
        } finally {
            em.close();
        }
    }

    // obtiene los datos del usuario con id y clave
    // para acceder al sistema
    public Usuario buscar_Usuario(Usuario u) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select * from usuario where id=? and clave=?", Usuario.class);
            q.setParameter(1, u.getId().trim());
            q.setParameter(2, u.getClave().trim());
            Util.log("buscando  usuario..." + q.toString());
            return (Usuario) q.getSingleResult();
        } catch (javax.persistence.NoResultException ne) {
            return null;
        } catch (Exception e) {
            Util.error("Error al buscar el usuario con id y clave..." + e.toString());
            return null;
        } finally {
            em.close();
        }
    }

    //revisar si se cargarà todo en memoria o se hara una consulta a la base de datos
    public boolean tiene_permiso(Usuario u, Rol rol) {
        boolean ret = false;
        try {
            if (u.getRolList() == null) {
                return false;
            } else {
                u.getRolList().contains(rol);
            }

//            for (Rol p : u.getRolList()) {
//                if (p.get().getId().equals(opcion) && p.getPermitido()) {
//                    ret = true;
//                    break;
//                }
//            }
        } catch (Exception e) {
            Util.log("Error al verificar si tiene permiso en funciones del sistema..." + e.toString());
        }
        return ret;
    }
    public static final int REGISTRAR_VENTAS = 1;
    public static final int REGISTRAR_COMPRAS = 2;
    public static final int VER_INFORMES = 3;
    public static final int ANULAR_VENTAS = 4;
    public static final int REGISTRAR_NUEVOS_PRODUCTOS = 5;
    public static final int MODIFICAR_PRODUCTOS = 6;
    public static final int ADMINISTRAR_PROMOCIONES = 7;
    public static final int REGISTRAR_CASILLEROS = 8;
    public static final int MODIFICAR_CASILLEROS = 9;
    public static final int RESTABLECER_CASILLEROS = 10;
    public static final int REGISTRAR_ALIMENTOS = 11;
    public static final int MODIFICAR_ALIMENTOS = 12;
    public static final int REGISTRAR_CUARTOS = 13;
    public static final int MODIFICAR_CUARTOS = 14;
    public static final int ADMINISTRAR_RESERVAS = 15;
    public static final int ADMINISTRAR_USUARIOS = 16;
    public static final int ADMINISTRAR_CLIENTES = 17;
    public static final int REGISTRAR_BAJAS = 18;
    public static final int VER_HISTORIAL_COMPRAS = 19;
    public static final int VER_CURSOS = 20;
    public static final int ADMINISTRAR_CURSOS = 21;
    public static final int ADMINISTRAR_RECAUDACIONES=22;
    public static final int VER_DEPOSITOS_CLIENTES=23;
    public static final int ADMINISTRAR_DEPOSITOS_CLIENTES=24;

    public  boolean tiene_permiso(Usuario u,  int funcion) {
        boolean ret = false;
        try {
            
            u = buscar_Usuario(u);
            if (u.getRolList() == null) {
                Util.mostrarMensaje_Tray("El usuario actual no tiene ningún permiso  ...", DesktopNotify.ERROR);
                ret= false;
            }
            for (Rol p : u.getRolList()) {
                if (p.getId().compareTo(funcion) == 0) {
                    ret = true;
                    break;
                }
            }

        } catch (Exception e) {
            Util.error("Error al verificar si tiene premiso al modulo..." + e.toString());
        }
        if (ret == false) {
            Util.mostrarMensaje_Tray("No tiene permiso para esta función ...", DesktopNotify.ERROR);
        }
        return ret;
    }

    public boolean tiene_permiso(Usuario u, int[] roles) {
        boolean ret = false;
        try {
            u = buscar_Usuario(u);
            if (u.getRolList() == null) {
                Util.mostrarMensaje_Tray("El usuario  actual no tiene ningún permiso  ...", DesktopNotify.ERROR);
                return false;
            }
            for (Rol p : u.getRolList()) {
                for (int i : roles) {
                    if (p.getId().compareTo(i) == 0) {
                        ret = true;
                        break;
                    }
                }
            }
//            if (ret == false) {
//                Util.mostrarMensaje_Tray("No tiene permiso para esta función ...", DesktopNotify.ERROR);
//            }
        } catch (Exception e) {
            Util.error("Error al verificar si tiene premiso al modulo..." + e.toString());
        }
        return ret;
    }
}
