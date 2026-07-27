/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.inicio;

import ds.desktop.notify.DesktopNotify;
import ds.desktop.notify.NotifyTheme;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import modelo.clases.Usuario;
import modelo.control.UsuarioJpaController;
import modulos.informes.Reportes;
import org.edisoncor.gui.util.WindowDragger;
import recursos.Util;

/**
 *
 * @author Luis
 */
public final class JFPrincipal extends javax.swing.JFrame {

    /**
     * Creates new form JFPrincipal
     */
    public static Usuario usuario;
    boolean ocupado = false;
    boolean inicio = false;
    public static boolean inicio_clientes = false;
    private int[] informes = new int[]{UsuarioJpaController.VER_INFORMES};
    private int[] usuarios = new int[]{UsuarioJpaController.ADMINISTRAR_USUARIOS};
    private int[] cursos = new int[]{UsuarioJpaController.VER_CURSOS, UsuarioJpaController.ADMINISTRAR_CURSOS};
    private int[] productos = new int[]{UsuarioJpaController.REGISTRAR_NUEVOS_PRODUCTOS, UsuarioJpaController.MODIFICAR_PRODUCTOS};

    public JFPrincipal() {
//        Main.setLookanfeel_defecto();      
//        SwingUtilities.updateComponentTreeUI(JFPrincipal.this);
//        setUndecorated(true);
        try {
//            Main.setLookanfeel_metal();
//            Main.setLookanFeelNimbus();
//            setUndecorated(true);
            initComponents();
            WindowDragger wd = new WindowDragger(this, this);
            Util.error("JPrincipal creado...");
        } catch (Exception e) {
            Util.error(e, "Error al crear formulario principal");
        }

    }

    public void cargar_panel(JPanel objeto) {

        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    while (ocupado) {
                        Thread.sleep(1000);
                    }
                    ocupado = true;

                    jPanel_Contenido.removeAll();
                    jPanel_Contenido.add(objeto);
                    jPanel_Contenido.doLayout();
                    objeto.doLayout();
                    objeto.updateUI();
                    jPanel_Contenido.updateUI();
                    refresSwing();
                    if (objeto == null) {
                        Util.error("el objeto es nulo");
                    }
                } catch (Exception e) {
                    Util.error("Error al agregar el panel ..." + e.toString());
                }
//                Util.log("panel cargado...");
//                Util.error("panel cargado " + objeto.toString());

                ocupado = false;
                return null;
            }
        };
        tarea.run();

    }

    public void set_Defecto(JPanel panel) {
        cargar_panel(panel);
    }

    void refresSwing() {
//        SwingUtilities.updateComponentTreeUI(this);
    }

    public void set_Usuario(Usuario u) {
        try {
            Util.error("set _usuario = " + u.toString());
            usuario = u;

            cargar_datos_usuario();
        } catch (Exception e) {
            Util.error(e, "Error al ser_usuario ");
        }

        //prueba de clases...
//        productos_db.get_ReferenciaCompras(new Producto(9), 6);
    }

    public void obtener_referencias() {
        try {
//            index_usuarios = Instancias.jp_usuarios;
//            index_productos = Instancias.jp_productos;
//            index_venta = Instancias.caja_directa;
//            //asignando la referencia de la clase principal
//            index_venta.padre=this;
//            usuario = Main.usuario;

        } catch (Exception e) {
        }
    }

    public void cargar_datos_usuario() {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    jLabel1.setText("<html>Usuario:<br>" + usuario.getNombre() + "</html>");
                    jLabel3.setText(usuario.getNombre());
                    Util.error("----------------Cargando la info del usuario actual ...");
                } catch (Exception e) {
                    Util.error(e, "Error al cargar info del usuario");
                }
                return null;
            }
        };
        tarea.run();

    }

    private void refres() {
        try {
////            jXImagePanel1.updateUI();
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            this.doLayout();
            this.repaint();
            jToggleButton_CURSOS.setEnabled(Instancias.usuarios_db.tiene_permiso(usuario, cursos));
            jToggleButton_USUARIOS.setEnabled(Instancias.usuarios_db.tiene_permiso(usuario, usuarios));
            jToggleButton_INVORMES.setEnabled(Instancias.usuarios_db.tiene_permiso(usuario, informes));
            jToggleButton_PRODUCTOS.setEnabled(Instancias.usuarios_db.tiene_permiso(usuario, productos));

        } catch (Exception e) {
        }
    }

    public JFPrincipal get_Padre() {
        return this;
    }

    private static final int MINIMIZADO = java.awt.Frame.ICONIFIED;
    private static final int RESTAURAR = java.awt.Frame.NORMAL;
    private static final int MAXIMIZAR = java.awt.Frame.MAXIMIZED_BOTH;
    private static final int CERRAR = -1;

    public void set_estado(final int estado) {
        try {
            Util.log("estado:" + this.getState());
            this.setState(estado);
            if (estado == CERRAR) {
                //preguntar se quiere cerrar la aplicacion
                System.exit(0);
            }

        } catch (Exception e) {
        }
    }

    public void cargar_notificacion() {

        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    String notfi = Instancias.cursos_db.get_Notificacion();
                    if (!notfi.isEmpty()) {
//                            Util.mostrarMensaje_Tray("--- PERSONAS "notfi, DesktopNotify.INFORMATION);
                        DesktopNotify.showDesktopMessage(" Lista Personas por pagar cuentas ", notfi, DesktopNotify.WARNING, null,
                                new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent evt) {
                                DesktopNotify.setDefaultTheme(NotifyTheme.Dark);
                                new Reportes().Mostrar_NotificacionPago();
                            }
                        }, 20000L);

                    }

                } catch (Exception e) {
                }
                return null;
            }
        };
        tarea.run();

    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jocCoverPane1 = new com.xzq.osc.JocCoverPane();
        jPanel1 = new javax.swing.JPanel();
        jocHyperlink1 = new com.xzq.osc.JocHyperlink();
        jocHyperlink2 = new com.xzq.osc.JocHyperlink();
        jocHyperlink3 = new com.xzq.osc.JocHyperlink();
        jPanelTransparente2 = new LIB.JPanelTransparente();
        jLabel1 = new javax.swing.JLabel();
        jToggleButton_vista = new javax.swing.JToggleButton();
        jToggleButton_vista1 = new javax.swing.JToggleButton();
        jPanel_Contenido = new javax.swing.JPanel();
        jXImagePanel1 = new org.jdesktop.swingx.JXImagePanel();
        jToggleButton_PEDIDOS = new javax.swing.JToggleButton();
        jToggleButton_PRODUCTOS = new javax.swing.JToggleButton();
        jToggleButton_CASILLEROS = new javax.swing.JToggleButton();
        jToggleButton_MENU = new javax.swing.JToggleButton();
        jToggleButton_CUARTOS = new javax.swing.JToggleButton();
        jToggleButton_CAJA = new javax.swing.JToggleButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel4 = new javax.swing.JLabel();
        jToggleButton_INVORMES = new javax.swing.JToggleButton();
        jToggleButton_USUARIOS = new javax.swing.JToggleButton();
        jToggleButton_CLIENTES = new javax.swing.JToggleButton();
        jToggleButton_CURSOS = new javax.swing.JToggleButton();
        jLabel5 = new javax.swing.JLabel();

        jocCoverPane1.setAlphaBlend(0.4F);
        jocCoverPane1.setBackground(new java.awt.Color(0, 0, 0));
        jocCoverPane1.setBusyIconVisible(true);
        jocCoverPane1.setMessageText("Cargando");

        jPanel1.setOpaque(false);

        jocHyperlink1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/minimize_window_24px.png"))); // NOI18N
        jocHyperlink1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink1ActionPerformed(evt);
            }
        });

        jocHyperlink2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/maximize_window_24px.png"))); // NOI18N
        jocHyperlink2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink2ActionPerformed(evt);
            }
        });

        jocHyperlink3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/close_window_24px.png"))); // NOI18N
        jocHyperlink3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink3ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(18, Short.MAX_VALUE)
                .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(23, Short.MAX_VALUE))
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("JSauna v1.0");
        setExtendedState(1);
        setFont(new java.awt.Font("Archivo Narrow", 0, 10)); // NOI18N
        addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                formFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                formFocusLost(evt);
            }
        });
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                formComponentResized(evt);
            }
        });
        addWindowFocusListener(new java.awt.event.WindowFocusListener() {
            public void windowGainedFocus(java.awt.event.WindowEvent evt) {
                formWindowGainedFocus(evt);
            }
            public void windowLostFocus(java.awt.event.WindowEvent evt) {
                formWindowLostFocus(evt);
            }
        });
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        jPanelTransparente2.setBackground(new java.awt.Color(9, 30, 38));
        jPanelTransparente2.setArch(0);
        jPanelTransparente2.setArcw(0);
        jPanelTransparente2.setColorPrimario(new java.awt.Color(9, 34, 40));
        jPanelTransparente2.setColorSecundario(new java.awt.Color(9, 34, 40));
        jPanelTransparente2.setOpaque(true);

        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/user_35px.png"))); // NOI18N
        jLabel1.setText("Usuario");

        jToggleButton_vista.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu_32px.png"))); // NOI18N
        jToggleButton_vista.setBorderPainted(false);
        jToggleButton_vista.setContentAreaFilled(false);
        jToggleButton_vista.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jToggleButton_vista.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton_vistaActionPerformed(evt);
            }
        });

        jToggleButton_vista1.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        jToggleButton_vista1.setForeground(new java.awt.Color(255, 255, 255));
        jToggleButton_vista1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/last_24_hours_50px.png"))); // NOI18N
        jToggleButton_vista1.setText("Alarmas");
        jToggleButton_vista1.setBorderPainted(false);
        jToggleButton_vista1.setContentAreaFilled(false);
        jToggleButton_vista1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jToggleButton_vista1.setFocusPainted(false);
        jToggleButton_vista1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jToggleButton_vista1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton_vista1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanelTransparente2Layout = new javax.swing.GroupLayout(jPanelTransparente2);
        jPanelTransparente2.setLayout(jPanelTransparente2Layout);
        jPanelTransparente2Layout.setHorizontalGroup(
            jPanelTransparente2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelTransparente2Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jToggleButton_vista)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jToggleButton_vista1, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(401, 401, 401)
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 418, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanelTransparente2Layout.setVerticalGroup(
            jPanelTransparente2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelTransparente2Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(jPanelTransparente2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jToggleButton_vista)
                    .addComponent(jToggleButton_vista1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel_Contenido.setBackground(new java.awt.Color(255, 255, 255));
        jPanel_Contenido.setAutoscrolls(true);
        jPanel_Contenido.setOpaque(false);
        jPanel_Contenido.setLayout(new java.awt.BorderLayout());

        jXImagePanel1.setBackground(new java.awt.Color(102, 102, 102));
        jXImagePanel1.setInheritAlpha(false);
        jXImagePanel1.setImage(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/panel_izquierdo.png")).getImage());
        jXImagePanel1.setStyle(org.jdesktop.swingx.JXImagePanel.Style.SCALED);

        buttonGroup1.add(jToggleButton_PEDIDOS);
        jToggleButton_PEDIDOS.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/pedidos.png"))); // NOI18N
        jToggleButton_PEDIDOS.setBorderPainted(false);
        jToggleButton_PEDIDOS.setContentAreaFilled(false);
        jToggleButton_PEDIDOS.setFocusPainted(false);
        jToggleButton_PEDIDOS.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/pedidos1.png"))); // NOI18N
        jToggleButton_PEDIDOS.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/pedidos1.png"))); // NOI18N
        jToggleButton_PEDIDOS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton_PEDIDOSActionPerformed(evt);
            }
        });

        buttonGroup1.add(jToggleButton_PRODUCTOS);
        jToggleButton_PRODUCTOS.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/productos.png"))); // NOI18N
        jToggleButton_PRODUCTOS.setBorderPainted(false);
        jToggleButton_PRODUCTOS.setContentAreaFilled(false);
        jToggleButton_PRODUCTOS.setFocusPainted(false);
        jToggleButton_PRODUCTOS.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/productos1.png"))); // NOI18N
        jToggleButton_PRODUCTOS.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/productos1.png"))); // NOI18N
        jToggleButton_PRODUCTOS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton_PRODUCTOSActionPerformed(evt);
            }
        });

        buttonGroup1.add(jToggleButton_CASILLEROS);
        jToggleButton_CASILLEROS.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/casillero.png"))); // NOI18N
        jToggleButton_CASILLEROS.setBorderPainted(false);
        jToggleButton_CASILLEROS.setContentAreaFilled(false);
        jToggleButton_CASILLEROS.setFocusPainted(false);
        jToggleButton_CASILLEROS.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/casillero1.png"))); // NOI18N
        jToggleButton_CASILLEROS.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/casillero1.png"))); // NOI18N
        jToggleButton_CASILLEROS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton_CASILLEROSActionPerformed(evt);
            }
        });

        buttonGroup1.add(jToggleButton_MENU);
        jToggleButton_MENU.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/menu.png"))); // NOI18N
        jToggleButton_MENU.setBorderPainted(false);
        jToggleButton_MENU.setContentAreaFilled(false);
        jToggleButton_MENU.setFocusPainted(false);
        jToggleButton_MENU.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/menu1.png"))); // NOI18N
        jToggleButton_MENU.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/menu1.png"))); // NOI18N
        jToggleButton_MENU.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton_MENUActionPerformed(evt);
            }
        });

        buttonGroup1.add(jToggleButton_CUARTOS);
        jToggleButton_CUARTOS.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/privados.png"))); // NOI18N
        jToggleButton_CUARTOS.setBorderPainted(false);
        jToggleButton_CUARTOS.setContentAreaFilled(false);
        jToggleButton_CUARTOS.setFocusPainted(false);
        jToggleButton_CUARTOS.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/privados1.png"))); // NOI18N
        jToggleButton_CUARTOS.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/privados1.png"))); // NOI18N
        jToggleButton_CUARTOS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton_CUARTOSActionPerformed(evt);
            }
        });

        buttonGroup1.add(jToggleButton_CAJA);
        jToggleButton_CAJA.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/caja.png"))); // NOI18N
        jToggleButton_CAJA.setSelected(true);
        jToggleButton_CAJA.setBorderPainted(false);
        jToggleButton_CAJA.setContentAreaFilled(false);
        jToggleButton_CAJA.setFocusPainted(false);
        jToggleButton_CAJA.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/caja1.png"))); // NOI18N
        jToggleButton_CAJA.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/caja1.png"))); // NOI18N
        jToggleButton_CAJA.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton_CAJAActionPerformed(evt);
            }
        });

        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/avatar-male.png"))); // NOI18N
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });

        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Datos del usuario");

        jLabel4.setFont(new java.awt.Font("Arial Narrow", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(204, 204, 204));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("ADMINISTRACIÓN DE INVENTARIOS");

        buttonGroup1.add(jToggleButton_INVORMES);
        jToggleButton_INVORMES.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/informes.png"))); // NOI18N
        jToggleButton_INVORMES.setBorderPainted(false);
        jToggleButton_INVORMES.setContentAreaFilled(false);
        jToggleButton_INVORMES.setFocusPainted(false);
        jToggleButton_INVORMES.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/informes1.png"))); // NOI18N
        jToggleButton_INVORMES.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/informes1.png"))); // NOI18N
        jToggleButton_INVORMES.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton_INVORMESActionPerformed(evt);
            }
        });

        buttonGroup1.add(jToggleButton_USUARIOS);
        jToggleButton_USUARIOS.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/usuarios.png"))); // NOI18N
        jToggleButton_USUARIOS.setBorderPainted(false);
        jToggleButton_USUARIOS.setContentAreaFilled(false);
        jToggleButton_USUARIOS.setFocusPainted(false);
        jToggleButton_USUARIOS.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/usuarios1.png"))); // NOI18N
        jToggleButton_USUARIOS.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/usuarios1.png"))); // NOI18N
        jToggleButton_USUARIOS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton_USUARIOSActionPerformed(evt);
            }
        });

        buttonGroup1.add(jToggleButton_CLIENTES);
        jToggleButton_CLIENTES.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/clientes.png"))); // NOI18N
        jToggleButton_CLIENTES.setBorderPainted(false);
        jToggleButton_CLIENTES.setContentAreaFilled(false);
        jToggleButton_CLIENTES.setFocusPainted(false);
        jToggleButton_CLIENTES.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/clientes1.png"))); // NOI18N
        jToggleButton_CLIENTES.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/clientes1.png"))); // NOI18N
        jToggleButton_CLIENTES.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton_CLIENTESActionPerformed(evt);
            }
        });

        buttonGroup1.add(jToggleButton_CURSOS);
        jToggleButton_CURSOS.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/cursos.png"))); // NOI18N
        jToggleButton_CURSOS.setBorderPainted(false);
        jToggleButton_CURSOS.setContentAreaFilled(false);
        jToggleButton_CURSOS.setFocusPainted(false);
        jToggleButton_CURSOS.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/cursos1.png"))); // NOI18N
        jToggleButton_CURSOS.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/menu/cursos1.png"))); // NOI18N
        jToggleButton_CURSOS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton_CURSOSActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Arial Narrow", 0, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("<html>JSauna<br>Todos los derechos reservados ©2023<br>Autor: Ing. Luis Choque C.<br>Cel: 73461671</html>");

        javax.swing.GroupLayout jXImagePanel1Layout = new javax.swing.GroupLayout(jXImagePanel1);
        jXImagePanel1.setLayout(jXImagePanel1Layout);
        jXImagePanel1Layout.setHorizontalGroup(
            jXImagePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator2)
            .addComponent(jToggleButton_PEDIDOS, javax.swing.GroupLayout.DEFAULT_SIZE, 345, Short.MAX_VALUE)
            .addComponent(jToggleButton_PRODUCTOS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jToggleButton_CASILLEROS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jToggleButton_MENU, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jToggleButton_CUARTOS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jToggleButton_CAJA, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jToggleButton_INVORMES, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jXImagePanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jXImagePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jXImagePanel1Layout.createSequentialGroup()
                        .addGroup(jXImagePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())))
            .addComponent(jToggleButton_USUARIOS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jToggleButton_CLIENTES, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jToggleButton_CURSOS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel5)
        );
        jXImagePanel1Layout.setVerticalGroup(
            jXImagePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jXImagePanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addGap(31, 31, 31)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jToggleButton_PEDIDOS, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(jToggleButton_PRODUCTOS, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(jToggleButton_CASILLEROS, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(jToggleButton_MENU, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(jToggleButton_CUARTOS, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(jToggleButton_INVORMES, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(jToggleButton_USUARIOS, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(jToggleButton_CAJA, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(jToggleButton_CLIENTES, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jToggleButton_CURSOS, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 339, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jXImagePanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel_Contenido, javax.swing.GroupLayout.DEFAULT_SIZE, 1074, Short.MAX_VALUE)
                    .addComponent(jPanelTransparente2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanelTransparente2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel_Contenido, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(jXImagePanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jToggleButton_vistaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton_vistaActionPerformed
        // TODO add your handling code here:
//         if(jToggleButton_vista.isSelected()){
//        setExtendedState(JFrame.MAXIMIZED_BOTH);
        jXImagePanel1.setVisible(!jToggleButton_vista.isSelected());
        this.doLayout();
//        this.pack();
//         }
    }//GEN-LAST:event_jToggleButton_vistaActionPerformed

    private void jToggleButton_CASILLEROSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton_CASILLEROSActionPerformed
//        if (Instancias. == null) {
//            setIndex_usuarios(new JP_Lista_Usuarios());
//        }
//        cargar_panel(Instancias.jp_usuarios);
        cargar_panel(Instancias.jp_casilleros);
     }//GEN-LAST:event_jToggleButton_CASILLEROSActionPerformed

    private void jToggleButton_PEDIDOSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton_PEDIDOSActionPerformed
        // TODO add your handling code here:
        cargar_panel(Instancias.jp_ventas);
        if (inicio) {
            inicio = false;
            Instancias.jp_ventas.cargar_Categorias();
        }
//        Instancias.jp_ventas.get_Cesta().nuevo_pedido();
    }//GEN-LAST:event_jToggleButton_PEDIDOSActionPerformed

    private void jToggleButton_PRODUCTOSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton_PRODUCTOSActionPerformed
        // TODO add your handling code here:
//        if (getIndex_productos() == null) {
//            Util.error("productos instanciado por causa null");
//            index_productos = new JP_Lista_Productos();
//        }
        Instancias.jp_productos.cargar_categorias(true);
        cargar_panel(Instancias.jp_productos);


    }//GEN-LAST:event_jToggleButton_PRODUCTOSActionPerformed

    private void jToggleButton_CUARTOSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton_CUARTOSActionPerformed
        // TODO add your handling code here:

        cargar_panel(Instancias.jp_cuartos);
    }//GEN-LAST:event_jToggleButton_CUARTOSActionPerformed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        // TODO add your handling code here:
        try {
            //        obtener_referencias();
            cargar_datos_usuario();
            Util.colocar_Icono(JFPrincipal.this);
//        Main.setLookanFeelNimbus();
            refres();

            cargar_notificacion();

            Instancias.jp_caja.refrescar_caja();
            set_Defecto(Instancias.jp_caja);
//        Main.setLookanFeelNimbus();   

        } catch (Exception e) {
            Util.error(e, "Error al mostrar componentes por defecto ");
        }


    }//GEN-LAST:event_formWindowOpened

    private void formFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_formFocusGained
        // TODO add your handling code here:
//         this.refres();


    }//GEN-LAST:event_formFocusGained

    private void formFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_formFocusLost
        // TODO add your handling code here:

    }//GEN-LAST:event_formFocusLost

    private void jToggleButton_MENUActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton_MENUActionPerformed
        // TODO add your handling code here:
//        cargar_panel(Instancias.jp_insumos);
        cargar_panel(Instancias.jp_alimentos);
    }//GEN-LAST:event_jToggleButton_MENUActionPerformed

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        // TODO add your handling code here:
//        Main.crear_movimiento();
        cargar_panel(Instancias.jp_parametros);
    }//GEN-LAST:event_jLabel2MouseClicked

    private void jToggleButton_INVORMESActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton_INVORMESActionPerformed
        // TODO add your handling code here:}
        Instancias.jp_informes.refrescar_estado_general();
        cargar_panel(Instancias.jp_informes);

//        cargar_panel(Instancias.jp_proveedores);
    }//GEN-LAST:event_jToggleButton_INVORMESActionPerformed

    private void jToggleButton_USUARIOSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton_USUARIOSActionPerformed
        // TODO add your handling code here:
        cargar_panel(Instancias.jp_usuarios);
    }//GEN-LAST:event_jToggleButton_USUARIOSActionPerformed

    private void jToggleButton_CLIENTESActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton_CLIENTESActionPerformed
        // TODO add your handling code here:
        try {
            cargar_panel(Instancias.jp_clientes);
            if (!JFPrincipal.inicio_clientes) {
                JFPrincipal.inicio_clientes = true;
                Instancias.jp_clientes.refrescar_tabla();
            }
        } catch (Exception e) {
            Util.error(e, "error al refrescar clientes");
        }

//       
    }//GEN-LAST:event_jToggleButton_CLIENTESActionPerformed

    private void jToggleButton_CAJAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton_CAJAActionPerformed
        // TODO add your handling code here:
        cargar_panel(Instancias.jp_caja);
    }//GEN-LAST:event_jToggleButton_CAJAActionPerformed

    private void formWindowLostFocus(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowLostFocus
        // TODO add your handling code here:
//        setVisible(false);
//        setUndecorated(true);
//        setOpacity(.8f);
//        setVisible(true);
//        setOpacity(0.8f);
    }//GEN-LAST:event_formWindowLostFocus

    private void formWindowGainedFocus(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowGainedFocus
////
////        setVisible(false);
//        setOpacity(1f);
//        setUndecorated(false);
////        setOpacity(1.0f)
//        
//         setVisible(true);
    }//GEN-LAST:event_formWindowGainedFocus

    private void jocHyperlink1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink1ActionPerformed
        // TODO add your handling code here:
        set_estado(MINIMIZADO);
    }//GEN-LAST:event_jocHyperlink1ActionPerformed

    private void jocHyperlink3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink3ActionPerformed
        // TODO add your handling code here:
        set_estado(CERRAR);
    }//GEN-LAST:event_jocHyperlink3ActionPerformed

    private void jocHyperlink2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink2ActionPerformed
        // TODO add your handling code here:
        set_estado(MAXIMIZAR);
    }//GEN-LAST:event_jocHyperlink2ActionPerformed

    private void formComponentResized(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentResized
        // TODO add your handling code here:
//         doLayout();
//         jPanel_Contenido.doLayout();
//         jPanel_Contenido.updateUI();

    }//GEN-LAST:event_formComponentResized

    private void jToggleButton_CURSOSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton_CURSOSActionPerformed
        // TODO add your handling code here:
        cargar_panel(Instancias.jp_cursos);
    }//GEN-LAST:event_jToggleButton_CURSOSActionPerformed

    private void jToggleButton_vista1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton_vista1ActionPerformed
        // TODO add your handling code here:
        if (Instancias.jd_alerta.get_alarmas() > 0) {
            Instancias.jd_alerta.setVisible(true);
        }
    }//GEN-LAST:event_jToggleButton_vista1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(JFPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(JFPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(JFPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(JFPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
//        java.awt.EventQueue.invokeLater(new Runnable() {
//            public void run() {
        new JFPrincipal().setVisible(true);
//            }
//        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private LIB.JPanelTransparente jPanelTransparente2;
    private static javax.swing.JPanel jPanel_Contenido;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JToggleButton jToggleButton_CAJA;
    private javax.swing.JToggleButton jToggleButton_CASILLEROS;
    private javax.swing.JToggleButton jToggleButton_CLIENTES;
    private javax.swing.JToggleButton jToggleButton_CUARTOS;
    private javax.swing.JToggleButton jToggleButton_CURSOS;
    private javax.swing.JToggleButton jToggleButton_INVORMES;
    private javax.swing.JToggleButton jToggleButton_MENU;
    private javax.swing.JToggleButton jToggleButton_PEDIDOS;
    private javax.swing.JToggleButton jToggleButton_PRODUCTOS;
    private javax.swing.JToggleButton jToggleButton_USUARIOS;
    private javax.swing.JToggleButton jToggleButton_vista;
    private javax.swing.JToggleButton jToggleButton_vista1;
    private org.jdesktop.swingx.JXImagePanel jXImagePanel1;
    private static com.xzq.osc.JocCoverPane jocCoverPane1;
    private com.xzq.osc.JocHyperlink jocHyperlink1;
    private com.xzq.osc.JocHyperlink jocHyperlink2;
    private com.xzq.osc.JocHyperlink jocHyperlink3;
    // End of variables declaration//GEN-END:variables

}
