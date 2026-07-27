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
import modelo.clases.Baja;
import modelo.clases.Compra;
import modelo.clases.Producto;

import modulos.inicio.Instancias;
import recursos.Util;

/**
 *
 * @author Luis
 */
public class ProductoJpaController implements Serializable {

    public ProductoJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

   
    public List<Producto> findProductoEntities() {
        return findProductoEntities(true, -1, -1);
    }

    public List<Producto> findProductoEntities(int maxResults, int firstResult) {
        return findProductoEntities(false, maxResults, firstResult);
    }

    private List<Producto> findProductoEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Producto.class));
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

    public Producto findProducto(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Producto.class, id);
        } finally {
            em.close();
        }
    }

    public int getProductoCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Producto> rt = cq.from(Producto.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    //----------------------------------------------------------------------------
    public List<Producto> listar_todos() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from producto  order by nombre asc", Producto.class);
            Util.log(" total productos ;"+q.getResultList().size());
            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar usuarios..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public List<Producto> listar_habilitados() {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select *  from producto where habilitado=true order by nombre asc", Producto.class);

            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar usuarios..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public List<Producto> listar(String categoria) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select id, nombre, descripcion, categoria, habilitado, cantidad, precio, \n"
                    + "       bajas, ventas, compras, control_stock from producto where upper(categoria)=? order by nombre asc", Producto.class);
            q.setParameter(1, categoria.trim().toUpperCase());
            return q.getResultList();
        } catch (Exception e) {
            Util.error(e, "error al listar productos por categoria x..." + e.toString());
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public boolean existe_Producto(String nombre) {

        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(u.*)::INTEGER  from producto  u where upper(nombre)=?");
            q.setParameter(1, nombre.trim().toUpperCase());
            Util.log("verificando el nombre del producto..." + q.toString());
            return (Integer) q.getSingleResult() != 0;
        } catch (Exception e) {
            Util.error(e, "error al verificar si existe el producto..." + e.toString());
            return false;
        } finally {
            em.close();
        }

    }

    public boolean nuevo(Producto producto) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO producto(\n"
                    + "             nombre, descripcion, categoria, habilitado, cantidad, precio, \n"
                    + "            bajas, ventas, compras,control_stock)\n"
                    + "    VALUES ( ?, ?, ?, ?, ?, ?, \n"
                    + "            ?, ?, ?,?);");
            q.setParameter(1, producto.getNombre().trim());
            q.setParameter(2, producto.getDescripcion() == null ? "" : producto.getDescripcion().trim());
            q.setParameter(3, producto.getCategoria().trim().toUpperCase());
            q.setParameter(4, producto.getHabilitado() == null ? false : producto.getHabilitado());
            q.setParameter(5, 0);//cantidad 0
            q.setParameter(6, producto.getPrecio() == null ? 0f : producto.getPrecio());
            q.setParameter(7, 0f);//bajas
            q.setParameter(8, 0f);//ventas
            q.setParameter(9, 0f);//compras
            q.setParameter(10, producto.getControlStock() == null ? false : producto.getControlStock());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al crear nuevo producto..." + e.toString());
        } finally {
            em.close();
        }

        return ret;
    }

    public boolean actualizar(Producto producto) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE producto\n"
                    + "   SET  nombre=?, descripcion=?, categoria=?, habilitado=?,  \n"
                    + "       precio=?,control_stock=? \n"
                    + " WHERE id=?;");
            q.setParameter(1, producto.getNombre().trim());
            q.setParameter(2, producto.getDescripcion().trim());
            q.setParameter(3, producto.getCategoria().trim().toUpperCase());
            q.setParameter(4, producto.getHabilitado() == null ? false : producto.getHabilitado());

            q.setParameter(5, producto.getPrecio());
            q.setParameter(6, producto.getControlStock() == null ? false : producto.getControlStock());
            q.setParameter(7, producto.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar  producto..." + e.toString());
        } finally {
            em.close();
        }
        return ret;
    }

    public boolean existe_Nombre_Producto(String nomb_actual, String nomb_nuevo) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(u.*)::INTEGER  from producto  u where upper(nombre)=? and upper(nombre)<>?");
            q.setParameter(1, nomb_nuevo.trim().toUpperCase());
            q.setParameter(2, nomb_actual.trim().toUpperCase());
            Util.log("verificando el nombre del producto para actualizar..." + q.toString());
            return ((Integer) q.getSingleResult()) == 0;
        } catch (Exception e) {
            Util.error(e, "error al verificar si existe el nombre del producto para actualizar id..." + e.toString());
            return false;
        } finally {
            em.close();
        }
    }

    public List<String> Listar_categorias_sin() {
        List<String> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT distinct(categoria) FROM PRODUCTO where categoria<>'INGRESO' order by categoria");

            em.getTransaction().begin();
            ret = q.getResultList();
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al listar las categorias..." + e.toString());
        }
        em.close();

        return ret;
    }

    public List<String> Listar_categorias() {
        List<String> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT distinct(categoria) FROM PRODUCTO  order by categoria");

            em.getTransaction().begin();
            ret = q.getResultList();
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al listar las categorias..." + e.toString());
        }
        em.close();

        return ret;
    }

    public int total_categoria(String categoria) {
        int ret = 0;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(p.*)  from producto  p where upper(categoria)=?");
            q.setParameter(1, categoria.trim().toUpperCase());
            Util.log("obteniendo la cantidad de productos en la categoria xx..." + q.toString());
            return ((Long) q.getSingleResult()).intValue();
        } catch (Exception e) {
            Util.error(e, "Error al get total categoria..." + e.toString());
        }
        em.close();
        return ret;
    }

    public int getStock(Producto p) {
        int ret = p.getCantidad();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select p.cantidad  from producto  p where id=?");
            q.setParameter(1, p.getId());
            Util.log("verificando el stock del producto..." + q.toString());
            return ((Integer) q.getSingleResult());

        } catch (Exception e) {
            Util.error(e, "Error al get stock producto");
        }
        return ret;
    }

    // obtiene la cantidad de alimentos ñalsdjfñalksjdfñalksjdñflkjañslkjñladf
    public int get_Stock_Pedidos_Alimentos(int id_alimento) {
        int ret = 0;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select pa.id_alimento,sum(pa.cantidad) from pedido_alimento  pa,pedido p \n"
                    + "where p.id=pa.id_pedido and p.finalizado=false and p.anulado=false and  pa.id_alimento=? group by pa.id_alimento order by pa.id_alimento ");
            q.setParameter(1, id_alimento);
            Util.log("verificando el stock del producto..." + q.toString());
            return ((Integer) q.getSingleResult());

        } catch (Exception e) {
            Util.error(e, "Error al get stock producto de los pedidos registrados");
        }
        return ret;
    }

//    public boolean reducir_Stock(Producto p, int cantidad) {
//        boolean ret = false;
//        EntityManager em = getEntityManager();
//        try {
//            Query q = em.createNativeQuery("UPDATE producto\n"
//                    + "   SET  cantidad=cantidad - ?"
//                    + " WHERE id=? ;");
//
//            q.setParameter(1, Math.abs(cantidad));
//            q.setParameter(2, p.getId());
//            em.getTransaction().begin();
//            ret = q.executeUpdate() != 0;
//            em.getTransaction().commit();
//
//        } catch (Exception e) {
//            Util.error(e, "Error al actualizar STOCK producto..." + e.toString());
//        }
//        em.close();
//        return ret;
//    }
//
//    public boolean aumentar_Stock(Producto p, int cantidad) {
//        boolean ret = false;
//        EntityManager em = getEntityManager();
//        try {
//            Query q = em.createNativeQuery("UPDATE producto\n"
//                    + "   SET  cantidad=cantidad + ?"
//                    + " WHERE id=? ;");
//
//            q.setParameter(1, cantidad);
//            q.setParameter(2, p.getId());
//            em.getTransaction().begin();
//            ret = q.executeUpdate() != 0;
//            em.getTransaction().commit();
//
//        } catch (Exception e) {
//            Util.error(e, "Error al actualizar STOCK producto..." + e.toString());
//        }
//        em.close();
//        return ret;
//    }
    //----------------------------------------------------------------------------
    //-------------------------------- inventario-------
    //aumenta la cantidad del producto por compra de intanrio
    public boolean agregar_stock(Producto p, int cantidad) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE producto\n"
                    + "   SET  cantidad=cantidad + ?"
                    + " WHERE id=? ;");

            q.setParameter(1, Math.abs(cantidad));
            q.setParameter(2, p.getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            Util.log(q.toString());
        } catch (Exception e) {
            Util.error(e, "Error al agregar y actualizar el stock de producto...");
        }
        em.close();
        return ret;
    }

    //disminuye la cantidad del producto
    public boolean retirar_stock(Producto p, int cantidad) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE producto\n"
                    + "   SET  cantidad=cantidad - ?"
                    + " WHERE id=? ;");

            q.setParameter(1, Math.abs(cantidad));
            q.setParameter(2, p.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al quitar y actualizar el stock de producto...");
        }
        em.close();
        return ret;
    }

    public boolean registrar_Compra(Compra c) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO compra(\n"
                    + "             fecha, cantidad, precio_u, total, id_producto, id_usuario, \n"
                    + "            cant_disponible)\n"
                    + "    VALUES ( ?, ?, ?, ?, ?, ?, \n"
                    + "            ?);");
            c.setFecha(Util.get_Fecha_Server());
            q.setParameter(1, new java.sql.Timestamp(c.getFecha().getTime()));
            q.setParameter(2, c.getCantidad());
            q.setParameter(3, c.getPrecioU());
            q.setParameter(4, c.getTotal());
            q.setParameter(5, c.getProducto().getId());
            q.setParameter(6, Instancias.usuario.getId());
            q.setParameter(7, c.getCantidad());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            if (ret) {
                //modificar el stok
                agregar_stock(c.getProducto(), c.getCantidad());
                agregar_Compras(c.getProducto(), c.getCantidad());
            }

        } catch (Exception e) {
            Util.error(e, "Error al registrar compra..." + e.toString());
        }
        em.close();

        return ret;
    }

    public boolean registrar_Baja(Baja c) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO baja(\n"
                    + "             fecha, cantidad, motivo, id_usuario, id_producto)\n"
                    + "    VALUES ( ?, ?, ?, ?, ?);");
            c.setFecha(Util.get_Fecha_Server());
            q.setParameter(1, new java.sql.Timestamp(c.getFecha().getTime()));
            q.setParameter(2, c.getCantidad());
            q.setParameter(3, c.getMotivo().trim().toUpperCase());
            q.setParameter(4, Instancias.usuario.getId());
            q.setParameter(5, c.getProducto().getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            if (ret) {
                //modificar el stok
                retirar_stock(c.getProducto(), c.getCantidad());
                agregar_Bajas(c.getProducto(), c.getCantidad());
            }

        } catch (Exception e) {
            Util.error(e, "Error al registrar baja de producto..." + e.toString());
        }
        em.close();

        return ret;
    }

    public List<Compra> Listar_compras(Producto p) {
        List<Compra> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT id, fecha, cantidad, precio_u, total, id_producto, id_usuario, \n"
                    + "       cant_disponible\n"
                    + "  FROM compra WHERE id_producto=? order by fecha desc;",Compra.class);
            q.setParameter(1, p.getId());
            em.getTransaction().begin();
            ret = q.getResultList();
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al listar las compras del producto..." + e.toString());
        }
        em.close();

        return ret;
    }

    public List<Compra> Listar_compras_Disponibles(Producto p) {
        List<Compra> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT id, fecha, cantidad, precio_u, total, id_producto, id_usuario, \n"
                    + "       cant_disponible\n"
                    + "  FROM compra WHERE id_producto=? and cant_disponible>0 order by fecha asc;",Compra.class);
            q.setParameter(1, p.getId());           
            ret = q.getResultList();
            
        } catch (Exception e) {
            Util.error(e, "Error al listar las compras del producto..." + e.toString());
        }
        em.close();

        return ret;
    }

    public List<Compra> Listar_bajas(Producto p) {
        List<Compra> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("SELECT id, fecha, cantidad, motivo, id_producto, id_usuario\n"
                    + "  FROM baja WHERE id_producto=? order by fecha desc;");
            q.setParameter(1, p.getId());
            em.getTransaction().begin();
            ret = q.getResultList();
            em.getTransaction().commit();

        } catch (Exception e) {
            Util.error(e, "Error al listar las bajas del producto..." + e.toString());
        }
        em.close();

        return ret;
    }

    //modifica la columna compras del producto
    boolean agregar_Compras(Producto p, int cantidad) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE producto\n"
                    + "   SET  compras=compras + ?"
                    + " WHERE id=? ;");

            q.setParameter(1, cantidad);
            q.setParameter(2, p.getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al modficiar estado de compras del producto..");
        }
        em.close();
        return ret;
    }

    //aumenta la cantidad de bajas del producto
    boolean agregar_Bajas(Producto p, int cantidad) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE producto\n"
                    + "   SET  bajas=bajas + ?"
                    + " WHERE id=? ;");

            q.setParameter(1, cantidad);
            q.setParameter(2, p.getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al modificar estado de bajas del producto..");
        }
        em.close();
        return ret;
    }

    //aumenta la cantidad de ventas del producto
    boolean agregar_Ventas(int cantidad, Producto p) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE producto\n"
                    + "   SET  ventas=ventas + ?"
                    + " WHERE id=? ;");

            q.setParameter(1, cantidad);
            q.setParameter(2, p.getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al modificar estado de ventas del producto..");
        }
        em.close();
        return ret;
    }

    //quitar la cantidad de ventas del producto
    boolean quitar_Ventas(int cantidad, Producto p) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE producto\n"
                    + "   SET  ventas=ventas - ?"
                    + " WHERE id=? ;");

            q.setParameter(1, cantidad);
            q.setParameter(2, p.getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al quitar cantidad de ventas del producto..");
        }
        em.close();
        return ret;
    }

    //----------------------------------------------------------------------------
    public float get_Utilidad(Producto p, int cantidad) {
        float ret = 0f;
        try {
            List<Compra> compras = Listar_compras_Disponibles(p);
            for (Compra c : compras) {
                int cant_Aux = c.getCantDisponible() <= cantidad ? c.getCantDisponible() : cantidad;
                // UTILIDAD precio_venta-precio_compra  
                ret += (p.getPrecio() - c.getPrecioU()) * cant_Aux;
                //reducir y actualizar la cantidad en compras
                reducir_Cantidad_Compra(c, cant_Aux);
                cantidad -= cant_Aux;
                if (cantidad <= 0) {
                    break;
                }
            }
            Util.log("total utilidad=" + ret);
        } catch (Exception e) {
            Util.error("Error al obtener la utilidad del producto..." + e.toString());
        }
        return ret;
    }

    public String get_ReferenciaCompras(Producto p, int cantidad) {
        String ret = "";
        try {
            List<Compra> compras = Listar_compras_Disponibles(p);
            for (Compra c : compras) {
                int cant_Aux = c.getCantDisponible() <= cantidad ? c.getCantDisponible() : cantidad;
                ret += "id:" + c.getId() + ":cant:" + cant_Aux;
                cantidad -= cant_Aux;
                if (cantidad <= 0) {
                    break;
                }
                ret += ";";
            }
            Util.log("referencia a compras=" + ret);
        } catch (Exception e) {
            Util.error(e,"Error al obtener la referencia de compras del producto..." + e.toString());
        }
        return ret;
    }

    public boolean reducir_Cantidad_Compra(Compra c, int cantidad) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE compra\n"
                    + "   SET   cant_disponible=cant_disponible-?\n"
                    + " WHERE id=? and id_producto=?;");
            q.setParameter(1, cantidad);
            q.setParameter(2, c.getId());
            q.setParameter(3, c.getProducto().getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al reducir la cantidad disponible de la compra X..." + e.toString());
        }
        em.close();

        return ret;
    }

}
