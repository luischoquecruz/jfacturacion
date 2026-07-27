/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.clientes;

import ds.desktop.notify.DesktopNotify;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import modelo.clases.Mensualidad;
import modelo.clases.PagosClientes;
import modelo.control.UsuarioJpaController;
import modulos.informes.Reportes;
import modulos.inicio.Instancias;
import recursos.Util;

/**
 *
 * @author Cepi
 */
public class JD_ListasClientes_Mensuales extends javax.swing.JDialog {

    /**
     * Creates new form JD_Clientes_Mensual
     */
    boolean ocupado = false;
    List<Mensualidad> mensualidades = new ArrayList<>();
    List<PagosClientes> historial_pagos = new ArrayList<>();
    Mensualidad mensualidad_sel = null;

    public JD_ListasClientes_Mensuales() {
        super(new JFrame());
        try {
            initComponents();
            setLocationRelativeTo(null);
            Util.FilterJtable(jTable1, textFieldRoundIcon1, 1);
        } catch (Exception e) {
        }

    }

    public void cargar_Tabla() {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    int fila_sel = jTable1.getSelectedRow();
                    jTable1.clearSelection();
                    //""N°", "ID", "Nombre", "Cargo", "Habilitado"
                    while (ocupado) {
                        Thread.sleep(500);
                    }
                    ocupado = true;

                    DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();

                    mensualidades = Instancias.mensualidad_db.listar();
                    modelo.setRowCount(mensualidades.size());
                    int fila = -1;

                    for (Mensualidad u : mensualidades) {
                        fila++;
                        try {
                            modelo.setValueAt(u.getId(), fila, 0);
                            modelo.setValueAt(formato(u.getCliente().getNombre(), u), fila, 1);
                            modelo.setValueAt(formato(u.getCosto() + "", u), fila, 2);
                            modelo.setValueAt(formato(u.getObservacion(), u), fila, 3);
                            modelo.setValueAt(formato(Util.formato(u.getFecha(), 10), u), fila, 4);
                            modelo.setValueAt(formato(Util.formato(u.getNotificacion(), 0), u), fila, 5);
                        } catch (Exception e) {
                        }

                    }
                    if (fila_sel != -1) {
                        jTable1.setRowSelectionInterval(fila_sel, fila_sel);
                    }
                } catch (Exception e) {
                    ocupado = false;
                    Util.error(e, "Error al cargar la tabla  de clientes con pago mensual..." + e.toString());
                }
                ocupado = false;

                cargar_Tabla_HistorialPagos();
                return null;
            }
        };
        tarea.run();
    }

    public void editar() {
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_DEPOSITOS_CLIENTES)) {
            int fila = jTable1.getSelectedRow();
            if (fila != -1) {
                new JD_Editar_Mensualidad(mensualidades.get(fila)).setVisible(true);
            }
        }

    }

    public String formato(String t, Mensualidad men) {
        String ret = t;
        try {
            if (men.getBaja()) {
                ret = Util.Html(ret, Color.RED, false, true, false);
            }
        } catch (Exception e) {
        }
        return ret;
    }

    public JD_ListasClientes_Mensuales(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    Mensualidad get_Mensualidad_Seleccionada() {
        Mensualidad ret = null;
        try {
            int fila = jTable1.getSelectedRow();
            if (fila != -1) {
                int id = Integer.valueOf(jTable1.getValueAt(fila, 0).toString());
                ret = Instancias.mensualidad_db.findMensualidad(id);
            }
        } catch (Exception e) {
            Util.error(e, "Error al obtener la mensualidad seleccionada");
        }
        return ret;
    }

    public void agregar_pago() {
        try {

            if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_DEPOSITOS_CLIENTES)) {
                Mensualidad men = get_Mensualidad_Seleccionada();
                if (men != null) {
                    PagosClientes p = new PagosClientes();
                    p.setCliente(men.getCliente());
                    p.setUsuario(Instancias.usuario);
                    p.setFecha(Util.get_Fecha_Server());

                    this.setVisible(false);
                    new JD_Edit_PagoMensual(p).setVisible(true);
                }
            }

        } catch (Exception e) {
            Util.error(e, "Error al agregar un pago mensual");
        }
    }

    public void anular() {
        try {
            if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_DEPOSITOS_CLIENTES)) {
                int fila = jTable2.getSelectedRow();
                if (fila != -1) {
                    PagosClientes pago = historial_pagos.get(fila);
                    if (pago.isAnulado()) {
                        Util.mostrarMensaje_Tray("Este pago ya fue anulado ! ", DesktopNotify.FAIL);
                    } else {
                        String t = "";
                        while (t.trim().isEmpty()) {
                            t = JOptionPane.showInputDialog(this, "Para anular el pago ingrese el motivo!", "Anular pago", JOptionPane.YES_NO_OPTION);
                        }
                        if (!t.trim().isEmpty()) {
                            pago.setObservacion(t);
                            if (Instancias.mensualidad_db.anular_deposito(pago)) {
                                Util.mostrarMensaje_Tray("El deposito fue anulado!", DesktopNotify.SUCCESS);
                                cargar_Tabla_HistorialPagos();
                            } else {
                                Util.mostrarMensaje_Tray("Nose pudo anular el pago!", DesktopNotify.ERROR);
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            Util.error(e, "Error al anular el pago mensual");
        }
    }

    //------------------------------
    public void cargar_Tabla_HistorialPagos() {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {

                    jTable2.clearSelection();
                    //""N°", "ID", "Nombre", "Cargo", "Habilitado"
                    while (ocupado) {
                        Thread.sleep(500);
                    }
                    ocupado = true;
                    historial_pagos = new ArrayList<>();
                    DefaultTableModel modelo = (DefaultTableModel) jTable2.getModel();

                    Mensualidad men = get_Mensualidad_Seleccionada();
                    if (men != null) {
                        jLabel2.setText(men.getCliente().getCi() + " - " + men.getCliente().getNombre());
                        jLabel6.setText(men.getCosto() + " Bs.-");
                        jLabel4.setText(Util.formato(men.getFecha(), 12));
                        jLabel8.setText("La notificacion de alerta  programado para el :" + Util.formato(men.getNotificacion(), 0));
                        historial_pagos = Instancias.mensualidad_db.historial_pagos(men.getCliente());
                        if (!historial_pagos.isEmpty()) {
                            tabbedSelector21.setSelectedIndex(1);

                        } else {
                            Util.mostrarMensaje_Tray("El cliente no tiene registros de pagos !", DesktopNotify.INFORMATION);
                        }
                    }

                    modelo.setRowCount(historial_pagos.size());
                    int fila = -1;

                    for (PagosClientes u : historial_pagos) {
                        fila++;
                        try {
                            modelo.setValueAt(formato2(u.getId() + "", u), fila, 0);
                            modelo.setValueAt(formato2(Util.formato(u.getFecha(), 10), u), fila, 1);
                            modelo.setValueAt(formato2(u.getMonto() + "", u), fila, 2);
                            modelo.setValueAt(formato2(u.getConcepto() + " " + u.getObservacion() != null ? u.getObservacion() : "", u), fila, 3);
                            modelo.setValueAt(formato2(u.getUsuario().getNombre(), u), fila, 4);
                        } catch (Exception e) {
                            Util.error(e, "Error al recorrer historial ");
                        }

                    }

                } catch (Exception e) {
                    ocupado = false;
                    Util.error(e, "Error al cargar historial de pago mensual del cliente.." + e.toString());
                }
                ocupado = false;

                return null;
            }
        };
        tarea.run();
    }

    public String formato2(String t, PagosClientes men) {
        String ret = t;
        try {
            if (men.isAnulado()) {
                ret = Util.Html(ret, Color.RED, false, true, false);
            }
        } catch (Exception e) {
        }
        return ret;
    }

    public void imprimir_recibo() {
        try {
            int fila = jTable2.getSelectedRow();
            if (fila != -1) {
                new Reportes().Mostrar_Recibo(historial_pagos.get(fila));
            }
        } catch (Exception e) {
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
        bindingGroup = new org.jdesktop.beansbinding.BindingGroup();

        jLabel7 = new javax.swing.JLabel();
        tabbedSelector21 = new org.edisoncor.gui.tabbedPane.TabbedSelector2();
        jPanel3 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jocHyperlink1 = new com.xzq.osc.JocHyperlink();
        jocHyperlink2 = new com.xzq.osc.JocHyperlink();
        jocHyperlink3 = new com.xzq.osc.JocHyperlink();
        jocHyperlink4 = new com.xzq.osc.JocHyperlink();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        textFieldRoundIcon1 = new org.edisoncor.gui.textField.TextFieldRoundIcon();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jPanel6 = new javax.swing.JPanel();
        jocHyperlink5 = new com.xzq.osc.JocHyperlink();
        jocHyperlink6 = new com.xzq.osc.JocHyperlink();
        jocHyperlink7 = new com.xzq.osc.JocHyperlink();
        jocHyperlink8 = new com.xzq.osc.JocHyperlink();

        jLabel7.setText("jLabel7");

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Lista de clientes con pago mensual");
        setModal(true);
        addWindowFocusListener(new java.awt.event.WindowFocusListener() {
            public void windowGainedFocus(java.awt.event.WindowEvent evt) {
                formWindowGainedFocus(evt);
            }
            public void windowLostFocus(java.awt.event.WindowEvent evt) {
            }
        });
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        tabbedSelector21.setBackground(new java.awt.Color(255, 255, 255));
        tabbedSelector21.setForeground(new java.awt.Color(255, 102, 0));
        tabbedSelector21.setColorBackGround(new java.awt.Color(255, 255, 255));
        tabbedSelector21.setColorDeBorde(new java.awt.Color(255, 255, 255));
        tabbedSelector21.setColorDeSegundoBorde(new java.awt.Color(255, 102, 0));
        tabbedSelector21.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        tabbedSelector21.setSelectionColor(new java.awt.Color(102, 102, 102));

        jPanel3.setOpaque(false);

        jPanel1.setOpaque(false);

        jocHyperlink1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/pencil_drawing_24px.png"))); // NOI18N
        jocHyperlink1.setText("Editar Registro Mensualidad");

        org.jdesktop.beansbinding.Binding binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink1, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink1ActionPerformed(evt);
            }
        });

        jocHyperlink2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/rent_24px.png"))); // NOI18N
        jocHyperlink2.setText("Ver Depositos");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink2, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink2ActionPerformed(evt);
            }
        });

        jocHyperlink3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/plus_+_24px.png"))); // NOI18N
        jocHyperlink3.setText("Agregar Deposito");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink3, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink3ActionPerformed(evt);
            }
        });

        jocHyperlink4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/synchronize_24px.png"))); // NOI18N
        jocHyperlink4.setText("Refrescar");
        jocHyperlink4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink4ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 325, Short.MAX_VALUE)
                .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(50, 50, 50)
                .addComponent(jocHyperlink4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(14, Short.MAX_VALUE))
        );

        jTable1.setFont(new java.awt.Font("Tahoma", 0, 15)); // NOI18N
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nro", "Cliente", "Costo", "Descripcion", "Registro", "Notificacion"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setOpaque(false);
        jTable1.setRowHeight(20);
        jTable1.setSelectionBackground(new java.awt.Color(102, 102, 102));
        jTable1.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable1.setShowVerticalLines(false);
        jScrollPane1.setViewportView(jTable1);
        jTable1.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        Util.dimensionar(jTable1, 0, 20, 60);
        Util.dimensionar(jTable1, 2, 80, 130);
        Util.dimensionar(jTable1, 4, 120, 180);
        Util.dimensionar(jTable1, 5, 120, 180);

        jPanel2.setOpaque(false);

        textFieldRoundIcon1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        textFieldRoundIcon1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/search_24px.png"))); // NOI18N
        textFieldRoundIcon1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                textFieldRoundIcon1KeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(textFieldRoundIcon1, javax.swing.GroupLayout.PREFERRED_SIZE, 355, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(textFieldRoundIcon1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addGap(12, 12, 12))
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(7, 7, 7)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 567, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        tabbedSelector21.addTab("Lista de Clientes VIP", jPanel3);

        jPanel4.setOpaque(false);

        jPanel5.setOpaque(false);

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        jLabel1.setText("Cliente:");

        jLabel2.setForeground(new java.awt.Color(153, 51, 0));
        jLabel2.setText(" ");

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        jLabel3.setText("Fecha registro:");

        jLabel4.setForeground(new java.awt.Color(153, 51, 0));
        jLabel4.setText(" ");

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        jLabel5.setText("Pago mensual:");

        jLabel6.setForeground(new java.awt.Color(153, 51, 0));
        jLabel6.setText("  ");

        jLabel8.setForeground(new java.awt.Color(153, 51, 0));
        jLabel8.setText("  ");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel5)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 335, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(97, 97, 97)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 11, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6)
                    .addComponent(jLabel8))
                .addContainerGap())
        );

        jTable2.setFont(new java.awt.Font("Arial Narrow", 0, 16)); // NOI18N
        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Id", "Fecha", "Monto", "Concepto", "Usuario"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable2.setRowHeight(20);
        jTable2.setSelectionBackground(new java.awt.Color(102, 102, 102));
        jTable2.setShowVerticalLines(false);
        jScrollPane2.setViewportView(jTable2);
        Util.dimensionar(jTable2, 0, 20, 40);
        Util.dimensionar(jTable2, 1, 130, 130);
        Util.dimensionar(jTable2, 2, 100, 100);
        Util.dimensionar(jTable2, 4, 200, 320);

        jPanel6.setOpaque(false);

        jocHyperlink5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/plus_+_24px.png"))); // NOI18N
        jocHyperlink5.setText("Agregar Deposito");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink5, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink5ActionPerformed(evt);
            }
        });

        jocHyperlink6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/synchronize_24px.png"))); // NOI18N
        jocHyperlink6.setText("Refrescar");

        jocHyperlink7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/unavailable_24px.png"))); // NOI18N
        jocHyperlink7.setText("Anular");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable2, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink7, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink7ActionPerformed(evt);
            }
        });

        jocHyperlink8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/print_24px.png"))); // NOI18N
        jocHyperlink8.setText("Imprimir Comprobante");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable2, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink8, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink8ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addComponent(jocHyperlink5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(55, 55, 55)
                .addComponent(jocHyperlink7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(jocHyperlink8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jocHyperlink6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jocHyperlink5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 542, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        tabbedSelector21.addTab("Historial de pagos", jPanel4);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabbedSelector21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabbedSelector21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        bindingGroup.bind();

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        // TODO add your handling code here:
        cargar_Tabla();
    }//GEN-LAST:event_formWindowOpened

    private void textFieldRoundIcon1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_textFieldRoundIcon1KeyReleased
        // TODO add your handling code here:
//        buscar();
    }//GEN-LAST:event_textFieldRoundIcon1KeyReleased

    private void jocHyperlink1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink1ActionPerformed
        // TODO add your handling code here:
        editar();
    }//GEN-LAST:event_jocHyperlink1ActionPerformed

    private void jocHyperlink4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink4ActionPerformed
        // TODO add your handling code here:
        cargar_Tabla();
    }//GEN-LAST:event_jocHyperlink4ActionPerformed

    private void jocHyperlink3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink3ActionPerformed
        // TODO add your handling code here:
        agregar_pago();
    }//GEN-LAST:event_jocHyperlink3ActionPerformed

    private void jocHyperlink2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink2ActionPerformed
        // TODO add your handling code here:
        cargar_Tabla_HistorialPagos();
    }//GEN-LAST:event_jocHyperlink2ActionPerformed

    private void jocHyperlink5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink5ActionPerformed
        // TODO add your handling code here:
        agregar_pago();
    }//GEN-LAST:event_jocHyperlink5ActionPerformed

    private void jocHyperlink7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink7ActionPerformed
        // TODO add your handling code here:
        anular();
    }//GEN-LAST:event_jocHyperlink7ActionPerformed

    private void jocHyperlink8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink8ActionPerformed
        // TODO add your handling code here:
        imprimir_recibo();
    }//GEN-LAST:event_jocHyperlink8ActionPerformed

    private void formWindowGainedFocus(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowGainedFocus
        // TODO add your handling code here:
        cargar_Tabla();
//         cargar_Tabla_HistorialPagos();
    }//GEN-LAST:event_formWindowGainedFocus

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
            java.util.logging.Logger.getLogger(JD_ListasClientes_Mensuales.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(JD_ListasClientes_Mensuales.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(JD_ListasClientes_Mensuales.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(JD_ListasClientes_Mensuales.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                JD_ListasClientes_Mensuales dialog = new JD_ListasClientes_Mensuales(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private com.xzq.osc.JocHyperlink jocHyperlink1;
    private com.xzq.osc.JocHyperlink jocHyperlink2;
    private com.xzq.osc.JocHyperlink jocHyperlink3;
    private com.xzq.osc.JocHyperlink jocHyperlink4;
    private com.xzq.osc.JocHyperlink jocHyperlink5;
    private com.xzq.osc.JocHyperlink jocHyperlink6;
    private com.xzq.osc.JocHyperlink jocHyperlink7;
    private com.xzq.osc.JocHyperlink jocHyperlink8;
    private org.edisoncor.gui.tabbedPane.TabbedSelector2 tabbedSelector21;
    private org.edisoncor.gui.textField.TextFieldRoundIcon textFieldRoundIcon1;
    private org.jdesktop.beansbinding.BindingGroup bindingGroup;
    // End of variables declaration//GEN-END:variables
}
