/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.cursos;

import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultCellEditor;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import modelo.clases.Asistencia;
import modelo.clases.Cliente;
import modelo.clases.Curso;
import modelo.clases.Participantes;
import modulos.inicio.Instancias;
import recursos.Util;

/**
 *
 * @author Dell
 */
public class JD_Asistencia extends javax.swing.JDialog {

    /**
     * Creates new form JD_Asistencia
     */
    Curso curso;
    List<Participantes> participantes = new ArrayList<>();
    List<Asistencia> asistencias = new ArrayList<>();
    boolean ocupado = false;
    JComboBox opciones = new JComboBox();
    
    public JD_Asistencia(Curso c) {
        super(new JFrame(), true);
        try {
            initComponents();
            this.curso = c;
            participantes = Instancias.cursos_db.get_Participantes(curso, false);
            jLabel2.setText(curso.toString());
            opciones.addItem("P");
            opciones.addItem("F");
            opciones.addItem("L");
            cargar_tabla();
            setLocationRelativeTo(null);
        } catch (Exception e) {
            Util.error(e, "Error al crear el formulario");
        }
    }
    
    public JD_Asistencia(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }
    
    public void cargar_tabla() {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    
                    jTable1.clearSelection();
                    // "N°", "Nombre Completo", "Asistencia", "Observación"
                    while (ocupado) {
                        Thread.sleep(500);
                    }
                    ocupado = true;
                    asistencias = Instancias.cursos_db.get_Asistencia(curso, jXDatePicker1.getDate());
                    DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
                    jTable1.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(opciones));
                    modelo.setRowCount(participantes.size());
                    int fila = -1;
                    
                    for (Participantes u : participantes) {
                        fila++;
                        try {
                            Cliente c = u.getCliente();
                            modelo.setValueAt(fila + 1, fila, 0);
                            modelo.setValueAt(c.getNombre(), fila, 1);
                            Asistencia a = get_asistencia(c);
                            
                            modelo.setValueAt(a == null ? "" : a.getEstado(), fila, 2);
                            modelo.setValueAt(a == null ? "" : a.getObservacion(), fila, 3);
                            
                        } catch (Exception e) {
                            Util.error(e, "Error al cargar asistencias");
                        }
                        
                    }
                } catch (Exception e) {
                    ocupado = false;
                    Util.error(e, "Error al cargar la tabla de asistencia..." + e.toString());
                }
                ocupado = false;//se asigna la clase finalizada

                return null;
            }
        };
        tarea.run();
    }
    
    public Asistencia get_asistencia(Cliente c) {
        Asistencia ret = null;
        try {
            for (Asistencia a : asistencias) {
                if (c.getCi().equalsIgnoreCase(a.getCliente().getCi())) {
                    ret = a;
                    break;
                }
            }
        } catch (Exception e) {
            Util.error(e, "Error al buscar la asitencia del cliente");
        }
        return ret;
    }
    
    public void guardar() {
        try {
            int fila = -1;
            for (Participantes u : participantes) {
                fila++;
                try {
                    Cliente c = u.getCliente();
                    
                    Asistencia a = get_asistencia(c);
                    
                    if (a == null) {//nuevo
                        a = new Asistencia(jXDatePicker1.getDate(), curso.getId(), c.getCi());
                        a.setEstado(jTable1.getValueAt(fila, 2).toString());
                        a.setObservacion(jTable1.getValueAt(fila, 3).toString());
                        a.setCurso(curso);
                        a.setCliente(c);
                        Instancias.cursos_db.registrar_Asistencia(a);
                    } else {//actualizar asistencia
                        a.setEstado(jTable1.getValueAt(fila, 2).toString());
                        a.setObservacion(jTable1.getValueAt(fila, 3).toString());
                        Instancias.cursos_db.actualizar_Asistencia(a);
                    }
                    
                } catch (Exception e) {
                    Util.error(e, "Error al guardar la asistencia");
                }
                
            }
            Util.mostrarMensaje_Tray("Se ha finalizado el registro de asistencia");
            this.dispose();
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

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jXDatePicker1 = new org.jdesktop.swingx.JXDatePicker();
        jocHyperlink1 = new com.xzq.osc.JocHyperlink();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Administración de asistencia");

        jLabel1.setText("Curso:");

        jLabel2.setFont(new java.awt.Font("Arial Narrow", 1, 18)); // NOI18N
        jLabel2.setText("jLabel2");

        jLabel3.setText("Fecha");

        jXDatePicker1.setDate(Util.get_Fecha_Server());
        jXDatePicker1.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        jXDatePicker1.setFormats(new String[]{"EEEE dd 'de' MMMM 'del' yyyy"});

        jocHyperlink1.setText("Mostrar");
        jocHyperlink1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 735, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jXDatePicker1, javax.swing.GroupLayout.PREFERRED_SIZE, 394, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel1)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jXDatePicker1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(54, Short.MAX_VALUE))
        );

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "N°", "Nombre Completo", "Asistencia", "Observación"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);
        Util.dimensionar(jTable1, 0, 20, 80);
        Util.dimensionar(jTable1, 2, 80, 100);
        Util.dimensionar(jTable1, 3, 200, 400);

        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/24/ok_24px.png"))); // NOI18N
        jButton1.setText("Guardar Asistencia");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(304, 304, 304)
                .addComponent(jButton1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jocHyperlink1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink1ActionPerformed
        // TODO add your handling code here:
        cargar_tabla();
    }//GEN-LAST:event_jocHyperlink1ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
         // TODO add your handling code here:
         guardar();
    }//GEN-LAST:event_jButton1ActionPerformed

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
            java.util.logging.Logger.getLogger(JD_Asistencia.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(JD_Asistencia.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(JD_Asistencia.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(JD_Asistencia.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                JD_Asistencia dialog = new JD_Asistencia(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private org.jdesktop.swingx.JXDatePicker jXDatePicker1;
    private com.xzq.osc.JocHyperlink jocHyperlink1;
    // End of variables declaration//GEN-END:variables
}
