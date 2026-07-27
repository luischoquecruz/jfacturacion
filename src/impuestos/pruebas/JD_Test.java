package impuestos.pruebas;

import impuestos.Servicios_Impuestos;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import recursos.Util;
import javax.swing.SwingWorker;

public class JD_Test extends javax.swing.JDialog {

    Servicios_Impuestos serv;

    public JD_Test(Servicios_Impuestos serv) {
        super(new JFrame(), true);
        try {
            this.serv = serv;
            initComponents();
            configurarPaneles();
            serv.verificarVigenciaCUIS();
            this.setLocationRelativeTo(null);
            this.setVisible(true);
        } catch (Exception e) {
        }
    }

    public JD_Test(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        configurarPaneles();
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    public void crear_sucursal(int numero) {
        serv.crear_punto_venta(numero);
    }

    public void pruebaI() {
        ejecutarPrueba(() -> {
            List<String> puntos = new ArrayList<>();
            for (int i = 0; i < jTable1.getRowCount(); i++) {
                puntos.add(jTable1.getValueAt(i, 0).toString());
            }
            serv.EtapaI(puntos, jTable1.getModel());
        });
    }

    public void pruebaII() {
        ejecutarPrueba(() -> serv.EtapaII(jTable2.getModel()));
    }

    public void pruebaIII() {
        ejecutarPrueba(() -> {
////            Util.log("Modelo tabla 3:" + jTable3.getModel() + " nulo:" + (jTable3.getModel() == null));
////            for (int i = 0; i < jTable3.getModel().getRowCount(); i++) {
////                for (int j = 0; j < jTable3.getModel().getColumnCount(); j++) {
////                    Util.log("[" + i + "," + j + "] " + (jTable3.getModel().getValueAt(i, j) != null ? jTable3.getModel().getValueAt(i, j).toString() : " NULL"));
////                }
////            }
            serv.EtapaIII(jTable3.getModel());
        });
    }

    public void pruebaIV() {
        String actividad = "";
        String producto = "";
        int docSector = 1;
        int actRow = tblActividades.getSelectedRow();
        int prodRow = tblProductos.getSelectedRow();
        if (actRow >= 0) {
            actividad = tblActividades.getModel().getValueAt(actRow, 0).toString();
            Object ds = tblActividades.getModel().getValueAt(actRow, 2);
            if (ds != null) { try { docSector = Integer.parseInt(ds.toString().split(" - ")[0].trim()); } catch (Exception e) {} }
        }
        if (prodRow >= 0) {
            producto = tblProductos.getModel().getValueAt(prodRow, 0).toString();
        }
        java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
        java.awt.Frame frame = win instanceof java.awt.Frame ? (java.awt.Frame) win : null;
        DlgConfigEtapaIV dlg = new DlgConfigEtapaIV(frame, serv, actividad, producto, docSector);
        dlg.setVisible(true);
    }

    public void pruebaV() {
        ejecutarPrueba(() -> serv.EtapaV(jTable5.getModel()));
    }

    public void pruebaVI() {
        ejecutarPrueba(() -> serv.EtapaVI(jTable6.getModel()));
    }

    public void pruebaVII() {
        ejecutarPrueba(() -> serv.EtapaVII(jTable7.getModel()));
    }

    public void pruebaVIII() {
        ejecutarPrueba(() -> serv.EtapaVIII(jTable8.getModel()));
    }

    public void pruebaIX() {
        ejecutarPrueba(() -> serv.EtapaIX(jTable9.getModel()));
    }

    public void pruebaX() {
        ejecutarPrueba(() -> serv.EtapaX(jTable10.getModel()));
    }

    public void pruebaXI() {
        ejecutarPrueba(() -> serv.EtapaXI(jTable11.getModel()));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jocHyperlink1 = new com.xzq.osc.JocHyperlink();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jocHyperlink2 = new com.xzq.osc.JocHyperlink();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTextPane_LOG = new javax.swing.JTextPane();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"1", "1", null},
                {"0", "1", null}
            },
            new String [] {
                "Codigo Punto Venta", "Total pruebas", "Resultado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setColumnSelectionAllowed(true);
        jTable1.setOpaque(false);
        jTable1.setRowHeight(30);
        jTable1.setShowHorizontalLines(false);
        jTable1.setShowVerticalLines(false);
        jTable1.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(jTable1);
        jTable1.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        jocHyperlink1.setText("Ejecutar Pruebas");
        jocHyperlink1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(362, 362, 362)
                .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(584, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Etapa 1", jPanel1);

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"LISTADO TOTAL DE ACTIVIDADES", "1", "50", ""},
                {"LISTADO TOTAL DE ACTIVIDADES", "0", "50", null},
                {"FECHA HORA ACTUAL", "1", "50", null},
                {"FECHA HORA ACTUAL", "0", "50", null},
                {"LISTADO TOTAL DE ACTIVIDADES DOCUMENTO SECTOR", "1", "50", null},
                {"LISTADO TOTAL DE ACTIVIDADES DOCUMENTO SECTOR", "0", "50", null},
                {"LISTADO TOTAL DE LEYENDAS DE FACTURAS", "1", "50", null},
                {"LISTADO TOTAL DE LEYENDAS DE FACTURAS", "0", "50", null},
                {"LISTADO TOTAL DE MENSAJES DE SERVICIOS", "1", "50", null},
                {"LISTADO TOTAL DE MENSAJES DE SERVICIOS", "0", "50", null},
                {"LISTADO TOTAL DE PRODUCTOS Y SERVICIOS", "1", "50", null},
                {"LISTADO TOTAL DE PRODUCTOS Y SERVICIOS", "0", "50", null},
                {"LISTADO TOTAL DE EVENTOS SIGNIFICATIVOS", "1", "50", null},
                {"LISTADO TOTAL DE EVENTOS SIGNIFICATIVOS", "0", "50", null},
                {"LISTADO TOTAL DE MOTIVO DE ANULACIÓN", "1", "50", null},
                {"LISTADO TOTAL DE MOTIVO DE ANULACIÓN", "0", "50", null},
                {"LISTADO TOTAL DE PAÍSES", "1", "50", null},
                {"LISTADO TOTAL DE PAÍSES", "0", "50", null},
                {"LISTADO TOTAL DE TIPOS DE DOCUMENTO DE IDENTIDAD", "1", "50", null},
                {"LISTADO TOTAL DE TIPOS DE DOCUMENTO DE IDENTIDAD", "0", "50", null},
                {"LISTADO TOTAL DE TIPOS DE DOCUMENTO SECTOR", "1", "50", null},
                {"LISTADO TOTAL DE TIPOS DE DOCUMENTO SECTOR", "0", "50", null},
                {"LISTADO TOTAL DE TIPO EMISIÓN", "1", "50", null},
                {"LISTADO TOTAL DE TIPO EMISIÓN", "0", "50", null},
                {"LISTADO TOTAL DE TIPO HABITACIÓN", "1", "50", null},
                {"LISTADO TOTAL DE TIPO HABITACIÓN", "0", "50", null},
                {"LISTADO TOTAL DE MÉTODO DE PAGO", "1", "50", null},
                {"LISTADO TOTAL DE MÉTODO DE PAGO", "0", "50", null},
                {"LISTADO TOTAL DE TIPOS DE MONEDA", "1", "50", null},
                {"LISTADO TOTAL DE TIPOS DE MONEDA", "0", "50", null},
                {"LISTADO TOTAL DE TIPOS DE PUNTO DE VENTA", "1", "50", null},
                {"LISTADO TOTAL DE TIPOS DE PUNTO DE VENTA", "0", "50", null},
                {"LISTADO TOTAL DE TIPOS DE FACTURA", "1", "50", null},
                {"LISTADO TOTAL DE TIPOS DE FACTURA", "0", "50", null},
                {"LISTADO TOTAL DE UNIDAD DE MEDIDA", "1", "50", null},
                {"LISTADO TOTAL DE UNIDAD DE MEDIDA", "0", "50", null}
            },
            new String [] {
                "Método", "Codigo Punto Venta", "Total pruebas", "Resultado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable2.setOpaque(false);
        jTable2.setRowHeight(30);
        jTable2.setShowHorizontalLines(false);
        jTable2.setShowVerticalLines(false);
        jTable2.getTableHeader().setReorderingAllowed(false);
        jScrollPane3.setViewportView(jTable2);
        jTable2.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        jocHyperlink2.setText("Ejecutar Pruebas");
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
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 1021, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 448, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Etapa 2", jPanel2);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1045, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 486, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("tab1", jPanel3);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1045, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 486, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("tab1", jPanel4);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1045, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 486, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("tab1", jPanel5);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1045, Short.MAX_VALUE)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 486, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("tab1", jPanel6);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1045, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 486, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("tab1", jPanel7);

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1045, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 486, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("tab1", jPanel8);

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1045, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 486, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("tab1", jPanel9);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1045, Short.MAX_VALUE)
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 486, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("tab1", jPanel10);

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1045, Short.MAX_VALUE)
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 486, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Etapa 11", jPanel11);

        jScrollPane2.setViewportView(jTextPane_LOG);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1050, Short.MAX_VALUE)
            .addComponent(jScrollPane2)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 516, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTextPane jTextPane_LOG;
    private com.xzq.osc.JocHyperlink jocHyperlink1;
    private com.xzq.osc.JocHyperlink jocHyperlink2;
    // End of variables declaration//GEN-END:variables

    private void jocHyperlink1ActionPerformed(java.awt.event.ActionEvent evt) {
        pruebaI();
    }

    private void jocHyperlink2ActionPerformed(java.awt.event.ActionEvent evt) {
        pruebaII();
    }

    private void jocHyperlink3ActionPerformed(java.awt.event.ActionEvent evt) {
        pruebaIII();
    }

    private SwingWorker<Void, String> currentWorker;
    private javax.swing.JButton jButtonStop;
    private PrintStream originalOut;

    private void ejecutarPrueba(Runnable tarea) {
        if (currentWorker != null && !currentWorker.isDone()) {
            appendLog("Ya hay una prueba en ejecución");
            return;
        }
        currentWorker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
                originalOut = System.out;
                StringBuilder lineBuffer = new StringBuilder();
                OutputStream customOut = new OutputStream() {
                    @Override
                    public void write(int b) {
                        if (b == '\n') {
                            if (lineBuffer.length() > 0) {
                                publish(lineBuffer.toString());
                                lineBuffer.setLength(0);
                            }
                        } else {
                            lineBuffer.append((char) b);
                        }
                    }
                };
                System.setOut(new PrintStream(customOut, true));
                tarea.run();
                if (lineBuffer.length() > 0) {
                    publish(lineBuffer.toString());
                }
                return null;
            }
            @Override
            protected void process(List<String> chunks) {
                for (String line : chunks) {
                    appendLog(line);
                }
            }
            @Override
            protected void done() {
                if (originalOut != null) {
                    System.setOut(originalOut);
                }
                currentWorker = null;
                jButtonStop.setEnabled(false);
                appendLog("--- Prueba finalizada ---");
            }
        };
        jButtonStop.setEnabled(true);
        appendLog("--- Iniciando prueba ---");
        currentWorker.execute();
    }

    private void appendLog(String msg) {
        String text = jTextPane_LOG.getText();
        if (text.isEmpty()) {
            jTextPane_LOG.setText(msg);
        } else {
            jTextPane_LOG.setText(text + "\n" + msg);
        }
    }

    // --- Componentes agregados programáticamente (fuera del bloque guardado de NetBeans) ---
    private javax.swing.JPanel pnlProductos;
    private javax.swing.JTable tblActividades;
    private javax.swing.JScrollPane scrollTblActividades;
    private javax.swing.JTable tblProductos;
    private javax.swing.JScrollPane scrollTblProductos;
    private javax.swing.JTextArea txtDetalleProducto;
    private javax.swing.JScrollPane scrollDetalleProducto;
    private javax.swing.JTextField txtFilterAct;
    private javax.swing.JTextField txtFilterProd;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JScrollPane jScrollPane10;
    private javax.swing.JScrollPane jScrollPane11;
    private javax.swing.JScrollPane jScrollPane12;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTable5;
    private javax.swing.JTable jTable6;
    private javax.swing.JTable jTable7;
    private javax.swing.JTable jTable8;
    private javax.swing.JTable jTable9;
    private javax.swing.JTable jTable10;
    private javax.swing.JTable jTable11;
    private com.xzq.osc.JocHyperlink jocHyperlink3;
    private com.xzq.osc.JocHyperlink jocHyperlink5;
    private com.xzq.osc.JocHyperlink jocHyperlink6;
    private com.xzq.osc.JocHyperlink jocHyperlink7;
    private com.xzq.osc.JocHyperlink jocHyperlink8;
    private com.xzq.osc.JocHyperlink jocHyperlink9;
    private com.xzq.osc.JocHyperlink jocHyperlink10;
    private com.xzq.osc.JocHyperlink jocHyperlink11;

    private void configurarPaneles() {
        // --- Etapa 3: CUFD ---
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jocHyperlink3 = new com.xzq.osc.JocHyperlink();
        jTable3.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{{"1", "100", null}, {"0", "100", null}},
                new String[]{"Codigo Punto Venta", "Total pruebas", "Resultado"}
        ) {
            boolean[] canEdit = new boolean[]{false, true, true};

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        jTable3.setRowHeight(30);
        jScrollPane4.setViewportView(jTable3);
        jocHyperlink3.setText("Ejecutar Pruebas");
        jocHyperlink3.addActionListener(evt -> pruebaIII());
        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(jPanel3Layout.createParallelGroup()
                .addComponent(jScrollPane4)
                .addGroup(jPanel3Layout.createSequentialGroup().addGap(362, 362, 362).addComponent(jocHyperlink3).addContainerGap(394, Short.MAX_VALUE)));
        jPanel3Layout.setVerticalGroup(jPanel3Layout.createParallelGroup()
                .addGroup(jPanel3Layout.createSequentialGroup().addContainerGap().addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18).addComponent(jocHyperlink3).addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jTabbedPane1.setTitleAt(2, "Etapa 3 - CUFD");

        // --- Etapa 4: Emisión Individual (Configuración Dinámica) ---
        javax.swing.JLabel lblEtapa4 = new javax.swing.JLabel("<html><h2>Configuracion Dinamica Etapa IV</h2></html>");
        javax.swing.JLabel lblDescEtapa4 = new javax.swing.JLabel("<html>Configure dinamicamente los parametros de sincronizacion<br>"
            + "y genere facturas de prueba para la certificacion SIAT.</html>");
        javax.swing.JButton btnConfigIV = new javax.swing.JButton("Abrir Configurador de Etapa IV");
        btnConfigIV.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
        btnConfigIV.setPreferredSize(new java.awt.Dimension(350, 50));
        btnConfigIV.addActionListener(evt -> {
            DlgConfigEtapaIV dlg = new DlgConfigEtapaIV((JFrame) javax.swing.SwingUtilities.getWindowAncestor(this), serv);
            dlg.setVisible(true);
        });
        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addGroup(jPanel4Layout.createSequentialGroup().addGap(50, 50, 50)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                        .addComponent(lblEtapa4)
                        .addComponent(lblDescEtapa4)
                        .addComponent(btnConfigIV))
                    .addGap(50, 50, 50)));
        jPanel4Layout.setVerticalGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addGroup(jPanel4Layout.createSequentialGroup().addGap(50, 50, 50)
                    .addComponent(lblEtapa4)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                    .addComponent(lblDescEtapa4)
                    .addGap(30, 30, 30)
                    .addComponent(btnConfigIV)
                    .addContainerGap(50, Short.MAX_VALUE)));
        jTabbedPane1.setTitleAt(3, "Etapa 4 - Emision");

        // --- Etapa 5: Eventos Significativos ---
        jScrollPane6 = new javax.swing.JScrollPane();
        jTable5 = new javax.swing.JTable();
        jocHyperlink5 = new com.xzq.osc.JocHyperlink();
        jTable5.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{{"Registro Evento Significativo", "5", null}},
                new String[]{"Descripcion", "Total pruebas", "Resultado"}
        ) {
            boolean[] canEdit = new boolean[]{false, true, true};

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        jTable5.setRowHeight(30);
        jScrollPane6.setViewportView(jTable5);
        jocHyperlink5.setText("Ejecutar Pruebas");
        jocHyperlink5.addActionListener(evt -> pruebaV());
        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(jPanel5Layout.createParallelGroup()
                .addComponent(jScrollPane6)
                .addGroup(jPanel5Layout.createSequentialGroup().addGap(362, 362, 362).addComponent(jocHyperlink5).addContainerGap(394, Short.MAX_VALUE)));
        jPanel5Layout.setVerticalGroup(jPanel5Layout.createParallelGroup()
                .addGroup(jPanel5Layout.createSequentialGroup().addContainerGap().addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18).addComponent(jocHyperlink5).addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jTabbedPane1.setTitleAt(4, "Etapa 5 - Eventos");

        // --- Etapa 6: Paquetes Contingencia ---
        jScrollPane7 = new javax.swing.JScrollPane();
        jTable6 = new javax.swing.JTable();
        jocHyperlink6 = new com.xzq.osc.JocHyperlink();
        jTable6.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{{"Paquete Factura Contingencia", "10", null}},
                new String[]{"Descripcion", "Total pruebas", "Resultado"}
        ) {
            boolean[] canEdit = new boolean[]{false, true, true};

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        jTable6.setRowHeight(30);
        jScrollPane7.setViewportView(jTable6);
        jocHyperlink6.setText("Ejecutar Pruebas");
        jocHyperlink6.addActionListener(evt -> pruebaVI());
        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(jPanel6Layout.createParallelGroup()
                .addComponent(jScrollPane7)
                .addGroup(jPanel6Layout.createSequentialGroup().addGap(362, 362, 362).addComponent(jocHyperlink6).addContainerGap(394, Short.MAX_VALUE)));
        jPanel6Layout.setVerticalGroup(jPanel6Layout.createParallelGroup()
                .addGroup(jPanel6Layout.createSequentialGroup().addContainerGap().addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18).addComponent(jocHyperlink6).addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jTabbedPane1.setTitleAt(5, "Etapa 6 - Contingencia");

        // --- Etapa 7: Anulación ---
        jScrollPane8 = new javax.swing.JScrollPane();
        jTable7 = new javax.swing.JTable();
        jocHyperlink7 = new com.xzq.osc.JocHyperlink();
        jTable7.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{{"Anulacion Factura Individual", "250", null}},
                new String[]{"Descripcion", "Total pruebas", "Resultado"}
        ) {
            boolean[] canEdit = new boolean[]{false, true, true};

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        jTable7.setRowHeight(30);
        jScrollPane8.setViewportView(jTable7);
        jocHyperlink7.setText("Ejecutar Pruebas");
        jocHyperlink7.addActionListener(evt -> pruebaVII());
        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(jPanel7Layout.createParallelGroup()
                .addComponent(jScrollPane8)
                .addGroup(jPanel7Layout.createSequentialGroup().addGap(362, 362, 362).addComponent(jocHyperlink7).addContainerGap(394, Short.MAX_VALUE)));
        jPanel7Layout.setVerticalGroup(jPanel7Layout.createParallelGroup()
                .addGroup(jPanel7Layout.createSequentialGroup().addContainerGap().addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18).addComponent(jocHyperlink7).addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jTabbedPane1.setTitleAt(6, "Etapa 7 - Anulacion");

        // --- Etapa 8: Firma Digital ---
        jScrollPane9 = new javax.swing.JScrollPane();
        jTable8 = new javax.swing.JTable();
        jocHyperlink8 = new com.xzq.osc.JocHyperlink();
        jTable8.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{{"Factura con Firma Digital", "250", null}},
                new String[]{"Descripcion", "Total pruebas", "Resultado"}
        ) {
            boolean[] canEdit = new boolean[]{false, true, true};

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        jTable8.setRowHeight(30);
        jScrollPane9.setViewportView(jTable8);
        jocHyperlink8.setText("Ejecutar Pruebas");
        jocHyperlink8.addActionListener(evt -> pruebaVIII());
        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(jPanel8Layout.createParallelGroup()
                .addComponent(jScrollPane9)
                .addGroup(jPanel8Layout.createSequentialGroup().addGap(362, 362, 362).addComponent(jocHyperlink8).addContainerGap(394, Short.MAX_VALUE)));
        jPanel8Layout.setVerticalGroup(jPanel8Layout.createParallelGroup()
                .addGroup(jPanel8Layout.createSequentialGroup().addContainerGap().addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18).addComponent(jocHyperlink8).addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jTabbedPane1.setTitleAt(7, "Etapa 8 - Firma Digital");

        // --- Etapa 9: Emisión Masiva ---
        jScrollPane10 = new javax.swing.JScrollPane();
        jTable9 = new javax.swing.JTable();
        jocHyperlink9 = new com.xzq.osc.JocHyperlink();
        jTable9.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{{"Emision Masiva Facturas", "10", null}},
                new String[]{"Descripcion", "Total pruebas", "Resultado"}
        ) {
            boolean[] canEdit = new boolean[]{false, true, true};

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        jTable9.setRowHeight(30);
        jScrollPane10.setViewportView(jTable9);
        jocHyperlink9.setText("Ejecutar Pruebas");
        jocHyperlink9.addActionListener(evt -> pruebaIX());
        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(jPanel9Layout.createParallelGroup()
                .addComponent(jScrollPane10)
                .addGroup(jPanel9Layout.createSequentialGroup().addGap(362, 362, 362).addComponent(jocHyperlink9).addContainerGap(394, Short.MAX_VALUE)));
        jPanel9Layout.setVerticalGroup(jPanel9Layout.createParallelGroup()
                .addGroup(jPanel9Layout.createSequentialGroup().addContainerGap().addComponent(jScrollPane10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18).addComponent(jocHyperlink9).addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jTabbedPane1.setTitleAt(8, "Etapa 9 - Masiva");

        // --- Etapa 10: Emisión Masiva IEHD ---
        jScrollPane11 = new javax.swing.JScrollPane();
        jTable10 = new javax.swing.JTable();
        jocHyperlink10 = new com.xzq.osc.JocHyperlink();
        jTable10.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{{"Emision Masiva IEHD", "10", null}},
                new String[]{"Descripcion", "Total pruebas", "Resultado"}
        ) {
            boolean[] canEdit = new boolean[]{false, true, true};

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        jTable10.setRowHeight(30);
        jScrollPane11.setViewportView(jTable10);
        jocHyperlink10.setText("Ejecutar Pruebas");
        jocHyperlink10.addActionListener(evt -> pruebaX());
        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(jPanel10Layout.createParallelGroup()
                .addComponent(jScrollPane11)
                .addGroup(jPanel10Layout.createSequentialGroup().addGap(362, 362, 362).addComponent(jocHyperlink10).addContainerGap(394, Short.MAX_VALUE)));
        jPanel10Layout.setVerticalGroup(jPanel10Layout.createParallelGroup()
                .addGroup(jPanel10Layout.createSequentialGroup().addContainerGap().addComponent(jScrollPane11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18).addComponent(jocHyperlink10).addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jTabbedPane1.setTitleAt(9, "Etapa 10 - IEHD");

        // --- Etapa 11: Reversión Anulación ---
        jScrollPane12 = new javax.swing.JScrollPane();
        jTable11 = new javax.swing.JTable();
        jocHyperlink11 = new com.xzq.osc.JocHyperlink();
        jTable11.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{{"Reversion Anulacion Factura", "98", null}},
                new String[]{"Descripcion", "Total pruebas", "Resultado"}
        ) {
            boolean[] canEdit = new boolean[]{false, true, true};

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        jTable11.setRowHeight(30);
        jScrollPane12.setViewportView(jTable11);
        jocHyperlink11.setText("Ejecutar Pruebas");
        jocHyperlink11.addActionListener(evt -> pruebaXI());
        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(jPanel11Layout.createParallelGroup()
                .addComponent(jScrollPane12)
                .addGroup(jPanel11Layout.createSequentialGroup().addGap(362, 362, 362).addComponent(jocHyperlink11).addContainerGap(394, Short.MAX_VALUE)));
        jPanel11Layout.setVerticalGroup(jPanel11Layout.createParallelGroup()
                .addGroup(jPanel11Layout.createSequentialGroup().addContainerGap().addComponent(jScrollPane12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18).addComponent(jocHyperlink11).addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jTabbedPane1.setTitleAt(10, "Etapa 11 - Reversion");

        // --- Botón Detener ---
        jButtonStop = new javax.swing.JButton("Detener");
        jButtonStop.setEnabled(false);
        jButtonStop.addActionListener(evt -> {
            if (currentWorker != null && !currentWorker.isDone()) {
                currentWorker.cancel(true);
                appendLog("--- Prueba detenida por el usuario ---");
                jButtonStop.setEnabled(false);
            }
        });

        // --- Restructurar layout: log + botón Detener ---
        java.awt.Container contentPane = getContentPane();
        contentPane.remove(jScrollPane2);
        javax.swing.JPanel logPanel = new javax.swing.JPanel(new java.awt.BorderLayout());
        javax.swing.JPanel buttonPanel = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        buttonPanel.add(jButtonStop);
        logPanel.add(jScrollPane2, java.awt.BorderLayout.CENTER);
        logPanel.add(buttonPanel, java.awt.BorderLayout.SOUTH);
        contentPane.setLayout(new java.awt.BorderLayout());
        contentPane.add(jTabbedPane1, java.awt.BorderLayout.NORTH);
        contentPane.add(logPanel, java.awt.BorderLayout.CENTER);

        // --- Utilidades: CUFD, Sucursal, Punto de Venta y Listar ---
        javax.swing.JPanel pnlUtils = new javax.swing.JPanel();
        javax.swing.JLabel lblSuc = new javax.swing.JLabel("Nro Sucursal:");
        javax.swing.JTextField txtSucursal = new javax.swing.JTextField(10);
        javax.swing.JButton btnGuardarSuc = new javax.swing.JButton("Guardar Sucursal");
        javax.swing.JLabel lblTipoPV = new javax.swing.JLabel("Tipo Punto Venta:");
        javax.swing.JComboBox<String> cmbTipoPV = new javax.swing.JComboBox<>(new String[]{
            "1 - Fijo (Ventanilla)",
            "2 - Móvil",
            "3 - Móvil NR",
            "4 - Comisionista"
        });
        javax.swing.JButton btnGetCUFD = new javax.swing.JButton("Obtener Nuevo CUFD");
        javax.swing.JButton btnCrearPV = new javax.swing.JButton("Crear Punto de Venta");
        javax.swing.JButton btnListarPV = new javax.swing.JButton("Listar Puntos de Venta");
        javax.swing.JButton btnActividades = new javax.swing.JButton("Sinc. Actividades Doc.Sector");
        javax.swing.JButton btnProductos = new javax.swing.JButton("Sinc. Productos");
        javax.swing.JButton btnProductosAct = new javax.swing.JButton("Sinc. Productos p/7420200");
        javax.swing.JTextArea txtResultados = new javax.swing.JTextArea();
        txtResultados.setEditable(false);
        javax.swing.JScrollPane scrollResultados = new javax.swing.JScrollPane(txtResultados);

        btnGetCUFD.addActionListener(evt -> {
            String cufd = serv.get_CUFD();
            appendLog("Nuevo CUFD solicitado: " + cufd);
        });
        btnGuardarSuc.addActionListener(evt -> {
            try {
                int nro = Integer.parseInt(txtSucursal.getText().trim());
                serv.guardarSucursal(nro);
                appendLog("Sucursal " + nro + " guardada");
            } catch (NumberFormatException ex) {
                appendLog("Error: ingrese un numero valido de sucursal");
            }
        });
        btnCrearPV.addActionListener(evt -> {
            String sel = (String) cmbTipoPV.getSelectedItem();
            int tipo = Integer.parseInt(sel.substring(0, 1));
            serv.crear_punto_venta(tipo);
            appendLog("Punto de venta creado: " + sel);
        });
        btnListarPV.addActionListener(evt -> {
            txtResultados.setText("Consultando puntos de venta...");
            String resultados = serv.listarPuntosVenta();
            txtResultados.setText(resultados.isEmpty() ? "No se encontraron puntos de venta" : resultados);
        });
        btnActividades.addActionListener(evt -> {
            txtResultados.setText("Sincronizando actividades...");
            int r = serv.sincronizar("LISTADO TOTAL DE ACTIVIDADES DOCUMENTO SECTOR", serv.getPuntoVenta());
            if (r > 0) {
                txtResultados.setText("Actividades sincronizadas, ver log.");
                serv.syncActividadesDocSector(serv.getPuntoVenta());
                StringBuilder sb = new StringBuilder("Actividades Doc.Sector sincronizadas: " + r + " codigos: ");
                for (impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto a : serv.getCachedActividades()) {
                    sb.append(a.getCodigoActividad()).append("(DS=").append(a.getTipoDocumentoSector()).append(") ");
                }
                appendLog(sb.toString());
            } else {
                txtResultados.setText("Error al sincronizar actividades");
            }
        });
        btnProductos.addActionListener(evt -> {
            txtResultados.setText("Sincronizando productos...");
            int r = serv.sincronizar("LISTADO TOTAL DE PRODUCTOS Y SERVICIOS", serv.getPuntoVenta());
            if (r > 0) {
                txtResultados.setText("Productos sincronizados, ver log.");
                appendLog("Productos sincronizados: " + r + " (use Productos SIAT para ver codigos)");
            } else {
                txtResultados.setText("Error al sincronizar productos");
            }
        });
        btnProductosAct.addActionListener(evt -> {
            txtResultados.setText("Sincronizando productos...");
            int r = serv.sincronizar("LISTADO TOTAL DE PRODUCTOS Y SERVICIOS", serv.getPuntoVenta());
            if (r > 0) {
                txtResultados.setText("Productos sincronizados, ver log.");
                serv.syncProductos(serv.getPuntoVenta());
                StringBuilder sb = new StringBuilder("Productos p/7420200 sincronizados, codigos: ");
                for (impuestos.soap.sincronizacion.ProductosDto p : serv.getCachedProductos()) {
                    if ("7420200".equals(p.getCodigoActividad())) {
                        sb.append(p.getCodigoProducto()).append(" ");
                    }
                }
                appendLog(sb.toString());
            } else {
                txtResultados.setText("Error al sincronizar productos");
            }
        });

        javax.swing.GroupLayout utilsLayout = new javax.swing.GroupLayout(pnlUtils);
        pnlUtils.setLayout(utilsLayout);
        utilsLayout.setHorizontalGroup(utilsLayout.createParallelGroup()
                .addGroup(utilsLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(utilsLayout.createParallelGroup()
                                .addComponent(btnGetCUFD)
                                .addGroup(utilsLayout.createSequentialGroup()
                                        .addComponent(lblSuc)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtSucursal, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(btnGuardarSuc))
                                .addGroup(utilsLayout.createSequentialGroup()
                                        .addComponent(lblTipoPV)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbTipoPV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(btnCrearPV))
                                .addComponent(btnListarPV)
                                .addComponent(btnActividades)
                                .addComponent(btnProductos)
                                .addComponent(btnProductosAct)
                                .addComponent(scrollResultados, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE))
                        .addContainerGap()));
        utilsLayout.setVerticalGroup(utilsLayout.createParallelGroup()
                .addGroup(utilsLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnGetCUFD)
                        .addGap(12, 12, 12)
                        .addGroup(utilsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(lblSuc)
                                .addComponent(txtSucursal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnGuardarSuc))
                        .addGap(12, 12, 12)
                        .addGroup(utilsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(lblTipoPV)
                                .addComponent(cmbTipoPV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnCrearPV))
                        .addGap(12, 12, 12)
                        .addComponent(btnListarPV)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnActividades)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnProductos)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnProductosAct)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(scrollResultados, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                        .addContainerGap()));
        // --- Productos SIAT: estructura visual (Sector > Actividad > Producto) ---
        pnlProductos = new javax.swing.JPanel(new java.awt.BorderLayout(5, 5));

        // Toolbar: sincronizar y controles
        javax.swing.JToolBar tbProductos = new javax.swing.JToolBar();
        tbProductos.setFloatable(false);
        javax.swing.JButton btnSyncAct = new javax.swing.JButton("Sinc. Actividades");
        btnSyncAct.addActionListener(evt -> {
            int pv = serv.getPuntoVenta();
            serv.syncActividadesDescripcion(pv);
            int n = serv.syncActividadesDocSector(pv);
            if (n > 0) {
                cargarActividades();
                StringBuilder sb = new StringBuilder("Actividades sincronizadas: " + n + " codigos: ");
                for (impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto a : serv.getCachedActividades()) {
                    String desc = serv.getDescripcionActividad(a.getCodigoActividad());
                    sb.append(a.getCodigoActividad()).append("(").append(desc).append(" DS=").append(a.getTipoDocumentoSector()).append(") ");
                }
                appendLog(sb.toString());
            } else {
                appendLog("No se encontraron actividades");
            }
        });
        tbProductos.add(btnSyncAct);
        javax.swing.JButton btnSyncProd = new javax.swing.JButton("Sinc. Productos");
        btnSyncProd.addActionListener(evt -> {
            int n = serv.syncProductos(serv.getPuntoVenta());
            if (n > 0) {
                cargarProductosPorActividad(null);
                cargarActividades();
                appendLog("Productos sincronizados: " + n + " (seleccione actividad para ver codigos)");
            }
        });
        tbProductos.add(btnSyncProd);
        tbProductos.addSeparator();
        javax.swing.JButton btnUsarEnIV = new javax.swing.JButton("Usar en Etapa IV");
        btnUsarEnIV.addActionListener(evt -> abrirETAPAIVconSeleccion());
        tbProductos.add(btnUsarEnIV);
        pnlProductos.add(tbProductos, java.awt.BorderLayout.NORTH);

        // Panel central: Actividades (izquierda) | Productos (derecha)
        javax.swing.JPanel pnlCentro = new javax.swing.JPanel(new java.awt.BorderLayout(3, 3));

        // --- Panel Actividades con filtro ---
        javax.swing.JPanel pnlAct = new javax.swing.JPanel(new java.awt.BorderLayout(3, 3));
        javax.swing.JPanel pnlFilterAct = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 2, 2));
        pnlFilterAct.add(new javax.swing.JLabel("Filtrar:"));
        txtFilterAct = new javax.swing.JTextField(15);
        pnlFilterAct.add(txtFilterAct);
        pnlAct.add(pnlFilterAct, java.awt.BorderLayout.NORTH);

        tblActividades = new javax.swing.JTable();
        tblActividades.setRowHeight(24);
        tblActividades.setModel(new javax.swing.table.DefaultTableModel(
                new String[]{"Actividad", "Descripcion", "Doc. Sector", "Prod."}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        });
        tblActividades.getColumnModel().getColumn(2).setPreferredWidth(60);
        tblActividades.getColumnModel().getColumn(3).setPreferredWidth(30);
        tblActividades.getSelectionModel().addListSelectionListener(evt -> {
            int row = tblActividades.getSelectedRow();
            if (row >= 0) {
                String act = tblActividades.getModel().getValueAt(row, 0).toString();
                String sectorInfo = tblActividades.getModel().getValueAt(row, 2).toString();
                appendLog("Actividad seleccionada: " + act + " (" + sectorInfo + ")");
                cargarProductosPorActividad(act);
            }
        });
        scrollTblActividades = new javax.swing.JScrollPane(tblActividades);
        pnlAct.add(scrollTblActividades, java.awt.BorderLayout.CENTER);

        // --- Panel Productos con filtro ---
        javax.swing.JPanel pnlProd = new javax.swing.JPanel(new java.awt.BorderLayout(3, 3));
        javax.swing.JPanel pnlFilterProd = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 2, 2));
        pnlFilterProd.add(new javax.swing.JLabel("Filtrar:"));
        txtFilterProd = new javax.swing.JTextField(15);
        pnlFilterProd.add(txtFilterProd);
        pnlProd.add(pnlFilterProd, java.awt.BorderLayout.NORTH);

        tblProductos = new javax.swing.JTable();
        tblProductos.setRowHeight(24);
        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
                new String[]{"Codigo", "Descripcion", "NANDINA"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        });
        tblProductos.getSelectionModel().addListSelectionListener(evt -> mostrarDetalleProducto());
        tblProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tblProductos.getSelectedRow() >= 0) {
                    abrirETAPAIVconSeleccion();
                }
            }
        });
        scrollTblProductos = new javax.swing.JScrollPane(tblProductos);
        pnlProd.add(scrollTblProductos, java.awt.BorderLayout.CENTER);

        // Filtros en tiempo real
        txtFilterAct.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterActividades(txtFilterAct.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterActividades(txtFilterAct.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterActividades(txtFilterAct.getText()); }
        });
        txtFilterProd.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterProductos(txtFilterProd.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterProductos(txtFilterProd.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterProductos(txtFilterProd.getText()); }
        });

        javax.swing.JSplitPane splitCentro = new javax.swing.JSplitPane(javax.swing.JSplitPane.HORIZONTAL_SPLIT,
                pnlAct, pnlProd);
        splitCentro.setResizeWeight(0.35);
        pnlCentro.add(splitCentro, java.awt.BorderLayout.CENTER);

        // Panel detalle inferior
        txtDetalleProducto = new javax.swing.JTextArea();
        txtDetalleProducto.setEditable(false);
        txtDetalleProducto.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        scrollDetalleProducto = new javax.swing.JScrollPane(txtDetalleProducto);
        scrollDetalleProducto.setPreferredSize(new java.awt.Dimension(0, 140));

        javax.swing.JSplitPane splitVertical = new javax.swing.JSplitPane(javax.swing.JSplitPane.VERTICAL_SPLIT,
                pnlCentro, scrollDetalleProducto);
        splitVertical.setResizeWeight(1.0);
        pnlProductos.add(splitVertical, java.awt.BorderLayout.CENTER);

        jTabbedPane1.addTab("Productos SIAT", pnlProductos);

        jTabbedPane1.addTab("Utilidades", pnlUtils);
    }

    private int contarProductosPorActividad(String actCod) {
        if (actCod == null) return 0;
        int n = 0;
        for (impuestos.soap.sincronizacion.ProductosDto p : serv.getCachedProductos()) {
            if (actCod.equals(p.getCodigoActividad())) n++;
        }
        return n;
    }

    private void cargarActividades() {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblActividades.getModel();
        model.setRowCount(0);
        for (impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto a : serv.getCachedActividades()) {
            String sector = a.getTipoDocumentoSector() != null ? a.getTipoDocumentoSector() : "";
            String sectorInfo = a.getCodigoDocumentoSector() + " - " + sector;
            String desc = serv.getDescripcionActividad(a.getCodigoActividad());
            int prodCount = contarProductosPorActividad(a.getCodigoActividad());
            model.addRow(new Object[]{a.getCodigoActividad(), desc, sectorInfo, prodCount});
        }
        appendLog("Actividades cargadas: " + serv.getCachedActividades().size());
    }

    private void cargarProductosPorActividad(String actividad) {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblProductos.getModel();
        model.setRowCount(0);
        int count = 0;
        StringBuilder sb = new StringBuilder();
        String filtro = txtFilterProd != null ? txtFilterProd.getText().toLowerCase() : "";
        for (impuestos.soap.sincronizacion.ProductosDto p : serv.getCachedProductos()) {
            if (actividad == null || actividad.equals(p.getCodigoActividad())) {
                String desc = p.getDescripcionProducto() != null ? p.getDescripcionProducto().toLowerCase() : "";
                if (!filtro.isEmpty() && !desc.contains(filtro) && !String.valueOf(p.getCodigoProducto()).contains(filtro)) continue;
                model.addRow(new Object[]{
                    p.getCodigoProducto(), p.getDescripcionProducto(),
                    p.getNandina() != null ? String.join(", ", p.getNandina()) : ""
                });
                sb.append(p.getCodigoProducto()).append(" ");
                count++;
            }
        }
        String actLabel = actividad != null ? actividad : "(todas)";
        if (count > 0) {
            appendLog("Productos en actividad " + actLabel + ": " + count + " codigos: " + sb.toString().trim());
        } else {
            appendLog("No hay productos para actividad " + actLabel);
        }
        txtDetalleProducto.setText("");
    }

    private void mostrarDetalleProducto() {
        int rowProd = tblProductos.getSelectedRow();
        int rowAct = tblActividades.getSelectedRow();
        if (rowProd < 0 || rowAct < 0) return;

        javax.swing.table.TableModel mProd = tblProductos.getModel();
        javax.swing.table.TableModel mAct = tblActividades.getModel();
        Object codProd = mProd.getValueAt(rowProd, 0);
        String desc = mProd.getValueAt(rowProd, 1) != null ? mProd.getValueAt(rowProd, 1).toString() : "";
        String actCod = mAct.getValueAt(rowAct, 0).toString();
        String docSec = mAct.getValueAt(rowAct, 2) != null ? mAct.getValueAt(rowAct, 2).toString() : "";
        String nandina = mProd.getValueAt(rowProd, 2) != null ? mProd.getValueAt(rowProd, 2).toString() : "";

        StringBuilder sb = new StringBuilder();
        sb.append("=== PRODUCTO A VENDER ===\n");
        sb.append("┌─ Documento Sector:  ").append(docSec).append("\n");
        sb.append("├─ Actividad:         ").append(actCod).append("\n");
        sb.append("├─ Codigo Producto:   ").append(codProd).append("\n");
        sb.append("├─ Descripcion:       ").append(desc).append("\n");
        sb.append("└─ NANDINA:           ").append(nandina).append("\n");

        // Otros productos de la misma actividad para referencia
        sb.append("\n>>> Otros productos en esta actividad (").append(actCod).append("):\n");
        int total = 0;
        for (impuestos.soap.sincronizacion.ProductosDto p : serv.getCachedProductos()) {
            if (actCod.equals(p.getCodigoActividad())) {
                total++;
                if (!p.getCodigoProducto().toString().equals(codProd != null ? codProd.toString() : "")) {
                    sb.append("    ").append(p.getCodigoProducto()).append(" - ").append(p.getDescripcionProducto()).append("\n");
                }
            }
        }
        sb.append("    Total en actividad: ").append(total).append(" producto(s)");

        txtDetalleProducto.setText(sb.toString());
    }

    private void filterActividades(String texto) {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblActividades.getModel();
        model.setRowCount(0);
        String filtro = texto.toLowerCase();
        for (impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto a : serv.getCachedActividades()) {
            String actCod = a.getCodigoActividad();
            String desc = serv.getDescripcionActividad(actCod);
            String secInfo = a.getCodigoDocumentoSector() + " - " + (a.getTipoDocumentoSector() != null ? a.getTipoDocumentoSector() : "");
            if (!filtro.isEmpty() && !actCod.toLowerCase().contains(filtro) && !desc.toLowerCase().contains(filtro) && !secInfo.toLowerCase().contains(filtro)) continue;
            int prodCount = contarProductosPorActividad(actCod);
            model.addRow(new Object[]{actCod, desc, secInfo, prodCount});
        }
    }

    private void filterProductos(String texto) {
        int rowAct = tblActividades.getSelectedRow();
        String actCod = rowAct >= 0 ? tblActividades.getModel().getValueAt(rowAct, 0).toString() : null;
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblProductos.getModel();
        model.setRowCount(0);
        String filtro = texto.toLowerCase();
        int count = 0;
        for (impuestos.soap.sincronizacion.ProductosDto p : serv.getCachedProductos()) {
            if (actCod != null && !actCod.equals(p.getCodigoActividad())) continue;
            String desc = p.getDescripcionProducto() != null ? p.getDescripcionProducto().toLowerCase() : "";
            String cod = String.valueOf(p.getCodigoProducto());
            if (!filtro.isEmpty() && !desc.contains(filtro) && !cod.contains(filtro)) continue;
            model.addRow(new Object[]{
                p.getCodigoProducto(), p.getDescripcionProducto(),
                p.getNandina() != null ? String.join(", ", p.getNandina()) : ""
            });
            count++;
        }
        txtDetalleProducto.setText("");
    }

    private void abrirETAPAIVconSeleccion() {
        int actRow = tblActividades.getSelectedRow();
        int prodRow = tblProductos.getSelectedRow();
        if (actRow < 0 || prodRow < 0) {
            appendLog("Seleccione una actividad y un producto primero");
            return;
        }
        String actCod = tblActividades.getModel().getValueAt(actRow, 0).toString();
        String prodCod = tblProductos.getModel().getValueAt(prodRow, 0).toString();
        int docSec = 1;
        try { docSec = Integer.parseInt(tblActividades.getModel().getValueAt(actRow, 2).toString().split(" - ")[0].trim()); } catch (Exception e) {}
        appendLog("Agregando a Etapa IV: Actividad=" + actCod + ", Producto=" + prodCod + ", DocSector=" + docSec);
        java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
        java.awt.Frame frame = win instanceof java.awt.Frame ? (java.awt.Frame) win : null;
        DlgConfigEtapaIV dlg = new DlgConfigEtapaIV(frame, serv, actCod, prodCod, docSec);
        dlg.setVisible(true);
    }
}
