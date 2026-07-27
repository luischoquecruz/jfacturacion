/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.productos;

import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import modelo.clases.Producto;
import modelo.control.ProductoJpaController;
import modelo.control.UsuarioJpaController;
import modulos.entradas_salidas.JD_Baja;
import modulos.entradas_salidas.JD_Compra;
import modulos.entradas_salidas.JD_HistorialCompras;
import modulos.inicio.Instancias;
import recursos.Util;

/**
 *
 * @author Luis
 */
public final class JP_Lista_Productos extends javax.swing.JPanel {

    /**
     * Creates new form JP_Lista_Productos
     */
    
    ProductoJpaController ctrl = Instancias.productos_db;
    List<Producto> productos = new ArrayList<>();
    List<String> categorias = ctrl.Listar_categorias();
    
    boolean ocupado = false;
    
    public JP_Lista_Productos() {
        try {
            initComponents();
            cargar_categorias(false);
            
        } catch (Exception e) {
        }
    }
    
    public void Cargar_Lista(String categoria) {
        JP_Lista_Productos p = this;
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    
                    while (ocupado) {
                        Thread.sleep(200);
                    }
                    jTable1.clearSelection();
                    ocupado = true;
                    productos = ctrl.listar(categoria);
                    DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
                    modelo.setRowCount(productos.size());
                    
                    int fila = -1;
                    for (Producto u : productos) {
                        if (u.getCategoria().equalsIgnoreCase(categoria)) {
                            fila++;
                            modelo.setValueAt(u.getId(), fila, 0);
                            modelo.setValueAt(u.getNombre(), fila, 1);
                            modelo.setValueAt(u.getHabilitado(), fila, 2);
                            modelo.setValueAt(u.getCantidad(), fila, 3);
                            modelo.setValueAt(u.getPrecio(), fila, 4);
                            modelo.setValueAt(u.getVentas(), fila, 5);
                            modelo.setValueAt(u.getBajas(), fila, 6);
                            modelo.setValueAt(u.getCompras(), fila, 7);
                        }
                    }
                    
                } catch (Exception e) {
                    ocupado = false;
                    Util.error(e, "Error al cargar los datos de los productos..." + e.toString());
                }
                ocupado = false;//se asigna la clase finalizada
                if (Instancias.jp_productos == null) {
                    Instancias.jp_productos = p;
                }
                return null;
            }
        };
        tarea.run();
    }
    
    public void cargar_categorias(boolean refrescar) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    String sel = null;
                    if (refrescar) {
                        categorias = ctrl.Listar_categorias();
                    }
                    if (jComboBox1.getSelectedIndex() != -1) {
                        sel = jComboBox1.getSelectedItem().toString();
                    }
                    jComboBox1.setModel(new javax.swing.DefaultComboBoxModel(categorias.toArray()));
                    
                    if (sel != null) {
                        jComboBox1.setSelectedItem(sel);
                        Cargar_Lista(jComboBox1.getSelectedItem().toString());
                        
                    } else {
                        Util.limpiar(jTable1);
                    }
                } catch (Exception e) {
                    Util.error(e, "Error al cargar categorias...");
                }
                return null;
            }
        };
        tarea.run();
    }
    
    public void mostrar_productos_categoria() {
        if (jComboBox1.isVisible()) {
            Cargar_Lista(jComboBox1.getSelectedItem().toString());
        }
    }
    
    void nuevo() {
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.REGISTRAR_NUEVOS_PRODUCTOS)) {
            new JD_Editar_Producto(null).setVisible(true);
        }
    }
    
    void editar() {
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.MODIFICAR_PRODUCTOS)) {
            new JD_Editar_Producto(productos.get(jTable1.getSelectedRow())).setVisible(true);
        }
    }
    
    void promociones() {
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_PROMOCIONES)) {
            new JD_Promociones().setVisible(true);
        }
    }
    
    void dar_baja() {
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.REGISTRAR_BAJAS)) {
            if (!jComboBox1.getSelectedItem().toString().equalsIgnoreCase("INGRESO")) {
                new JD_Baja(productos.get(jTable1.getSelectedRow())).setVisible(true);
                
            }
        }
    }
    
    void compras() {
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.REGISTRAR_COMPRAS)) {
            if (!jComboBox1.getSelectedItem().toString().equalsIgnoreCase("INGRESO")) {
                new JD_Compra(productos.get(jTable1.getSelectedRow())).setVisible(true);
            }
        }
    }
    
    void listar_compras() {
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.VER_HISTORIAL_COMPRAS)) {
            if (!jComboBox1.getSelectedItem().toString().equalsIgnoreCase("INGRESO")) {
                new JD_HistorialCompras(productos.get(jTable1.getSelectedRow())).setVisible(true);
            }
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
        jocHyperlink2 = new com.xzq.osc.JocHyperlink();
        jocHyperlink3 = new com.xzq.osc.JocHyperlink();
        jLabel1 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jocHyperlink7 = new com.xzq.osc.JocHyperlink();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        panelRoundTranslucido1 = new org.edisoncor.gui.panel.PanelRoundTranslucido();
        jocHyperlink4 = new com.xzq.osc.JocHyperlink();
        jocHyperlink5 = new com.xzq.osc.JocHyperlink();
        jocHyperlink6 = new com.xzq.osc.JocHyperlink();

        addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                formFocusGained(evt);
            }
        });

        jocHyperlink1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/xbox_cross_24px.png"))); // NOI18N
        jocHyperlink1.setText("Nuevo");
        jocHyperlink1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink1ActionPerformed(evt);
            }
        });

        jocHyperlink2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/pencil_drawing_24px.png"))); // NOI18N
        jocHyperlink2.setText("Editar");

        org.jdesktop.beansbinding.Binding binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink2, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink2ActionPerformed(evt);
            }
        });

        jocHyperlink3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/synchronize_24px.png"))); // NOI18N
        jocHyperlink3.setText("Refrescar");
        jocHyperlink3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink3ActionPerformed(evt);
            }
        });

        jLabel1.setText("Categorias:");

        jComboBox1.setFont(new java.awt.Font("Tahoma", 1, 15)); // NOI18N
        jComboBox1.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                jComboBox1ComponentShown(evt);
            }
        });
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        jocHyperlink7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/instagram_check_mark_32px.png"))); // NOI18N
        jocHyperlink7.setText("Promociones");
        jocHyperlink7.setUnvisitColor(new java.awt.Color(204, 0, 0));
        jocHyperlink7.setVisitedColor(new java.awt.Color(153, 0, 0));
        jocHyperlink7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink7ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jocHyperlink7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(138, 138, 138)
                .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(73, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel1))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jocHyperlink7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );

        jScrollPane1.setAutoscrolls(true);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nombre", "Habilitado", "Cantidad", "Precio", "Ventas", "Bajas", "Compras"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.Object.class, java.lang.Boolean.class, java.lang.Integer.class, java.lang.Float.class, java.lang.Float.class, java.lang.Float.class, java.lang.Float.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setGridColor(new java.awt.Color(153, 153, 153));
        jTable1.setOpaque(false);
        jTable1.setRowHeight(30);
        jTable1.setShowVerticalLines(false);
        Util.dimensionar(jTable1, 0, 20, 100);
        Util.dimensionar(jTable1, 2, 100, 200);
        Util.dimensionar(jTable1, 3, 100, 300);
        Util.dimensionar(jTable1, 4, 100, 300);
        Util.dimensionar(jTable1, 5, 100, 300);
        Util.dimensionar(jTable1, 6, 100, 300);
        Util.dimensionar(jTable1, 7, 100, 300);
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable1MouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(jTable1);

        panelRoundTranslucido1.setAnchoDeBorde(2.0F);
        panelRoundTranslucido1.setColorPrimario(new java.awt.Color(255, 255, 255));

        jocHyperlink4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/joyent_48px.png"))); // NOI18N
        jocHyperlink4.setText("Agregar Nueva Compra");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink4, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink4ActionPerformed(evt);
            }
        });

        jocHyperlink5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/bulleted_list_48px.png"))); // NOI18N
        jocHyperlink5.setText("Ver lista de compras");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink5, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink5ActionPerformed(evt);
            }
        });

        jocHyperlink6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/cancel_48px.png"))); // NOI18N
        jocHyperlink6.setText("Dar baja");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink6, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink6ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelRoundTranslucido1Layout = new javax.swing.GroupLayout(panelRoundTranslucido1);
        panelRoundTranslucido1.setLayout(panelRoundTranslucido1Layout);
        panelRoundTranslucido1Layout.setHorizontalGroup(
            panelRoundTranslucido1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRoundTranslucido1Layout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addComponent(jocHyperlink6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jocHyperlink4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jocHyperlink5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(66, 66, 66))
        );
        panelRoundTranslucido1Layout.setVerticalGroup(
            panelRoundTranslucido1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRoundTranslucido1Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(panelRoundTranslucido1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jocHyperlink5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addComponent(panelRoundTranslucido1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 344, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelRoundTranslucido1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        bindingGroup.bind();
    }// </editor-fold>//GEN-END:initComponents

    private void jocHyperlink3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink3ActionPerformed
        // TODO add your handling code here:
        cargar_categorias(true);
    }//GEN-LAST:event_jocHyperlink3ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        // TODO add your handling code here:
        mostrar_productos_categoria();
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jocHyperlink1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink1ActionPerformed
        // TODO add your handling code here:
        nuevo();
    }//GEN-LAST:event_jocHyperlink1ActionPerformed

    private void jocHyperlink2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink2ActionPerformed
        // TODO add your handling code here:
        editar();
    }//GEN-LAST:event_jocHyperlink2ActionPerformed

    private void jComboBox1ComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_jComboBox1ComponentShown
        // TODO add your handling code here:

    }//GEN-LAST:event_jComboBox1ComponentShown

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseClicked
        // TODO add your handling code here:
        if (evt.getClickCount() == 2) {
            editar();
        }
    }//GEN-LAST:event_jTable1MouseClicked

    private void jocHyperlink4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink4ActionPerformed
        // TODO add your handling code here:
        compras();

    }//GEN-LAST:event_jocHyperlink4ActionPerformed

    private void jocHyperlink5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink5ActionPerformed
        // TODO add your handling code here:
        listar_compras();
    }//GEN-LAST:event_jocHyperlink5ActionPerformed

    private void jocHyperlink6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink6ActionPerformed
        // TODO add your handling code here:
        dar_baja();

    }//GEN-LAST:event_jocHyperlink6ActionPerformed

    private void jocHyperlink7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink7ActionPerformed
        // TODO add your handling code here:
        promociones();
    }//GEN-LAST:event_jocHyperlink7ActionPerformed

    private void formFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_formFocusGained
        // TODO add your handling code here:
        cargar_categorias(true);
    }//GEN-LAST:event_formFocusGained


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private com.xzq.osc.JocHyperlink jocHyperlink1;
    private com.xzq.osc.JocHyperlink jocHyperlink2;
    private com.xzq.osc.JocHyperlink jocHyperlink3;
    private com.xzq.osc.JocHyperlink jocHyperlink4;
    private com.xzq.osc.JocHyperlink jocHyperlink5;
    private com.xzq.osc.JocHyperlink jocHyperlink6;
    private com.xzq.osc.JocHyperlink jocHyperlink7;
    private org.edisoncor.gui.panel.PanelRoundTranslucido panelRoundTranslucido1;
    private org.jdesktop.beansbinding.BindingGroup bindingGroup;
    // End of variables declaration//GEN-END:variables
}
