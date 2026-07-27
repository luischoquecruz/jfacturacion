/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.pedidos;

import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.Date;
import javax.swing.JFrame;
import modelo.clases.PedidoCuarto;
import modelo.clases.Reserva;
import modelo.clases.ReservaPK;
import modulos.inicio.Instancias;
import org.edisoncor.gui.util.WindowDragger;
import recursos.Util;

/**
 *
 * @author usuario
 */
public final class JD_EditCuartoPrivado extends javax.swing.JDialog {

    /**
     * Creates new form JD_EditCuartoPrivado
     */
    public PedidoCuarto pcuarto;
    boolean inicio = true;

    public JD_EditCuartoPrivado(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    public JD_EditCuartoPrivado(PedidoCuarto ped) {
        super(new JFrame(), true);
        try {
            this.pcuarto = ped;
            initComponents();
            setBackground(new Color(0, 0, 0, 0));
            WindowDragger wd = new WindowDragger(this, this);
            inicio = true;
            cargar_valores();
            setLocationRelativeTo(null);
        } catch (Exception e) {
            Util.error(e, "Error al iniciar pedido cuarto privado");
        }

    }

    public void cargar_valores() {
        try {
            jFormattedTextField_INICIO.setText(Util.formato(pcuarto.getHoraInicio(), 7));
            jFormattedTextField_FINAL.setText(Util.formato(pcuarto.getHoraFinal(), 7));

            if (inicio) {
                int horas = pcuarto.getHoras().intValue();
                jSpinner_HORAS.setValue(horas);
                int minutos = (int) ((pcuarto.getHoras() - horas) * 60);
                jSpinner_MINUTOS.setValue(minutos);
                inicio = false;// solo se cargará al inicio
            }

            if (pcuarto.getPedido() != null) {
                if (pcuarto.getPedido().getFinalizado()) {
                    jocHyperlink1.setEnabled(false);
                }
            }
        } catch (Exception e) {
            Util.error(e, "Error al cargar valores por defecto");
        }
    }

    public void refrescar_campos() {
        try {
            Date inicio = Util.setHora(pcuarto.getHoraInicio(),
                    get_hora(jFormattedTextField_INICIO.getText()),
                    get_minutos(jFormattedTextField_INICIO.getText()), 0);

            int horas = Integer.valueOf(jSpinner_HORAS.getValue().toString());
            int minutos = Integer.valueOf(jSpinner_MINUTOS.getValue().toString());
            Date hfinal = Util.agregarHora(inicio, horas, minutos);

            pcuarto.setHoraInicio(inicio);
            pcuarto.setHoraFinal(hfinal);
            pcuarto.setHoras(Util.DiferenciaHrs(inicio, hfinal));
            pcuarto.setSubtotal(pcuarto.getHoras() * pcuarto.getCosto());
            cargar_valores();
        } catch (Exception e) {
            Util.error(e, "Error al refrescar valores...");
        }
    }

    void agregar_media() {
        try {
            Date inicio = pcuarto.getHoraInicio();

            Date hfinal = Util.agregarHora(pcuarto.getHoraFinal(), 0, 30);
            pcuarto.setHoraInicio(inicio);
            pcuarto.setHoraFinal(hfinal);
            pcuarto.setHoras(Util.DiferenciaHrs(inicio, hfinal));
            pcuarto.setSubtotal(pcuarto.getHoras() * pcuarto.getCosto());
            Util.log("horas cuarto privado: " + pcuarto.getHoras());
            cargar_valores();
        } catch (Exception e) {
            Util.error(e, "Error al validar fechas y horas");
        }
    }

    public int get_hora(String txt) {
        try {
            if (txt.trim().isEmpty()) {
                return 0;
            } else {

                return Integer.parseInt(txt.split(":")[0].trim());
            }
        } catch (Exception e) {
            Util.error(e, "Error al get hora ");
            return 0;
        }

    }

    public int get_minutos(String txt) {
        try {
            if (txt.trim().isEmpty()) {
                return 0;
            } else {

                return Integer.parseInt(txt.split(":")[1].trim());
            }
        } catch (Exception e) {
            Util.error(e, "Error al get hora ");
            return 0;
        }

    }

    public void Guardar_Cambios() {
        //validar en caso de que el pedido ya sea finalizado
        try {
            refrescar_campos();
            if (pcuarto.getPedido() != null) {
                Instancias.pedidos_db.actualizar_Pedido_Cuarto(pcuarto);
                Instancias.jp_ventas.get_Cesta().actualizar_detalle(pcuarto);
                Reserva res_actual = Instancias.cuartos_db.get_Reserva(pcuarto.getPedido().getId(), pcuarto.getCuartoPrivado().getId());

                Reserva nuevo = new Reserva();

                nuevo.setCuartoPrivado(pcuarto.getCuartoPrivado());
                nuevo.setHoras(pcuarto.getHoras());
                nuevo.setHrFinal(pcuarto.getHoraFinal());
                nuevo.setCliente(pcuarto.getPedido().getCliente());
                nuevo.setIdPedido(pcuarto.getPedido().getId());
                nuevo.setObservacion(pcuarto.getObservaciones());
                nuevo.setReservaPK(new ReservaPK(pcuarto.getPedido().getFecha(), pcuarto.getCuartoPrivado().getId(), pcuarto.getHoraInicio()));

                Instancias.cuartos_db.actualizar_Reserva(res_actual, nuevo);

            } else {
                Instancias.jp_ventas.get_Cesta().actualizar_detalle(pcuarto);
            }
            this.dispose();
        } catch (Exception e) {
            Util.error(e, "Error al guardar pedido cuarto privado ");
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

        pedidoCuarto1 = pcuarto!=null?pcuarto:new modelo.clases.PedidoCuarto();
        panelRoundTranslucido1 = new org.edisoncor.gui.panel.PanelRoundTranslucido();
        jocHyperlink2 = new com.xzq.osc.JocHyperlink();
        jocHyperlink1 = new com.xzq.osc.JocHyperlink();
        jPanel1 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jSpinner_HORAS = new javax.swing.JSpinner();
        jFormattedTextField_INICIO = new javax.swing.JFormattedTextField();
        jFormattedTextField_FINAL = new javax.swing.JFormattedTextField();
        jSpinner_MINUTOS = new javax.swing.JSpinner();
        jLabel4 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextPane1 = new javax.swing.JTextPane();
        jLabel8 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Administración de cuarto privado");
        setUndecorated(true);

        panelRoundTranslucido1.setColorPrimario(new java.awt.Color(204, 204, 204));

        jocHyperlink2.setText("Cancelar");
        jocHyperlink2.setUnvisitColor(new java.awt.Color(255, 255, 255));
        jocHyperlink2.setVisitedColor(new java.awt.Color(255, 255, 255));
        jocHyperlink2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink2ActionPerformed(evt);
            }
        });

        jocHyperlink1.setText("Actualizar");
        jocHyperlink1.setUnvisitColor(new java.awt.Color(255, 255, 255));
        jocHyperlink1.setVisitedColor(new java.awt.Color(255, 255, 255));
        jocHyperlink1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink1ActionPerformed(evt);
            }
        });

        jPanel1.setOpaque(false);

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 50)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        org.jdesktop.beansbinding.Binding binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, pedidoCuarto1, org.jdesktop.beansbinding.ELProperty.create("${cuartoPrivado.id}"), jLabel5, org.jdesktop.beansbinding.BeanProperty.create("text"));
        bindingGroup.addBinding(binding);

        jPanel3.setOpaque(false);

        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel1.setText("Hora inicio:");

        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel2.setText("Hora final");

        jSpinner_HORAS.setModel(new javax.swing.SpinnerNumberModel(1, 1, 24, 1));
        jSpinner_HORAS.setToolTipText("");
        jSpinner_HORAS.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                jSpinner_HORASStateChanged(evt);
            }
        });

        jFormattedTextField_INICIO.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.DateFormatter(new java.text.SimpleDateFormat("HH:mm"))));
        jFormattedTextField_INICIO.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jFormattedTextField_INICIOKeyReleased(evt);
            }
        });

        jFormattedTextField_FINAL.setEditable(false);
        jFormattedTextField_FINAL.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.DateFormatter(new java.text.SimpleDateFormat("HH:mm"))));

        jSpinner_MINUTOS.setModel(new javax.swing.SpinnerNumberModel(0, 0, 60, 30));
        jSpinner_MINUTOS.setToolTipText("");
        jSpinner_MINUTOS.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                jSpinner_MINUTOSStateChanged(evt);
            }
        });

        jLabel4.setText("Hrs");

        jLabel9.setText("Minutos");

        jLabel7.setFont(new java.awt.Font("Arial Narrow", 0, 11)); // NOI18N
        jLabel7.setText("Para la HORA utilizar un formato de 24 Hrs");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jFormattedTextField_INICIO)
                                .addGap(63, 63, 63))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jSpinner_HORAS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jSpinner_MINUTOS, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel9)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel7)
                                .addContainerGap(70, Short.MAX_VALUE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jFormattedTextField_FINAL)
                                .addGap(63, 63, 63))))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jSpinner_HORAS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jSpinner_MINUTOS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel9))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jFormattedTextField_INICIO, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jFormattedTextField_FINAL, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel7)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel6.setText("Observacion:");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, pedidoCuarto1, org.jdesktop.beansbinding.ELProperty.create("${observaciones}"), jTextPane1, org.jdesktop.beansbinding.BeanProperty.create("text"));
        bindingGroup.addBinding(binding);

        jScrollPane1.setViewportView(jTextPane1);

        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("CUARTO");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, 153, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 29, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 58, Short.MAX_VALUE))
                .addContainerGap())
        );

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 102, 0));
        jLabel3.setText("Administración de cuartos Privados");

        javax.swing.GroupLayout panelRoundTranslucido1Layout = new javax.swing.GroupLayout(panelRoundTranslucido1);
        panelRoundTranslucido1.setLayout(panelRoundTranslucido1Layout);
        panelRoundTranslucido1Layout.setHorizontalGroup(
            panelRoundTranslucido1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRoundTranslucido1Layout.createSequentialGroup()
                .addGroup(panelRoundTranslucido1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelRoundTranslucido1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(panelRoundTranslucido1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(panelRoundTranslucido1Layout.createSequentialGroup()
                                .addGap(218, 218, 218)
                                .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(176, 176, 176))))
                    .addGroup(panelRoundTranslucido1Layout.createSequentialGroup()
                        .addGap(155, 155, 155)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(24, 24, 24))
        );
        panelRoundTranslucido1Layout.setVerticalGroup(
            panelRoundTranslucido1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRoundTranslucido1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(panelRoundTranslucido1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelRoundTranslucido1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelRoundTranslucido1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        bindingGroup.bind();

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jSpinner_HORASStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_jSpinner_HORASStateChanged
        // TODO add your handling code here:
        if (this.isVisible()) {
            refrescar_campos();
        }
    }//GEN-LAST:event_jSpinner_HORASStateChanged

    private void jocHyperlink1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink1ActionPerformed
        // TODO add your handling code here:
        Guardar_Cambios();
    }//GEN-LAST:event_jocHyperlink1ActionPerformed

    private void jocHyperlink2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink2ActionPerformed
        // TODO add your handling code here:
        this.dispose();
    }//GEN-LAST:event_jocHyperlink2ActionPerformed

    private void jFormattedTextField_INICIOKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jFormattedTextField_INICIOKeyReleased
        // TODO add your handling code here:
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            refrescar_campos();
        }
    }//GEN-LAST:event_jFormattedTextField_INICIOKeyReleased

    private void jSpinner_MINUTOSStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_jSpinner_MINUTOSStateChanged
        // TODO add your handling code here:
        if (this.isVisible()) {
            refrescar_campos();
        }
    }//GEN-LAST:event_jSpinner_MINUTOSStateChanged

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
            java.util.logging.Logger.getLogger(JD_EditCuartoPrivado.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(JD_EditCuartoPrivado.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(JD_EditCuartoPrivado.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(JD_EditCuartoPrivado.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                JD_EditCuartoPrivado dialog = new JD_EditCuartoPrivado(new javax.swing.JFrame(), true);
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
    private javax.swing.JFormattedTextField jFormattedTextField_FINAL;
    private javax.swing.JFormattedTextField jFormattedTextField_INICIO;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSpinner jSpinner_HORAS;
    private javax.swing.JSpinner jSpinner_MINUTOS;
    private javax.swing.JTextPane jTextPane1;
    private com.xzq.osc.JocHyperlink jocHyperlink1;
    private com.xzq.osc.JocHyperlink jocHyperlink2;
    private org.edisoncor.gui.panel.PanelRoundTranslucido panelRoundTranslucido1;
    private modelo.clases.PedidoCuarto pedidoCuarto1;
    private org.jdesktop.beansbinding.BindingGroup bindingGroup;
    // End of variables declaration//GEN-END:variables
}
