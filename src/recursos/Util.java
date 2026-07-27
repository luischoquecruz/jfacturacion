/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package recursos;

import modulos.inicio.Main;
import ds.desktop.notify.DesktopNotify;
import ds.desktop.notify.NotifyTheme;

import java.awt.Color;
import java.awt.Component;
import java.awt.Image;
import java.awt.Point;
import java.awt.Robot;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JProgressBar;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableColumnModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import jcmouse.materialdesign.TextInput;
import org.jdesktop.swingx.JXTable;
import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;

/**
 *
 * @author PCFamily
 */
public class Util {

    public static Logger LOG;

    public static void crear_log() {
        FileHandler fileHandler;
        try {
            if (LOG == null) {
                LOG = Logger.getLogger("jSaunaR_log");
                fileHandler = new FileHandler("log/" + Util.formato(Util.get_Fecha_Server(), 22) + ".log", false);
                LOG.addHandler(fileHandler);
                SimpleFormatter simpleFormatter = new SimpleFormatter();
                fileHandler.setFormatter(simpleFormatter);
                fileHandler.setLevel(Level.SEVERE);
            }
//            logger.info("Log to test");
        } catch (SecurityException e) {
            LOG.severe("Exception:" + e.getMessage());
            e.printStackTrace();
        } catch (IOException e) {
            LOG.severe("IO Exception:" + e.getMessage());
            e.printStackTrace();
        }
//        LOG.severe("Se ha iniciado el control de LOG ");
    }

    public static int get_Id(PreparedStatement ps) {
        int ret = -1;
        try {
            ResultSet rs = ps.getGeneratedKeys();
            while (rs.next()) {
                ret = rs.getInt(1);
                log("---------------- Clave generada = " + ret);

            }
        } catch (Exception e) {
            error("error al extraer indice generado al insertar una tupla..." + e.toString());
        }
        return ret;
    }

    public static void log(String msg) {
        try {
            System.out.println(formato(Calendar.getInstance().getTime(), 19) + " ---> " + msg);
        } catch (Exception e) {
            System.out.println("Error al mostrar log:" + e.toString());
        }
    }

    public static void error(Exception ex, String msg) {
        try {
            msg = msg + " : " + ex.toString();

            System.err.println(formato(Calendar.getInstance().getTime(), 19) + " ---> " + msg);

            ex.printStackTrace();

            DesktopNotify.setDefaultTheme(NotifyTheme.Dark);
            DesktopNotify.showDesktopMessage("E.G.I. Error interno...", formato(Calendar.getInstance().getTime(), 19) + " ---> " + msg, DesktopNotify.FAIL, 6000L);

            if (LOG == null) {
                crear_log();
            }
            LOG.severe(formato(Calendar.getInstance().getTime(), 19) + "  - " + msg);
            LOG.severe("CAUSA: " + ex.getCause().toString());
        } catch (Exception e) {
            System.out.println("Error al mostrar log:" + e.toString());
        }
    }

    public static void error(String msg) {
        try {
            System.err.println(formato(Calendar.getInstance().getTime(), 19) + " ---> " + msg);
//            DesktopNotify.setDefaultTheme(NotifyTheme.Dark);
//            DesktopNotify.showDesktopMessage("E.G.I. Error interno...", formato(Calendar.getInstance().getTime(), 19) + " ---> " + msg, DesktopNotify.FAIL, 6000L);

        } catch (Exception e) {
            System.out.println("Error al mostrar log:" + e.toString());
        }
    }

    public static String formato(Date s, int index) {
        String formato[] = new String[]{
            "dd/MM/yyyy", //0
            "dd MMMMM yyyy", //1
            "dd.MM.yy", //2
            "MM/dd/yy", //3
            "yyyy.MM.dd G 'at' hh:mm:ss z", //4
            "EEE, MMM d, ''yy", //5
            "hh:mm aa", //6
            "H:mm", //7
            "K:mm a,z", //8
            "yyyy.MMMMM.dd GGG hh:mm aaa", //9
            "yyyy-MM-dd hh:mm",//10
            "EEEE dd 'de' MMMM 'del' yyyy",//11
            "dd/MM/yyyy H:mm:ss",//12
            "yyyy-MM-dd",//13
            "dd/MM/yyyy hh:mm:ss aaa",//14
            "EEEEE",//15
            "d 'de' MMMMM 'del' yyyy", //16
            "yyyy-MM-dd h:m aaa",//17
            "hh:mm", //18
            "hh:mm:sss",//19
            "hh:mm:ss aa", //20
            "HH:mm", //21
            "dd_MM_yyyy hhmmss",//24
        };
        SimpleDateFormat formatter = new SimpleDateFormat(formato[index]);
        try {
            String dateString = formatter.format(s);
            return dateString;
        } catch (IllegalArgumentException iae) {
            log(":: Error al poner formato  " + iae.toString());
            return s.toString();
        }
    }

    public static String formato(int index) {
        Date s = Calendar.getInstance().getTime();
        String formato[] = new String[]{
            "dd/MM/yyyy", //0
            "dd MMMMM yyyy", //1
            "dd.MM.yy", //2
            "MM/dd/yy", //3
            "yyyy.MM.dd G 'at' hh:mm:ss z", //4
            "EEE, MMM d, ''yy", //5
            "hh:mm aa", //6
            "H:mm", //7
            "K:mm a,z", //8
            "yyyy.MMMMM.dd GGG hh:mm aaa", //9
            "yyyy-MM-dd hh:mm",//10
            "EEEE dd 'de' MMMM 'del' yyyy",//11
            "dd/MM/yyyy H:mm:ss",//12
            "yyyy-MM-dd",//13
            "dd/MM/yyyy hh:mm:ss aaa",//14
            "EEEEE",//15
            "d 'de' MMMMM 'del' yyyy", //16
            "yyyy-MM-dd h:m aaa",//17
            "hh:mm", //18
            "hh:mm:sss",//19
            "hh:mm:ss aa", //20
            "HH:mm", //21
        };
        SimpleDateFormat formatter = new SimpleDateFormat(formato[index]);
        try {
            String dateString = formatter.format(s);
            return dateString;
        } catch (IllegalArgumentException iae) {
            log(":: Error al poner formato  " + iae.toString());
            return s.toString();
        }
    }

    public static void limpiar(JTable t) {
        try {
            log("------------------------LIMPIANDO LA TABLA -----------------------------");
            DefaultTableModel modelo = (DefaultTableModel) t.getModel();
            for (int i = modelo.getRowCount(); i > 0; i--) {
                modelo.removeRow(modelo.getRowCount() - 1);
            }
//            t.updateUI();
//            t.repaint();
//            t.revalidate();
//            t.doLayout();
        } catch (Exception e) {
            log("Error al limpiar tabla..." + e.toString());
        }
    }

    public static void limpiar(JTable t, int filas) {
        try {
            log("------------------------LIMPIANDO LA TABLA -----------------------------");
            DefaultTableModel modelo = (DefaultTableModel) t.getModel();
//            for (int i = modelo.getRowCount(); i > 0; i--) {
//                modelo.removeRow(modelo.getRowCount() - 1);
//            }
            modelo.setRowCount(filas);
//            t.updateUI();
//            t.repaint();
//            t.revalidate();
//            t.doLayout();
        } catch (Exception e) {
            log("Error al limpiar tabla..." + e.toString());
        }
    }

    public static void agregar(JTable t, Object[] datos) {
        try {
//            Util.log(":::::::::::::::::::  Agregando a la tabla: " + datos.toString());
            DefaultTableModel modelo = (DefaultTableModel) t.getModel();
//            modelo.setRowCount(modelo.getRowCount()+1);
            modelo.addRow(datos);
//            t.updateUI();
//            t.repaint();
//            t.revalidate();
        } catch (Exception e) {
            log("Error al agregar filas a la tabla..." + e.toString());
        }
    }

    public static void agregar(JTable t, Object[] datos, int fila) {
        try {
//            Util.log(":::::::::::::::::::  Agregando a la tabla: " + datos.toString());
            DefaultTableModel modelo = (DefaultTableModel) t.getModel();
//            modelo.setRowCount(modelo.getRowCount()+1);
            for (int i = 0; i < datos.length; i++) {
                modelo.setValueAt(datos[i], fila, i);
            }
//            modelo.addRow(datos);
//            t.updateUI();
//            t.repaint();
//            t.revalidate();
        } catch (Exception e) {
            log("Error al agregar filas a la tabla..." + e.toString());
        }
    }

    public static void ajustar(JTable t) {
        for (int j = 0; j < t.getColumnCount(); j++) {
            t.getColumnModel().getColumn(j).sizeWidthToFit();
        }
        t.revalidate();
    }

    public static void dimensionar(JTable t, int columna, int ancho_min, int ancho_max) {
        try {
            t.getColumnModel().getColumn(columna).setMinWidth(ancho_min);
            t.getColumnModel().getColumn(columna).setMaxWidth(ancho_max);
//            t.getColumnModel().getColumn(columna).setPreferredWidth(ancho_min);
            t.getColumnModel().getColumn(columna).sizeWidthToFit();
        } catch (Exception e) {
            log("Error al redimensionar la tabla..." + e.toString());
        }
    }

    public static void packColumn(JTable table, int vColIndex, int margin) {

        TableModel model = table.getModel();
        DefaultTableColumnModel colModel = (DefaultTableColumnModel) table.getColumnModel();
        TableColumn col = colModel.getColumn(vColIndex);

        int width = 0;

        // Get width of column header         
        TableCellRenderer renderer = col.getHeaderRenderer();
        if (renderer == null) {
            renderer = table.getTableHeader().getDefaultRenderer();
        }
        Component comp = renderer.getTableCellRendererComponent(
                table, col.getHeaderValue(), false, false, 0, 0);

        width = comp.getPreferredSize().width;

        // Get maximum width of column data         
        for (int r = 0; r < table.getRowCount(); r++) {

            renderer = table.getCellRenderer(r, vColIndex);
            comp = renderer.getTableCellRendererComponent(
                    table, table.getValueAt(r, vColIndex), false,
                    false, r, vColIndex);
            width = Math.max(width, comp.getPreferredSize().width);
        }

        // Add margin 
        width += 2 * margin;
        // Set the width         
        col.setPreferredWidth(width);
    }

    //----------------------------------------------------------------------
    public static Date get_Fecha_Server() {
        Date ret = null;
        String sql = "select LOCALTIMESTAMP  as fecha";
        EntityManager em = Main.crear_Entidad();
        try {
            Query q = em.createNativeQuery(sql);
            ret = (Date) q.getSingleResult();
            Util.log("\t " + q.toString());
            Util.log("\t\t..... obteniendo fecha del servidor... " + ret);

        } catch (Exception e) {
            error(e, "** Error SQL al obtener fecha del servidor... " + e.toString());
        }
        em.close();
        return ret;
    }

    //obtiene la secuencia actual 
    public static Long get_Secuencia(String nombre_secuencia) {
        Long ret = -1L;
        EntityManager em = Main.crear_Entidad();
        try {
            String sql = "select last_value from " + nombre_secuencia;
            Query q = em.createNativeQuery(sql);
            ret = (Long) q.getSingleResult();

            Util.log("" + nombre_secuencia + " = " + ret.intValue());

        } catch (Exception e) {
            error("Error al get secuencia .." + e.toString());
        }
        em.close();
        return ret;
    }

    public static void actualizar_Secuencia(String tabla, String numero) {
        EntityManager em = Main.crear_Entidad();
        try {
            String sql = "ALTER SEQUENCE " + tabla + " RESTART WITH " + numero + " start " + numero;
            Query q = em.createNativeQuery(sql);
            em.getTransaction().begin();
            if (q.executeUpdate() != 0) {
                log("   (SECUENCIA) actualizando la secuencia " + tabla + " a numero " + numero);
            } else {
                error("******no se pudo actualizar la secuencia " + tabla);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            error("Error al actualizar la secuencia " + tabla + " " + e.toString());
        }
        em.close();

    }

    //verifica la correlacion del numero que se genera en la tabla de los indices
    //ajusta la SECUENCIA en caso de que no haya correlacion
    public static Long siguiente_indice(String secuencia) {
        Long ret = 0L;
        EntityManager em = Main.crear_Entidad();
        try {
            String sql = "select nextval('" + secuencia + "') as siguiente";
            Query q = em.createNativeQuery(sql);
            em.getTransaction().begin();
            ret = (Long) q.getSingleResult();
            em.getTransaction().commit();
        } catch (Exception e) {
            error(" ***** Error al obtener la secuencia " + secuencia + " " + e.toString());
        }
        em.close();
        return ret;
    }

    public static void log_GUI(String mensaje) {
        try {
//            JOptionPane.showMessageDialog(null, mensaje, "*****  E.G.I. Mensaje ******", JOptionPane.WARNING_MESSAGE);
            DesktopNotify.setDefaultTheme(NotifyTheme.Light);
            DesktopNotify.showDesktopMessage(" Log :::: E.G.I.:::: ", mensaje, DesktopNotify.SUCCESS, 9000L);
        } catch (Exception e) {
        }
    }

    public static String get_Arquitectura_SO() {
        String ret = "";
        try {
            String arch = System.getenv("PROCESSOR_ARCHITECTURE");
            String wow64Arch = System.getenv("PROCESSOR_ARCHITEW6432");

            String realArch = arch.endsWith("64")
                    || wow64Arch != null && wow64Arch.endsWith("64")
                    ? "64" : "32";
            ret = realArch;
        } catch (Exception e) {
            log("Error al get arquitectura so..." + e.toString());
        }
        return ret;
    }

    public static void mostrarError(final JComponent componente, final String mensaje, Icon icono) {
        try {
            //muestra un mensaje durante 6 segundos
//            if (Util.get_Arquitectura_SO().equalsIgnoreCase("64")) {
            DesktopNotify.setDefaultTheme(NotifyTheme.Light);
            DesktopNotify.showDesktopMessage("E.G.I. ", mensaje, DesktopNotify.ERROR, 9000L);

            final String tip = componente.getToolTipText();
            componente.setToolTipText(Util.Html(mensaje, Color.RED, false, false));

            class Tarea extends SwingWorker {

                @Override
                protected Object doInBackground() {
                    Color fondo = componente.getBackground();
                    try {

                        for (int i = 1; i < 2; i++) {
//                            mover.mouseMove(componente.getLocationOnScreen().x + 5, componente.getLocationOnScreen().y + 9);
                            componente.setBackground(i % 2 == 0 ? fondo : Color.red);
                            Thread.sleep(900);
                        }
                    } catch (Exception e) {
                        System.out.println("Error al poner el error... " + e.toString());
                    }
                    componente.setBackground(fondo);
                    componente.setToolTipText(tip);
                    try {
                        seleccionar2(componente);
                    } catch (Exception e) {
                    }
                    return null;
                }
            }
            new Tarea().execute();
//            }
        } catch (Exception e) {
            System.out.println("Error al poner el error... " + e.toString());
        }
    }

    public static void mover_cursor_hacer_clic(final JComponent componente) {
        try {
//            Robot mover = new Robot();
//            mover.mouseMove(componente.getLocationOnScreen().x + 5, componente.getLocationOnScreen().y + 9);
//            mover.wait(100);
//            mover.keyRelease(KeyEvent.CTRL_DOWN_MASK);
//            mover.mouseRelease(0);

//           jTable1.changeSelection(0, 0, false, false);
            if (!componente.isShowing()) {
                return;
            }
            Thread.sleep(5);
            Point p = componente.getLocationOnScreen();
//            Point punto = componente.getLocation();
            Robot r = new Robot();

            r.mouseMove(p.x, p.y);
            r.mouseMove(p.x + componente.getWidth() / 2, p.y + componente.getHeight() / 3);
            Util.seleccionar2(componente);
            r.delay(40);

            r.mousePress(InputEvent.BUTTON1_MASK);
            r.mouseRelease(InputEvent.BUTTON1_MASK);

//            r.keyPress(KeyEvent.VK_ENTER);
//            r.keyRelease(KeyEvent.VK_ENTER);
//            r.mouseMove(mouse.x, mouse.y);
        } catch (Exception e) {
            Util.error(e, "Error al hacer clic");
        }
    }

    public static void mostrarMensaje_Tray(final String mensaje) {
        try {
//            final JComponent componente = new JLabel();
            //muestra un mensaje durante 6 segundos
//            if (Util.get_Arquitectura_SO().equalsIgnoreCase("64")) {  
            SwingWorker tarea = new SwingWorker() {
                @Override
                protected Object doInBackground() throws Exception {
                    try {
                        DesktopNotify.setDefaultTheme(NotifyTheme.Light);
                        DesktopNotify.showDesktopMessage("E.G.I. ", mensaje, DesktopNotify.INFORMATION, 9000L);
//                        TrayIcon trayIcon = null;
//                        final SystemTray tray = SystemTray.getSystemTray();
//                        try {
//                            trayIcon = new TrayIcon(new javax.swing.ImageIcon(componente.getClass().getResource("/recursos/img/spinner.gif")).getImage());
//                            tray.add(trayIcon);
//                            trayIcon.displayMessage("E.G.I.", mensaje, TrayIcon.MessageType.INFO);
//                        } catch (Exception e) {
//                            log("Error al mostrar tray..." + e.toString());
//                        }
//                        Thread.sleep(4500);
//                        if (trayIcon != null) {
//                            tray.remove(trayIcon);
//                        }
                    } catch (Exception e) {
                        System.out.println("Error al poner el error... " + e.toString());
                    }
                    return null;
                }
            };
//            class Tarea extends SwingWorker {
//
//                @Override
//                protected Object doInBackground() {
//                    try {
//                        DesktopNotify.setDefaultTheme(NotifyTheme.Light);
//                        DesktopNotify.showDesktopMessage("E.G.I. ", mensaje, DesktopNotify.INFORMATION, 9000L);
////                        TrayIcon trayIcon = null;
////                        final SystemTray tray = SystemTray.getSystemTray();
////                        try {
////                            trayIcon = new TrayIcon(new javax.swing.ImageIcon(componente.getClass().getResource("/recursos/img/spinner.gif")).getImage());
////                            tray.add(trayIcon);
////                            trayIcon.displayMessage("E.G.I.", mensaje, TrayIcon.MessageType.INFO);
////                        } catch (Exception e) {
////                            log("Error al mostrar tray..." + e.toString());
////                        }
////                        Thread.sleep(4500);
////                        if (trayIcon != null) {
////                            tray.remove(trayIcon);
////                        }
//                    } catch (Exception e) {
//                        System.out.println("Error al poner el error... " + e.toString());
//                    }
//                    return null;
//                }
//            }
//            Tarea mitar = new Tarea();
            tarea.run();
//            }
        } catch (Exception e) {
            System.out.println("Error al poner el error... " + e.toString());
        }
    }

    public static void mostrarMensaje_Tray(final String mensaje, int opcion) {
        try {
//            final JComponent componente = new JLabel();
            //muestra un mensaje durante 6 segundos
//            if (Util.get_Arquitectura_SO().equalsIgnoreCase("64")) {         
            class Tarea extends SwingWorker {

                @Override
                protected Object doInBackground() {
                    try {
                        DesktopNotify.setDefaultTheme(NotifyTheme.Light);
                        DesktopNotify.showDesktopMessage("E.G.I. ", mensaje, opcion, 8000L);
//                        TrayIcon trayIcon = null;
//                        final SystemTray tray = SystemTray.getSystemTray();
//                        try {
//                            trayIcon = new TrayIcon(new javax.swing.ImageIcon(componente.getClass().getResource("/recursos/img/spinner.gif")).getImage());
//                            tray.add(trayIcon);
//                            trayIcon.displayMessage("E.G.I.", mensaje, TrayIcon.MessageType.INFO);
//                        } catch (Exception e) {
//                            log("Error al mostrar tray..." + e.toString());
//                        }
//                        Thread.sleep(4500);
//                        if (trayIcon != null) {
//                            tray.remove(trayIcon);
//                        }
                    } catch (Exception e) {
                        System.out.println("Error al poner el error... " + e.toString());
                        e.printStackTrace();
                    }
                    return null;
                }
            }
            Tarea mitar = new Tarea();
            mitar.doInBackground();
//            }
        } catch (Exception e) {
            System.out.println("Error al poner el error... " + e.toString());
        }
    }

    public static void mostrarMensaje(final JComponent componente, final String mensaje) {
        try {
            //muestra un mensaje durante 6 segundos
//            if (Util.get_Arquitectura_SO().equalsIgnoreCase("64")) {         
            class Tarea extends SwingWorker {

                @Override
                protected Object doInBackground() {
                    try {
                        TrayIcon trayIcon = null;
                        final SystemTray tray = SystemTray.getSystemTray();
                        try {
                            trayIcon = new TrayIcon(new javax.swing.ImageIcon(componente.getClass().getResource("/recursos/img/spinner.gif")).getImage());
                            tray.add(trayIcon);
                            trayIcon.displayMessage("E.G.I.", mensaje, TrayIcon.MessageType.INFO);
                        } catch (Exception e) {
                            log("Error al mostrar tray..." + e.toString());
                        }
                        Thread.sleep(4500);
                        if (trayIcon != null) {
                            tray.remove(trayIcon);
                        }
                    } catch (Exception e) {
                        System.out.println("Error al poner el error... " + e.toString());
                    }
                    return null;
                }
            }
            Tarea mitar = new Tarea();
            mitar.execute();
//            }
        } catch (Exception e) {
            System.out.println("Error al poner el error... " + e.toString());
        }
    }

    public static void mostrarMensaje(final JComponent componente, final String mensaje, int seg) {
        try {
            //muestra un mensaje durante 6 segundos
//            if (Util.get_Arquitectura_SO().equalsIgnoreCase("64")) {         
            class Tarea extends SwingWorker {

                @Override
                protected Object doInBackground() {
                    try {
                        TrayIcon trayIcon = null;
                        final SystemTray tray = SystemTray.getSystemTray();
                        try {
                            trayIcon = new TrayIcon(new javax.swing.ImageIcon(componente.getClass().getResource("com/egi/santiago/recursos/img/spinner.gif")).getImage());
                            tray.add(trayIcon);
                            trayIcon.displayMessage("E.G.I.", mensaje, TrayIcon.MessageType.INFO);
                        } catch (Exception e) {
                            log("Error al mostrar tray..." + e.toString());
                        }
                        //espera 5 segundos para ocultar y eliminar el mensaje de la bandeja
                        if (seg > 0) {
                            Thread.sleep(seg > 0 ? seg * 1000 : 5000);
                        }
                        if (trayIcon != null) {
                            tray.remove(trayIcon);
                        }
                    } catch (Exception e) {
                        System.out.println("Error al poner el error... " + e.toString());
                    }
                    return null;
                }
            }
            Tarea mitar = new Tarea();
            mitar.execute();
//            }
        } catch (Exception e) {
            System.out.println("Error al poner el error... " + e.toString());
        }
    }

    public static void colocar_Icono(final JFrame componente) {
        try {
            java.net.URL imgURL = componente.getClass().getResource("/recursos/img/logo/brakel.png");
            if (imgURL != null) {
                componente.setIconImage(new ImageIcon(imgURL).getImage());
            }
        } catch (Exception e) {
            System.err.println("Error al poner el error... " + e.toString());
        }
    }

    public static void colocar_Icono(final java.awt.Window componente) {
        try {
            java.net.URL imgURL = componente.getClass().getResource("/recursos/img/logo/brakel.png");
            if (imgURL != null) {
                componente.setIconImage(new ImageIcon(imgURL).getImage());
            }
        } catch (Exception e) {
            System.out.println("Error al poner el error... " + e.toString());
        }
    }

    public static String Abreviado(String departamento) {
        String ret = departamento.toUpperCase();
        try {
            Map departamentos = new HashMap();

            departamentos.put("CHUQUISACA", "CH");
            departamentos.put("POTOSI", "PT");
            departamentos.put("TARIJA", "TJ");
            departamentos.put("ORURO", "OR");
            departamentos.put("LA PAZ", "LP");
            departamentos.put("COCHABAMBA", "CB");
            departamentos.put("SANTA CRUZ", "SC");
            departamentos.put("BENI", "BE");
            departamentos.put("PANDO", "PA");

            ret = departamentos.get(departamento).toString();

        } catch (Exception e) {
            log(":: Error al extraer la abreviatura departamentos " + e.toString());
            ret = departamento.toUpperCase();
        }
        return ret;
    }

    public static String Mes(String Numero_Mes) {
        String ret = Numero_Mes;
        try {
            Map meses = new HashMap();

            meses.put("0", "ENERO");
            meses.put("1", "FEBRERO");
            meses.put("2", "MARZO");
            meses.put("3", "ABRIL");
            meses.put("4", "MAYO");
            meses.put("5", "JUNIO");
            meses.put("6", "JULIO");
            meses.put("7", "AGOSTO");
            meses.put("8", "SEPTIEMBRE");
            meses.put("9", "OCTUBRE");
            meses.put("10", "NOVIEMBRE");
            meses.put("11", "DICIEMBRE");

            ret = meses.get(Numero_Mes) + "";
            log("buscando mes(" + Numero_Mes + "):" + ret);
        } catch (Exception e) {
            log(":: Error al extraer la abreviatura departamentos " + e.toString());
        }
        return ret;
    }

    //1 lunes -7 domingo
    public static String Dia_Semana(String Numero_Semana) {
        String ret = Numero_Semana;
        try {
            Map dias = new HashMap();

            dias.put("1", "LUNES");
            dias.put("2", "MARTES");
            dias.put("3", "MIERCOLES");
            dias.put("4", "JUEVES");
            dias.put("5", "VIERNES");
            dias.put("6", "SABADO");
            dias.put("7", "DOMINGO");

            ret = dias.get(Numero_Semana) + "";

        } catch (Exception e) {
            log(":: Error al extraer la abreviatura departamentos " + e.toString());
        }
        return ret;
    }
//
    //-----------------------------------------------------------------------

    public static Date fecha() {
        return Calendar.getInstance().getTime();
    }

    public static Date fecha_add(int cantidad_dias) {
        Calendar cale = Calendar.getInstance();
        cale.add(Calendar.DAY_OF_YEAR, cantidad_dias);
        return cale.getTime();
    }

    public static Date fecha_add(Date fecha, int cantidad_dias) {
        Calendar cale = Calendar.getInstance();
        cale.setTime(fecha);
        cale.add(Calendar.DAY_OF_YEAR, cantidad_dias);
        return cale.getTime();
    }

    public static Date fecha_add_Meses(Date fecha, int cantidad_meses) {
        Calendar cale = Calendar.getInstance();
        cale.setTime(fecha);
        cale.add(Calendar.MONTH, cantidad_meses);
        return cale.getTime();
    }

// agrega hora a la fecha 
    public static Date fecha_hora(Date fecha, String hora) {
        Date ret = fecha;
        Calendar cal = Calendar.getInstance();
        cal.setTime(ret);
        try {
            String[] h = hora.split(":");
            for (int i = 0; i < h.length; i++) {
                if (i == 0) {
                    cal.set(Calendar.HOUR_OF_DAY, Integer.valueOf(h[i]));
                } else if (i == 1) {
                    cal.set(Calendar.MINUTE, Integer.valueOf(h[i]));
                }
            }
            log("SET FECHAS... ini:" + formato(cal.getTime(), 12));
        } catch (Exception e) {
            log("Error al poner hora a la fecha a partir de un campo de texto..." + e.toString());
        }
        return cal.getTime();
    }

    public static Date setHora(Date fecha, int hora, int minuto, int segundo) {
        Calendar ca = Calendar.getInstance();
        try {
            ca.setTime(fecha);
            ca.set(Calendar.HOUR_OF_DAY, hora);
            ca.set(Calendar.MINUTE, minuto);
            ca.set(Calendar.SECOND, segundo);
            fecha = ca.getTime();

        } catch (Exception e) {
            log("Error al set hora fecha:");
        }
        return fecha;
    }

    public static Date agregarHora(Date fecha, int hora, int minuto) {
        Calendar ca = Calendar.getInstance();
        try {
            ca.setTime(fecha);
            ca.add(Calendar.HOUR, hora);
            ca.add(Calendar.MINUTE, minuto);
        } catch (Exception e) {
            log("Error al agregar hora fecha:");
        }
        return ca.getTime();
    }

    //convierte la diferencia de dos fechas en horas como numero
    public static Float DiferenciaHrs(Date fecha_a, Date fecha_b) {
        Float ret = 0f;

        try {
            ret = TimeUnit.MILLISECONDS.toMinutes(fecha_b.getTime() - fecha_a.getTime()) / 60f;
        } catch (Exception e) {
            log("Error al agregar hora fecha:");
        }
        Util.log("diferencia: " + ret + " horas");
        return ret;
    }

    public static int get_Hora(Date fecha) {
        Calendar ca = Calendar.getInstance();
        try {
            ca.setTime(fecha);
            return ca.get(Calendar.HOUR_OF_DAY);

        } catch (Exception e) {
            log("Error al get hora fecha:");
            return 0;
        }

    }

    public static int get_Minutos(Date fecha) {
        Calendar ca = Calendar.getInstance();
        try {
            ca.setTime(fecha);
            return ca.get(Calendar.MINUTE);

        } catch (Exception e) {
            log("Error al get minutos fecha:");
            return 0;
        }

    }

    public static String Espacios_Html(int cantidad) {
        String s = "&nbsp";
        for (int i = 0; i < cantidad; i++) {
            s += s;
        }
        return s;
    }

    public static String Html(String txt, Color color, boolean fondo, boolean tachado) {
        String r = txt;

        try {
            r = "<html><a  style='" + (fondo ? "background-" : "") + "color:" + new OperaColor(color.getRed(), color.getGreen(), color.getBlue()).getHex() + "; "
                    + (tachado ? (" text-decoration: line-through;") : "") + "'>"
                    + txt + "</a>"
                    + "</html>";
//            Util.log("\n color:"+r);
        } catch (Exception e) {
        }
        return r;
    }

    public static String Html(String txt, Color color, boolean fondo, boolean tachado, boolean negrita) {
        StringBuffer r = new StringBuffer();

        try {
            r.append("<html>");
            r.append("<a  style='");
            //agregar estilos
            if (fondo) {
                r.append("background-");
            }
            r.append("color:");
            r.append(new OperaColor(color.getRed(), color.getGreen(), color.getBlue()).getHex());
            r.append(";");
            if (tachado) {
                r.append(" text-decoration: line-through;");
            }
            r.append("'>");
            if (negrita) {
                r.append("<b>");
            }
            r.append(txt);
            if (negrita) {
                r.append("</b>");
            }
            r.append("</a>");
            r.append("</html>");

//            Util.log("\n color:"+r);
        } catch (Exception e) {
            r = new StringBuffer(txt);
        }
        return r.toString();
    }

    public static String Html(String txt, Color color, boolean fondo, boolean tachado, boolean negrita, int px) {
        StringBuffer r = new StringBuffer();

        try {
            r.append("<html>");
            r.append("<font size=" + px + ">");
            r.append("<a  style='");
            //agregar estilos
            if (fondo) {
                r.append("background-");
            }
            r.append("color:");
            r.append(new OperaColor(color.getRed(), color.getGreen(), color.getBlue()).getHex());
            r.append(";");
            if (tachado) {
                r.append(" text-decoration: line-through;");
            }
            r.append("'>");
            if (negrita) {
                r.append("<b>");
            }
            r.append(txt);
            if (negrita) {
                r.append("</b>");
            }
            r.append("</a>");
            r.append("</font>");
            r.append("</html>");

//            Util.log("\n color:"+r);
        } catch (Exception e) {
            r = new StringBuffer(txt);
        }
        return r.toString();
    }

    public static Calendar calendario() {
        return Calendar.getInstance();
    }

    public static byte[] serializartoByteArchivo1(File f) {
        byte[] r = null;
        try {
            System.out.println("\n******************************* Serializando Archivo \n" + f.getAbsolutePath());
            FileInputStream fis = new FileInputStream(f);
            //System.out.println(file.exists() + "!!");
            //InputStream in = resource.openStream();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            try {
                for (int readNum; (readNum = fis.read(buf)) != -1;) {
                    bos.write(buf, 0, readNum); //no doubt here is 0
                    //Writes len bytes from the specified byte array starting at offset off to this byte array output stream.
                    //System.out.println("read " + readNum + " bytes,");
                }
            } catch (Exception ex) {
                System.out.println("#Ocurrio un error al serializartoByteArchivo write  .. " + ex.toString());
            }
            r = bos.toByteArray();
        } catch (Exception e) {
            System.out.println("\n#Ocurrio un $$ error al serializartoByteArchivo  .. " + e.toString());
        }
        return r;
    }

    public static File importar_Archivo(String titulo, Filtro filtro, Component comp) {
        File ret = null;
        try {
            JFileChooser jFileChooser1 = new JFileChooser();
            jFileChooser1.setApproveButtonText("Importar");
            jFileChooser1.setMultiSelectionEnabled(false);
            jFileChooser1.setDialogTitle(titulo);
            jFileChooser1.setDialogType(JFileChooser.FILES_ONLY);
//            jFileChooser1.setFileFilter(filtro);
            jFileChooser1.addChoosableFileFilter(filtro);
            jFileChooser1.setFileHidingEnabled(true);
            jFileChooser1.setAcceptAllFileFilterUsed(false);
            String userHome = System.getProperty("user.home");
            jFileChooser1.setCurrentDirectory(new File(userHome));
            int returnVal = jFileChooser1.showOpenDialog(comp);
            if (returnVal == JFileChooser.APPROVE_OPTION) {
                ret = jFileChooser1.getSelectedFile();
            }
        } catch (Exception e) {
            Util.log("** error al importar archivo " + e.toString());
        }
        return ret;
    }

    public static String getExtension(File fichero) {
        return fichero.getName().substring(fichero.getName().lastIndexOf('.') + 1);
    }

    public static Image ConvertirImagen(byte[] bytes, String tipo) throws IOException {
        ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
        Iterator readers = ImageIO.getImageReadersByFormatName(tipo);
        ImageReader reader = (ImageReader) readers.next();
        Object source = bis;
        ImageInputStream iis = ImageIO.createImageInputStream(source);
        reader.setInput(iis, true);
        ImageReadParam param = reader.getDefaultReadParam();
        return reader.read(0, param);
    }

    public static List<String> sugerencia(String txt, String columna, String tabla) {
        List<String> ret = new ArrayList<>();
        EntityManager em = Main.crear_Entidad();
        try {
            if (txt == null) {
                return ret;
            }
            if (txt.isEmpty()) {
                return ret;
            }
            String sql = "SELECT distinct(upper(?)) AS ? from ?"
                    + " where upper(?) like '?%'"
                    + " order by ?  limit 5";
            Query pg = em.createNativeQuery(sql, String.class);

            pg.setParameter(1, columna);
            pg.setParameter(2, columna);
            pg.setParameter(3, tabla);
            pg.setParameter(4, columna);
            pg.setParameter(5, txt.toUpperCase());
            pg.setParameter(6, columna);

            ret = pg.getResultList();

        } catch (Exception e) {
            error("Error  sugerencia..." + e.toString());
        }
        em.close();
        return ret;
    }

    public static void Progreso(JProgressBar barra, Integer valor, Integer total, String txt) {
        try {
            if (total != null) {
                barra.setStringPainted(true);
                barra.setVisible(true);
                barra.setIndeterminate(false);
                barra.setMaximum(total);
                barra.setMinimum(0);
            }
            barra.setValue(valor);
            barra.setString(txt);
//            log("max:" + barra.getMaximum() + "  valor:" + barra.getValue());
        } catch (Exception e) {
            log("Error al poner el porcentaje...");
            barra.setVisible(false);
        }
    }

    public static void Progreso(JProgressBar barra, boolean inicio) {
        try {
            barra.setIndeterminate(inicio);
            barra.setVisible(inicio);
        } catch (Exception e) {
            Util.log("progresbar error:" + e.toString());
        }
    }
//------------------------------------------------------------------------------------------

    public static void seleccionar(JTextField componente) {

        try {
            componente.requestFocusInWindow();
            componente.setSelectionStart(0);
            componente.setSelectionEnd(500);
//            if (componente instanceof JTextField) {
//                ((JTextField) componente).setSelectionStart(0);
//                ((JTextField) componente).setSelectionEnd(100);
//            } else if (componente instanceof JTextArea) {
//                ((JTextArea) componente).setSelectionStart(0);
//                ((JTextArea) componente).setSelectionEnd(100);
//            } else if (componente instanceof JEditorPane) {
//                ((JEditorPane) componente).setSelectionStart(0);
//                ((JEditorPane) componente).setSelectionEnd(100);
//            } else if (componente instanceof JSpinner) {
//                ((JTextField) ((JSpinner) componente).getEditor()).setSelectionStart(0);
//                ((JTextField) ((JSpinner) componente).getEditor()).setSelectionEnd(100);
//            }
        } catch (Exception e) {
            Util.error("Error al seleccionar componente..." + e.toString());
        }
    }

    public static void seleccionar2(JComponent componente) {

        try {
            componente.requestFocusInWindow();
            componente.requestFocus();
//            componente.setSelectionStart(0);
//            componente.setSelectionEnd(100);
            if (componente instanceof JTextField) {
                ((JTextField) componente).setSelectionStart(0);
                ((JTextField) componente).setSelectionEnd(100);
            } else if (componente instanceof JTextArea) {
                ((JTextArea) componente).setSelectionStart(0);
                ((JTextArea) componente).setSelectionEnd(100);
            } else if (componente instanceof JEditorPane) {
                ((JEditorPane) componente).setSelectionStart(0);
                ((JEditorPane) componente).setSelectionEnd(100);
            } else if (componente instanceof JSpinner) {
                ((JTextField) ((JSpinner) componente.getComponent(0)).getEditor()).setSelectionStart(0);
                ((JTextField) ((JSpinner) componente.getComponent(0)).getEditor()).setSelectionEnd(100);
            } else if (componente instanceof TextInput) {
                ((JTextField) componente.getComponent(1)).setSelectionStart(0);;
                ((JTextField) componente.getComponent(1)).setSelectionEnd(100);
                ((JTextField) componente.getComponent(1)).requestFocus();
                ((JTextField) componente.getComponent(1)).requestFocusInWindow();

            }

        } catch (Exception e) {
            Util.error("Error al seleccionar Jcomponente..." + e.toString());
        }
    }

    public static void autorellenar(final JTextField textfield, String columna, String tabla, KeyEvent evt) {
        try {
            log("==============================================");
            int pos = textfield.getText().length();
            Object txt_sel = textfield.getSelectedText();
            try {
                if (txt_sel != null) {
                    log("TEXTO SEL:" + txt_sel);
                    pos = textfield.getText().indexOf(txt_sel.toString());
                }
            } catch (Exception e) {
            }
            String s = textfield.getText().substring(0, pos).toUpperCase();
            log("TEXTO IN:" + s + "--pos:" + pos + "--- entero:" + textfield.getText());

            if (s != null) {
                log("key:" + evt.getKeyCode() + " tecla:" + KeyEvent.getKeyText(evt.getKeyCode()));
                switch (evt.getKeyCode()) {
                    case KeyEvent.VK_BACK_SPACE:
                    case KeyEvent.VK_END:
                    case KeyEvent.VK_LEFT:
                    case KeyEvent.VK_RIGHT:
                    case KeyEvent.VK_UP:
                    case KeyEvent.VK_DOWN:
                    case KeyEvent.VK_SHIFT:
                    case KeyEvent.VK_DELETE:
                    case KeyEvent.VK_ENTER:

                        log("SIN BUSQUEDA...");
                        break;
                    default:
                        if (!s.isEmpty()) {
                            List<String> items = sugerencia("%" + s, columna, tabla, 5);
                            log("autocompletando...");
                            AutoCompleteDecorator.decorate(textfield, items, false);

                            textfield.setText(s);
//                        jTextField1.getDocument().insertString(pos-1, s, null);
                        }
                        break;
                }

//                jTextField1.getDocument().insertString(0, s, null);
            }
            log("*==============================================");
        } catch (Exception e) {
            log("Error al key presss " + e.toString());
        }

    }

    public static List<String> sugerencia(String txt, String columna, String tabla, int cantidad) {
        List<String> ret = new ArrayList<>();
        EntityManager em = Main.crear_Entidad();
        try {
            if (txt == null) {
                return ret;
            }
            if (txt.isEmpty()) {
                return ret;
            }
            String sql = "SELECT distinct(upper(" + columna + ")) AS filtro from " + tabla
                    + " where upper(" + columna + ") like '" + txt.toUpperCase() + "%'"
                    + " order by filtro  limit " + cantidad;

            Query q = em.createNativeQuery(sql, String.class);
            ret = q.getResultList();

        } catch (Exception e) {
            error("Error al buscar get sugerencia..." + e.toString());
        }
        em.close();
        return ret;
    }

    public static String recortar(String txt, String inicio) {
        String ret = txt;
        try {
            if (txt.indexOf(inicio) != -1) {
                ret = txt.substring(0, txt.indexOf(inicio));
                Util.log("RECORTADO:" + ret);
            }

        } catch (Exception e) {
            Util.error("Error al recortar..." + e.toString());
        }
        return ret;
    }

    public static void seleccionar_foco(final JTextField t) {
        t.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                try {
                    if (!t.getText().trim().isEmpty()) {
                        t.setSelectionStart(0);
                        t.setSelectionEnd(100);
                    }

                } catch (Exception e) {
                }

            }
        });
    }

    public static boolean es_codigo_interno(String codigo) {
        boolean ret = false;
        try {
            Util.log("tamaño codigo:" + codigo.length());
            if (es_numero(codigo) && codigo.length() == 12) {
                //revisando si es un numero de 12 digitos
                return true;
            }
            String[] val = codigo.split(":");
            log("** DECODIFICANDO: ");
            for (String ss : val) {
                log(ss);
            }
            if (val.length == 1) {
                log("val[0,1]=" + val[0].substring(0, 1));
                log("val[1,fin]=" + val[0].substring(1));
                if (val[0].substring(0, 1).equalsIgnoreCase("i") && es_numero(val[0].substring(1))) {
                    //es codigo interno
                    return true;
                } else {
                    log("El formato no corresponde:" + codigo);
                    return false;
                }
            } else if (val.length != 2) {
                log("No es codigo interno:" + codigo);
                return false;
            }
            int cont_i = 0;
            int cont_v = 0;
//            for (String s : val) {
//                log(s);
            cont_i += val[0].substring(0, 1).equalsIgnoreCase("i") && es_numero(val[0].substring(1)) ? 1 : 0;
            cont_v += val[1].substring(0, 1).equalsIgnoreCase("v") && es_numero(val[1].substring(1)) ? 1 : 0;
//            }
            log("tamaño secuencia:" + val.length);
            log("total coincidencias i:" + cont_i + " total coincidencias v:" + cont_v);
            ret = cont_i == 1 && cont_v == 1;
            if (ret) {
//                get_ID(codigo);
//                get_Volumen(codigo);
            }
        } catch (Exception e) {
            error("Error al verificar si es codigo interno..." + e.toString());
        }
        log("******************** Resultado verificacion codigo interno:" + ret);
        return ret;
    }

    public static boolean es_numero(String conten) {
        if (conten == null || conten.isEmpty()) {
            return false;
        }
        int i = 0;
        if (conten.charAt(0) == '-') {
            if (conten.length() > 1) {
                i++;
            } else {
                return false;
            }
        }
        for (; i < conten.length(); i++) {
            if (!Character.isDigit(conten.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean es_numero_flotante(String conten) {
        if (conten == null || conten.trim().isEmpty()) {
            return false;
        }
        try {
            if (Float.valueOf(conten) instanceof Float) {
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    public static int get_ID(String codigo) {
        int ret = -1;
        try {
            if (!codigo.contains(":") && codigo.length() == 12) {
                return Integer.parseInt(codigo.substring(3));
            }
            String[] val = codigo.split(":");
            log("Extraer id :" + codigo);
//            for (String s : val) {
//                log(s);
//            }
            log("Valor: " + val[0].substring(1));
            ret = Integer.parseInt(val[0].substring(1));

        } catch (Exception e) {
            error("Error al extraer el id del codigo de " + codigo + " error:" + e.toString());
        }
        log("Valor ID extraido:" + ret);
        return ret;
    }

    public static int get_Volumen(String codigo) {
        int ret = -1;
        try {
            if (!codigo.contains(":") && codigo.length() == 12) {
                return Integer.parseInt(codigo.substring(0, 1));
            }
            String[] val = codigo.split(":");
            log("Extraer volumen :" + codigo);
//            for (String s : val) {
//                log(s);
//            }
            if (val.length == 2) {
                log("Valor: " + val[1].substring(1));
                ret = Integer.parseInt(val[1].substring(1));
            } else {
                log("este codigo no tiene volúmen...");
            }

        } catch (Exception e) {
            error("Error al extraer el volumen del codigo de " + codigo + " error:" + e.toString());
        }
        log("Valor VOLUMEN extraido:" + ret);
        return ret;
    }

//    public static String codificar(Producto p, int cantidad) {
//        String ret = p.getId().toString();
//        String formato = "00000000000";//11 digitos
//        String id = p.getId().toString();
//        try {
//            for (int i = 0; i < (formato.length() - id.length()); i++) {
//                ret = "0" + ret;
//            }
//            ret = cantidad + ret;
//        } catch (Exception e) {
//            Util.error("Error al codificar ...." + e.toString());
//        }
//        return ret;
//    }
//    public static void Abrir_Archivo(Archivo archivo) {
//        try {
//            if (archivo.getContenido() != null) {
//                byte[] bytes = archivo.getContenido();
//                String ext = archivo.getExt();
//                if (bytes != null) {
//                    File file = File.createTempFile("Archivo_" + archivo.getId(), "." + ext);
//                    FileOutputStream fos = new FileOutputStream(file);
//                    fos.write(bytes);
//                    fos.flush();
//                    fos.close();
//
//                    try {
//                        while (!file.canRead() || !file.exists()) {
//                            Thread.sleep(300);
//                            log("Esperando a abrir el archivo...");
//                        }
//                    } catch (Exception e) {
//                    }
//                    file.deleteOnExit();
//                    Runtime.getRuntime().exec("cmd /c " + file.getAbsolutePath());
//
//                }
//            } else {
//                log("no se puede abrir el archivo , no hay contenido...");
//            }
//        } catch (IOException e) {
//            System.out.println("Error al abrir el archivo ... " + e.toString());
//        }
//    }
//
//    public static boolean Exportar_Archivo(Archivo archivo, Component comp) {
//        boolean ret = false;
//        try {
//            if (archivo.getContenido() != null) {
//                String nombre = "";
////                JocFolderChooser sel=new JocFolderChooser(null);
//
//                JFileChooser selector = new JFileChooser();
//                selector.setFileHidingEnabled(true);
//                selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
//                selector.showSaveDialog(comp);
//                File file = selector.getSelectedFile();
//
//                if (file != null) {
//                    File destino = File.createTempFile("Archivo_" + archivo.getId() + "_", "." + archivo.getExt(), file);
//                    FileOutputStream fos = new FileOutputStream(destino);
//                    fos.write(archivo.getContenido());
//                    fos.flush();
//                    fos.close();
//                    ret = true;
//                }
//            } else {
//                log("No hay contenido que guardar...");
//            }
//        } catch (IOException ex) {
//            log("Error al tratar de guardar el archivo..." + ex.toString());
//        }
//        return ret;
//    }
    public static void Salir() {
        System.exit(0);
    }

    public String decimal(String n) {
        String t = n + "";
        try {
            //1,232323
            t = t.replaceAll(",", t);

        } catch (Exception e) {
            System.out.println("Error al convertir... " + e.toString());

        }
        return t;

    }

    public static String Redondear_txt(Object numero) {
        try {
//            log("::: redondeo:" + numero + "-->" + (String.format("%." + decimales + "f", numero)));
            DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
            simbolos.setDecimalSeparator('.');

            DecimalFormat formateador = new DecimalFormat("####.##", simbolos);
            return formateador.format(numero);

        } catch (Exception e) {
            log("Error al redondear..." + e.toString());
            return numero + "";
        }
    }

    public static float Redondear(float numero, int digitos) {
        try {
            int cifras = (int) Math.pow(10, digitos);
            float valor = Float.valueOf((Math.rint(numero * cifras) / cifras) + "");
            log("redondeo:" + numero + "-->" + valor);
            return valor;
        } catch (Exception e) {
            log("Error al redondear... " + e.toString());
            return numero;
        }
    }

    public static int getParteEntera(float numero) {
        int digitos = 3;
        String cad = String.format("%." + digitos + "f", numero).replaceAll(",", ".");
        return (int) (Float.parseFloat(cad));

    }

    public static float getParteDecimal(float numero) {
        int digitos = 3;
        String cad = String.format("%." + digitos + "f", numero).replaceAll(",", ".");
        return Redondear(numero - (int) (Float.parseFloat(cad)), 2);

    }

    public static float Redondear(Float numero, float valorMin, float valorMax) {
//        int parte_entera=(int)numero; 
//        float parte_decimal=numero-parte_entera;

        float parteReal;
        int parteEntera;
        int digitos = 2;

        try {

            //DecimalFormat format = new DecimalFormat("#######.##");
            String cad = String.format("%." + digitos + "f", numero).replaceAll(",", ".");
            parteEntera = (int) Float.parseFloat(cad);
            parteReal = Redondear(numero - parteEntera, 2);

            System.out.printf("numero=%." + digitos + "f%n", numero);
            System.out.printf("parteEntera=%d%n", parteEntera);
            System.out.printf("parteReal=%." + digitos + "f%n", parteReal);

            if (parteReal >= valorMin && parteReal <= valorMax) {
                parteEntera++;
                parteReal = 0.0f;
            }
//        int cifras = (int) Math.pow(10, digitos);
//        float valor = Float.valueOf((Math.rint(numero * cifras) / cifras) + "");

            log(":::: +redondeo:" + numero + "-->" + (parteEntera + parteReal));
            return (parteEntera + parteReal);
        } catch (Exception e) {
            log("Error al redondear limites ... " + e.toString());
            return numero;
        }
    }

    public static boolean Exportar(Object objeto) {
        boolean resp = true;
        try {
            FileOutputStream fs = new FileOutputStream("productos.jlibreria");
            ObjectOutputStream os = new ObjectOutputStream(fs);
            os.writeObject(objeto);
            os.close();
        } catch (Exception e) {
            mostrarMensaje_Tray("Error al exportar la clase ... " + e.toString());
            resp = false;
        }
        mostrarMensaje_Tray("Se termino de exportar:" + resp);
        return resp;
    }
//
//    public static List<Producto> Leer_Productos(String ruta) {
//        List<Producto> config = new ArrayList<>();
//        try {
//            FileInputStream fis = new FileInputStream("productos.jlibreria");
//            ObjectInputStream ois = new ObjectInputStream(fis);
//            config = (List<Producto>) ois.readObject(); // 4
//            if (config != null) {
//                log("RESULTADO LECTURA...");
//                for (Producto p : config) {
//                    log("id:" + p.getId() + " nombre:" + p.getNombre());
//                }
//            }
//            ois.close();
//        } catch (Exception e) {
//            mostrarMensaje_Tray("Error al leer el archivo " + e.toString());
//            config = null;
//        }
//        return config;
//    }

    //devuelve los meses transcurridos (en caso de que la fecha sea mayor a la actual devuelve negativo meses faltantes...)
    public static int getMesesTranscurridos(Date fecha) {
        //select age(timestamp '1957-06-13')        
        int mes = 0;
        String sql = "select age(timestamp '" + Util.formato(fecha, 13) + "') as edad";
        String edad = "";
        EntityManager em = Main.crear_Entidad();
        try {
            Query q = em.createNativeQuery(sql, String.class);
            edad = (String) q.getSingleResult();
            System.out.println("calulando la edad: " + edad);
            if (!edad.contains("year")) {
                if (edad.contains("mon")) {
                    mes = new Integer(edad.substring(0, edad.indexOf("mon")).replaceAll(" ", ""));
                }
            } else {
                int anios = new Integer(edad.substring(0, edad.indexOf("year")).replaceAll(" ", ""));
                if (edad.contains("mon")) {
                    mes = new Integer(edad.substring(edad.indexOf("year") + 5, edad.indexOf("mon")).replaceAll(" ", ""));
                }
                mes = anios * 12 + mes;
            }
        } catch (Exception e) {
            System.out.println("Error al calcular la edad... " + e.toString());
        }
        em.close();
        log("meses: " + mes);
        return mes;

    }

    public static String Detalle_Tiempo_Transcurrido(Date fechaIni, Date fechaFin) {
        String edad = "";
        EntityManager em = Main.crear_Entidad();
        try {
            String sql = "select age(date '" + Util.formato(fechaFin, 0) + "', date '" + Util.formato(fechaIni, 0) + "') as edad";
            Query q = em.createNativeQuery(sql, String.class);
            edad = (String) q.getSingleResult();

            if (edad.indexOf("year") != -1) {
                edad = edad.replaceAll("year", "año");
            }
            if (edad.indexOf("mon") != -1) {
                edad = edad.replaceAll("mon", "mese");
            }
            if (edad.indexOf("day") != -1) {
                edad = edad.replaceAll("day", "día");
            }

            Util.log("\t\t..... diff fecha... " + edad);

        } catch (Exception e) {
            Util.error(e, "Error al calcular el tiempo transcurrido entre dos fechas...");
        }
        return edad;
    }

    public static String Tiempo_Transcurrido(Date fechaIni, Date fechaFin) {
        String edad = "";
        EntityManager em = Main.crear_Entidad();
        try {
            String sql = "select age( ?,  ?) as edad";
            Query q = em.createNativeQuery(sql);
            q.setParameter(1, fechaIni);
            q.setParameter(2, fechaFin);
            edad = q.getSingleResult().toString();

            if (edad.indexOf("year") != -1) {
                edad = edad.replaceAll("year", "año");
            }
            if (edad.indexOf("mon") != -1) {
                edad = edad.replaceAll("mon", "mese");
            }
            if (edad.indexOf("day") != -1) {
                edad = edad.replaceAll("day", "día");
            }

            Util.log("\t\t..... diff fecha... " + edad);

        } catch (Exception e) {
            Util.error(e, "---Error al calcular el tiempo transcurrido entre dos fechas...");
        }
        return edad;
    }

    public static ImageIcon escalar(ImageIcon icono, int ancho, int alto) {
        ImageIcon ret = icono;
        try {
            Image newimg = icono.getImage().getScaledInstance(ancho, alto, java.awt.Image.SCALE_SMOOTH);
            ret = new ImageIcon(newimg);
        } catch (Exception e) {
        }
        return ret;
    }

    //filtro
    public static void FilterJtable(JTable jTable, JTextField jtfFilter, Integer columna) {
        jTable.setRowSorter(null);
        TableRowSorter<TableModel> rowSorter = new TableRowSorter<>(jTable.getModel());
        jTable.setRowSorter(rowSorter);
//        for (KeyListener key : jtfFilter.getKeyListeners()) {
//            jtfFilter.removeKeyListener(key);
//        }

        jtfFilter.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = jtfFilter.getText();

                if (text.trim().length() == 0) {
                    rowSorter.setRowFilter(null);
                } else {
                    log("insertUpdate filtrar:" + rowSorter.toString());
//                    rowSorter.setRowFilter(columna != null ? RowFilter.regexFilter( text, columna) : RowFilter.regexFilter( text));
                    rowSorter.setRowFilter(columna != null ? RowFilter.regexFilter("(?i)" + text, columna) : RowFilter.regexFilter("(?i)" + text));
                }
                jTable.doLayout();
//                super.keyReleased(e); //To change body of generated methods, choose Tools | Templates.
            }

        });
//        jtfFilter.getDocument().addDocumentListener(new DocumentListener() {
//
//            @Override
//            public void insertUpdate(DocumentEvent e) {
//                String text = jtfFilter.getText();
//
//                if (text.trim().length() == 0) {
//                    rowSorter.setRowFilter(null);
//                } else {
//                    log("insertUpdate filtrar:" + rowSorter.toString());
//                    rowSorter.setRowFilter(columna != null ? RowFilter.regexFilter("(?i)" + text, columna) : RowFilter.regexFilter("(?i)" + text));
//                }
//            }
//
//            @Override
//            public void removeUpdate(DocumentEvent e) {
//                String text = jtfFilter.getText();
//
//                if (text.trim().length() == 0) {
//                    rowSorter.setRowFilter(null);
//                } else {
//                    log("removeUpdate filtrar:" + rowSorter.toString());
//                    rowSorter.setRowFilter(columna != null ? RowFilter.regexFilter("(?i)" + text, columna) : RowFilter.regexFilter("(?i)" + text));
//                }
//            }
//
//            @Override
//            public void changedUpdate(DocumentEvent e) {
//                throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
//            }
//
//        });
//   
    }

    public static void FilterJtable(JXTable jTable, JTextField jtfFilter, Integer columna) {
        TableRowSorter<TableModel> rowSorter = new TableRowSorter<>(jTable.getModel());
        jTable.setRowSorter(rowSorter);
        jtfFilter.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                String text = jtfFilter.getText();

                if (text.trim().length() == 0) {
                    rowSorter.setRowFilter(null);
                } else {
                    log("insertUpdate filtrar:" + rowSorter.toString());
                    rowSorter.setRowFilter(columna != null ? RowFilter.regexFilter("(?i)" + text, columna) : RowFilter.regexFilter("(?i)" + text));
                }
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                String text = jtfFilter.getText();

                if (text.trim().length() == 0) {
                    rowSorter.setRowFilter(null);
                } else {
                    log("removeUpdate filtrar:" + rowSorter.toString());
                    rowSorter.setRowFilter(columna != null ? RowFilter.regexFilter("(?i)" + text, columna) : RowFilter.regexFilter("(?i)" + text));
                }
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
            }

        });
    }
}
