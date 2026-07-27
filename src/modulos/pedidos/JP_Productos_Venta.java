/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.pedidos;

import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.SwingWorker;
import modelo.clases.AlimentoCocina;
import modelo.clases.Casillero;
import modelo.clases.CuartoPrivado;
import modelo.clases.Producto;
import modelo.control.UsuarioJpaController;
import modulos.inicio.Instancias;
import recursos.Util;

/**
 * _
 *
 * @author Luis
 */
public final class JP_Productos_Venta extends javax.swing.JPanel {

    /**
     * Creates new form JP_Productos_Venta
     */
    List<Producto> productos = new ArrayList<>();
    List<CuartoPrivado> cuartos = new ArrayList<>();
    List<AlimentoCocina> alimentos = new ArrayList<>();
    List<Casillero> casilleros = new ArrayList<>();

    List<String> categorias_productos = Instancias.productos_db.Listar_categorias_sin();
    List<String> categorias_alimentos = Instancias.alimentos_db.Listar_categorias();

    List<JP_Objeto> objetos = new ArrayList<>();
    boolean ocupado = false;
    boolean ocupado_listar = false;

    final static int INGRESO = 0;
    final static int CASILLEROS = 1;
    final static int CUARTOS = 2;
    final static int PRODUCTOS = 3;
    final static int ALIMENTOS = 4;

    public JP_Productos_Venta() {
        try {
            initComponents();
            jPanel_CATEGORIAS.setVisible(false);
            cargar_todos();
            referencia();
        } catch (Exception e) {
            Util.error(e, "Error al crea jp: productos venta");
        }

//        cargar_Categorias();
    }

    public void cargar_Categorias() {
        try {
            categorias_productos = Instancias.productos_db.Listar_categorias_sin();
            categorias_alimentos = Instancias.alimentos_db.Listar_categorias();
            comboBoxRound_ALIMENTOS.setModel(new DefaultComboBoxModel(categorias_alimentos.toArray()));
            comboBoxRound_PRODUCTOS.setModel(new DefaultComboBoxModel(categorias_productos.toArray()));
        } catch (Exception e) {
        }

    }

    public void referencia() {
//        if (Instancias.jp_ventas == null) {
//            Instancias.jp_ventas = this;
//        }
    }

    public void cargar_todos() {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    while (ocupado) {
                        Thread.sleep(800);
                    }
                    ocupado = true;
                    jPanel_CONTENEDOR.removeAll();
                    jPanel_CONTENEDOR.updateUI();
                    objetos.clear();
                    cargar_Categorias();
                    productos = Instancias.productos_db.listar_todos();
                    cargar_objetos(productos);
                    cuartos = Instancias.cuartos_db.listar_todos();
                    cargar_objetos(cuartos);
                    alimentos = Instancias.alimentos_db.listar_todos();
                    cargar_objetos(alimentos);
                    casilleros = Instancias.casilleros_db.listar_todos();
                    cargar_objetos(casilleros);
                    seleccionar_ingreso();

                } catch (Exception e) {
                }
                ocupado = false;
                mostrar_categoria();

                return null;
            }
        };
        tarea.run();
    }

    public void cargar_objetos(List lista) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {

                    for (Object c : lista) {
                        JP_Objeto cp = new JP_Objeto(c);
                        objetos.add(cp);
                        jPanel_CONTENEDOR.add(cp);
//                        cp.setVisible(true);
//                        Util.log("add elementoX panel " + c.toString());
                    }
                    Util.log("Total objetos agregados.." + objetos.size());

                } catch (Exception e) {
                    Util.error(e, "Error al cargar objetos...");
                }

                return null;
            }
        };
        tarea.run();
    }

    public void mostrar_categoria() {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                int index = tabbedPaneRound1.getSelectedIndex();
                try {
                    if (index != -1) {
                        while (ocupado_listar) {
                            Thread.sleep(1000);
                        }
                        ocupado_listar = true;
                        jPanel_CATEGORIAS.setVisible(false);
                        for (JP_Objeto obj : objetos) {
                            obj.setVisible(false);
                            switch (index) {
                                case INGRESO:
                                    if (obj.getProducto() != null) {
                                        if (obj.getProducto().getCategoria().equalsIgnoreCase("ingreso")) {
                                            obj.setVisible(true);
                                        }
                                    }
                                    break;
                                case PRODUCTOS:
                                    jPanel_CATEGORIAS.setVisible(true);
                                    comboBoxRound_PRODUCTOS.setVisible(true);
                                    comboBoxRound_ALIMENTOS.setVisible(false);
                                    if (obj.getProducto() != null) {
                                        if (!obj.getProducto().getCategoria().equalsIgnoreCase("ingreso")) {
                                            String cat = comboBoxRound_PRODUCTOS.getSelectedItem().toString();
                                            if (obj.getProducto().getCategoria().equalsIgnoreCase(cat)) {
                                                obj.setVisible(true);

                                            }

                                        }
                                    }
                                    break;
                                case CASILLEROS:
                                    if (obj.getCasillero() != null) {
                                        obj.setVisible(true);
                                    }
                                    break;
                                case CUARTOS:
                                    if (obj.getCuarto() != null) {
                                        obj.setVisible(true);
                                    }
                                    break;
                                case ALIMENTOS:
                                    jPanel_CATEGORIAS.setVisible(true);
                                    comboBoxRound_PRODUCTOS.setVisible(false);
                                    comboBoxRound_ALIMENTOS.setVisible(true);
                                    if (obj.getAlimento() != null) {
                                        String cat = comboBoxRound_ALIMENTOS.getSelectedItem().toString();
                                        if (obj.getAlimento().getCategoria().equalsIgnoreCase(cat)) {
                                            obj.setVisible(true);

                                        }

                                    }
                                    break;
                            }
                        }
                    }
                    Util.log("OBJETOS CREADOS ." + objetos.size());
                    jPanel_CONTENEDOR.doLayout();
                    int cont_obj = 0;
                    for (JP_Objeto obj : objetos) {
                        if (obj.isVisible()) {
                            try {
                                cont_obj += obj.isShowing() ? 1 : 0;

                                jPanel_CONTENEDOR.setPreferredSize(new Dimension(1, obj.getLocation().y + 200));
                                jPanel_CONTENEDOR.updateUI();
                            } catch (Exception e) {

                            }
                        }
                    }
                    Util.error("Total objetos visualizados: " + cont_obj);
                } catch (Exception e) {

                }
                ocupado_listar = false;

                return null;
            }
        };
        tarea.run();
    }

    public JP_Cesta get_Cesta() {
        return jP_Cesta1;
    }

    public void seleccionar_ingreso() {
        try {
            tabbedPaneRound1.setSelectedIndex(0);
            Thread.sleep(500);
            mostrar_categoria();
        } catch (Exception e) {
        }
    }

    public void refrescar_Estado(Object elemento) {
        try {
            for (JP_Objeto obj : objetos) {

                if (obj.getProducto() != null && elemento instanceof Producto) {
                    if (obj.getProducto().getId().compareTo(((Producto) elemento).getId()) == 0) {
                        obj.verificar_stock();
                        break;
                    }
                } else if (obj.getCasillero() != null && elemento instanceof Casillero) {
                    if (obj.getCasillero().getId().compareTo(((Casillero) elemento).getId()) == 0) {
                        obj.verificar_stock();
                        Instancias.jp_ventas.jP_Cesta1.refrescar_pedidos_casilleros();//refrescamos la lista de pedidos casilleros
                        break;
                    }
                } else if (obj.getCuarto() != null && elemento instanceof CuartoPrivado) {
                    if (obj.getCuarto().getId().compareTo(((CuartoPrivado) elemento).getId()) == 0) {
                        obj.verificar_stock();
                        break;
                    }
                } else if (obj.getAlimento() != null && elemento instanceof AlimentoCocina) {

                    if (obj.getAlimento().getId().compareTo(((AlimentoCocina) elemento).getId()) == 0) {
                        obj.verificar_stock();
                        break;
                    }
                }

            }
        } catch (Exception e) {
            Util.error(e, "Error al refrescar estado del objeto X");
        }
    }

    void nuevo_pedido() {
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.REGISTRAR_VENTAS)) {
            jP_Cesta1.nuevo_pedido();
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
        java.awt.GridBagConstraints gridBagConstraints;

        jScrollPane2 = new javax.swing.JScrollPane();
        jPanel_CONTENEDOR = new javax.swing.JPanel();
        jP_Cesta1 = new modulos.pedidos.JP_Cesta();
        jPanel_CATEGORIAS = new javax.swing.JPanel();
        comboBoxRound_PRODUCTOS = new org.edisoncor.gui.comboBox.ComboBoxRound();
        comboBoxRound_ALIMENTOS = new org.edisoncor.gui.comboBox.ComboBoxRound();
        jPanel1 = new javax.swing.JPanel();
        tabbedPaneRound1 = new org.edisoncor.gui.tabbedPane.TabbedPaneRound();
        jPanel10 = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        jPanel14 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jocHyperlink1 = new com.xzq.osc.JocHyperlink();
        jocHyperlink2 = new com.xzq.osc.JocHyperlink();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });

        jScrollPane2.setAutoscrolls(true);
        jScrollPane2.setOpaque(false);

        jPanel_CONTENEDOR.setAutoscrolls(true);
        jPanel_CONTENEDOR.setPreferredSize(new java.awt.Dimension(1, 600));
        java.awt.FlowLayout flowLayout1 = new java.awt.FlowLayout(java.awt.FlowLayout.LEADING);
        flowLayout1.setAlignOnBaseline(true);
        jPanel_CONTENEDOR.setLayout(flowLayout1);
        jScrollPane2.setViewportView(jPanel_CONTENEDOR);

        jPanel_CATEGORIAS.setBackground(new java.awt.Color(255, 153, 0));
        jPanel_CATEGORIAS.setOpaque(false);
        jPanel_CATEGORIAS.setLayout(new java.awt.GridBagLayout());

        comboBoxRound_PRODUCTOS.setColorDeBorde(new java.awt.Color(255, 102, 0));
        comboBoxRound_PRODUCTOS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboBoxRound_PRODUCTOSActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.ipadx = 261;
        gridBagConstraints.ipady = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.PAGE_START;
        gridBagConstraints.insets = new java.awt.Insets(0, 7, 0, 12);
        jPanel_CATEGORIAS.add(comboBoxRound_PRODUCTOS, gridBagConstraints);

        comboBoxRound_ALIMENTOS.setColorDeBorde(new java.awt.Color(255, 102, 0));
        comboBoxRound_ALIMENTOS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboBoxRound_ALIMENTOSActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.ipadx = 319;
        gridBagConstraints.ipady = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.PAGE_START;
        gridBagConstraints.insets = new java.awt.Insets(0, 119, 0, 0);
        jPanel_CATEGORIAS.add(comboBoxRound_ALIMENTOS, gridBagConstraints);

        jPanel1.setLayout(new java.awt.BorderLayout());

        tabbedPaneRound1.setColorDeBorde(new java.awt.Color(204, 102, 0));
        tabbedPaneRound1.setFont(new java.awt.Font("Arial Narrow", 0, 20)); // NOI18N
        tabbedPaneRound1.setOpaque(true);
        tabbedPaneRound1.setPreferredSize(new java.awt.Dimension(758, 40));
        tabbedPaneRound1.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                tabbedPaneRound1StateChanged(evt);
            }
        });

        jPanel10.setMaximumSize(new java.awt.Dimension(32767, 1));
        jPanel10.setOpaque(false);
        jPanel10.setPreferredSize(new java.awt.Dimension(758, 1));

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 758, Short.MAX_VALUE)
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        tabbedPaneRound1.addTab("Ingreso", jPanel10);

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 758, Short.MAX_VALUE)
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        tabbedPaneRound1.addTab("Casilleros", jPanel12);

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 758, Short.MAX_VALUE)
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        tabbedPaneRound1.addTab("Cuartos Privados", jPanel13);

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 758, Short.MAX_VALUE)
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        tabbedPaneRound1.addTab("Productos", jPanel11);

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 758, Short.MAX_VALUE)
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        tabbedPaneRound1.addTab("Alimentos Cocina", jPanel14);

        jPanel1.add(tabbedPaneRound1, java.awt.BorderLayout.CENTER);

        jPanel2.setOpaque(false);

        jocHyperlink1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/add_48px.png"))); // NOI18N
        jocHyperlink1.setText("NUEVO");
        jocHyperlink1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink1ActionPerformed(evt);
            }
        });

        jocHyperlink2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/synchronize_24px.png"))); // NOI18N
        jocHyperlink2.setText("Refrescar");
        jocHyperlink2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(1, 1, 1)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2)
                    .addComponent(jPanel_CATEGORIAS, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jP_Cesta1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel_CATEGORIAS, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jP_Cesta1, javax.swing.GroupLayout.DEFAULT_SIZE, 700, Short.MAX_VALUE)))
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void tabbedPaneRound1StateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabbedPaneRound1StateChanged
        // TODO add your handling code here:
        if (tabbedPaneRound1.isVisible()) {
            mostrar_categoria();
//            jP_Cesta1.nuevo_pedido();
        }
    }//GEN-LAST:event_tabbedPaneRound1StateChanged

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        // TODO add your handling code here:

        if (tabbedPaneRound1.isVisible()) {
            cargar_todos();
            mostrar_categoria();
//            jP_Cesta1.nuevo_pedido();
        }
    }//GEN-LAST:event_formComponentShown

    private void jocHyperlink1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink1ActionPerformed
        // TODO add your handling code here:car
        nuevo_pedido();

    }//GEN-LAST:event_jocHyperlink1ActionPerformed

    private void jocHyperlink2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink2ActionPerformed
        // TODO add your handling code here:
        cargar_todos();
    }//GEN-LAST:event_jocHyperlink2ActionPerformed

    private void comboBoxRound_PRODUCTOSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboBoxRound_PRODUCTOSActionPerformed
        // TODO add your handling code here:
        if (comboBoxRound_PRODUCTOS.isVisible()) {
            mostrar_categoria();
        }
    }//GEN-LAST:event_comboBoxRound_PRODUCTOSActionPerformed

    private void comboBoxRound_ALIMENTOSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboBoxRound_ALIMENTOSActionPerformed
        // TODO add your handling code here:
        if (comboBoxRound_ALIMENTOS.isVisible()) {
            mostrar_categoria();
        }
    }//GEN-LAST:event_comboBoxRound_ALIMENTOSActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private org.edisoncor.gui.comboBox.ComboBoxRound comboBoxRound_ALIMENTOS;
    private org.edisoncor.gui.comboBox.ComboBoxRound comboBoxRound_PRODUCTOS;
    private modulos.pedidos.JP_Cesta jP_Cesta1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel_CATEGORIAS;
    private javax.swing.JPanel jPanel_CONTENEDOR;
    private javax.swing.JScrollPane jScrollPane2;
    private com.xzq.osc.JocHyperlink jocHyperlink1;
    private com.xzq.osc.JocHyperlink jocHyperlink2;
    private org.edisoncor.gui.tabbedPane.TabbedPaneRound tabbedPaneRound1;
    // End of variables declaration//GEN-END:variables
}
