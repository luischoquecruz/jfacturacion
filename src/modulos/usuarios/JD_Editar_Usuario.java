/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.usuarios;


import ds.desktop.notify.DesktopNotify;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListModel;
import modelo.clases.Rol;
import modelo.clases.Usuario;
import modulos.inicio.Instancias;

import org.edisoncor.gui.util.WindowDragger;
import recursos.Util;

/**
 *
 * @author Lui
 */
public final class JD_Editar_Usuario extends javax.swing.JDialog {

    /**
     * Creates new form JD_EditarUsuario
     *
     */
    Usuario usuario;
    List<Rol> roles_db = new ArrayList<>();
    List<Rol> permisos_usr = new ArrayList<>();

    public JD_Editar_Usuario() {
        super(Instancias.padre, true);

        initComponents();

        setBackground(new Color(0, 0, 0, 0));
        WindowDragger wd = new WindowDragger(this, this);
        setLocationRelativeTo(null);
        defecto();
    }

    public JD_Editar_Usuario(Usuario u) {
        super(Instancias.padre, true);
        try {
            this.usuario = u;

            initComponents();

            setBackground(new Color(0, 0, 0, 0));
            WindowDragger wd = new WindowDragger(this, this);
            setLocationRelativeTo(null);
            defecto();

        } catch (Exception e) {
            Util.error(e, "Error al crear jd_editar_usuario ");
        }

    }

    public void defecto() {
        try {
            doLayout();
            roles_db = Instancias.jp_usuarios.ctrl_rol.listar();
            DefaultListModel modelo = new DefaultListModel();

            for (Rol fun : roles_db) {
                modelo.addElement(fun);
            }
            jocCheckedList1.setModel(modelo);

        } catch (Exception e) {
            Util.error(e, "Error al poner valores por defecto! ");
        }
    }

    public void cargar_Permisos() {
        try {
            if (usuario1.getRolList() != null) {
                int i = 0;
                ArrayList<Integer> seleccion = new ArrayList<>();
                for (Rol fun : roles_db) {
                    try {
                        for (Rol p : usuario1.getRolList()) {
                            if (p.getId().equals(fun.getId())) {
                                seleccion.add(i);
                                break;
                            }
                        }
                    } catch (Exception e) {
                        Util.error("Error al seleccionar el permiso..." + e.toString());
                    }
                    i++;
                }
                int[] indices = new int[seleccion.size()];
                for (i = 0; i < seleccion.size(); i++) {
                    indices[i] = seleccion.get(i);
                }
                jocCheckedList1.setSelectedIndices(indices);
            }
        } catch (Exception e) {
            Util.error("Error al cargar los permisos..." + e.toString());
        }
        refresh();
    }

    public List<Rol> get_Permisos_Seleccionados() {
        List<Rol> ret = new ArrayList<>();
        try {
            for (Object ob : jocCheckedList1.getSelectedValuesList()) {
                ret.add((Rol) ob);
            }
        } catch (Exception e) {
            Util.error("Error al extraer la seleccion de los permisos..." + e.toString());
        }
        return ret;
    }

    public boolean validar() {
        boolean ret = false;
        try {

            //validando los datos personal //validando para datos nuevo usuario
            if (usuario1.getNombre() == null) {
                Util.mostrarError(jTextField_NOMBRES, "Ingrese el nombre del personal", null);
            } else if (usuario1.getNombre().trim().isEmpty()) {
                Util.mostrarError(jTextField_NOMBRES, "Ingrese el nombre del personal", null);
            } else if (usuario1.getCargo() == null) {
                Util.mostrarError(jComboBox_CARGO, "Seleccione el cargo del usuario", null);
            } else if (usuario1.getCargo().trim().isEmpty()) {
                Util.mostrarError(jComboBox_CARGO, "Seleccione el cargo del usuario", null);
            } else if (usuario1.getId() == null) {
                Util.mostrarError(jTextField_ID, "Ingrese el identificador de usuario", null);
            } else if (usuario1.getId().trim().isEmpty()) {
                Util.mostrarError(jTextField_ID, "Ingrese el identificador de usuario", null);
            } else if (usuario1.getClave() == null) {
                Util.mostrarError(jPasswordField_CLAVE, "Ingrese la clave de usuario", null);
            } else if (usuario1.getClave().trim().isEmpty()) {
                Util.mostrarError(jPasswordField_CLAVE, "Ingrese la clave de usuario", null);
            } else {
                if (usuario != null) {
                    //validando para actualizar cambios
                    //verificar si se cambio el id de usuario...
                    if (!usuario.getId().equals(usuario1.getId())) {
                        if (!Instancias.jp_usuarios.ctrl.validoIDUsuario(usuario.getId(), usuario1.getId())) {
                            Util.mostrarError(jTextField_ID, "El ID de usuario ya está en uso", null);
                            return false;
                        }
                    }
                } else {
                    if (Instancias.jp_usuarios.ctrl.existeIDUsuario(usuario1.getId())) {
                        Util.mostrarError(jTextField_ID, "El ID de usuario ya está registrado en otro USUARIO", null);
                        return false;
                    }
                }
                ret = true;
            }

        } catch (Exception e) {
            Util.error("Error al validar los campos..." + e.toString());
        }
        return ret;
    }

    public void guardar() {

        try {
            if (validar()) {
                usuario1.setRolList(get_Permisos_Seleccionados());
//                usuario1.setActivo(jCheckBox1.isSelected());
                //guardar nuevo
                if (usuario == null) {
                    if (Instancias.jp_usuarios.ctrl.nuevo(usuario1)) {
                        Util.mostrarMensaje_Tray("Se registró con éxito un nuevo usuario", DesktopNotify.SUCCESS);
                        this.dispose();
                        Instancias.jp_usuarios.refrescar_tabla();
                        //recargar panel principal...
                    } else {
                        Util.mostrarMensaje_Tray("Error al registrar el nuevo usuario", DesktopNotify.FAIL);
                    }
                } else {
                    if (Instancias.jp_usuarios.ctrl.actualizar(usuario1, usuario.getId())) {
                        Util.mostrarMensaje_Tray("Se actualizó con éxito un los datos del usuario", DesktopNotify.SUCCESS);
                        this.dispose();
                        Instancias.jp_usuarios.refrescar_tabla();
                        //recargar panel principal...
                    } else {
                        Util.mostrarMensaje_Tray("Error al actualizar los datos del usuario...", DesktopNotify.FAIL);
                    }
                }

            }
        } catch (Exception e) {
            Util.error("Error al registrar o actualizar los datos del usuario..." + e.toString());
        }
    }

    public void refresh(){
        tabbedPaneRound1.setTitleAt(2, "Roles Asignados "+usuario1.getRolList().size()+" de "+roles_db.size());
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings(value = "unchecked")

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        bindingGroup = new org.jdesktop.beansbinding.BindingGroup();

        usuario1 = usuario!=null?(Usuario)usuario.clone():new modelo.clases.Usuario();
        panelRound1 = new org.edisoncor.gui.panel.PanelRound();
        tabbedPaneRound1 = new org.edisoncor.gui.tabbedPane.TabbedPaneRound();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jTextField_NOMBRES = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jComboBox_CARGO = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        jCheckBox_Activo = new javax.swing.JCheckBox();
        jPanel4 = new javax.swing.JPanel();
        jTextField_ID = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPasswordField_CLAVE = new javax.swing.JPasswordField();
        jLabel5 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jocCheckedList1 = new com.xzq.osc.JocCheckedList();
        jocHyperlink3 = new com.xzq.osc.JocHyperlink();
        jLabel4 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setAlwaysOnTop(true);
        setUndecorated(true);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        panelRound1.setColorDeBorde(new java.awt.Color(255, 153, 0));
        panelRound1.setColorPrimario(new java.awt.Color(255, 255, 255));
        panelRound1.setColorSecundario(new java.awt.Color(153, 153, 153));
        panelRound1.setOpaque(true);

        tabbedPaneRound1.setBackground(new java.awt.Color(204, 204, 204));
        tabbedPaneRound1.setTabLayoutPolicy(javax.swing.JTabbedPane.SCROLL_TAB_LAYOUT);
        tabbedPaneRound1.setColorDeBorde(new java.awt.Color(255, 204, 51));
        tabbedPaneRound1.setColorDeSegundoBorde(new java.awt.Color(204, 204, 204));

        jPanel1.setOpaque(false);

        jLabel1.setText("Nombre completo:");

        org.jdesktop.beansbinding.Binding binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, usuario1, org.jdesktop.beansbinding.ELProperty.create("${nombre}"), jTextField_NOMBRES, org.jdesktop.beansbinding.BeanProperty.create("text"));
        bindingGroup.addBinding(binding);

        jTextField_NOMBRES.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField_NOMBRESActionPerformed(evt);
            }
        });

        jLabel6.setText(" ");

        jLabel7.setText("Cargo:");

        jComboBox_CARGO.setEditable(true);
        jComboBox_CARGO.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Cajero", "Mesero", "Chef", "Contador", "Administrador", " " }));

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, usuario1, org.jdesktop.beansbinding.ELProperty.create("${cargo}"), jComboBox_CARGO, org.jdesktop.beansbinding.BeanProperty.create("selectedItem"));
        bindingGroup.addBinding(binding);

        jLabel8.setText("Permiso:");

        jCheckBox_Activo.setOpaque(false);

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, usuario1, org.jdesktop.beansbinding.ELProperty.create("${permiso}"), jCheckBox_Activo, org.jdesktop.beansbinding.BeanProperty.create("selected"));
        binding.setSourceNullValue(false);
        bindingGroup.addBinding(binding);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(166, 166, 166)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel7)
                    .addComponent(jLabel8)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jTextField_NOMBRES)
                        .addComponent(jComboBox_CARGO, 0, 232, Short.MAX_VALUE))
                    .addComponent(jCheckBox_Activo))
                .addGap(18, 18, Short.MAX_VALUE)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jTextField_NOMBRES, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jComboBox_CARGO, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(23, 23, 23)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jCheckBox_Activo))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(104, 104, 104))
        );

        tabbedPaneRound1.addTab("Información Personal", jPanel1);

        jPanel4.setOpaque(false);

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, usuario1, org.jdesktop.beansbinding.ELProperty.create("${id}"), jTextField_ID, org.jdesktop.beansbinding.BeanProperty.create("text"));
        bindingGroup.addBinding(binding);

        jLabel2.setText("ID:");

        jLabel3.setText("Contraseña:");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, usuario1, org.jdesktop.beansbinding.ELProperty.create("${clave}"), jPasswordField_CLAVE, org.jdesktop.beansbinding.BeanProperty.create("text"));
        bindingGroup.addBinding(binding);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(119, 119, 119)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel3)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jTextField_ID, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                    .addComponent(jPasswordField_CLAVE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 79, Short.MAX_VALUE)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jTextField_ID, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jPasswordField_CLAVE, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(96, 96, 96))
        );

        tabbedPaneRound1.addTab("Información de acceso", jPanel4);

        jPanel2.setOpaque(false);

        jocCheckedList1.setBackground(new java.awt.Color(153, 153, 153));
        jocCheckedList1.setDoubleBuffered(true);
        jocCheckedList1.setFont(new java.awt.Font("Arial Narrow", 0, 15)); // NOI18N
        jocCheckedList1.setLayoutOrientation(javax.swing.JList.VERTICAL_WRAP);
        jocCheckedList1.setSelectionBackground(new java.awt.Color(0, 0, 0));
        jocCheckedList1.setValueIsAdjusting(true);
        jScrollPane1.setViewportView(jocCheckedList1);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 703, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                .addContainerGap())
        );

        tabbedPaneRound1.addTab("Roles", jPanel2);

        jocHyperlink3.setText("X");
        jocHyperlink3.setUnvisitColor(new java.awt.Color(153, 51, 0));
        jocHyperlink3.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        jocHyperlink3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink3ActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(204, 51, 0));
        jLabel4.setText("Configuración de usuario");

        javax.swing.GroupLayout panelRound1Layout = new javax.swing.GroupLayout(panelRound1);
        panelRound1.setLayout(panelRound1Layout);
        panelRound1Layout.setHorizontalGroup(
            panelRound1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRound1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelRound1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tabbedPaneRound1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelRound1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 415, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        panelRound1Layout.setVerticalGroup(
            panelRound1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRound1Layout.createSequentialGroup()
                .addGroup(panelRound1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelRound1Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(jocHyperlink3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelRound1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel4)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabbedPaneRound1, javax.swing.GroupLayout.PREFERRED_SIZE, 249, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(30, Short.MAX_VALUE))
        );

        jButton1.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/24/cancel_24px.png"))); // NOI18N
        jButton1.setText("Cancelar");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/24/checked_24px.png"))); // NOI18N
        jButton2.setText(usuario==null?" Guardar ":"Actualizar Cambios");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(221, 221, 221)
                .addComponent(jButton1)
                .addGap(36, 36, 36)
                .addComponent(jButton2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelRound1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelRound1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton2)
                    .addComponent(jButton1))
                .addContainerGap(19, Short.MAX_VALUE))
        );

        bindingGroup.bind();

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jocHyperlink3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink3ActionPerformed
        // TODO add your handling code here:
        this.dispose();
    }//GEN-LAST:event_jocHyperlink3ActionPerformed

    private void jTextField_NOMBRESActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField_NOMBRESActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField_NOMBRESActionPerformed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        // TODO add your handling code here:
        cargar_Permisos();
    }//GEN-LAST:event_formWindowOpened

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        this.dispose();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        guardar();
    }//GEN-LAST:event_jButton2ActionPerformed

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
            java.util.logging.Logger.getLogger(JD_Editar_Usuario.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(JD_Editar_Usuario.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(JD_Editar_Usuario.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(JD_Editar_Usuario.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
//                JD_Editar_Usuario dialog = new JD_Editar_Usuario(new javax.swing.JFrame(), true);
//                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
//                    @Override
//                    public void windowClosing(java.awt.event.WindowEvent e) {
//                        System.exit(0);
//                    }
//                });
//                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JCheckBox jCheckBox_Activo;
    private javax.swing.JComboBox<String> jComboBox_CARGO;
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
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPasswordField jPasswordField_CLAVE;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTextField_ID;
    private javax.swing.JTextField jTextField_NOMBRES;
    private com.xzq.osc.JocCheckedList jocCheckedList1;
    private com.xzq.osc.JocHyperlink jocHyperlink3;
    private org.edisoncor.gui.panel.PanelRound panelRound1;
    private org.edisoncor.gui.tabbedPane.TabbedPaneRound tabbedPaneRound1;
    private modelo.clases.Usuario usuario1;
    private org.jdesktop.beansbinding.BindingGroup bindingGroup;
    // End of variables declaration//GEN-END:variables
}
