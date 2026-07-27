/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.clientes;

import java.util.ArrayList;
import java.util.List;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import modelo.clases.Cliente;
import modelo.clases.Mensualidad;
import modelo.control.UsuarioJpaController;
import modulos.inicio.Instancias;
import recursos.Util;

/**
 *
 * @author Luis
 */
public final class JP_Lista_Clientes extends javax.swing.JPanel {

    /**
     * Creates new form JP_Lista_Usuarios
     */
    
    public List<Cliente> clientes = new ArrayList<>();
    static boolean ocupado = false;

    int registros_pagina = 16;
    int total = 0;
    int paginas = 0;

    public JP_Lista_Clientes() {
        try {
            initComponents();
//            refrescar_tabla();
        } catch (Exception e) {
            Util.error(e, "Error al crear entorno gráfico de la administración de clientes");
        }

    }

    public void Cargar_Lista() {
        JP_Lista_Clientes p = this;
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {

                    jTable1.clearSelection();
                    //""N°", "ID", "Nombre", "Cargo", "Habilitado"
                    while (ocupado) {
                        Thread.sleep(200);
                    }
                    ocupado = true;

                    DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();

                    if (textFieldRoundIcon1.getText().trim().isEmpty()) {// en caso de que no haya nada que buscar
                        clientes = Instancias.clientes_db.findClienteEntities(registros_pagina, get_MaxRegistrosPagina());
//                            clientes=Instancias.clientes_db.listar(registros_pagina, get_MaxRegistrosPagina());
                        Util.log("Listando clientes " + clientes.size());
                    }

                    modelo.setRowCount(clientes.size());
                    int fila = -1;

                    int pag = get_Pagina_Actual() * registros_pagina - registros_pagina;
                    for (Cliente u : clientes) {
                        fila++;
                        pag++;
                        try {
                            modelo.setValueAt(pag, fila, 0);
                            modelo.setValueAt(u.getCi(), fila, 1);
                            modelo.setValueAt(u.getNombre(), fila, 2);
                            modelo.setValueAt(u.getDireccion(), fila, 3);
                            modelo.setValueAt(u.getTelefono(), fila, 4);
                            modelo.setValueAt(Util.formato(u.getFechaRegistro(), 0), fila, 5);
                        } catch (Exception e) {
                            Util.error(e, "Error al cargar valores en la tabla");
                        }

                    }
                } catch (Exception e) {
                    ocupado = false;
                    Util.error(e, "Error al cargar los datos de los clientes..." + e.toString());
                }
                ocupado = false;//se asigna la clase finalizada

                if (Instancias.jp_clientes == null) {
                    Instancias.jp_clientes = p;
                }
                return null;
            }
        };
        tarea.run();
    }

    int get_MaxRegistrosPagina() {
        int pag_actual = Integer.valueOf(jSpinner_PAGINA.getValue().toString()) - 1;
        pag_actual = pag_actual > paginas ? 0 : pag_actual;//se cambia si exede el total de paginas...
        return pag_actual * registros_pagina;
    }

    int get_Pagina_Actual() {
        return Integer.valueOf(jSpinner_PAGINA.getValue().toString());
    }

    int get_RegistrosXPagina() {
        return (int) (jPanel2.getHeight() / jTable1.getRowHeight());
    }

    public void refrescar_tabla() {
        try {
            //de acuerdo al tamaño del componente obtiene el numero de registros que pueden entrar en la tabla
            registros_pagina = (int) (jPanel2.getHeight() / jTable1.getRowHeight());
            registros_pagina = registros_pagina <= 0 ? 16 : registros_pagina;
            total = Instancias.clientes_db.getClienteCount();
            float pag_aux = (total * 1f) / (registros_pagina * 1f);
//            paginas = (int) ((total / registros_pagina));
//            Util.error("parte entera de: "+pag_aux+"= "+Util.getParteEntera(pag_aux)+" parte decimal= "+Util.getParteDecimal(pag_aux));
            paginas = Util.getParteEntera(pag_aux) + (Util.getParteDecimal(pag_aux) > 0f ? 1 : 0);
            paginas = paginas <= 0 ? 1 : paginas;
            jLabel_total.setText("de " + paginas);
            Util.log("-----------> reg*pag:" + registros_pagina + " total:" + total + " paginas:" + paginas);
            SpinnerNumberModel modelo_spinner = (SpinnerNumberModel) jSpinner_PAGINA.getModel();
            modelo_spinner.setValue(1);
            modelo_spinner.setMaximum(paginas);
            jSpinner_PAGINA.repaint();
//            jSpinner_PAGINA.setModel(new javax.swing.SpinnerNumberModel(1, 1, paginas, 1));
            Cargar_Lista();
        } catch (Exception e) {
            Util.error(e, "Error al refrescar la tabla de clientes");
        }

    }

    public void buscar() {
        try {
            String valor = textFieldRoundIcon1.getText().trim();
            if (!valor.isEmpty() && valor.length() >= 2) {
                clientes = Instancias.clientes_db.buscar(valor);
                total = clientes.size();
                registros_pagina = total;
                paginas = 1;
                jLabel_total.setText("de " + paginas);
                Util.log("-----------> reg*pag:" + registros_pagina + " total:" + total + " paginas:" + paginas);
                jSpinner_PAGINA.setModel(new javax.swing.SpinnerNumberModel(1, 1, paginas, 1));
                Cargar_Lista();
            } else {
                if (valor.isEmpty()) {
                    refrescar_tabla();
                }
            }
        } catch (Exception e) {
            Util.error(e, "Error al buscar clientes...");
        }

    }

    void ir_inicio() {
        jSpinner_PAGINA.setValue(1);
    }

    void ir_final() {
        jSpinner_PAGINA.setValue(paginas);
    }

    void nuevo() {
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_CLIENTES)) {
            new JD_Editar_Cliente(null).setVisible(true);
        }
    }

    void editar() {
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_CLIENTES)) {
            new JD_Editar_Cliente(clientes.get(jTable1.getSelectedRow())).setVisible(true);
        }
    }

    void mostrar_clientesVIP() {
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.VER_DEPOSITOS_CLIENTES)) {
            new JD_ListasClientes_Mensuales().setVisible(true);
        }

    }

    void agregar_VIP() {
        try {
            if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_DEPOSITOS_CLIENTES)) {
                Cliente cl = clientes.get(jTable1.getSelectedRow());
                Mensualidad m = Instancias.mensualidad_db.get_Mensualidad(cl);
                if (m == null) {
                    m = new Mensualidad();
                    m.setCliente(cl);
                    m.setNotificacion(Util.fecha_add_Meses(Util.get_Fecha_Server(), 1));
                }
                new JD_Editar_Mensualidad(m).setVisible(true);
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
        textFieldRoundIcon1 = new org.edisoncor.gui.textField.TextFieldRoundIcon();
        jocHyperlink4 = new com.xzq.osc.JocHyperlink();
        jocHyperlink5 = new com.xzq.osc.JocHyperlink();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jSpinner_PAGINA = new javax.swing.JSpinner();
        jLabel1 = new javax.swing.JLabel();
        jocHyperlink_PRIMERO = new com.xzq.osc.JocHyperlink();
        jocHyperlink_ULTIMO = new com.xzq.osc.JocHyperlink();
        jLabel_total = new javax.swing.JLabel();
        jocHyperlink3 = new com.xzq.osc.JocHyperlink();
        jocHyperlink6 = new com.xzq.osc.JocHyperlink();
        jocHyperlink7 = new com.xzq.osc.JocHyperlink();

        setOpaque(false);
        addContainerListener(new java.awt.event.ContainerAdapter() {
            public void componentAdded(java.awt.event.ContainerEvent evt) {
                formComponentAdded(evt);
            }
        });
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });

        jPanel1.setOpaque(false);

        jocHyperlink1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/add_16px.png"))); // NOI18N
        jocHyperlink1.setText("Nuevo");
        jocHyperlink1.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jocHyperlink1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink1ActionPerformed(evt);
            }
        });

        textFieldRoundIcon1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                textFieldRoundIcon1KeyReleased(evt);
            }
        });

        jocHyperlink4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/search_24px.png"))); // NOI18N
        jocHyperlink4.setText("Buscar");

        org.jdesktop.beansbinding.Binding binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, textFieldRoundIcon1, org.jdesktop.beansbinding.ELProperty.create("${text!=null}"), jocHyperlink4, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink4ActionPerformed(evt);
            }
        });

        jocHyperlink5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/pencil_drawing_24px.png"))); // NOI18N
        jocHyperlink5.setText("Editar");
        jocHyperlink5.setFont(new java.awt.Font("Tahoma", 0, 16)); // NOI18N
        jocHyperlink5.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink5, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink5ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jocHyperlink5, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(textFieldRoundIcon1, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jocHyperlink4, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(65, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jocHyperlink5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(textFieldRoundIcon1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jocHyperlink4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );

        jPanel2.setOpaque(false);
        jPanel2.setLayout(new java.awt.BorderLayout(10, 10));

        jScrollPane1.setOpaque(false);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "N°", "CI", "Nombre Completo", "Dirección", "Teléfono", "Fecha Reg"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setGridColor(new java.awt.Color(153, 153, 153));
        jTable1.setOpaque(false);
        jTable1.setRowHeight(25);
        jTable1.setShowVerticalLines(false);
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable1MouseClicked(evt);
            }
        });
        Util.dimensionar(jTable1, 0, 20, 80);
        Util.dimensionar(jTable1, 1, 100, 300);
        Util.dimensionar(jTable1, 5, 100, 200);
        jScrollPane1.setViewportView(jTable1);

        jPanel2.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jSpinner_PAGINA.setModel(new javax.swing.SpinnerNumberModel(1, 1, 5, 1));
        jSpinner_PAGINA.setAutoscrolls(true);
        jSpinner_PAGINA.setDoubleBuffered(true);
        jSpinner_PAGINA.setEditor(new javax.swing.JSpinner.NumberEditor(jSpinner_PAGINA, ""));
        jSpinner_PAGINA.setOpaque(false);
        jSpinner_PAGINA.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                jSpinner_PAGINAStateChanged(evt);
            }
        });

        jLabel1.setText("Pág");

        jocHyperlink_PRIMERO.setText("<<");
        jocHyperlink_PRIMERO.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink_PRIMEROActionPerformed(evt);
            }
        });

        jocHyperlink_ULTIMO.setText(">>");
        jocHyperlink_ULTIMO.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink_ULTIMOActionPerformed(evt);
            }
        });

        jLabel_total.setText("de ");

        jocHyperlink3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/synchronize_24px.png"))); // NOI18N
        jocHyperlink3.setText("Refrescar");
        jocHyperlink3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink3ActionPerformed(evt);
            }
        });

        jocHyperlink6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/group_24px.png"))); // NOI18N
        jocHyperlink6.setText("Lista Clientes VIP");
        jocHyperlink6.setUnvisitColor(new java.awt.Color(255, 102, 0));
        jocHyperlink6.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jocHyperlink6.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        jocHyperlink6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink6ActionPerformed(evt);
            }
        });

        jocHyperlink7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/connected_people_24px.png"))); // NOI18N
        jocHyperlink7.setText("Agregar como VIP");
        jocHyperlink7.setUnvisitColor(new java.awt.Color(255, 102, 0));
        jocHyperlink7.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jocHyperlink7.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink7, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink7ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jocHyperlink_PRIMERO, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSpinner_PAGINA, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel_total, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jocHyperlink_ULTIMO, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(94, 94, 94)
                .addComponent(jocHyperlink6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jocHyperlink7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 106, Short.MAX_VALUE)
                .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(7, 7, 7)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jSpinner_PAGINA)
                    .addComponent(jLabel1)
                    .addComponent(jocHyperlink_PRIMERO, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink_ULTIMO, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel_total)
                    .addComponent(jocHyperlink3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jocHyperlink6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jocHyperlink7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 905, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, 223, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6))
        );

        bindingGroup.bind();
    }// </editor-fold>//GEN-END:initComponents

    private void jocHyperlink1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink1ActionPerformed
        // TODO add your handling code here:
        nuevo();
    }//GEN-LAST:event_jocHyperlink1ActionPerformed

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseClicked
         // TODO add your handling code here:
        if (evt.getClickCount() == 2) {
            editar();
        }
    }//GEN-LAST:event_jTable1MouseClicked

    private void jocHyperlink3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink3ActionPerformed
        // TODO add your handling code here:
        refrescar_tabla();
    }//GEN-LAST:event_jocHyperlink3ActionPerformed

    private void jSpinner_PAGINAStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_jSpinner_PAGINAStateChanged
        // TODO add your handling code here:
        if (this.isVisible()) {
            Cargar_Lista();
        }
    }//GEN-LAST:event_jSpinner_PAGINAStateChanged

    private void jocHyperlink4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink4ActionPerformed
        // TODO add your handling code here:
        buscar();
    }//GEN-LAST:event_jocHyperlink4ActionPerformed

    private void textFieldRoundIcon1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_textFieldRoundIcon1KeyReleased
        // TODO add your handling code here:
        buscar();
    }//GEN-LAST:event_textFieldRoundIcon1KeyReleased

    private void jocHyperlink_PRIMEROActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink_PRIMEROActionPerformed
        // TODO add your handling code here:
        ir_inicio();
    }//GEN-LAST:event_jocHyperlink_PRIMEROActionPerformed

    private void jocHyperlink_ULTIMOActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink_ULTIMOActionPerformed
        // TODO add your handling code here:
        ir_final();
    }//GEN-LAST:event_jocHyperlink_ULTIMOActionPerformed

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        // TODO add your handling code here:


    }//GEN-LAST:event_formComponentShown

    private void formComponentAdded(java.awt.event.ContainerEvent evt) {//GEN-FIRST:event_formComponentAdded
        // TODO add your handling code here:
        refrescar_tabla();
    }//GEN-LAST:event_formComponentAdded

    private void jocHyperlink5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink5ActionPerformed
        // TODO add your handling code here:
        editar();
    }//GEN-LAST:event_jocHyperlink5ActionPerformed

    private void jocHyperlink6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink6ActionPerformed
        // TODO add your handling code here:
        mostrar_clientesVIP();
    }//GEN-LAST:event_jocHyperlink6ActionPerformed

    private void jocHyperlink7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink7ActionPerformed
        // TODO add your handling code here:
        agregar_VIP();
    }//GEN-LAST:event_jocHyperlink7ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel_total;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSpinner jSpinner_PAGINA;
    private javax.swing.JTable jTable1;
    private com.xzq.osc.JocHyperlink jocHyperlink1;
    private com.xzq.osc.JocHyperlink jocHyperlink3;
    private com.xzq.osc.JocHyperlink jocHyperlink4;
    private com.xzq.osc.JocHyperlink jocHyperlink5;
    private com.xzq.osc.JocHyperlink jocHyperlink6;
    private com.xzq.osc.JocHyperlink jocHyperlink7;
    private com.xzq.osc.JocHyperlink jocHyperlink_PRIMERO;
    private com.xzq.osc.JocHyperlink jocHyperlink_ULTIMO;
    private org.edisoncor.gui.textField.TextFieldRoundIcon textFieldRoundIcon1;
    private org.jdesktop.beansbinding.BindingGroup bindingGroup;
    // End of variables declaration//GEN-END:variables

}
