package modulos.informes;

import ds.desktop.notify.DesktopNotify;
import java.io.Serializable;
import java.net.URL;
import java.sql.Connection;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.persistence.EntityManager;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import modelo.clases.Curso;
import modelo.clases.Pagos;
import modelo.clases.PagosClientes;
import modelo.clases.Pedido;
import modelo.control.PedidoJpaController;
import modulos.inicio.Main;
import net.sf.jasperreports.engine.JRPrintPage;

import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

import net.sf.jasperreports.swing.JRViewer;
import recursos.Util;
import recursos.factura.Numero_a_Letra;

/**
 *
 * @author Lucho
 */
public class Reportes implements Serializable {

    public java.awt.Frame getFrame() {
        return frame;
    }

    public void setFrame(java.awt.Frame aFrame) {
        frame = aFrame;
    }
    private String nomjasper;
    private URL in;
    private Map parametros;
    public JasperReport repor;
    private JasperPrint re;
    Connection con;
    static Connection conex = null;
    static Map masterParams = new HashMap();
    private JasperPrint ReporteImp = null;
    private JasperPrint Hoja1 = null;
    private JasperPrint Hoja2 = null;
    static Map masterParams1 = new HashMap();
    static Map masterParams2 = new HashMap();
    private java.awt.Frame frame = null;
    private String titulo = "";
    public static final int GRANDE = 0;
    public static final int NORMAL = 1;
    public static final int PEQUEÑO = 2;

    public static final int OFICIO = 1;
    public static final int CARTA = 0;

    public static final int COD_BARRA = 0;
    public static final int COD_MATRIX = 1;
    public static  int COPIAS=0;

//    Metodos fun = new ImplMetodos();
    public Reportes() {
        parametros = new HashMap();
//        con = Conexion.conn;
//        conex = Conexion.conn;
//        Session session = Main.emf.createEntityManager().unwrap(Session.class);
//        if(session.isConnected()){
//            Util.log("sesion conectada a la base de datos...");
//        }
        EntityManager manejador_entidades = Main.emf.createEntityManager();
        manejador_entidades.getTransaction().begin();
        con = manejador_entidades.unwrap(java.sql.Connection.class);
        manejador_entidades.getTransaction().commit();
        if (con != null) {
            Util.log("conexion db normal");
        } else {
            Util.log("Conexion db NULL");
        }
        conex = con;
        parametros.clear();
        //parametros.put("REPORT_CONNECTION", con);
//        parametros.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, man);

    }

    public void Mostrar_Pedido(Pedido pedido) {
        try {

            //mostrando el reporte
            parametros.clear();
            nomjasper = "Pedido.jasper";
            titulo = "Orden de Pedido";
            parametros.put("id_pedido", pedido.getId());
            parametros.put("casilleros", new PedidoJpaController(Main.emf).getCasilleros(pedido));
            COPIAS=1;
            mostrarReporte();

            
        } catch (Exception e) {
            Util.error(e, "Error al mostrar el tiquete del pedido");
        }
    }

    public void Mostrar_Pedido_Cocina(Pedido pedido, List<Integer> alimentos) {
        try {

            //mostrando el reporte
            parametros.clear();
            nomjasper = "Pedido_cocina.jasper";
            titulo = "Orden de Pedido";
            parametros.put("id_pedido", pedido.getId());
            //position(alimento_cocina.id||'' in '11-15-17')<>0 busca el texto dentro de otro
            String txt = "";
            for (int i : alimentos) {
                txt += i + "  ";
            }

            parametros.put("lista", txt);
            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar el tiquete del pedido");
        }
    }

    public void Mostrar_Ventas(Date inicio, Date fin) {
        try {

            //mostrando el reporte
            parametros.clear();

            nomjasper = "ventas.jasper";
            titulo = "Lista de detalle de ventas";

            inicio = new java.sql.Timestamp(Util.setHora(inicio, 0, 0, 0).getTime());
            fin = new java.sql.Timestamp(Util.setHora(Util.fecha_add(fin, 1), 0, 0, 0).getTime());

            parametros.put("inicio", inicio);
            parametros.put("fin", fin);
            String txt = inicio.compareTo(fin) == 0 ? (" el " + Util.formato(inicio, 11)) : (" desde el " + Util.formato(inicio, 11) + " al " + Util.formato(fin, 11));
            parametros.put("fecha_txt", " Ventas realizadas " + txt);

            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar ventas entre fechas");
        }
    }

    public void Mostrar_Inventario() {
        try {

            //mostrando el reporte
            parametros.clear();
            nomjasper = "inventario.jasper";
            titulo = "Inventario de productos";

            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar inventario");
        }
    }

    public void Mostrar_Listado_Participantes(Curso curso) {
        try {

            //mostrando el reporte
            parametros.clear();
            nomjasper = "Participantes.jasper";
            titulo = "Listado de alumnos";
            parametros.put("id_curso", curso.getId());

            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar el lista de participantes");
        }
    }

    public void Mostrar_Clientes(Date inicio, Date fin) {
        try {

            //mostrando el reporte
            parametros.clear();

            nomjasper = "asistencia_clientes.jasper";
            titulo = "Listado de clientes";
            String fecha_txt = Util.formato(inicio, 11) + " " + (inicio.compareTo(fin) == 0 ? "" : (" hasta el  " + Util.formato(fin, 11)));

            inicio = new java.sql.Timestamp(Util.setHora(inicio, 0, 0, 0).getTime());
            fin = new java.sql.Timestamp(Util.setHora(Util.fecha_add(fin, 1), 0, 0, 0).getTime());
            parametros.put("fecha_txt", fecha_txt);
            parametros.put("fecha_ini", inicio);
            parametros.put("fecha_fin", fin);
//            String txt = inicio.compareTo(fin) == 0 ? (" el " + Util.formato(inicio, 11)) : (" desde el " + Util.formato(inicio, 11) + " al " + Util.formato(fin, 11));
//            parametros.put("fecha_txt", " Ventas realizadas " + txt);

            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar ventas entre fechas");
        }
    }

    public void Mostrar_Historial_Pedido(Pedido pedido) {
        try {

            //mostrando el reporte
            parametros.clear();
            nomjasper = "Pedido_Historial.jasper";
            titulo = "Historial de pedidos";
            parametros.put("id_pedido", pedido.getId());
            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar el historial del pedido pedido");
        }
    }

    public void Mostrar_Grafico_VentasAlimentos(Date inicio, Date fin) {
        try {
            //mostrando el reporte
            parametros.clear();

            nomjasper = "Utilidades_alimentos.jasper";
            titulo = "Gráfico de ventas";
            String fecha_txt = Util.formato(inicio, 11) + " " + (inicio.compareTo(fin) == 0 ? "" : (" hasta el  " + Util.formato(fin, 11)));

            inicio = new java.sql.Timestamp(Util.setHora(inicio, 0, 0, 0).getTime());
            fin = new java.sql.Timestamp(Util.setHora(Util.fecha_add(fin, 1), 0, 0, 0).getTime());
            parametros.put("fecha_txt", fecha_txt);
            parametros.put("fecha_ini", inicio);
            parametros.put("fecha_fin", fin);

            mostrarReporte();
        } catch (Exception e) {
            Util.error(e, "Error al mostrar el informe de venta de alimentos");
        }
    }

    public void Mostrar_Recibo(Pagos p) {
        try {

            //mostrando el reporte
            parametros.clear();
            nomjasper = "recibo_pago.jasper";
            titulo = "Recibo de pago";
            parametros.put("fecha", new java.sql.Timestamp(p.getPagosPK().getFecha().getTime()));
            parametros.put("ci", p.getCliente().getCi());
            parametros.put("id_curso", p.getCurso().getId());
            parametros.put("monto_txt", Numero_a_Letra.a_Literal(p.getMonto() + ""));
            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar el recibo de pago");
        }
    }

    public void Mostrar_Asistencia(Curso c, Date fecha_ini, Date fecha_fin) {
        try {

            //mostrando el reporte
            parametros.clear();
            nomjasper = "asistencia.jasper";
            titulo = "Planilla de asistencia";
            fecha_ini = Util.setHora(fecha_ini, 0, 0, 0);
            Date fecha_aux = fecha_fin;
            fecha_fin = Util.setHora(Util.fecha_add(1), 23, 59, 59);
            parametros.put("inicio", new java.sql.Timestamp(fecha_ini.getTime()));
            parametros.put("fin", new java.sql.Timestamp(fecha_fin.getTime()));
            parametros.put("id_curso", c.getId());
            parametros.put("fecha_txt", fecha_aux);
            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar planilla de asistencia ");
        }
    }

    public void Mostrar_NotificacionPago() {
        try {

            //mostrando el reporte
            parametros.clear();
            nomjasper = "notificacion.jasper";
            titulo = "Lista de personas por pagar cuentas";
            parametros.put("fecha", new java.sql.Timestamp(Util.setHora(Util.fecha_add(2), 23, 59, 59).getTime()));

            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar reporte notificaciones");
        }
    }

    void Mostrar_Visitas() {
        try {

            //mostrando el reporte
            parametros.clear();
            nomjasper = "clientes_ventas.jasper";
            titulo = "Visitas de clientes ";
            //parametros.put("fecha", new java.sql.Timestamp(Util.setHora(Util.fecha_add(2), 23, 59, 59).getTime()));

            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar reporte notificaciones");
        }
    }

    public void Mostrar_Recibo(PagosClientes p) {
        try {
            parametros.clear();
            nomjasper = "recibo_pago_mensual.jasper";
            titulo = "Recibo de pago";
            parametros.put("id", p.getId());
            parametros.put("monto_txt", Numero_a_Letra.a_Literal(p.getMonto() + ""));
            mostrarReporte();
        } catch (Exception e) {
            Util.error(e, "Error al mostrar el recibo de pago mensual");
        }
    }

    public void Mostrar_Historial_PagosMensuales(Date inicio, Date fin) {
        try {

            //mostrando el reporte
            parametros.clear();

            nomjasper = "Historial_pagos_mensuales.jasper";
            titulo = "Lista de pagos mensuales";

            inicio = new java.sql.Timestamp(Util.setHora(inicio, 0, 0, 0).getTime());
            fin = new java.sql.Timestamp(Util.setHora(Util.fecha_add(fin, 1), 0, 0, 0).getTime());

            parametros.put("inicio", inicio);
            parametros.put("fin", fin);
            String txt = inicio.compareTo(fin) == 0 ? (" el " + Util.formato(inicio, 11)) : (" Desde el " + Util.formato(inicio, 11) + " al " + Util.formato(fin, 11));
            parametros.put("fecha_txt", "   " + txt);

            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar historial depagos mensuales");
        }
    }

    public void Mostrar_NotificacionPagos_Mensuales() {
        try {

            //mostrando el reporte
            parametros.clear();
            nomjasper = "notificacion_mensualidad.jasper";
            titulo = "Lista de personas por pagar cuentas mensuales";
//            parametros.put("fecha", new java.sql.Timestamp(Util.setHora(Util.fecha_add(2), 23, 59, 59).getTime()));

            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar reporte notificaciones");
        }
    }

    public void Pedidos_Sin_Finalizar(Date inicio, Date fin) {
        try {

            //mostrando el reporte
            parametros.clear();

            nomjasper = "Pedidos_no_finalizados.jasper";
            titulo = "Lista de pedidos no finalizados!";

            inicio = new java.sql.Timestamp(Util.setHora(inicio, 0, 0, 0).getTime());
            fin = new java.sql.Timestamp(Util.setHora(Util.fecha_add(fin, 1), 0, 0, 0).getTime());

            parametros.put("inicio", inicio);
            parametros.put("fin", fin);
            String txt = inicio.compareTo(fin) == 0 ? (" el " + Util.formato(inicio, 11)) : (" Desde el " + Util.formato(inicio, 11) + " al " + Util.formato(fin, 11));
            parametros.put("fecha_txt", "   " + txt);

            mostrarReporte();

        } catch (Exception e) {
            Util.error(e, "Error al mostrar pedidos no finalizados");
        }
    }

//-------------------------------------------------------------------------------------------------------------
    public void mostrar_etiquetas(final int tipo, String sms, int hoja, int tipo_codigo) {
        try {

            parametros.clear();
            titulo = "VISTA PREVIA ETIQUETAS";
            parametros.put("mensaje", sms);
            if (tipo_codigo == COD_MATRIX) {
                nomjasper = "productos_codmatriz";
            } else {
                switch (tipo) {
                    case GRANDE:
                        nomjasper = "productos_codbarra0";
                        break;
                    case NORMAL:
                        nomjasper = "productos_codbarra";
                        break;
                    case PEQUEÑO:
                        nomjasper = "productos_codbarra2";
                        break;
                }
            }
            switch (hoja) {
                case CARTA:
//                    nomjasper = nomjasper + "_carta";
                    break;
                case OFICIO:
                    nomjasper = nomjasper + "_oficio";
                    break;
            }
            nomjasper = nomjasper + ".jasper";

            mostrarReporte();

        } catch (Exception e) {
            Util.error("Error al mostrar etiquetas..." + e.toString());
        }
    }

    public void mostrar_inventario() {
        try {
            parametros.clear();
            nomjasper = "inventario_items.jasper";
            titulo = "ESTADO DE INVENTARIO";
            mostrarReporte();
//            new SwingWorker() {
//                @Override
//                protected Object doInBackground() throws Exception {
//                    try {
//                       
//                    } catch (Exception e) {
//                    }
//                    return null;
//                }
//            }.execute();

        } catch (Exception e) {
        }
    }

    public void mostrar_fechas_vencimiento() {
        try {
            parametros.clear();
            nomjasper = "fechas_vencimiento.jasper";
            titulo = "ESTADO DE INVENTARIO";
            mostrarReporte();
//            new SwingWorker() {
//                @Override
//                protected Object doInBackground() throws Exception {
//                    try {
//                       
//                    } catch (Exception e) {
//                    }
//                    return null;
//                }
//            }.execute();

        } catch (Exception e) {
        }
    }

    public void mostrar_productos_reabastecimiento() {
        try {
            parametros.clear();
            nomjasper = "productos_stock_minimo.jasper";
            titulo = "ESTADO DE INVENTARIO";
            mostrarReporte();
//            new SwingWorker() {
//                @Override
//                protected Object doInBackground() throws Exception {
//                    try {
//                       
//                    } catch (Exception e) {
//                    }
//                    return null;
//                }
//            }.execute();

        } catch (Exception e) {
        }
    }

    public void mostrar_productos_agotados() {
        try {
            parametros.clear();
            nomjasper = "productos_stock0.jasper";
            titulo = "ESTADO DE INVENTARIO";
            mostrarReporte();
//            new SwingWorker() {
//                @Override
//                protected Object doInBackground() throws Exception {
//                    try {
//                       
//                    } catch (Exception e) {
//                    }
//                    return null;
//                }
//            }.execute();

        } catch (Exception e) {
        }
    }

    public void rankin_clientes(Date fecha_inicio, Date fecha_final, int top) {
        try {
            parametros.clear();
            nomjasper = "ventas_cliente.jasper";
            titulo = "ESTADO DE INVENTARIO";
            parametros.put("inicio", new java.sql.Date(fecha_inicio.getTime()));
            parametros.put("fin2", new java.sql.Date(fecha_final.getTime()));
            parametros.put("limite", top);
            Calendar fecha = Calendar.getInstance();
            fecha.setTime(fecha_final);
            fecha.add(Calendar.DAY_OF_YEAR, 1);
            parametros.put("fin", new java.sql.Date(fecha.getTime().getTime()));
//            URL rul = new URL("" + getClass().getResource("/Informes/"));
//            parametros.put("SUBREPORT_DIR", rul.toURI().toASCIIString());
//            System.out.println("...Directorio reportes:::[" + parametros.get("SUBREPORT_DIR") + "]");
            mostrarReporte();

        } catch (Exception e) {
        }
    }

    public void movimiento_general(Date fecha_inicio, Date fecha_final) {
        try {
            parametros.clear();
            nomjasper = "movimiento.jasper";
            titulo = "ESTADO DE INVENTARIO";
            parametros.put("inicio", new java.sql.Date(fecha_inicio.getTime()));
            parametros.put("fin2", new java.sql.Date(fecha_final.getTime()));
            Calendar fecha = Calendar.getInstance();
            fecha.setTime(fecha_final);
            fecha.add(Calendar.DAY_OF_YEAR, 1);
            parametros.put("fin", new java.sql.Date(fecha.getTime().getTime()));
//            URL rul = new URL("" + getClass().getResource("/Informes/"));
//            parametros.put("SUBREPORT_DIR", rul.toURI().toASCIIString());
//            System.out.println("...Directorio reportes:::[" + parametros.get("SUBREPORT_DIR") + "]");
            mostrarReporte();

        } catch (Exception e) {
        }
    }

    public void mostrar_inventario_venta(Date fecha_inicio, Date fecha_final) {
        try {
            parametros.clear();
            nomjasper = "inventario_itemsOrden.jasper";
            titulo = "ESTADO DE INVENTARIO & VENTAS";
            parametros.put("inicio", new java.sql.Date(fecha_inicio.getTime()));
            parametros.put("fin2", new java.sql.Date(fecha_final.getTime()));
            Calendar fecha = Calendar.getInstance();
            fecha.setTime(fecha_final);
            fecha.add(Calendar.DAY_OF_YEAR, 1);
            parametros.put("fin", new java.sql.Date(fecha.getTime().getTime()));
//            URL rul = new URL("" + getClass().getResource("/Informes/"));
//            parametros.put("SUBREPORT_DIR", rul.toURI().toASCIIString());
//            System.out.println("...Directorio reportes:::[" + parametros.get("SUBREPORT_DIR") + "]");
            mostrarReporte();

        } catch (Exception e) {
        }
    }

    public void ventas_gral(Date fecha_inicio, Date fecha_final) {
        try {
            parametros.clear();
            nomjasper = "ventas_gral.jasper";
            titulo = "INFORME DE VENTAS";
            parametros.put("inicio", new java.sql.Timestamp(fecha_inicio.getTime()));
            parametros.put("fin", new java.sql.Timestamp(fecha_final.getTime()));
//            Calendar fecha = Calendar.getInstance();
//            fecha.setTime(fecha_final);
//            fecha.add(Calendar.DAY_OF_YEAR, 1);
//            parametros.put("fin", new java.sql.Date(fecha.getTime().getTime()));
            URL rul = new URL("" + getClass().getResource("/informes/"));
            parametros.put("SUBREPORT_DIR", rul.toURI().toASCIIString());
            System.out.println("...Directorio reportes:::[" + parametros.get("SUBREPORT_DIR") + "]");
            mostrarReporte();

        } catch (Exception e) {
            Util.error("Error al visualizar las ventas..." + e.toString());
        }
    }

    public void ventas_productos_estadisticas(Date fecha_inicio, Date fecha_final) {
        try {
            parametros.clear();
            nomjasper = "ventas_productos_estadisticas.jasper";//reemplazado
            nomjasper = "ventas_productos_categoria.jasper";
            titulo = "ESTADO DE INVENTARIO";
            parametros.put("inicio", new java.sql.Date(fecha_inicio.getTime()));
            parametros.put("fin2", new java.sql.Date(fecha_final.getTime()));
            Calendar fecha = Calendar.getInstance();
            fecha.setTime(fecha_final);
            fecha.add(Calendar.DAY_OF_YEAR, 1);
            parametros.put("fin", new java.sql.Date(fecha.getTime().getTime()));
            mostrarReporte();

        } catch (Exception e) {
        }
    }

    public void top_rankin_productos(int top, Date fecha_inicio, Date fecha_final) {
        try {
            parametros.clear();
            nomjasper = "estadistica2.jasper";
            titulo = "Productos mas vendidos";
            parametros.put("top", top);
            parametros.put("finicio", new java.sql.Timestamp(Util.setHora(fecha_inicio, 0, 0, 0).getTime()));
            parametros.put("fin", new java.sql.Timestamp(Util.setHora(fecha_final, 23, 59, 59).getTime()));
//            Calendar fecha = Calendar.getInstance();
//            fecha.setTime(fecha_final);
//            fecha.add(Calendar.DAY_OF_YEAR, 1);
//            parametros.put("fin", new java.sql.Date(fecha.getTime().getTime()));
            mostrarReporte();

        } catch (Exception e) {
        }
    }

    public void top_rankin_productos_utilidad(int top, Date fecha_inicio, Date fecha_final) {
        try {
            parametros.clear();
            nomjasper = "estadistica1.jasper";
            titulo = "Productos mas vendidos";
            parametros.put("top", top);
            parametros.put("finicio", new java.sql.Timestamp(Util.setHora(fecha_inicio, 0, 0, 0).getTime()));
            parametros.put("fin", new java.sql.Timestamp(Util.setHora(fecha_final, 23, 59, 59).getTime()));
//            Calendar fecha = Calendar.getInstance();
//            fecha.setTime(fecha_final);
//            fecha.add(Calendar.DAY_OF_YEAR, 1);
//            parametros.put("fin", new java.sql.Date(fecha.getTime().getTime()));
            mostrarReporte();

        } catch (Exception e) {
        }
    }

    public void ventas_productos_consumo(Date fecha_inicio, Date fecha_final) {
        try {
            parametros.clear();
            nomjasper = "Informe_consumo.jasper";
            titulo = "ESTADO DE INVENTARIO";
            parametros.put("inicio", new java.sql.Date(Util.setHora(fecha_inicio, 0, 0, 0).getTime()));
            parametros.put("fin2", new java.sql.Date(Util.setHora(fecha_final, 23, 59, 59).getTime()));
            Calendar fecha = Calendar.getInstance();
            fecha.setTime(fecha_final);
            fecha.add(Calendar.DAY_OF_YEAR, 1);
            parametros.put("fin", new java.sql.Date(fecha.getTime().getTime()));
            mostrarReporte();

        } catch (Exception e) {
        }
    }

    public void mostrar_inventario(String categoria) {
        try {
            if (!categoria.isEmpty()) {

                //mostrando el reporte
                parametros.clear();
                nomjasper = "inventario_items_Categoria.jasper";
                titulo = "ESTADO DE INVENTARIO";
                parametros.put("categoria", categoria);
                mostrarReporte();
            }

        } catch (Exception e) {
        }
    }

    public void imprimir_Estadisticas() {
        try {
            System.out.println("\n\nPreparando los parametros reporte indice r firmas:");
            parametros.clear();

            nomjasper = "inventario.jasper";

            titulo = "ESTADO DE SERVICIOS";

//            String url=getClass().getResource("/informes/").getPath().replaceAll("%20", " ").substring(1);
//            url=url.replaceAll(" /".substring(1), "\\");
//            URL rul = new URL("" + getClass().getResource("/informes/"));
//            parametros.put("SUBREPORT_DIR", rul.toURI().toASCIIString());
//            System.out.println("...Directorio reportes:::[" + parametros.get("SUBREPORT_DIR") + "]");
            mostrarReporte();

        } catch (Exception e) {
        }
    }

    public void mostrarReporte() {
        try {
            new Visualizar2().start();
//            new Visualizar().execute();
//            System.out.println("\n1.-proceso de vista del reporte");
//            in = this.getClass().getResource(nomjasper);
//            System.out.println("\t2.-Mostrando el reporte..." + in.getPath());
//            repor = (JasperReport) JRLoader.loadObject(in);
//            if (repor != null) {
//                System.out.println("\t3.-se cargo correctamente el reporte");
//                re = JasperFillManager.fillReport(repor, parametros, con);
//
//                System.out.println("\t4.- se lleno correctamente los parametros..");
//
//                if (re.getPages().isEmpty()) {
//                    Util.mostrarMensaje(new JLabel(), "El informe no contiene resultados...");
//                    JOptionPane.showMessageDialog(null, "<html><b><a color='red'>El informe no contiene resultados...</a></b></html>");
//                } else {
//
//                    JRViewer reporte = new JRViewer(re);
//
//                    Visor_Reporte visor = new Visor_Reporte(reporte);
////                int op = JOptionPane.showConfirmDialog(null, "Desea ver una vista preliminar?", "Vistra preliminar", JOptionPane.YES_NO_OPTION);
////                if (op == 0) {
////                    JasperViewer jv = new JasperViewer(re, false);
////                    jv.setLocationRelativeTo(null);
////                    jv.setTitle(titulo.isEmpty() ? "Vista preliminar" : titulo);
////                    jv.setFitPageZoomRatio();
////                    jv.setFitWidthZoomRatio();
////                    jv.setVisible(true);
////                    jv.toFront();
////                }
////                JasperPrintManager.printReport(re, true);
//                }
//
//            } else {
//                Util.mostrarMensaje_Tray("No se pudo abrir el archivo del reporte...");
//            }

        } catch (Exception E) {
            System.out.println("\nError al mostrar el jasper... ");
            System.out.println("\n: " + E.toString());
//            E.printStackTrace();
        }
    }

    public class Visualizar2 extends Thread {

        @Override
        public void run() {
            try {
                Util.mostrarMensaje_Tray("Procesando el reporte...");
                System.out.println("\n1.-proceso de vista del reporte");
                in = this.getClass().getResource(nomjasper);
                System.out.println("\t2.-Mostrando el reporte..." + in.getPath());
                repor = (JasperReport) JRLoader.loadObject(in);
                if (repor != null) {
                    System.out.println("\t3.-Se abrió el reporte:" + nomjasper + " correctamente");

                    re = JasperFillManager.fillReport(repor, parametros, con);
//                    re = JasperFillManager.fillReport(repor, parametros);
                    System.out.println("\t4.- se llenó los parametros del reporte..");

                    if (re.getPages().isEmpty()) {
                        Util.mostrarMensaje_Tray("El informe no contiene resultados...", DesktopNotify.INFORMATION);
                        JOptionPane.showMessageDialog(null, "<html><b><a color='red'>El informe no contiene resultados...</a></b></html>");
                    } else {
                        for(int i=1;i<=COPIAS;i++){
                            re.addPage((JRPrintPage) re.getPages().get(0));
                        }
                        COPIAS=0;
                        JRViewer reporte = new JRViewer(re);

                        Visor_Reporte visor = new Visor_Reporte(reporte);
//                int op = JOptionPane.showConfirmDialog(null, "Desea ver una vista preliminar?", "Vistra preliminar", JOptionPane.YES_NO_OPTION);
//                if (op == 0) {
//                    JasperViewer jv = new JasperViewer(re, false);
//                    jv.setLocationRelativeTo(null);
//                    jv.setTitle(titulo.isEmpty() ? "Vista preliminar" : titulo);
//                    jv.setFitPageZoomRatio();
//                    jv.setFitWidthZoomRatio();
//                    jv.setVisible(true);
//                    jv.toFront();
//                }
//                JasperPrintManager.printReport(re, true);
                    }

                } else {
                    Util.mostrarMensaje_Tray("No se pudo abrir el archivo del reporte...");
                }

            } catch (Exception E) {
                Util.error(E, "\nOcurrió un error inesperado al mostrar el reporte... " + E.toString());

            }
        }

    }

    public class Visualizar extends SwingWorker {

        public Visualizar() {
        }

        @Override
        protected Object doInBackground() throws Exception {
            try {
                Util.mostrarMensaje_Tray("Procesando el reporte...");
                System.out.println("\n1.-proceso de vista del reporte");
                in = this.getClass().getResource(nomjasper);
                System.out.println("\t2.-Mostrando el reporte..." + in.getPath());
                repor = (JasperReport) JRLoader.loadObject(in);
                if (repor != null) {
                    System.out.println("\t3.-se cargo correctamente el reporte");
                    re = JasperFillManager.fillReport(repor, parametros, con);

                    System.out.println("\t4.- se lleno correctamente los parametros..");

                    if (re.getPages().isEmpty()) {
                        Util.mostrarMensaje(new JLabel(), "El informe no contiene resultados...");
                        JOptionPane.showMessageDialog(null, "<html><b><a color='red'>El informe no contiene resultados...</a></b></html>");
                    } else {

                        JRViewer reporte = new JRViewer(re);

                        Visor_Reporte visor = new Visor_Reporte(reporte);
//                int op = JOptionPane.showConfirmDialog(null, "Desea ver una vista preliminar?", "Vistra preliminar", JOptionPane.YES_NO_OPTION);
//                if (op == 0) {
//                    JasperViewer jv = new JasperViewer(re, false);
//                    jv.setLocationRelativeTo(null);
//                    jv.setTitle(titulo.isEmpty() ? "Vista preliminar" : titulo);
//                    jv.setFitPageZoomRatio();
//                    jv.setFitWidthZoomRatio();
//                    jv.setVisible(true);
//                    jv.toFront();
//                }
//                JasperPrintManager.printReport(re, true);
                    }

                } else {
                    Util.mostrarMensaje_Tray("No se pudo abrir el archivo del reporte...");
                }

            } catch (Exception E) {
                System.out.println("\nError al mostrar el jasper... ");
                System.out.println("\n: " + E.toString());
//            E.printStackTrace();
            }
            return null;
        }

    }

    public void VerReporte() {
        try {
            if (getReporteImp() != null) {
//                try {
//                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
//                } catch (Exception e) {
//                }
                JasperViewer.viewReport(getReporteImp(), false);
                System.out.println(" jasper VER correctamente");
            } else {
                System.out.println(" error VER reporte");
            }
        } catch (Exception e) {
            System.out.println("View report error: " + e.toString());
//                System.exit(6);
        }
    }

    public void mostrarReporte2() {
        try {
            System.out.println("\n1.-proceso de vista del reporte");
            in = this.getClass().getResource(nomjasper);
            System.out.println("\t2.-Mostrando el reporte..." + in.getPath());
            repor = (JasperReport) JRLoader.loadObject(in);
            System.out.println("\t3.-se cargo correctamente el reporte");
            re = JasperFillManager.fillReport(repor, parametros, con);
            System.out.println("\t4.- se lleno correctamente los parametros..");
//            System.out.println("\tSQL: " + repor.getQuery().getText());
            //JRViewer jrv = new JRViewer(re);
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                System.out.println("skin defecto: " + UIManager.getSystemLookAndFeelClassName());
//                        UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");
            } catch (Exception e) {
            }

//            UIManager.setLookAndFeel(JNotaria.getLookanfeel());
            int op = JOptionPane.showConfirmDialog(null, "Desea ver una vista preliminar?", "Vistra preliminar", JOptionPane.YES_NO_OPTION);
            if (op == 0) {
                JasperViewer jv = new JasperViewer(re, false);

                jv.setLocationRelativeTo(null);
//                jv.setSize(370, 600);
                jv.setTitle(titulo.isEmpty() ? "Vista preliminar" : titulo);
                jv.setFitPageZoomRatio();
                jv.setFitWidthZoomRatio();
//                jv.setAlwaysOnTop(true);
//                jv.toFront();
                jv.setVisible(true);
                jv.toFront();
            }
            JasperPrintManager.printReport(re, true);

        } catch (Exception E) {
            System.out.println("\nError al mostrar el reporte \nNo se encontraron parametros llamar al jasper ");
            System.out.println("\n: " + E.toString());
//            E.printStackTrace();
        }
    }

    /**
     * @return the ReporteImp
     */
    public JasperPrint getReporteImp() {
        return ReporteImp;
    }

    /**
     * @param ReporteImp the ReporteImp to set
     */
    public void setReporteImp(JasperPrint ReporteImp) {
        this.ReporteImp = ReporteImp;
    }

    public JasperPrint getHoja1() {
        return Hoja1;
    }

    public void setHoja1(JasperPrint Hoja1) {
        this.Hoja1 = Hoja1;
    }

    public JasperPrint getHoja2() {
        return Hoja2;
    }

    public void setHoja2(JasperPrint Hoja2) {
        this.Hoja2 = Hoja2;
    }
}
