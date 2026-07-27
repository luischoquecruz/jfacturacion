/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.cursos;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import modelo.clases.Curso;
import modelo.clases.Pagos;
import modelo.clases.Participantes;
import modelo.control.CursoJpaController;
import modelo.control.UsuarioJpaController;
import modulos.informes.Reportes;
import modulos.inicio.Instancias;
import recursos.Util;

/**
 *
 * @author Luis
 */
public final class JP_Lista_cursos extends javax.swing.JPanel {

    /**
     * Creates new form JP_Lista_cursos
     */
    List<Curso> cursos = new ArrayList<>();
    List<Participantes> participantes = new ArrayList<>();
    CursoJpaController crt = Instancias.cursos_db;
    boolean ocupado = false;
    boolean ocupado2 = false;

    public JP_Lista_cursos() {
        try {
            initComponents();
            jPanel2.setVisible(false);
            Cargar_tabla();
            Util.FilterJtable(jTable2, jTextField_BUSCAR, 1);
        } catch (Exception e) {
            Util.error(e, "Error al crear jp lista de cursos");
        }

    }

    public void Cargar_tabla() {
        JP_Lista_cursos p = this;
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
                    switch (jComboBox1.getSelectedIndex()) {
                        case 0:
                            cursos = crt.listar(true);
                            break;
                        case 1:
                            cursos = crt.listar(false);
                            break;
                        case 2:
                            cursos = crt.listar_todos();
                            break;
                    }

                    modelo.setRowCount(cursos.size());
                    int fila = -1;

                    for (Curso u : cursos) {
                        fila++;
                        try {
                            modelo.setValueAt(fila + 1, fila, 0);
                            modelo.setValueAt(u.getNombre(), fila, 1);
                            modelo.setValueAt(u.getProfesor(), fila, 2);
                            modelo.setValueAt(u.getCosto(), fila, 3);
                            modelo.setValueAt(u.getHabilitado(), fila, 4);
                            modelo.setValueAt(u.getParticipantesList().size(), fila, 5);
                        } catch (Exception e) {
                        }

                    }
                } catch (Exception e) {
                    ocupado = false;
                    Util.error(e, "Error al cargar la tabla  de los cursos..." + e.toString());
                }
                ocupado = false;//se asigna la clase finalizada

                if (Instancias.jp_cursos == null) {
                    Instancias.jp_cursos = p;
                }
                return null;
            }
        };
        tarea.run();
        jPanel2.setVisible(false);
    }

    public void nuevo() {
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_CURSOS)) {
            new JD_Editar_Curso(null).setVisible(true);
        }

    }

    public void editar() {
        int fila = jTable1.getSelectedRow();
        if (fila != -1) {
            if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_CURSOS)) {
                new JD_Editar_Curso(cursos.get(fila)).setVisible(true);
            }
        }
    }

    public void cargar_participantes() {

        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {

                    int index = jTable1.getSelectedRow();
                    jLabel3.setText("");
                    jPanel2.setVisible(index != -1);
                    if (index == -1) {
                        return null;
                    }
                    jTable2.clearSelection();
                    //"N°", "NOMBRES", "MATRICULACION", "PAGOS", "BAJA"
                    while (ocupado2) {
                        Thread.sleep(500);
                    }
                    ocupado2 = true;

                    DefaultTableModel modelo = (DefaultTableModel) jTable2.getModel();
                    participantes = crt.get_Participantes(cursos.get(index));
                    jLabel3.setText(cursos.get(index).toString());
                    modelo.setRowCount(participantes.size());
                    int fila = -1;

                    for (Participantes u : participantes) {
                        fila++;
                        try {
                            modelo.setValueAt(fila + 1, fila, 0);
                            modelo.setValueAt(u.getCliente().toString(), fila, 1);
                            modelo.setValueAt(Util.formato(u.getFechaRegistro(), index), fila, 2);
                            Pagos pp = Instancias.cursos_db.get_ultimoPago(u.getCliente(), u.getCurso());
                            modelo.setValueAt(pp == null ? "---" : (Util.formato(pp.getPagosPK().getFecha(), 0) + "-" + pp.getConcepto()), fila, 3);
                            modelo.setValueAt(u.getBaja(), fila, 4);
                        } catch (Exception e) {
                        }

                    }
                } catch (Exception e) {
                    ocupado2 = false;
                    Util.error(e, "Error al cargar la tabla de participantes del curso..." + e.toString());
                }
                ocupado2 = false;//se asigna la clase finalizada
                Actualizar_Estado();
                return null;
            }
        };
        tarea.run();

    }

    public void Imprimir_Particiapantes() {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    new Reportes().Mostrar_Listado_Participantes(cursos.get(jTable1.getSelectedRow()));
                } catch (Exception e) {

                }
                return null;
            }
        };
        tarea.run();
    }

    public void refrescar_baja() {
        try {
//            if (!Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_CURSOS)) {
//                cargar_participantes();
//                return;
//            }
            int fila = jTable2.getSelectedRow();
            jocHyperlink_ALTA.setVisible(false);
            jocHyperlink_BAJA.setVisible(false);

            if (fila != -1) {
                jocHyperlink_ALTA.setVisible(participantes.get(fila).getBaja());
                jocHyperlink_BAJA.setVisible(!participantes.get(fila).getBaja());
            }
        } catch (Exception e) {
            Util.error(e, "Error al refrescar enlaces");
        }
    }

    public void Actualizar_Estado() {
        try {

            int fila = jTable2.getSelectedRow();

            if (fila != -1) {
                if (!Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_CURSOS)) {
                    return;
                }
                Participantes p = participantes.get(fila);
                String op = "Desea " + (p.getBaja() ? " Habilitar " : " Dar baja") + " en el curso actual a la persona " + p.getCliente().toString() + " ?";

                int opcion = JOptionPane.showConfirmDialog(this, op, "Modificar estado", JOptionPane.YES_NO_OPTION);
                if (opcion == 0) {
                    if (Instancias.cursos_db.Habilitar_participante(p.getCliente(), p.getCurso(), !p.getBaja())) {
                        cargar_participantes();

                    }
                }
            }
        } catch (Exception e) {
            Util.error(e, "Error al actualizar estado");
        }
    }

    public void Desmatricular() {
        try {

            int fila = jTable2.getSelectedRow();

            if (fila != -1) {
                if (!Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_CURSOS)) {
                    return;
                }
                Participantes p = participantes.get(fila);
                String op = "Desea quitar a la persona " + p.getCliente().toString() + " del curso? nTome nota que los pagos seràn borrados !";

                int opcion = JOptionPane.showConfirmDialog(this, op, "Eliminar del curso", JOptionPane.YES_NO_OPTION);
                if (opcion == 0) {
                    if (Instancias.cursos_db.eliminar_participante(p.getCliente(), p.getCurso())) {
                        cargar_participantes();

                    }
                }
            }
        } catch (Exception e) {
            Util.error(e, "Error al eliminar del curso");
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
        jSeparator1 = new javax.swing.JSeparator();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jocHyperlink7 = new com.xzq.osc.JocHyperlink();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel2 = new LIB.JPanelTransparente();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jTextField_BUSCAR = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jocHyperlink_BAJA = new com.xzq.osc.JocHyperlink();
        jocHyperlink8 = new com.xzq.osc.JocHyperlink();
        jocHyperlink_ELIMINAR = new com.xzq.osc.JocHyperlink();
        jocHyperlink_ALTA = new com.xzq.osc.JocHyperlink();
        jocHyperlink_PAGOS = new com.xzq.osc.JocHyperlink();
        jocHyperlink6 = new com.xzq.osc.JocHyperlink();
        jocHyperlink10 = new com.xzq.osc.JocHyperlink();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();

        jocHyperlink1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/plus_+_24px.png"))); // NOI18N
        jocHyperlink1.setText("Nuevo Curso");
        jocHyperlink1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink1ActionPerformed(evt);
            }
        });

        jocHyperlink2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/pencil_drawing_24px.png"))); // NOI18N
        jocHyperlink2.setText("Editar Curso");

        org.jdesktop.beansbinding.Binding binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink2, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink2ActionPerformed(evt);
            }
        });

        jocHyperlink3.setText("Refrescar");
        jocHyperlink3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink3ActionPerformed(evt);
            }
        });

        jSeparator1.setOrientation(javax.swing.SwingConstants.VERTICAL);

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Cursos Activos", "No disponibles", "Todos" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("CURSOS");

        jocHyperlink7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/calendar_23_24px.png"))); // NOI18N
        jocHyperlink7.setText("Administrar Asistencias");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink7, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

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
                .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jocHyperlink7, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(191, 191, 191)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 222, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 51, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jocHyperlink7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "N°", "Curso", "Profesor", "Costo", "Disponible", "Participantes"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setSelectionBackground(new java.awt.Color(153, 153, 153));
        Util.dimensionar(jTable1, 0, 10, 80);
        Util.dimensionar(jTable1, 3, 10, 100);
        Util.dimensionar(jTable1, 4, 10, 100);
        Util.dimensionar(jTable1, 5, 10, 100);
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable1MouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jPanel2.setColorPrimario(new java.awt.Color(255, 255, 255));
        jPanel2.setColorSecundario(new java.awt.Color(186, 185, 185));

        jScrollPane2.setOpaque(false);

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "N°", "NOMBRES", "MATRICULACION", "ULTIMO PAGO", "BAJA"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable2.setOpaque(false);
        jTable2.setSelectionBackground(new java.awt.Color(204, 102, 0));
        Util.dimensionar(jTable2, 0, 10, 80);
        Util.dimensionar(jTable2, 2, 100, 250);
        Util.dimensionar(jTable2, 4, 50, 100);
        jTable2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable2MouseClicked(evt);
            }
        });
        jTable2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jTable2KeyReleased(evt);
            }
        });
        jScrollPane2.setViewportView(jTable2);

        jLabel4.setText("Buscar:");

        jPanel3.setOpaque(false);

        jocHyperlink_BAJA.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/do_not_disturb_24px.png"))); // NOI18N
        jocHyperlink_BAJA.setText("Dar baja");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable2, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink_BAJA, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink_BAJA.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink_BAJAActionPerformed(evt);
            }
        });

        jocHyperlink8.setText("Refrescar");

        jocHyperlink_ELIMINAR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/remove_24px.png"))); // NOI18N
        jocHyperlink_ELIMINAR.setText("Eliminar");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable2, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink_ELIMINAR, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink_ELIMINAR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink_ELIMINARActionPerformed(evt);
            }
        });

        jocHyperlink_ALTA.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/checked_24px.png"))); // NOI18N
        jocHyperlink_ALTA.setText("Dar alta");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable2, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink_ALTA, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink_ALTA.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink_ALTAActionPerformed(evt);
            }
        });

        jocHyperlink_PAGOS.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/rent_24px.png"))); // NOI18N
        jocHyperlink_PAGOS.setText("Registrar Pago");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable2, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink_PAGOS, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink_PAGOS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink_PAGOSActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jocHyperlink8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink_BAJA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink_PAGOS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jocHyperlink_ELIMINAR, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jocHyperlink_ALTA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 67, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jocHyperlink_BAJA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jocHyperlink_ALTA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jocHyperlink_ELIMINAR, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jocHyperlink_PAGOS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 80, Short.MAX_VALUE)
                .addComponent(jocHyperlink8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jocHyperlink6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/24/customer_24px.png"))); // NOI18N
        jocHyperlink6.setText("Matricular");
        jocHyperlink6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink6ActionPerformed(evt);
            }
        });

        jocHyperlink10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/negro/print_24px.png"))); // NOI18N
        jocHyperlink10.setText("Imprimir");
        jocHyperlink10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink10ActionPerformed(evt);
            }
        });

        jLabel2.setText("Lista de participantes del curso:");

        jLabel3.setFont(new java.awt.Font("Arial Narrow", 1, 24)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 102, 0));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField_BUSCAR, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jocHyperlink6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jocHyperlink10, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 674, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField_BUSCAR, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(jocHyperlink6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        bindingGroup.bind();
    }// </editor-fold>//GEN-END:initComponents

    private void jocHyperlink1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink1ActionPerformed
        // TODO add your handling code here:
        nuevo();
    }//GEN-LAST:event_jocHyperlink1ActionPerformed

    private void jocHyperlink2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink2ActionPerformed
        // TODO add your handling code here:
        editar();
    }//GEN-LAST:event_jocHyperlink2ActionPerformed

    private void jocHyperlink3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink3ActionPerformed
        // TODO add your handling code here:
        Cargar_tabla();
    }//GEN-LAST:event_jocHyperlink3ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        // TODO add your handling code here:
        if (this.isVisible()) {
            Cargar_tabla();
        }
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseClicked
        // TODO add your handling code here:
        if (evt.getClickCount() == 2) {
            editar();
        }
        cargar_participantes();

    }//GEN-LAST:event_jTable1MouseClicked

    private void jocHyperlink6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink6ActionPerformed
        // TODO add your handling code here:
        new JD_Editar_Cliente_Matricular(cursos.get(jTable1.getSelectedRow())).setVisible(true);
    }//GEN-LAST:event_jocHyperlink6ActionPerformed

    private void jocHyperlink10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink10ActionPerformed
        // TODO add your handling code here:
        Imprimir_Particiapantes();
    }//GEN-LAST:event_jocHyperlink10ActionPerformed

    private void jTable2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jTable2KeyReleased
        // TODO add your handling code here:
        refrescar_baja();
    }//GEN-LAST:event_jTable2KeyReleased

    private void jTable2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable2MouseClicked
        // TODO add your handling code here:
        refrescar_baja();
    }//GEN-LAST:event_jTable2MouseClicked

    private void jocHyperlink_BAJAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink_BAJAActionPerformed
        // TODO add your handling code here:
        Actualizar_Estado();
    }//GEN-LAST:event_jocHyperlink_BAJAActionPerformed

    private void jocHyperlink_ALTAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink_ALTAActionPerformed
        // TODO add your handling code here:
        Actualizar_Estado();
    }//GEN-LAST:event_jocHyperlink_ALTAActionPerformed

    private void jocHyperlink_ELIMINARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink_ELIMINARActionPerformed
        // TODO add your handling code here:
        Desmatricular();
    }//GEN-LAST:event_jocHyperlink_ELIMINARActionPerformed

    private void jocHyperlink_PAGOSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink_PAGOSActionPerformed
        if (!Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_CURSOS)) {
            return;
        }       

        new JD_Editar_ClientePago(participantes.get(jTable2.getSelectedRow()).getCliente()).setVisible(true);
    }//GEN-LAST:event_jocHyperlink_PAGOSActionPerformed

    private void jocHyperlink7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink7ActionPerformed
        // TODO add your handling code here:
        if (Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.ADMINISTRAR_CURSOS)) {
            new JD_Asistencia(cursos.get(jTable1.getSelectedRow())).setVisible(true);
        }

    }//GEN-LAST:event_jocHyperlink7ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private LIB.JPanelTransparente jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTextField jTextField_BUSCAR;
    private com.xzq.osc.JocHyperlink jocHyperlink1;
    private com.xzq.osc.JocHyperlink jocHyperlink10;
    private com.xzq.osc.JocHyperlink jocHyperlink2;
    private com.xzq.osc.JocHyperlink jocHyperlink3;
    private com.xzq.osc.JocHyperlink jocHyperlink6;
    private com.xzq.osc.JocHyperlink jocHyperlink7;
    private com.xzq.osc.JocHyperlink jocHyperlink8;
    private com.xzq.osc.JocHyperlink jocHyperlink_ALTA;
    private com.xzq.osc.JocHyperlink jocHyperlink_BAJA;
    private com.xzq.osc.JocHyperlink jocHyperlink_ELIMINAR;
    private com.xzq.osc.JocHyperlink jocHyperlink_PAGOS;
    private org.jdesktop.beansbinding.BindingGroup bindingGroup;
    // End of variables declaration//GEN-END:variables
}
