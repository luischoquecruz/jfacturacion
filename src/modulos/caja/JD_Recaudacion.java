/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.caja;

import ds.desktop.notify.DesktopNotify;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import modelo.clases.Recaudacion;
import modelo.clases.Usuario;
import modulos.inicio.Instancias;
import recursos.Util;

/**
 *
 * @author Cepi
 */
public final class JD_Recaudacion extends javax.swing.JDialog {
    
    boolean ocupado = false;
    List<Recaudacion> recaudaciones = new ArrayList<>();

    /**
     * Creates new form JD_Recaudacion
     */
    public JD_Recaudacion(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }
    
    public JD_Recaudacion() {
        super(new JFrame());
        try {
            initComponents();
            setLocationRelativeTo(null);
           // defecto();
        } catch (Exception e) {
//            Util.error(e, "Error al crear formulario de recaudaciones");
        }
    }
    
    public void defecto() {
        try {
            Usuario u = new Usuario();
            u.setNombre("Seleccione el usuario");
            jComboBox2.addItem(u);
            jComboBox2.setSelectedItem(u);
            if (Instancias.usuario.getCargo().equalsIgnoreCase("Administrador")) {
                jComboBox2.setEnabled(true);
                
            }
            jComboBox2.setSelectedItem(Instancias.usuario);
        } catch (Exception e) {
        }
    }
    
    public void refrescar() {
        if (jTabbedPane1.getSelectedIndex() == 0) {
            Cargar_Depositos_Usuario();
        } else {
            Mostrar_Historial_fecha();
        }
    }
    
    public void Cargar_Depositos_Usuario() {
        
        if (!this.isVisible()) {
            return;
        }
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                
                try {
                    
                    jTable1.clearSelection();
                    //""N°", "ID", "Nombre", "Cargo", "Habilitado"
                    while (ocupado) {
                        Thread.sleep(500);
                    }
                    ocupado = true;
                    
                    DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
                    Usuario us = (Usuario) jComboBox2.getSelectedItem();
                    recaudaciones = Instancias.recaudaciones_db.listar(us, Integer.valueOf(jSpinner1.getValue().toString()));
                    modelo.setRowCount(recaudaciones.size());
                    int fila = -1;
                    
                    for (Recaudacion u : recaudaciones) {
                        fila++;
                        try {
                            modelo.setValueAt(fila + 1, fila, 0);
                            modelo.setValueAt(Util.formato(u.getFecha(), 12), fila, 1);
                            modelo.setValueAt(u.getMonto(), fila, 2);
                            modelo.setValueAt(u.getDescripcion(), fila, 3);
                            modelo.setValueAt(u.getUsuario().toString(), fila, 4);
//                            modelo.setValueAt(u.getUsuario1().toString(), fila, 5);
                        } catch (Exception e) {
                        }
                        
                    }
                } catch (Exception e) {
                    ocupado = false;
                    Util.error(e, "Error al cargar la tabla  de recaudaciones..." + e.toString());
                }
                ocupado = false;//se asigna la clase finalizada

                return null;
                
            }
        };
        tarea.run();
    }
    
    public void Mostrar_Historial_fecha() {
        
        if (!this.isVisible()) {
            return;
        }
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                
                try {
                    
                    jTable1.clearSelection();
                    //""N°", "ID", "Nombre", "Cargo", "Habilitado"
                    while (ocupado) {
                        Thread.sleep(500);
                    }
                    ocupado = true;
                    
                    DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
                    
                    recaudaciones = Instancias.recaudaciones_db.listar_todos(jXDatePicker1.getDate(), jXDatePicker2.getDate());
                    modelo.setRowCount(recaudaciones.size());
                    int fila = -1;
                    
                    for (Recaudacion u : recaudaciones) {
                        fila++;
                        try {
                            modelo.setValueAt(fila + 1, fila, 0);
                            modelo.setValueAt(Util.formato(u.getFecha(), 12), fila, 1);
                            modelo.setValueAt(u.getMonto(), fila, 2);
                            modelo.setValueAt(u.getDescripcion(), fila, 3);
                            modelo.setValueAt(u.getUsuario().toString(), fila, 4);
//                            modelo.setValueAt(u.getUsuario1().toString(), fila, 5);
                        } catch (Exception e) {
                        }
                        
                    }
                } catch (Exception e) {
                    ocupado = false;
                    Util.error(e, "Error al cargar la tabla  de recaudaciones..." + e.toString());
                }
                ocupado = false;//se asigna la clase finalizada

                return null;
                
            }
        };
        tarea.run();
    }
    
    public void nuevo() {
        this.setVisible(false);
        new JD_Editar_Recaudacion(null).setVisible(true);
    }
    
    public void editar() {
        try {
            if (Instancias.usuario.getCargo().equalsIgnoreCase("Administrador")) {
                int fila = jTable1.getSelectedRow();
                if (fila != -1) {
                    this.setVisible(false);
                    new JD_Editar_Recaudacion(recaudaciones.get(fila)).setVisible(true);
                }
            } else {
                Util.mostrarMensaje_Tray("Solo el administrador puede modificar estos valores!", DesktopNotify.WARNING);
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

        jPanel1 = new javax.swing.JPanel();
        jocHyperlink1 = new com.xzq.osc.JocHyperlink();
        jocHyperlink3 = new com.xzq.osc.JocHyperlink();
        jocHyperlink6 = new com.xzq.osc.JocHyperlink();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jocHyperlink5 = new com.xzq.osc.JocHyperlink();
        jXDatePicker1 = new org.jdesktop.swingx.JXDatePicker();
        jXDatePicker2 = new org.jdesktop.swingx.JXDatePicker();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox();
        jocHyperlink4 = new com.xzq.osc.JocHyperlink();
        jSpinner1 = new javax.swing.JSpinner();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Administración de recaudaciones");
        setAlwaysOnTop(true);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        jocHyperlink1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/plus_+_24px.png"))); // NOI18N
        jocHyperlink1.setText("Registrar");
        jocHyperlink1.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jocHyperlink1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink1ActionPerformed(evt);
            }
        });

        jocHyperlink3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/pencil_drawing_24px.png"))); // NOI18N
        jocHyperlink3.setText("Editar");
        jocHyperlink3.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N

        org.jdesktop.beansbinding.Binding binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink3, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink3ActionPerformed(evt);
            }
        });

        jocHyperlink6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/synchronize_24px.png"))); // NOI18N
        jocHyperlink6.setText("Refrescar");
        jocHyperlink6.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jocHyperlink6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink6ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47)
                .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(219, 219, 219)
                .addComponent(jocHyperlink6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "N°", "Fecha", "Monto", "Detalle", "Depositante"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setShowVerticalLines(false);
        Util.dimensionar(jTable1, 0, 10, 40);
        Util.dimensionar(jTable1, 1, 150, 180);
        Util.dimensionar(jTable1, 2, 100, 150);
        jScrollPane1.setViewportView(jTable1);

        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Inicio");

        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Fin");

        jocHyperlink5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/graph_24px.png"))); // NOI18N
        jocHyperlink5.setText("Mostrar Historial");
        jocHyperlink5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink5ActionPerformed(evt);
            }
        });

        jXDatePicker1.setDate(Util.get_Fecha_Server()
        );
        jXDatePicker1.setFormats(new String[]{"EEEE dd 'de' MMMM 'del' yyyy"});

        jXDatePicker2.setDate(Util.get_Fecha_Server()
        );
        jXDatePicker2.setFormats(new String[]{"EEEE dd 'de' MMMM 'del' yyyy"});

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jXDatePicker1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jXDatePicker2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jocHyperlink5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(166, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jXDatePicker1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jXDatePicker2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4))
                .addGap(92, 92, 92))
        );

        jTabbedPane1.addTab("Historial de depósitos", new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/calendar_23_24px.png")), jPanel3); // NOI18N

        jLabel2.setText("Usuarios:");

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel(Instancias.usuarios_db.listar().toArray()));
        jComboBox2.setEnabled(false);

        jocHyperlink4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/search_24px.png"))); // NOI18N
        jocHyperlink4.setText("Mostrar depósitos los ultimos ");
        jocHyperlink4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink4ActionPerformed(evt);
            }
        });

        jSpinner1.setModel(new javax.swing.SpinnerNumberModel(10, 10, null, 1));

        jLabel1.setText("Registros");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 289, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jocHyperlink4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addContainerGap(55, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Recaudaciones por usuarios", new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/connected_people_24px.png")), jPanel2); // NOI18N

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTabbedPane1))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 640, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        bindingGroup.bind();

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jocHyperlink4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink4ActionPerformed
        // TODO add your handling code here:
        Cargar_Depositos_Usuario();
    }//GEN-LAST:event_jocHyperlink4ActionPerformed

    private void jocHyperlink5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink5ActionPerformed
        // TODO add your handling code here:
        Mostrar_Historial_fecha();
    }//GEN-LAST:event_jocHyperlink5ActionPerformed

    private void jocHyperlink1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink1ActionPerformed
        // TODO add your handling code here:
        nuevo();
    }//GEN-LAST:event_jocHyperlink1ActionPerformed

    private void jocHyperlink3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink3ActionPerformed
        // TODO add your handling code here:
        editar();
    }//GEN-LAST:event_jocHyperlink3ActionPerformed

    private void jocHyperlink6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink6ActionPerformed
        // TODO add your handling code here:
        refrescar();
    }//GEN-LAST:event_jocHyperlink6ActionPerformed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        // TODO add your handling code here:
        defecto();
        refrescar();
        
    }//GEN-LAST:event_formWindowOpened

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
            java.util.logging.Logger.getLogger(JD_Recaudacion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(JD_Recaudacion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(JD_Recaudacion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(JD_Recaudacion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                JD_Recaudacion dialog = new JD_Recaudacion(new javax.swing.JFrame(), true);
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
    private javax.swing.JComboBox jComboBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable1;
    private org.jdesktop.swingx.JXDatePicker jXDatePicker1;
    private org.jdesktop.swingx.JXDatePicker jXDatePicker2;
    private com.xzq.osc.JocHyperlink jocHyperlink1;
    private com.xzq.osc.JocHyperlink jocHyperlink3;
    private com.xzq.osc.JocHyperlink jocHyperlink4;
    private com.xzq.osc.JocHyperlink jocHyperlink5;
    private com.xzq.osc.JocHyperlink jocHyperlink6;
    private org.jdesktop.beansbinding.BindingGroup bindingGroup;
    // End of variables declaration//GEN-END:variables
}
