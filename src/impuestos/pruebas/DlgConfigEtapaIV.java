package impuestos.pruebas;

import impuestos.Servicios_Impuestos;
import impuestos.Servicios_Impuestos.ConfigPruebaIV;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;
import recursos.Util;

public class DlgConfigEtapaIV extends javax.swing.JDialog {

    private final Servicios_Impuestos serv;
    private final List<ConfigPruebaIV> configs = new ArrayList<>();

    public DlgConfigEtapaIV(java.awt.Frame parent, Servicios_Impuestos serv) {
        this(parent, serv, "", "", 1);
    }

    public DlgConfigEtapaIV(java.awt.Frame parent, Servicios_Impuestos serv,
                            String actividadSeleccionada, String productoSel, int docSector) {
        super(parent, true);
        this.serv = serv;
        initComponents();
        setLocationRelativeTo(parent);
        setTitle("Configurar Etapa IV - Emision Individual");
        cargarParametrosActuales();
        populateDocSectorCombo();
        precargarDesdeProductosSIAT(actividadSeleccionada, productoSel, docSector);
    }

    private void cargarParametrosActuales() {
        try {
            txtActividad.setText(serv.getStrParam("actividad_economica"));
            txtProducto.setText(serv.getStrParam("codigo_producto_sin"));
            txtPV.setText(String.valueOf(serv.getPuntoVenta()));
        } catch (Exception e) {
            Util.error(e, "Error cargando parametros");
        }
    }

    private void precargarDesdeProductosSIAT(String actividad, String producto, int docSector) {
        // Setear campos de texto primero (actualizarComboProductos los necesita)
        if (actividad != null && !actividad.isEmpty()) {
            txtActividad.setText(actividad);
        }
        if (producto != null && !producto.isEmpty()) {
            txtProducto.setText(producto);
        }
        // Poblar combos desde cache si ya se sincronizó en Productos SIAT
        if (!serv.getCachedActividades().isEmpty()) {
            java.util.List<String> items = new java.util.ArrayList<>();
            items.add("-- Seleccionar --");
            for (impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto a : serv.getCachedActividades()) {
                items.add(a.getCodigoActividad() + " - " + (a.getTipoDocumentoSector() != null ? a.getTipoDocumentoSector() : ""));
            }
            cmbActividades.setModel(new DefaultComboBoxModel<>(items.toArray(new String[0])));
            if (!actividad.isEmpty()) {
                for (int i = 0; i < cmbActividades.getItemCount(); i++) {
                    if (cmbActividades.getItemAt(i).startsWith(actividad)) {
                        cmbActividades.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
        if (!serv.getCachedProductos().isEmpty()) {
            actualizarComboProductos();
            if (!producto.isEmpty()) {
                for (int i = 0; i < cmbProductos.getItemCount(); i++) {
                    if (cmbProductos.getItemAt(i).startsWith(producto)) {
                        cmbProductos.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
        for (int i = 0; i < cmbDocSector.getItemCount(); i++) {
            if (cmbDocSector.getItemAt(i).equals(docSector)) {
                cmbDocSector.setSelectedIndex(i);
                break;
            }
        }
    }

    private void populateDocSectorCombo() {
        java.util.List<Integer> disponibles = serv.getAvailableDocSectores();
        if (disponibles.isEmpty()) {
            cmbDocSector.setModel(new DefaultComboBoxModel<>(new Integer[]{1}));
        } else {
            cmbDocSector.setModel(new DefaultComboBoxModel<>(disponibles.toArray(new Integer[0])));
        }
        cmbDocSector.setSelectedIndex(0);
    }

    private int getModalidadValue() {
        String sel = (String) cmbModalidad.getSelectedItem();
        if (sel == null) return 1;
        if (sel.startsWith("2")) return 2;
        return 1;
    }

    private int getEmisionValue() {
        String sel = (String) cmbEmision.getSelectedItem();
        if (sel == null) return 1;
        if (sel.startsWith("2")) return 2;
        return 1;
    }

    private void onModalidadChanged() {
        // Re-populate docSector from sync data when modalidad changes
        // (docSector availability is determined by SIAT registration, but
        //  re-reading the combo serves as a reminder to sync if needed)
        populateDocSectorCombo();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        java.awt.GridBagLayout gridbag = new java.awt.GridBagLayout();
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
        getContentPane().setLayout(gridbag);

        c.insets = new java.awt.Insets(4, 6, 4, 6);
        c.fill = java.awt.GridBagConstraints.HORIZONTAL;
        c.anchor = java.awt.GridBagConstraints.WEST;

        // Row 0: Header
        c.gridx = 0; c.gridy = 0; c.gridwidth = 4;
        javax.swing.JLabel lblHeader = new javax.swing.JLabel("<html><b>Configuracion Dinamica Etapa IV</b></html>");
        getContentPane().add(lblHeader, c);
        c.gridwidth = 1;

        // Row 1: Sync buttons
        c.gridx = 0; c.gridy = 1; c.gridwidth = 2;
        javax.swing.JButton btnSyncAct = new javax.swing.JButton("Sinc. Actividades Doc.Sector");
        btnSyncAct.addActionListener(evt -> syncActividades());
        getContentPane().add(btnSyncAct, c);
        c.gridx = 2; c.gridwidth = 2;
        javax.swing.JButton btnSyncProd = new javax.swing.JButton("Sinc. Productos/Servicios");
        btnSyncProd.addActionListener(evt -> syncProductos());
        getContentPane().add(btnSyncProd, c);
        c.gridwidth = 1;

        // Row 2: Actividad economica
        c.gridx = 0; c.gridy = 2;
        getContentPane().add(new javax.swing.JLabel("Actividad Economica:"), c);
        c.gridx = 1; c.gridwidth = 1;
        txtActividad = new javax.swing.JTextField(10);
        getContentPane().add(txtActividad, c);
        c.gridx = 2;
        getContentPane().add(new javax.swing.JLabel("o seleccionar:"), c);
        c.gridx = 3;
        cmbActividades = new javax.swing.JComboBox<>();
        cmbActividades.setPreferredSize(new java.awt.Dimension(200, 25));
        cmbActividades.addActionListener(evt -> onActividadSelected());
        getContentPane().add(cmbActividades, c);

        // Row 3: Producto
        c.gridx = 0; c.gridy = 3;
        getContentPane().add(new javax.swing.JLabel("Codigo Producto SIN:"), c);
        c.gridx = 1;
        txtProducto = new javax.swing.JTextField(10);
        getContentPane().add(txtProducto, c);
        c.gridx = 2;
        getContentPane().add(new javax.swing.JLabel("o seleccionar:"), c);
        c.gridx = 3;
        cmbProductos = new javax.swing.JComboBox<>();
        cmbProductos.setPreferredSize(new java.awt.Dimension(200, 25));
        cmbProductos.addActionListener(evt -> onProductoSelected());
        getContentPane().add(cmbProductos, c);

        // Row 4: PV, DocSector
        c.gridx = 0; c.gridy = 4;
        getContentPane().add(new javax.swing.JLabel("Punto Venta:"), c);
        c.gridx = 1;
        txtPV = new javax.swing.JTextField(4);
        getContentPane().add(txtPV, c);
        c.gridx = 2;
        getContentPane().add(new javax.swing.JLabel("Doc. Sector:"), c);
        c.gridx = 3;
        cmbDocSector = new javax.swing.JComboBox<>();
        cmbDocSector.setPreferredSize(new java.awt.Dimension(80, 25));
        getContentPane().add(cmbDocSector, c);

        // Row 5: Modalidad, Emision
        c.gridx = 0; c.gridy = 5;
        getContentPane().add(new javax.swing.JLabel("Modalidad:"), c);
        c.gridx = 1;
        cmbModalidad = new javax.swing.JComboBox<>(new String[]{"1 - Electronica", "2 - Computarizada"});
        cmbModalidad.setPreferredSize(new java.awt.Dimension(140, 25));
        try {
            String saved = serv.getStrParam("codigo_modalidad");
            if ("2".equals(saved)) cmbModalidad.setSelectedIndex(1);
            else cmbModalidad.setSelectedIndex(0);
        } catch (Exception e) { cmbModalidad.setSelectedIndex(0); }
        cmbModalidad.addActionListener(evt -> onModalidadChanged());
        getContentPane().add(cmbModalidad, c);
        c.gridx = 2;
        getContentPane().add(new javax.swing.JLabel("Emision:"), c);
        c.gridx = 3;
        cmbEmision = new javax.swing.JComboBox<>(new String[]{"1 - Normal", "2 - Contingencia"});
        cmbEmision.setPreferredSize(new java.awt.Dimension(140, 25));
        try {
            String saved = serv.getStrParam("codigo_emision");
            if ("2".equals(saved)) cmbEmision.setSelectedIndex(1);
            else cmbEmision.setSelectedIndex(0);
        } catch (Exception e) { cmbEmision.setSelectedIndex(0); }
        getContentPane().add(cmbEmision, c);

        // Row 6: Tipo Factura, Cantidad
        c.gridx = 0; c.gridy = 6;
        getContentPane().add(new javax.swing.JLabel("Tipo Factura:"), c);
        c.gridx = 1;
        cmbTipoFact = new javax.swing.JComboBox<>(new String[]{"1 - Con Derecho a Credito Fiscal", "2 - Sin Derecho a Credito Fiscal"});
        cmbTipoFact.setPreferredSize(new java.awt.Dimension(200, 25));
        getContentPane().add(cmbTipoFact, c);
        c.gridx = 2;
        getContentPane().add(new javax.swing.JLabel("Cantidad:"), c);
        c.gridx = 3;
        txtCantidad = new javax.swing.JTextField("5", 4);
        getContentPane().add(txtCantidad, c);

        // Row 7: Add button
        c.gridx = 0; c.gridy = 7; c.gridwidth = 4;
        c.fill = java.awt.GridBagConstraints.NONE;
        javax.swing.JButton btnAdd = new javax.swing.JButton("Agregar configuracion a la tabla");
        btnAdd.addActionListener(evt -> addConfig());
        getContentPane().add(btnAdd, c);
        c.fill = java.awt.GridBagConstraints.HORIZONTAL;

        // Row 8: Table scroll
        c.gridx = 0; c.gridy = 8; c.gridwidth = 4;
        c.fill = java.awt.GridBagConstraints.BOTH;
        c.weightx = 1.0; c.weighty = 1.0;
        tableModel = new DefaultTableModel(new String[]{"Config", "Modalidad", "Emision", "PV", "DocSector", "TipoFact", "Actividad", "Producto", "Cantidad"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblConfigs = new javax.swing.JTable(tableModel);
        tblConfigs.setRowHeight(24);
        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(tblConfigs);
        scroll.setPreferredSize(new java.awt.Dimension(700, 180));
        getContentPane().add(scroll, c);
        c.weightx = 0; c.weighty = 0; c.fill = java.awt.GridBagConstraints.HORIZONTAL;

        // Row 9: Remove + Ejecutar buttons
        c.gridx = 0; c.gridy = 9; c.gridwidth = 2;
        c.fill = java.awt.GridBagConstraints.NONE;
        javax.swing.JButton btnRemove = new javax.swing.JButton("Eliminar seleccionado");
        btnRemove.addActionListener(evt -> removeConfig());
        getContentPane().add(btnRemove, c);
        c.gridx = 2; c.gridwidth = 2;
        javax.swing.JButton btnEjecutar = new javax.swing.JButton("Ejecutar Pruebas");
        btnEjecutar.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        btnEjecutar.addActionListener(evt -> ejecutar());
        getContentPane().add(btnEjecutar, c);

        // Row 10: Status label
        c.gridx = 0; c.gridy = 10; c.gridwidth = 4;
        lblStatus = new javax.swing.JLabel("Configure los parametros, agregue a la tabla y presione 'Ejecutar Pruebas'");
        lblStatus.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11));
        getContentPane().add(lblStatus, c);

        pack();
        setSize(800, 600);
    }

    private javax.swing.JTextField txtActividad, txtProducto, txtPV, txtCantidad;
    private javax.swing.JComboBox<String> cmbActividades, cmbProductos, cmbModalidad, cmbEmision, cmbTipoFact;
    private javax.swing.JComboBox<Integer> cmbDocSector;
    private javax.swing.JTable tblConfigs;
    private javax.swing.JLabel lblStatus;
    private DefaultTableModel tableModel;

    private void syncActividades() {
        try {
            int pv = Integer.parseInt(txtPV.getText().trim());
            int n = serv.syncActividadesDocSector(pv);
            if (n > 0) {
                List<String> items = new ArrayList<>();
                items.add("-- Seleccionar --");
                for (impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto a : serv.getCachedActividades()) {
                    items.add(a.getCodigoActividad() + " - " + (a.getTipoDocumentoSector() != null ? a.getTipoDocumentoSector() : ""));
                }
                cmbActividades.setModel(new DefaultComboBoxModel<>(items.toArray(new String[0])));
                // Refresh docSector combo with actual available sectors
                populateDocSectorCombo();
                Util.log("Actividades sincronizadas: " + n);
            } else {
                Util.log("No se encontraron actividades");
            }
        } catch (Exception e) {
            Util.error(e, "Error sync actividades");
        }
    }

    private void syncProductos() {
        try {
            int pv = Integer.parseInt(txtPV.getText().trim());
            int n = serv.syncProductos(pv);
            if (n > 0) {
                actualizarComboProductos();
                Util.log("Productos sincronizados: " + n);
            } else {
                Util.log("No se encontraron productos");
            }
        } catch (Exception e) {
            Util.error(e, "Error sync productos");
        }
    }

    private void actualizarComboProductos() {
        String act = txtActividad.getText().trim();
        List<String> items = new ArrayList<>();
        items.add("-- Seleccionar --");
        for (impuestos.soap.sincronizacion.ProductosDto p : serv.getCachedProductos()) {
            if (act.isEmpty() || act.equals(p.getCodigoActividad())) {
                items.add(p.getCodigoProducto() + " - " + (p.getDescripcionProducto() != null ? p.getDescripcionProducto() : ""));
            }
        }
        cmbProductos.setModel(new DefaultComboBoxModel<>(items.toArray(new String[0])));
    }

    private void onActividadSelected() {
        String sel = (String) cmbActividades.getSelectedItem();
        if (sel != null && !sel.startsWith("--")) {
            String codigo = sel.split(" - ")[0].trim();
            txtActividad.setText(codigo);
            actualizarComboProductos();
        }
    }

    private void onProductoSelected() {
        String sel = (String) cmbProductos.getSelectedItem();
        if (sel != null && !sel.startsWith("--")) {
            String codigo = sel.split(" - ")[0].trim();
            txtProducto.setText(codigo);
        }
    }

    private void addConfig() {
        try {
            String act = txtActividad.getText().trim();
            String prod = txtProducto.getText().trim();
            int pv = Integer.parseInt(txtPV.getText().trim());
            int docSec = (Integer) cmbDocSector.getSelectedItem();
            String tfSel = (String) cmbTipoFact.getSelectedItem();
            int tipoFact = (tfSel != null && tfSel.startsWith("2")) ? 2 : 1;
            int modalidad = getModalidadValue();
            int emision = getEmisionValue();
            int cant = Integer.parseInt(txtCantidad.getText().trim());
            if (act.isEmpty()) { Util.log("Error: Actividad economica requerida"); return; }
            if (prod.isEmpty()) { Util.log("Error: Codigo producto requerido"); return; }
            ConfigPruebaIV cfg = new ConfigPruebaIV(act, prod, pv, docSec, tipoFact, cant, modalidad, emision);
            configs.add(cfg);
            String modLabel = (modalidad == 2 ? "2-Electronica" : "1-Computarizada");
            String emLabel = (emision == 2 ? "2-Contingencia" : "1-Normal");
            tableModel.addRow(new Object[]{cfg.toString(), modLabel, emLabel, pv, docSec, tipoFact, act, prod, cant});
            Util.log("Config agregada: " + cfg);
        } catch (NumberFormatException e) {
            Util.log("Error: Verifique los valores numericos");
        }
    }

    private void removeConfig() {
        int row = tblConfigs.getSelectedRow();
        if (row >= 0 && row < configs.size()) {
            configs.remove(row);
            tableModel.removeRow(row);
        }
    }

    private void ejecutar() {
        if (configs.isEmpty()) {
            Util.log("No hay configuraciones para ejecutar. Agregue al menos una.");
            return;
        }
        Util.log("--- Ejecutando " + configs.size() + " configuraciones de Etapa IV ---");
        serv.ejecutarPruebaIV(configs);
    }
}
