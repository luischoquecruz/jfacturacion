/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.pedidos;

import java.awt.Color;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import modelo.clases.AlimentoCocina;
import modelo.clases.Casillero;
import modelo.clases.CuartoPrivado;
import modelo.clases.Pedido;
import modelo.clases.Producto;
import modelo.control.UsuarioJpaController;
import modulos.inicio.Instancias;

import recursos.Util;

/**
 *
 * @author Lui
 */
public final class JP_Objeto extends javax.swing.JPanel {

//    ImageIcon plato = new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/plato.png"));
//    new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/plato.png"))
//    ImageIcon usr = new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/usr.png"));
    boolean verificando = false;
    private Object objeto;

    public JP_Objeto(Object objeto) {
        initComponents();
        this.objeto = objeto;
        jocHyperlink_CANTIDAD.setVisible(false);
        cargar();
        setVisible(false);

    }

    public void cargar() {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    jocHyperlink_CANTIDAD.setText("");
                    String info = "";
                    String del1 = "";
                    String del2 = "";
                    if (objeto instanceof Producto) {
                        labeL_PRECIO.setText("" + getProducto().getPrecio());
                        del1 = getProducto().getHabilitado() ? "" : "<strike>";
                        del2 = getProducto().getHabilitado() ? "" : "</strike>";
                        jLNombre.setText("<html><b><p align='center'>" + del1 + getProducto().getNombre() + del2 + "</p></b></html>");
                        set_activo(getProducto().getHabilitado());
                        if (getProducto().getCategoria().equalsIgnoreCase("ingreso")) {
                            jLImagen.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/usr.png")));
                        }
                        if (getProducto().getControlStock()) {
                            jocHyperlink_CANTIDAD.setVisible(true);
                            jocHyperlink_CANTIDAD.setText(getProducto().getCantidad() + "u");//revisar stock
                            set_activo(getProducto().getCantidad() > 0 && getProducto().getHabilitado());
                            try {
                                int total_cesta = Instancias.jp_ventas.get_Cesta().get_Total_Cesta_NoRegistrado(objeto);//referenicia en caso de que el pedido no este registrado todavia
                                int cantidad_disponible = Instancias.productos_db.getStock(getProducto());
                                Util.log("PRODUCTO cant_disponible:" + cantidad_disponible + " cantidad cesta:" + total_cesta);
                                boolean ret = cantidad_disponible > (total_cesta) && cantidad_disponible > 0 && getProducto().getHabilitado();
                                jocHyperlink_CANTIDAD.setText((cantidad_disponible - total_cesta) + "u.");//revisar stock
                                getProducto().setHabilitado(ret);
                                set_activo(ret);
                            } catch (Exception e) {
                            }
                        }

                    } else if (objeto instanceof Casillero) {
                        del1 = getCasillero().getDisponible() ? "" : "<strike>";
                        del2 = getCasillero().getDisponible() ? "" : "</strike>";
                        labeL_PRECIO.setVisible(false);
                        jLNombre.setText("<html><b><p align='center'>" + del1 + "Casillero" + del2 + "</p></b></html>");
                        jLImagen.setIcon(null);
                        jLImagen.setText("" + getCasillero().getId());
                        jLImagen.setForeground(Color.blue);
                        set_activo(getCasillero().getDisponible());//revisar
                        String tt="";
                        for(String s:getCasillero().getAsignado().split(";")){
                            tt+=s+"<br>";
                        }
                        jLImagen.setToolTipText(Util.Html(tt, Color.RED, false, false, true,6));
                        

                    } else if (objeto instanceof CuartoPrivado) {
                        del1 = getCuarto().getDisponible() ? "" : "<strike>";
                        del2 = getCuarto().getDisponible() ? "" : "</strike>";
                        jLImagen.setText(getCuarto().getId() + "");
                        jLNombre.setText("<html><b><p align='center'>" + del1 + "Cuarto Privado" + del2 + "</p></b></html>");
                        labeL_PRECIO.setText("" + getCuarto().getPrecio());
                        jocHyperlink_CANTIDAD.setText("tiempo...");

                        jLImagen.setIcon(null);
                        jLImagen.setForeground(Color.lightGray);
                        set_activo(getCuarto().getDisponible());
                        jLImagen.setToolTipText(Util.Html(getCuarto().getAsignado(), Color.ORANGE, true, false, true));
                    } else if (objeto instanceof AlimentoCocina) {
                        del1 = getAlimento().getHabilitado() ? "" : "<strike>";
                        del2 = getAlimento().getHabilitado() ? "" : "</strike>";
                        jLNombre.setText("<html><b><p align='center'>" + del1 + getAlimento().getNombre() + del2 + "</p></b></html>");
                        labeL_PRECIO.setText("" + getAlimento().getPrecio());
                        set_activo(getAlimento().getHabilitado());
                    } else {
                        Util.error("Objeto null");
                    }
//                    jLNombre.setForeground(jLImagen.getForeground());
                } catch (Exception e) {
                    Util.error(e, "Error al cargar img..." + e.toString());
                }
//                verificar_stock();
                return null;
            }
        };
        tarea.run();

    }

    private void set_activo(boolean activo) {
        jLImagen.setEnabled(activo);
        jLNombre.setEnabled(activo);
        this.setEnabled(activo);
    }

    public void aumentar() {
        try {
//            verificar_stock();
            this.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 153, 0), 4, true));
            this.doLayout();
            this.repaint();
            jLNombre.setFont(new java.awt.Font("Arial Narrow", 0, 20));
            jLImagen.setFont(new java.awt.Font("Arial Narrow", 0, 80));
        } catch (Exception e) {
        }
    }

    public void restablecer() {
        try {
            setBorder(null);
//            verificar_stock();
            jLNombre.setFont(new java.awt.Font("Arial Narrow", 0, 15));
            jLImagen.setFont(new java.awt.Font("Arial Narrow", 0, 60));
        } catch (Exception e) {
        }
    }

//    private ImageIcon cortar_img(Archivo a) {
//        ImageIcon ret = new javax.swing.ImageIcon(getClass().getResource("/com/egi/santiago/recursos/img/productos/plato.png"));
//        try {
//            if (a == null) {
//                return ret;
//            } else {
//                ret = new javax.swing.ImageIcon(a.getContenido());
//            }
//            Image img = ret.getImage();
//
//            Timer timer = new Timer();
//            TimerTask timerColor = new TimerTask() {
//                @Override
//                public void run() {
//                    Util.mostrarMensaje_Tray("ejecutando.." + Util.fecha());
//                }
//            };
//            timer.schedule(timerColor, 1000, 350);
//        } catch (Exception e) {
//            Util.error(e, "Error al recortar la imagen...");
//        }
//        return ret;
//    }
    private void agregar() {

        //Util.log_GUI("agregando :"+objeto.toString());
        if (!Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.REGISTRAR_VENTAS)) {
            return;
        }
        try {

            if (jLNombre.isEnabled()) {
                Instancias.jp_ventas.get_Cesta().agregar_elemento(objeto);
            } else if (objeto instanceof Casillero) {
                // carga el detalle del pedido asignado al casillero 
                int op = JOptionPane.showConfirmDialog(this, Util.Html("Mostrar detalle del Pedido? <br> casillero  ºN:" + ((Casillero) objeto).getId() , Color.RED, false, false, true,5), "Ver detalle del pedido", JOptionPane.YES_NO_OPTION);
                if (op == 0) {
                    List<Pedido> pedidos = Instancias.pedidos_db.listar();
                    for (Pedido pp : pedidos) {
                        for (Casillero c : pp.getCasilleroList()) {
                            if (c.getId().compareTo(((Casillero) objeto).getId()) == 0) {
                                Instancias.jp_ventas.get_Cesta().set_Pedido(pp);
                                break;
                            }
                        }
                    }
                }

            }
        } catch (Exception e) {
            Util.error(e, "Error al agregar desde el objeto");
        }

    }

    public void verificar_stock() {

        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    while (verificando) {
                        Thread.sleep(200);
                    }
                    verificando = true;

                    boolean ret = false;
                    if (objeto instanceof AlimentoCocina) {
                        objeto = Instancias.alimentos_db.findAlimentoCocina(((AlimentoCocina) objeto).getId());
//                        AlimentoCocina p=(AlimentoCocina)objeto;   
                        cargar();
                    } else if (objeto instanceof Producto) {
                        objeto = Instancias.productos_db.findProducto(((Producto) objeto).getId());
                        cargar();
                        Producto p = (Producto) objeto;
                        if (!p.getCategoria().equalsIgnoreCase("INGRESO")) {// se ovia al producto tipo ingreso eso no se controla la cantidad
                            if (p.getControlStock()) {
                                int total_cesta = Instancias.jp_ventas.get_Cesta().get_Total_Cesta_NoRegistrado(objeto);//referenicia en caso de que el pedido no este registrado todavia
                                int cantidad_disponible = Instancias.productos_db.getStock(p);
                                Util.log("PRODUCTO cant_disponible:" + cantidad_disponible + " cantidad cesta:" + total_cesta);
                                ret = cantidad_disponible > (total_cesta) && cantidad_disponible > 0 && getProducto().getHabilitado();
                                jocHyperlink_CANTIDAD.setText((cantidad_disponible - total_cesta) + "u.");//revisar stock
                                p.setHabilitado(ret);
                                set_activo(ret);
                            }
                        }
                    } else if (objeto instanceof CuartoPrivado) {
                        //verificar rango
                        objeto = Instancias.cuartos_db.getCuarto(((CuartoPrivado) objeto).getId());
                        //cargar las referencias a las reservas...
                        cargar();
                    } else if (objeto instanceof Casillero) {
                        objeto = Instancias.casilleros_db.findCasillero(((Casillero) objeto).getId());

                        int total_cesta = Instancias.jp_ventas.get_Cesta().get_Total_Cesta_NoRegistrado(objeto);
                        Util.log("CASILLERO cant_cesta:" + total_cesta);
                        ret = total_cesta == 0 && ((Casillero) objeto).getDisponible();
                        ((Casillero) objeto).setDisponible(ret);
                        cargar();
                        set_activo(ret);
                    }
//                    set_activo(ret);
//                    cargar();
                    Util.log("Verificando stock..." + ret);
                } catch (Exception e) {
                    Util.error(e, "Error al verificar stock comp pro...");
                }
                verificando = false;

                return null;
            }
        };
        tarea.run();
    }

    public void refrescar_stock() {

    }

    public void refres() {
//        this.updateUI();
//        this.repaint();
    }

    public Producto getProducto() {
        if (objeto instanceof Producto) {
            return (Producto) objeto;
        } else {
            return null;
        }
    }

    public CuartoPrivado getCuarto() {
        if (objeto instanceof CuartoPrivado) {
            return (CuartoPrivado) objeto;
        } else {
            return null;
        }
    }

    public Casillero getCasillero() {
        if (objeto instanceof Casillero) {
            return (Casillero) objeto;
        } else {
            return null;
        }
    }

    public AlimentoCocina getAlimento() {
        if (objeto instanceof AlimentoCocina) {
            return (AlimentoCocina) objeto;
        } else {
            return null;
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLNombre = new javax.swing.JLabel();
        jLImagen = new javax.swing.JLabel();
        labeL_PRECIO = new org.edisoncor.gui.label.LabelRound();
        jocHyperlink_CANTIDAD = new com.xzq.osc.JocHyperlink();

        setMaximumSize(new java.awt.Dimension(200, 200));
        setMinimumSize(new java.awt.Dimension(135, 120));
        setOpaque(false);
        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseMoved(java.awt.event.MouseEvent evt) {
                formMouseMoved(evt);
            }
        });
        addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                formFocusLost(evt);
            }
        });
        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                formMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                formMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                formMouseExited(evt);
            }
        });
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLNombre.setFont(new java.awt.Font("Arial Narrow", 0, 15)); // NOI18N
        jLNombre.setForeground(new java.awt.Color(255, 102, 0));
        jLNombre.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLNombre.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jLNombre.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jLNombre.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLNombreMouseClicked(evt);
            }
        });
        add(jLNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 80, 135, 40));

        jLImagen.setFont(new java.awt.Font("Arial Narrow", 0, 60)); // NOI18N
        jLImagen.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLImagen.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/plato.png"))); // NOI18N
        jLImagen.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jLImagen.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jLImagenFocusGained(evt);
            }
        });
        jLImagen.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLImagenMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLImagenMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLImagenMouseExited(evt);
            }
        });
        jLImagen.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                jLImagenComponentShown(evt);
            }
        });
        add(jLImagen, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 5, 90, 90));

        labeL_PRECIO.setBackground(new java.awt.Color(255, 102, 0));
        labeL_PRECIO.setText("0.0");
        labeL_PRECIO.setColorDeBorde(new java.awt.Color(204, 153, 0));
        labeL_PRECIO.setColorDeSegundoBorde(new java.awt.Color(255, 102, 0));
        labeL_PRECIO.setColorDeSombra(new java.awt.Color(204, 102, 0));
        labeL_PRECIO.setFont(new java.awt.Font("Arial Narrow", 0, 18)); // NOI18N
        add(labeL_PRECIO, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 50, -1));

        jocHyperlink_CANTIDAD.setFont(new java.awt.Font("Arial Narrow", 0, 16)); // NOI18N
        jocHyperlink_CANTIDAD.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                jocHyperlink_CANTIDADFocusLost(evt);
            }
        });
        jocHyperlink_CANTIDAD.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jocHyperlink_CANTIDADMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jocHyperlink_CANTIDADMouseExited(evt);
            }
        });
        jocHyperlink_CANTIDAD.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink_CANTIDADActionPerformed(evt);
            }
        });
        add(jocHyperlink_CANTIDAD, new org.netbeans.lib.awtextra.AbsoluteConstraints(76, 0, 60, 20));
        jocHyperlink_CANTIDAD.setVisible(false);
    }// </editor-fold>//GEN-END:initComponents

    private void formMouseMoved(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_formMouseMoved
        // TODO add your handling code here:

    }//GEN-LAST:event_formMouseMoved

    private void formMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_formMouseEntered
        // TODO add your handling code here:
        aumentar();
    }//GEN-LAST:event_formMouseEntered

    private void formMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_formMouseExited
        // TODO add your handling code here:
        restablecer();
    }//GEN-LAST:event_formMouseExited

    private void formFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_formFocusLost
        // TODO add your handling code here:
        restablecer();

    }//GEN-LAST:event_formFocusLost

    private void jLImagenMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLImagenMouseEntered
        // TODO add your handling code here:
        aumentar();
    }//GEN-LAST:event_jLImagenMouseEntered

    private void jLImagenMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLImagenMouseExited
        // TODO add your handling code here:
        restablecer();
    }//GEN-LAST:event_jLImagenMouseExited

    private void jLImagenMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLImagenMouseClicked
        // TODO add your handling code here:
        agregar();
    }//GEN-LAST:event_jLImagenMouseClicked

    private void jLNombreMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLNombreMouseClicked
        // TODO add your handling code here:
        agregar();
    }//GEN-LAST:event_jLNombreMouseClicked

    private void formMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_formMouseClicked
        // TODO add your handling code here:
        agregar();
    }//GEN-LAST:event_formMouseClicked

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        // TODO add your handling code here:

    }//GEN-LAST:event_formComponentShown

    private void jLImagenComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_jLImagenComponentShown
        // TODO add your handling code here:

    }//GEN-LAST:event_jLImagenComponentShown

    private void jLImagenFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jLImagenFocusGained
        // TODO add your handling code here:
//        verificar_stock();
    }//GEN-LAST:event_jLImagenFocusGained

    private void jocHyperlink_CANTIDADFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jocHyperlink_CANTIDADFocusLost
        // TODO add your handling code here:
        restablecer();
    }//GEN-LAST:event_jocHyperlink_CANTIDADFocusLost

    private void jocHyperlink_CANTIDADMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jocHyperlink_CANTIDADMouseEntered
        // TODO add your handling code here:
        aumentar();
    }//GEN-LAST:event_jocHyperlink_CANTIDADMouseEntered

    private void jocHyperlink_CANTIDADMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jocHyperlink_CANTIDADMouseExited
        // TODO add your handling code here:
        restablecer();
    }//GEN-LAST:event_jocHyperlink_CANTIDADMouseExited

    private void jocHyperlink_CANTIDADActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink_CANTIDADActionPerformed
        // TODO add your handling code here:
        //        quitar();
    }//GEN-LAST:event_jocHyperlink_CANTIDADActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLImagen;
    private javax.swing.JLabel jLNombre;
    private com.xzq.osc.JocHyperlink jocHyperlink_CANTIDAD;
    private org.edisoncor.gui.label.LabelRound labeL_PRECIO;
    // End of variables declaration//GEN-END:variables

}
