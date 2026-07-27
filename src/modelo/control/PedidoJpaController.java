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
import modelo.clases.Casillero;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.NoResultException;
import modelo.clases.AlimentoCocina;
import modelo.clases.Cliente;
import modelo.clases.Pedido;
import modelo.clases.PedidoAlimento;
import modelo.clases.PedidoCuarto;
import modelo.clases.PedidoHistorial;
import modelo.clases.PedidoProducto;
import modelo.clases.Promocion;
import modelo.clases.Reserva;
import modelo.clases.ReservaPK;
import modelo.clases.Usuario;

import modulos.informes.Reportes;
import modulos.inicio.Instancias;
import modulos.inicio.Main;
import recursos.Util;

/**
 *
 * @author Luis
 */
public class PedidoJpaController implements Serializable {

    public PedidoJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public List<Pedido> findPedidoEntities() {
        return findPedidoEntities(true, -1, -1);
    }

    public List<Pedido> findPedidoEntities(int maxResults, int firstResult) {
        return findPedidoEntities(false, maxResults, firstResult);
    }

    private List<Pedido> findPedidoEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Pedido.class));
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

    public Pedido findPedido(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Pedido.class, id);
        } finally {
            em.close();
        }
    }

    public int getPedidoCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Pedido> rt = cq.from(Pedido.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }

    //---------------------------------------------------------------------------
    // Actualizar los campos de las cuentas en los pedidos
    public void actualizar_cuentas_pedido() {
        //      Modificar en caso de que haya DESCUENTOS...................................
        try {
            actualizar("update pedido_alimento set subtotal=cantidad*precio where cantidad*precio<> subtotal");
            actualizar("update pedido_cuarto set subtotal=horas*costo where horas*costo<>subtotal");
            actualizar("update pedido_producto set subtotal=cantidad*precio where cantidad*precio<>subtotal");
        } catch (Exception e) {
            Util.error(e, "Error al actualizar las cuentas en los pedidos ");
        }
    }

    public void actualizar_cuentas_ventas() {
        //      Modificar en caso de que haya DESCUENTOS...................................
        try {
            actualizar("update venta set subtotal=cantidad*precio where cantidad*precio<> subtotal");
        } catch (Exception e) {
            Util.error(e, "Error al actualizar las cuentas en las ventas ");
        }
    }

    public boolean actualizar(String sql) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery(sql);
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al ejecutar consulta Pgsql...");
        } finally {
            em.close();
        }

        return ret;
    }

    public boolean nuevo(Pedido pedido, List<Object> detalle) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Cliente cliente_aux = new ClienteJpaController(emf).findCliente(pedido.getCliente().getCi());
            if (cliente_aux == null) {
                new ClienteJpaController(emf).nuevo(pedido.getCliente());
            } else {
                //verificar si se ha de actualizar los datos del cliente NOMBRE Y TELEFONO en caso de que sean diferentes++++++++++++++++++++++++
//                cliente_aux.setTelefono(cliente_aux.getTelefono() == null ? "" : cliente_aux.getTelefono());
//                if (cliente_aux.getNombre().toUpperCase().compareTo(pedido.getCliente().getNombre().toUpperCase()) != 0
//                        || cliente_aux.getTelefono().toUpperCase().compareTo(pedido.getCliente().getTelefono()) != 0) {
                new ClienteJpaController(emf).actualizar(pedido.getCliente());
//                }
            }
            Query q = em.createNativeQuery("INSERT INTO pedido(\n"
                    + "             fecha, finalizado, anulado, ci_cliente, id_usuario, total, \n"
                    + "            descuento, subtotal, efectivo, cambio, tiquete)\n"
                    + "    VALUES (?, ?, ?, ?, ?, ?, \n"
                    + "            ?, ?, ?, ?, ?);");
            pedido.setFecha(Util.get_Fecha_Server());
            pedido.setUsuario(Instancias.usuario);
            pedido.setTiquete(generar_tikets());
            q.setParameter(1, new java.sql.Timestamp(pedido.getFecha().getTime()));
            q.setParameter(2, false);
            q.setParameter(3, false);
            q.setParameter(4, pedido.getCliente().getCi());
            q.setParameter(5, pedido.getUsuario().getId());
            q.setParameter(6, pedido.getTotal());
            q.setParameter(7, pedido.getDescuento());//
            q.setParameter(8, pedido.getSubtotal());//
            q.setParameter(9, pedido.getEfectivo());//
            q.setParameter(10, pedido.getCambio());
            q.setParameter(11, pedido.getTiquete());    //------------------------GENERAR TIQUETE       

            em.getTransaction().begin();
            em.persist(pedido);
//            ret = q.executeUpdate() != 0;

            em.getTransaction().commit();

            if (pedido.getId() != null) {
                //registrar los vinculos a las otras tablas

                ret = registrar_detalle(pedido, detalle);

                Util.mostrarMensaje_Tray("Se ha registrado un nuevo pedido N° " + pedido.getTiquete(), DesktopNotify.SUCCESS);
            }
        } catch (Exception e) {
            Util.error(e, "Error al crear nuevo PEDIDO..." + e.toString());
        } finally {
            em.close();
        }

        return ret;
    }

    public Pedido getPedido(Integer tiquete) {
        Pedido ret = null;
        EntityManager em = getEntityManager();
        try {
            actualizar_cuentas_pedido();// para corregir errores en las cuentas del detalle de pedidos si es existieran
            Query q = em.createNativeQuery("select * from pedido where tiquete=? and (fecha between ? and ? )", Pedido.class);
//            Query q = em.createNativeQuery("select *  from pedido where tiquete=? ", Pedido.class);
            q.setParameter(1, tiquete);
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 0, 0, 0).getTime()));
            q.setParameter(3, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 23, 59, 59).getTime()));
            ret = (Pedido) q.getSingleResult();
        } catch (Exception e) {
            Util.error(e, "Error al obtener el pedido");
        }
        em.close();
        return ret;
    }

    public PedidoAlimento getPedidoAlimento(Pedido p, AlimentoCocina a) {
        PedidoAlimento ret = null;
        EntityManager em = getEntityManager();
        try {

            Query q = em.createNativeQuery("select * from pedido_alimento where id_pedido=? and id_alimento= ? ", PedidoAlimento.class);
//            Query q = em.createNativeQuery("select *  from pedido where tiquete=? ", Pedido.class);
            q.setParameter(1, p.getId());
            q.setParameter(2, a.getId());

            ret = (PedidoAlimento) q.getSingleResult();
        } catch (NoResultException e) {
            Util.error(e, "Error al obtener el pedido alimento, no existe");
        }
        em.close();
        return ret;
    }

    public Pedido getPedido(String ci_cliente) {
        Pedido ret = null;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select * from pedido where ci_cliente=? and (fecha between ? and ? )", Pedido.class);

            q.setParameter(1, ci_cliente);
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 0, 0, 0).getTime()));
            q.setParameter(3, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 23, 59, 59).getTime()));
            ret = (Pedido) q.getSingleResult();
        } catch (Exception e) {
            Util.error(e, "Error al obtener el pedido");
        }
        em.close();
        return ret;
    }

    public List<Pedido> listar() {
        List<Pedido> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select * from pedido where (fecha between ? and ? ) ORDER BY tiquete", Pedido.class);

            q.setParameter(1, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 0, 0, 0).getTime()));
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 23, 59, 59).getTime()));
            ret = q.getResultList();
            Util.log("total pedidos. " + ret.size());
        } catch (Exception e) {
            Util.error(e, "Error al obtener el pedido");
        }
        em.close();
        return ret;
    }

    public boolean finalizar(Pedido pedido, List<Object> detalle) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Cliente cliente_aux = new ClienteJpaController(emf).findCliente(pedido.getCliente().getCi());
            if (cliente_aux == null) {
                new ClienteJpaController(emf).nuevo(pedido.getCliente());
            } else {
                //verificar si se ha de actualizar los datos del cliente NOMBRE Y TELEFONO en caso de que sean diferentes++++++++++++++++++++++++
                cliente_aux.setTelefono(cliente_aux.getTelefono() == null ? "" : cliente_aux.getTelefono());
                Cliente cc = pedido.getCliente();
                cc.setTelefono(cc.getTelefono() == null ? "" : cc.getTelefono());
                if (cliente_aux.getNombre().toUpperCase().compareTo(cc.getNombre().toUpperCase()) != 0
                        || cliente_aux.getTelefono().toUpperCase().compareTo(cc.getTelefono()) != 0) {
                    new ClienteJpaController(emf).actualizar(cc);
                }
            }
            Query q = em.createNativeQuery("UPDATE pedido\n"
                    + "   SET finalizado=?, "
                    + "         efectivo=?, cambio=?\n"
                    + " WHERE id=?;");
            q.setParameter(1, true);
//            q.setParameter(2, false);
//            q.setParameter(3, pedido.getTotal());
//            q.setParameter(4, pedido.getDescuento());//
//            q.setParameter(5, pedido.getSubtotal());//
            q.setParameter(2, pedido.getEfectivo());//
            q.setParameter(3, pedido.getCambio());
            q.setParameter(4, pedido.getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            if (ret) {
                actualizar_total(pedido);//actualiza el estado del total y subtotal
                Registrar_Ventas(pedido);// registra el detalle de la venta 
                //actualizar el estado de los casilleros y cuartos privados  
                for (Object obj : detalle) {
                    if (obj instanceof PedidoProducto) {
                        PedidoProducto pro = (PedidoProducto) obj;
                        new ProductoJpaController(Main.emf).agregar_Ventas(pro.getCantidad(), pro.getProducto());//actualiza las ventas
                    } else if (obj instanceof PedidoAlimento) {
                        PedidoAlimento pali = (PedidoAlimento) obj;
                        set_Entregado(pali, true, pedido);
                        // Verificar si se puede controlar stock
                    } else if (obj instanceof PedidoCuarto) {
                        new CuartoPrivadoJpaController(emf).set_Estado(((PedidoCuarto) obj).getCuartoPrivado(), true, pedido.getFecha(), "");
                        finalizar_cuarto_Privado((PedidoCuarto) obj);
                    } else if (obj instanceof Casillero) {
                        new CasilleroJpaController(emf).set_Estado((Casillero) obj, true, "");
                    }
                }

                Promocion promo = new PromocionJpaController(Main.emf).get_Promocion_Disponible(true);
                if (promo != null) {

                    if (pedido.getCliente().getVisitas() >= promo.getCantidad()) {
                        Instancias.clientes_db.restablecer_Visitas(pedido.getCliente());
                    } else {
                        Instancias.clientes_db.agregar_Visita(pedido.getCliente());
                    }
                }
                actualizar_cuentas_ventas();// para corregir errores en la cuentas
                //VER REPORTE
                new Reportes().Mostrar_Pedido(pedido);
                Instancias.jp_caja.refrescar_caja();
            }

        } catch (Exception e) {
            Util.error(e, "Error al finalizar el pedido..." + e.toString());
        } finally {
            em.close();
        }

        return ret;
    }

    //Extrae la lista de casilleros de un pedido
    public String getCasilleros(Pedido p) {
        String ret = "";

        try {
            for (Casillero c : p.getCasilleroList()) {
                ret += c.getId() + " ,";
            }
            if (ret.isEmpty()) {
                return ret;
            }
            ret = ret.substring(0, ret.length() - 1);
            ret = "Casilleros: " + ret;

        } catch (Exception e) {
            Util.error(e, "Error al getCasilleros pedido");
        }
        return ret;
    }

    public boolean Registrar_Ventas(Pedido p) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        int total = 0;
        try {
            Pedido ped = findPedido(p.getId());

            List<PedidoProducto> ingresos = new ArrayList<>();
            List<PedidoProducto> productos = new ArrayList<>();
            List<Object> detalle = new ArrayList<>();

            if (ped.getPedidoProductoList() != null) {
                for (PedidoProducto pp : ped.getPedidoProductoList()) {
                    if (pp.getProducto().getCategoria().equalsIgnoreCase("ingreso")) {
                        ingresos.add(pp);
                    } else {
                        productos.add(pp);
                    }
                }

            }
            if (!ingresos.isEmpty()) {
                for (PedidoProducto px : ingresos) {
                    detalle.add(px);
                }
            }
            if (ped.getCasilleroList() != null) {
                for (Casillero pc : ped.getCasilleroList()) {
                    detalle.add(pc);
                }
            }
            if (ped.getPedidoCuartoList() != null) {
                for (PedidoCuarto pcu : ped.getPedidoCuartoList()) {
                    detalle.add(pcu);
                }
            }
            if (ped.getPedidoAlimentoList() != null) {
                for (PedidoAlimento pa : ped.getPedidoAlimentoList()) {
                    detalle.add(pa);
                }
            }
            if (!productos.isEmpty()) {
                for (PedidoProducto pxx : productos) {
                    detalle.add(pxx);
                }
            }

            String sql = "INSERT INTO venta(\n"
                    + "            id_pedido, fecha, descripcion, cantidad, precio, descuento, subtotal, \n"
                    + "            tipo, posicion, utilidad,compras,hora)\n"
                    + "    VALUES ";
            for (Object r : detalle) {
                sql += " (?, ?, ?, ?,?,?,?,?,?,?,?,?) ,";
            }
            sql = sql.substring(0, sql.length() - 1);
            Query q = em.createNativeQuery(sql);
            int k = 0;
            int pos = 1;
            String descripcion = "";
            float cantidad = 0f;
            float precio = 0f;
            float subtotal = 0f;
            float descuento = 0f;
            String tipo = "";
            float utilidad;
            for (Object obj : detalle) {
                cantidad = 0f;
                precio = 0f;
                subtotal = 0f;
                descuento = 0f;
                utilidad = 0f;
                String compras = "";
                Date hora = p.getFecha();
                try {
                    if (obj instanceof PedidoProducto) {
                        tipo = ((PedidoProducto) obj).getProducto().getCategoria();
                        descripcion = (tipo.equalsIgnoreCase("ingreso") ? "(Ingreso) " : "") + ((PedidoProducto) obj).getProducto().getNombre();
                        cantidad = ((PedidoProducto) obj).getCantidad();
                        precio = ((PedidoProducto) obj).getPrecio();
                        subtotal = (cantidad * precio);
                        utilidad = subtotal;
                        hora = ((PedidoProducto) obj).getFecha();
                        if (!tipo.equalsIgnoreCase("ingreso")) {
                            compras = Instancias.productos_db.get_ReferenciaCompras(((PedidoProducto) obj).getProducto(), (int) cantidad);
                            utilidad = Instancias.productos_db.get_Utilidad(((PedidoProducto) obj).getProducto(), (int) cantidad);//------ REVISAR COSTO DE COMPRA Y CALCULAR LA UTILIDAD
                        }
                    } else if (obj instanceof PedidoAlimento) {
                        descripcion = ((PedidoAlimento) obj).getAlimentoCocina().getNombre();
                        tipo = "Alimento Cocina";
                        cantidad = ((PedidoAlimento) obj).getCantidad();
                        precio = ((PedidoAlimento) obj).getPrecio();
                        subtotal = cantidad * precio;
                        hora = ((PedidoAlimento) obj).getFecha();
                        utilidad = subtotal;
                    } else if (obj instanceof PedidoCuarto) {
                        cantidad = ((PedidoCuarto) obj).getHoras();
                        descripcion = "(Hrs) Cuarto Privado " + ((PedidoCuarto) obj).getCuartoPrivado().getId();
                        tipo = "Cuarto Privado";
                        precio = ((PedidoCuarto) obj).getCosto();
                        subtotal = cantidad * precio;
                        hora = ((PedidoCuarto) obj).getFecha();
                        utilidad = subtotal;
                    } else if (obj instanceof Casillero) {
                        descripcion = "Casillero" + ((Casillero) obj).getId();
                        tipo = "Casillero";
                        cantidad = 1f;
                        precio = 0f;
                        subtotal = 0f;
                    }
                    q.setParameter(k + 1, p.getId());
                    q.setParameter(k + 2, new java.sql.Timestamp(p.getFecha().getTime()));
                    q.setParameter(k + 3, descripcion);
                    q.setParameter(k + 4, cantidad);
                    q.setParameter(k + 5, precio);
                    q.setParameter(k + 6, descuento);//------------------------------------ no se está tomando en cuenta MODIFICAR EN CASO DE DESCUENTO!!!!!!!!!!
                    q.setParameter(k + 7, subtotal);
                    q.setParameter(k + 8, tipo);
                    q.setParameter(k + 9, pos);
                    q.setParameter(k + 10, utilidad);
                    q.setParameter(k + 11, compras);
                    q.setParameter(k + 12, new java.sql.Time(hora.getTime()));
                } catch (Exception e) {
                    Util.error(e, "Error al generar sql venta..");
                }
                pos++;
                k += 12;
            }

            Util.log(q.toString());
            em.getTransaction().begin();
            total = q.executeUpdate();
            ret = total == detalle.size();
            em.getTransaction().commit();
            Util.log("Se registro " + total + "/" + detalle.size() + " items para la venta ");

        } catch (Exception e) {
            Util.error(e, "Error al registrar ventas...");
        }
        return ret;
    }

    //select sum(sub_total) from detalle_pedido where id_pedido=22
    public boolean actualizar_total(Pedido pedido) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE pedido\n"
                    + "   SET   \n"
                    + "       total=(select sum(sub_total) from vista_detalle_pedido where id_pedido=?)\n,"
                    + "       subtotal=total"
                    + " WHERE id=?;");

            q.setParameter(1, pedido.getId());
            q.setParameter(2, pedido.getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar TOTAL COSTO PEDIDO..." + e.toString());
        } finally {
            em.close();
        }

        return ret;
    }

    public boolean actualizar(Pedido pedido) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE pedido\n"
                    + "   SET   \n"
                    + "       total=?, descuento=?, subtotal=?, efectivo=?, cambio=?\n"
                    + " WHERE id=?;");

            q.setParameter(1, pedido.getTotal());
            q.setParameter(2, pedido.getDescuento());//
            q.setParameter(3, pedido.getSubtotal());//
            q.setParameter(4, pedido.getEfectivo());//
            q.setParameter(5, pedido.getCambio());
            q.setParameter(6, pedido.getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al actualizar PEDIDO..." + e.toString());
        } finally {
            em.close();
        }

        return ret;
    }

    public boolean registrar_detalle(Pedido pedido, List<Object> lista) {
        boolean ret = false;
        int cont = 0;
        try {
            for (Object obj : lista) {
                if (obj instanceof PedidoProducto) {
                    cont += agregar_Pedido_Producto((PedidoProducto) obj, pedido) ? 1 : 0;
                } else if (obj instanceof PedidoCuarto) {
                    cont += agregar_Pedido_Cuarto((PedidoCuarto) obj, pedido) ? 1 : 0;
                } else if (obj instanceof Casillero) {
                    cont += agregar_Pedido_Casillero((Casillero) obj, pedido) ? 1 : 0;
                } else if (obj instanceof PedidoAlimento) {
                    cont += agregar_Pedido_Alimento((PedidoAlimento) obj, pedido) ? 1 : 0;
                }
                Thread.sleep(1L, 2);//retrasar una fraccion de segundos para evitar la duplicidad
            }
            ret = cont == lista.size();
        } catch (Exception e) {
            Util.error(e, "Error al registrar el detalle del pedido");
        }
        return ret;
    }

    public boolean agregar_Pedido_Producto(PedidoProducto ped, Pedido p) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO pedido_producto(\n"
                    + "            id_pedido, id_producto, cantidad, precio, subtotal, observacion)\n"
                    + "    VALUES (?, ?, ?, ?, ?, ?);");
            q.setParameter(1, p.getId());
            q.setParameter(2, ped.getProducto().getId());
            q.setParameter(3, ped.getCantidad());
            q.setParameter(4, ped.getPrecio());
            q.setParameter(5, ped.getCantidad() * ped.getPrecio());
            q.setParameter(6, ped.getObservacion() == null ? "" : ped.getObservacion());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            if (ret) {
                if (ped.getProducto().getControlStock()) {// se aumenta el stock por retirar de la cesta
                    new ProductoJpaController(Main.emf).retirar_stock(ped.getProducto(), ped.getCantidad());
                }
                //agregando al historial!
                registrar_historia(ped, p, NUEVO);
            }
        } catch (Exception e) {
            Util.error(e, "Error al registrar pedido producto...");
        }
        em.close();
        return ret;
    }

    public boolean agregar_Pedido_Alimento(PedidoAlimento ped, Pedido p) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO pedido_alimento(\n"
                    + "            id_pedido, id_alimento, cantidad, precio, subtotal, observacion, \n"
                    + "            estado, entregado)\n"
                    + "    VALUES (?, ?, ?, ?, ?, ?, \n"
                    + "            ?, ?);");
            q.setParameter(1, p.getId());
            q.setParameter(2, ped.getAlimentoCocina().getId());
            q.setParameter(3, ped.getCantidad());
            q.setParameter(4, ped.getPrecio());
            q.setParameter(5, ped.getCantidad() * ped.getPrecio());
            q.setParameter(6, ped.getObservacion());
            q.setParameter(7, ped.getEstado());//-----------------valor de estado cambiente
            q.setParameter(8, false);//-------------------------- valor de estado cmbiante
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            if (ret) {
                //agregando al historial!
                registrar_historia(ped, p, NUEVO);
            }

        } catch (Exception e) {
            Util.error(e, "Error al registrar pedido alimento cocina...");
        }
        em.close();
        return ret;
    }

    public boolean agregar_Pedido_Cuarto(PedidoCuarto ped, Pedido p) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO pedido_cuarto(\n"
                    + "            id_pedido, id_cuarto, hora_inicio, hora_final, costo, observaciones, \n"
                    + "            horas, subtotal)\n"
                    + "    VALUES (?, ?, ?, ?, ?, ?, \n"
                    + "            ?, ?);");
            q.setParameter(1, p.getId());
            q.setParameter(2, ped.getCuartoPrivado().getId());
            q.setParameter(3, new java.sql.Timestamp(ped.getHoraInicio().getTime()));//manipulado desde GUI
            q.setParameter(4, new java.sql.Timestamp(ped.getHoraFinal().getTime()));//autocalculado en GUI
            q.setParameter(5, ped.getCosto());
            q.setParameter(6, ped.getObservaciones());
            q.setParameter(7, ped.getHoras());//-----------------valor de estado cambiente
            q.setParameter(8, ped.getHoras() * ped.getCosto());//-------------------------- valor de estado cmbiante
            em.getTransaction().begin();

            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            if (ret) {
                //agregando al historial!
                registrar_historia(ped, p, NUEVO);
                //Reservas
                Reserva re = new Reserva();
                re.setCuartoPrivado(ped.getCuartoPrivado());
                re.setHoras(ped.getHoras());
                re.setHrFinal(ped.getHoraFinal());
                re.setCliente(p.getCliente());
                re.setIdPedido(p.getId());
                re.setReservaPK(new ReservaPK(p.getFecha(), ped.getCuartoPrivado().getId(), ped.getHoraInicio()));
                Instancias.cuartos_db.registrar_Reserva(re, Util.get_Fecha_Server());
                new CuartoPrivadoJpaController(emf).set_Estado(ped.getCuartoPrivado(), true, ped.getHoraFinal(), "Pedido:" + p.getTiquete() + ";Cliente:" + p.getCliente().getCi() + ";" + p.getCliente().getNombre());
                Instancias.jd_alerta.set_Cuarto(ped);
                Instancias.jd_alerta.setVisible(true);
            }

        } catch (Exception e) {
            Util.error(e, "Error al registrar pedido cuarto privado...");
        }
        em.close();
        return ret;
    }

    public boolean agregar_Pedido_Casillero(Casillero casi, Pedido ped) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery(" INSERT INTO pedido_casillero(\n"
                    + "            id_pedido, id_casillero)\n"
                    + "    VALUES (?, ?);");
            q.setParameter(1, ped.getId());
            q.setParameter(2, casi.getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            if (ret) {
                //agregando al historial!
                registrar_historia(casi, ped, NUEVO);
                new CasilleroJpaController(emf).set_Estado(casi, false, "Pedido:" + ped.getTiquete() + ";Cliente:" + ped.getCliente().getCi() + ";" + ped.getCliente().getNombre());
            }

        } catch (Exception e) {
            Util.error(e, "Error al registrar pedido casillero...");
        }
        em.close();
        return ret;
    }

    //ELIMINA UN ELEMENTO DEL PELDIDO   detalle=(PEDIDOPRODUCTO,PEDIDOALIMENTO,PEDIDO ...)
    public boolean eliminar(Object detalle, Pedido p) {
        boolean ret = false;
        EntityManager em = getEntityManager();

        try {
            String sql = "delete from ";
            Query q = null;

            if (detalle instanceof PedidoProducto) {
                sql += "pedido_producto where id_producto=? and id_pedido=?";
                q = em.createNativeQuery(sql);
                q.setParameter(1, ((PedidoProducto) detalle).getProducto().getId());
                if (((PedidoProducto) detalle).getProducto().getControlStock()) {// se aumenta el stock por retirar de la cesta
                    new ProductoJpaController(Main.emf).agregar_stock(((PedidoProducto) detalle).getProducto(), ((PedidoProducto) detalle).getCantidad());
                }
            } else if (detalle instanceof PedidoAlimento) {
                sql += "pedido_alimento where id_alimento=? and id_pedido=?";
                q = em.createNativeQuery(sql);
                q.setParameter(1, ((PedidoAlimento) detalle).getAlimentoCocina().getId());
            } else if (detalle instanceof PedidoCuarto) {
                sql += "pedido_cuarto where id_cuarto=? and id_pedido=?";
                q = em.createNativeQuery(sql);
                q.setParameter(1, ((PedidoCuarto) detalle).getCuartoPrivado().getId());
                new CuartoPrivadoJpaController(emf).set_Estado(((PedidoCuarto) detalle).getCuartoPrivado(), true, ((PedidoCuarto) detalle).getHoraFinal(), "");// actualizar estado cuarto
            } else if (detalle instanceof Casillero) {
                sql += "pedido_casillero where id_casillero=? and id_pedido=?";
                q = em.createNativeQuery(sql);
                q.setParameter(1, ((Casillero) detalle).getId());
                new CasilleroJpaController(emf).set_Estado((Casillero) detalle, true, "");//actualizar estado
            }
            q.setParameter(2, p.getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != -1;
            em.getTransaction().commit();
            if (ret) {
                registrar_historia(detalle, p, ELIMINAR);
            }
        } catch (Exception e) {
            Util.error(e, "Error al eliminar detalle de pedido");
        }
        actualizar_total(p);
        return ret;
    }

    public boolean actualizar_Pedido_Producto(PedidoProducto ped) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE pedido_producto\n"
                    + "   SET  cantidad=?, precio=?, subtotal=?, \n"
                    + "       observacion=?\n"
                    + " WHERE id_pedido=? and id_producto=?;");

            q.setParameter(1, ped.getCantidad());
            q.setParameter(2, ped.getPrecio());
            q.setParameter(3, ped.getCantidad() * ped.getPrecio());
            q.setParameter(4, ped.getObservacion() == null ? "" : ped.getObservacion());
            q.setParameter(5, ped.getPedido().getId());
            q.setParameter(6, ped.getProducto().getId());
            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            if (ret) {
                registrar_historia(ped, ped.getPedido(), ACTUALIZAR);
            }
        } catch (Exception e) {
            Util.error(e, "Error al ACTUALIZAR pedido producto...");
        }
        actualizar_total(ped.getPedido());
        em.close();
        return ret;
    }

    public boolean actualizar_Pedido_Alimento(PedidoAlimento ped) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE pedido_alimento\n"
                    + "   SET  cantidad=?, precio=?, subtotal=?, \n"
                    + "       observacion=?, estado=?\n,entregado=?"
                    + " WHERE id_pedido=? and id_alimento=?;");

            q.setParameter(1, ped.getCantidad());
            q.setParameter(2, ped.getPrecio());
            q.setParameter(3, ped.getCantidad() * ped.getPrecio());
            q.setParameter(4, ped.getObservacion());
            q.setParameter(5, ped.getEstado());//-----------------valor de estado cambiente
            q.setParameter(6, ped.getEntregado());//-------------------------- valor de estado cmbiante
            q.setParameter(7, ped.getPedido().getId());
            q.setParameter(8, ped.getAlimentoCocina().getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            if (ret) {
                registrar_historia(ped, ped.getPedido(), ACTUALIZAR);
            }
        } catch (Exception e) {
            Util.error(e, "Error al ACTUALIZAR pedido alimento cocina...");
        }
        em.close();
        actualizar_total(ped.getPedido());
        return ret;
    }

    public boolean actualizar_Pedido_Cuarto(PedidoCuarto ped) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE pedido_cuarto\n"
                    + "   SET  hora_inicio=?, hora_final=?, costo=?, \n"
                    + "       observaciones=?, horas=?, subtotal=?\n"
                    + " WHERE id_pedido=? and id_cuarto=?;");

            q.setParameter(1, new java.sql.Timestamp(ped.getHoraInicio().getTime()));//manipulado desde GUI
            q.setParameter(2, new java.sql.Timestamp(ped.getHoraFinal().getTime()));//autocalculado en GUI
            q.setParameter(3, ped.getCosto());
            q.setParameter(4, ped.getObservaciones());
            q.setParameter(5, ped.getHoras());//-----------------valor de estado cambiente
            q.setParameter(6, ped.getHoras() * ped.getCosto());//-------------------------- valor de estado cmbiante
            q.setParameter(7, ped.getPedido().getId());
            q.setParameter(8, ped.getCuartoPrivado().getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
            if (ret) {

                registrar_historia(ped, ped.getPedido(), ACTUALIZAR);

//                new CuartoPrivadoJpaController(emf).set_Estado(ped.getCuartoPrivado(), false, ped.getHoraFinal(), "Pedido:" + ped.getPedido().getTiquete());
                Reserva re = Instancias.cuartos_db.get_Reserva(ped.getPedido().getId(), ped.getCuartoPrivado().getId());
                if (re != null) {
                    re.setHoras(ped.getHoras());
                    re.setHrFinal(ped.getHoraFinal());
                    Instancias.cuartos_db.actualizar_Reserva(re, re);
                    Instancias.jd_alerta.set_Cuarto(ped);
                    Instancias.jd_alerta.setVisible(true);
                }
            }
        } catch (Exception e) {
            Util.error(e, "Error al ACTUALIZAR pedido cuarto privado...");
        }
        actualizar_total(ped.getPedido());
        em.close();
        return ret;
    }

    public boolean set_Entregado(PedidoAlimento ped, boolean entregado, Pedido p) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE pedido_alimento\n"
                    + "   SET   entregado=?\n"
                    + " WHERE id_pedido=? and id_alimento=?;");

            q.setParameter(1, entregado);//-------------------------- valor de estado cmbiante
            q.setParameter(2, p.getId());
            q.setParameter(3, ped.getAlimentoCocina().getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al set entregado pedido alimento");
        }
        return ret;
    }

    public boolean finalizar_cuarto_Privado(PedidoCuarto ped) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("UPDATE pedido_cuarto\n"
                    + "   SET   finalizado=TRUE\n"
                    + " WHERE id_pedido=? and id_cuarto=?;");

//            q.setParameter(1, 1);//-------------------------- valor de estado cmbiante
            q.setParameter(1, ped.getPedido().getId());
            q.setParameter(2, ped.getCuartoPrivado().getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al set FINALIZADO pedido cuarto privado");
        }
        return ret;

    }

    public List<PedidoCuarto> get_PedidosCuartos_Actuales() {
        List<PedidoCuarto> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            String sql = "select * from pedido_cuarto where (? between hora_inicio and hora_final ) and finalizado=FALSE ORDER BY id_cuarto asc";
            Query q = em.createNativeQuery(sql, PedidoCuarto.class);
            q.setParameter(1, new java.sql.Timestamp(Util.get_Fecha_Server().getTime()));

            ret = q.getResultList();
            Util.log("total pedidos cuartos en hora actual. " + ret.size());
        } catch (Exception e) {
            Util.error(e, "Error al obtener el pedido cuartos actuales");
        }
        em.close();
        return ret;
    }

    //-------------------------------------------------------------------------
    public int generar_tikets() {
        int ret = 0;
        EntityManager em = getEntityManager();
        try {
            if (!existe_tikets(Util.get_Fecha_Server())) {
                //preparar para registrar nuevos datos para el dia y la cantidad de tikets
                //poner la secuencia de tikets a 0
                Util.actualizar_Secuencia("tiket_seq", "0");
                Query q = em.createNativeQuery("INSERT INTO tiket( conteo)"
                        + "    VALUES (0);");
                em.getTransaction().begin();
                if (q.executeUpdate() != 0) {
                    Util.log("Iniando conteo diario valor 0 ");
                }
                em.getTransaction().commit();
                em.clear();
            }

            int secuencia = Util.siguiente_indice("tiket_seq").intValue();
            secuencia = secuencia <= 0 ? Util.siguiente_indice("tiket_seq").intValue() : secuencia;
            ret = secuencia;
            //actualizando los datos del tiket no es importante
            Query q2 = em.createNativeQuery("UPDATE tiket set conteo=" + secuencia + " WHERE fecha='" + Util.formato(Util.get_Fecha_Server(), 0) + "'");

            em.getTransaction().begin();
            q2.executeUpdate();
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al generar tikets.....");
        }
        em.close();
        return ret;
    }

    public boolean existe_tikets(Date fecha) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(*) as total from tiket where fecha='" + Util.formato(fecha, 0) + "'");
            em.getTransaction().begin();
            ret = (Long) q.getSingleResult() > 0L;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error al verificar si existe registro de tikets hoy");
        }
        em.close();
        return ret;
    }

    public Float get_Caja(Date fecha) {
        Float ret = 0f;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select sum(total)::REAL from pedido where (fecha between ? and ? ) AND finalizado=true and anulado=false", Float.class);

            q.setParameter(1, new java.sql.Timestamp(Util.setHora(fecha, 0, 0, 0).getTime()));
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(fecha, 23, 59, 59).getTime()));
            Object t = q.getSingleResult();
            if (t != null) {
                ret = (Float) t;
            }
            Util.log("total ventas de pedidos finalizados. " + ret);
        } catch (Exception e) {
            Util.error(e, "Error al obtener el total de ventas generados en una fecha");
        }
        em.close();
        return ret;
    }

    public Float get_Caja(Date fechaINICIO, Date fechaFINAL) {
        Float ret = 0f;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select sum(subtotal)::REAL as total from venta where (fecha between ? and ? ) ");

            q.setParameter(1, new java.sql.Timestamp(Util.setHora(fechaINICIO, 0, 0, 0).getTime()));
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(Util.fecha_add(fechaFINAL, 1), 0, 0, 0).getTime()));
            if (q.getSingleResult() != null) {
                ret = (Float) q.getSingleResult();
            }

            Util.log("total ventas de pedidos finalizados entre fechas. " + ret);
        } catch (Exception e) {
            Util.error(e, "Error al obtener el total de ventas generados entre  fechas");
        }
        em.close();
        return ret;
    }

    public Float get_Caja(Usuario u, Date fechaINICIO, Date fechaFINAL) {
        Float ret = 0f;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select sum(v.subtotal)::REAL as total from venta as v,pedido as p where v.id_pedido=p.id and (v.fecha between ? and ? ) and p.id_usuario=? ");

            q.setParameter(1, new java.sql.Timestamp(Util.setHora(fechaINICIO, 0, 0, 0).getTime()));
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(Util.fecha_add(fechaFINAL, 1), 0, 0, 0).getTime()));
            q.setParameter(3, u.getId());
            if (q.getSingleResult() != null) {
                ret = (Float) q.getSingleResult();
            }

            Util.log("total ventas usuario: " + u.toString() + " de pedidos finalizados entre fechas. " + ret);
        } catch (Exception e) {
            Util.error(e, "Error al obtener el total de ventas del usuario generados entre  fechas");
        }
        em.close();
        return ret;
    }

    public Float get_Caja() {
        Float ret = 0f;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select sum(subtotal)::REAL as total from venta where (fecha between ? and ? )");

            q.setParameter(1, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 0, 0, 0).getTime()));
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 23, 59, 59).getTime()));
            if (q.getSingleResult() != null) {
                ret = (Float) q.getSingleResult();
            }

            Util.log("total ventas de pedidos finalizados entre fechas. " + ret);
        } catch (Exception e) {
            Util.error(e, "Error al obtener el total de ventas generados entre  fechas");
        }
        em.close();
        return ret;
    }

    public Float get_Caja(Usuario u) {
        float ret = 0;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select sum(total)::REAL as total from pedido where (fecha between ? and ? ) AND finalizado=true and anulado=false and id_usuario=?");

            q.setParameter(1, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 0, 0, 0).getTime()));
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 23, 59, 59).getTime()));
            q.setParameter(3, u.getId());
            if (q.getSingleResult() != null) {
                ret = (Float) q.getSingleResult();
            }

            Util.log("total ventas " + u.toString() + " de pedidos finalizados entre fechas. " + ret);
        } catch (Exception e) {
            Util.error(e, "Error al obtener el total de ventas usuario generados entre  fechas");
        }
        em.close();
        return ret;
    }

    public int get_CantidadVentas(Usuario u) {
        int ret = 0;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(total)::INTEGER as total from pedido where (fecha between ? and ? ) AND finalizado=true and anulado=false and id_usuario=?");

            q.setParameter(1, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 0, 0, 0).getTime()));
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 23, 59, 59).getTime()));
            q.setParameter(3, u.getId());
            if (q.getSingleResult() != null) {
                ret = (int) q.getSingleResult();
            }

            Util.log("total ventas " + u.toString() + " de pedidos finalizados entre fechas. " + ret);
        } catch (Exception e) {
            Util.error(e, "Error al obtener el total de ventas usuario generados entre  fechas");
        }
        em.close();
        return ret;
    }

    public int get_CantidadVentas() {
        int ret = 0;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select count(total)::INTEGER as total from pedido where (fecha between ? and ? ) AND finalizado=true and anulado=false");

            q.setParameter(1, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 0, 0, 0).getTime()));
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 23, 59, 59).getTime()));
            if (q.getSingleResult() != null) {
                ret = (int) q.getSingleResult();
            }

            Util.log("total ventas de pedidos finalizados entre fechas. " + ret);
        } catch (Exception e) {
            Util.error(e, "Error al obtener el total de ventas generados entre  fechas");
        }
        em.close();
        return ret;
    }

    //--------------------------------------------------------------------------
    public static String NUEVO = "Nuevo";
    public static String ELIMINAR = "Eliminado";
    public static String ACTUALIZAR = "Actualizado";
    public static String AGREGO = "Incremento";
    public static String RESTAR = "Reducido";
// verifica que tipo de accion se ha realizado de acuerdo a la cantidad 

//    public String get_tipo_estado(Object PedidoObjeto, Pedido pedido, String estado) {
//        String s = "";
//        if (estado.equalsIgnoreCase(ELIMINAR)) {
//            return ELIMINAR;
//        }
//        try {
//            if (PedidoObjeto instanceof PedidoProducto) {
//                PedidoProducto px=Instancias.pedidos_db.findPedido(pedido.getId()).getPedidoProductoList().g;
//                        +
//                cantidad = ((PedidoProducto) PedidoObjeto).getCantidad();
//
//            } else if (PedidoObjeto instanceof PedidoAlimento) {
//
//                cantidad = ((PedidoAlimento) PedidoObjeto).getCantidad();
//
//            } else if (PedidoObjeto instanceof PedidoCuarto) {
//                cantidad = ((PedidoCuarto) PedidoObjeto).getHoras();
//
//            } else if (PedidoObjeto instanceof Casillero) {
//
//            }
//        } catch (Exception e) {
//            Util.error(e, "Error al obtener el tipo de estado del movimiento en almacen ...");
//        }
//
//        return s;
//    }
    public boolean registrar_historia(Object PedidoObjeto, Pedido pedido, String estado) {

        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            float cantidad = 0f;
            float precio = 0f;
            float subtotal = 0f;
            float descuento = 0f;
            String tipo = "";
            String descripcion = "";
            if (PedidoObjeto instanceof PedidoProducto) {
                tipo = ((PedidoProducto) PedidoObjeto).getProducto().getCategoria();
                descripcion = (tipo.equalsIgnoreCase("ingreso") ? "(Ingreso) " : "") + ((PedidoProducto) PedidoObjeto).getProducto().getNombre();
                cantidad = ((PedidoProducto) PedidoObjeto).getCantidad();
                precio = ((PedidoProducto) PedidoObjeto).getPrecio();
            } else if (PedidoObjeto instanceof PedidoAlimento) {
                descripcion = ((PedidoAlimento) PedidoObjeto).getAlimentoCocina().getNombre();
                tipo = "Alimento Cocina";
                cantidad = ((PedidoAlimento) PedidoObjeto).getCantidad();
                precio = ((PedidoAlimento) PedidoObjeto).getPrecio();
            } else if (PedidoObjeto instanceof PedidoCuarto) {
                cantidad = ((PedidoCuarto) PedidoObjeto).getHoras();
                descripcion = "(Hrs) Cuarto Privado " + ((PedidoCuarto) PedidoObjeto).getCuartoPrivado().getId();
                tipo = "Cuarto Privado";
                precio = ((PedidoCuarto) PedidoObjeto).getCosto();
            } else if (PedidoObjeto instanceof Casillero) {
                descripcion = "Casillero" + ((Casillero) PedidoObjeto).getId();
                tipo = "Casillero";
                cantidad = 1f;
                precio = 0f;
            }
            subtotal = cantidad * precio;
            Query q = em.createNativeQuery("INSERT INTO pedido_historial(\n"
                    + "            id_pedido, fecha, descripcion, cantidad, precio, descuento, subtotal, \n"
                    + "            tipo, id_usuario,estado)\n"
                    + "    VALUES (?, ?, ?, ?, ?, ?, ?,  ?, ?,?);");
            q.setParameter(1, pedido.getId());
            q.setParameter(2, new java.sql.Timestamp(Util.get_Fecha_Server().getTime()));
            q.setParameter(3, descripcion);
            q.setParameter(4, cantidad);
            q.setParameter(5, precio);
            q.setParameter(6, descuento);//
            q.setParameter(7, subtotal);//
            q.setParameter(8, tipo);//
            q.setParameter(9, pedido.getUsuario().getId());
            q.setParameter(10, estado);

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error registrar nuevo historial de pedido.." + e.toString());
        } finally {
            em.close();
        }

        return ret;
    }

    public boolean agregar_historia(PedidoHistorial pedido) {
        boolean ret = false;
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("INSERT INTO pedido_historial(\n"
                    + "            id_pedido, fecha, descripcion, cantidad, precio, descuento, subtotal, \n"
                    + "            tipo, id_usuario)\n"
                    + "    VALUES (?, ?, ?, ?, ?, ?, ?, \n"
                    + "            ?, ?);");
            q.setParameter(1, pedido.getPedido().getId());
            q.setParameter(2, new java.sql.Timestamp(Util.get_Fecha_Server().getTime()));
            q.setParameter(3, pedido.getDescripcion());
            q.setParameter(4, pedido.getCantidad());
            q.setParameter(5, pedido.getPrecio());
            q.setParameter(6, pedido.getDescuento());//
            q.setParameter(7, pedido.getSubtotal());//
            q.setParameter(8, pedido.getTipo());//
            q.setParameter(9, pedido.getUsuario().getId());

            em.getTransaction().begin();
            ret = q.executeUpdate() != 0;
            em.getTransaction().commit();
        } catch (Exception e) {
            Util.error(e, "Error registrar historial de pedido.." + e.toString());
        } finally {
            em.close();
        }

        return ret;
    }

    public List<PedidoHistorial> get_Historial(Pedido pedido) {
        List<PedidoHistorial> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            Query q = em.createNativeQuery("select * from pedido_historial where id_pedido=?  ORDER BY fecha", PedidoHistorial.class);

            q.setParameter(1, pedido.getId());
            ret = q.getResultList();
            Util.log("total historial del pedidos. " + ret.size());
        } catch (Exception e) {
            Util.error(e, "Error al obtener el historial pedido");
        }
        em.close();
        return ret;
    }
//------------------------------------------------------------------------------------
    // obtiene los cuartos que estan en alerta! como minimo 5 minutos antes hasta que se finalice el pedido

    public List<PedidoCuarto> get_Cuartos_Alerta() {
        List<PedidoCuarto> ret = new ArrayList<>();
        EntityManager em = getEntityManager();
        try {
            String sql = "SELECT pc.*"
                    + "  FROM pedido as p, pedido_cuarto as pc\n"
                    + "  where p.id=pc.id_pedido and (p.finalizado=false and p.anulado=false) and (p.fecha between ? and ? )\n"
                    + "  order by pc.hora_final desc";
            Query q = em.createNativeQuery(sql, PedidoCuarto.class);

            q.setParameter(1, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 0, 0, 0).getTime()));
            q.setParameter(2, new java.sql.Timestamp(Util.setHora(Util.get_Fecha_Server(), 23, 59, 59).getTime()));
            ret = q.getResultList();
            Util.log("total pedidos cuartos para hoy aun en curso sin finalizar ... " + ret.size());
        } catch (Exception e) {
            Util.error(e, "Error al obtener cuartos privados en curso ");
        }
        em.close();
        return ret;
    }
}
