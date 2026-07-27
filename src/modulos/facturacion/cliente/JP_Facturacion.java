package modulos.facturacion.cliente;

import impuestos.ServicioGenerarFactura;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import modelo.clases.Factura;
import modelo.clases.FacturaDetalle;
import modelo.clases.Pedido;
import modulos.inicio.Instancias;
import recursos.Util;

public class JP_Facturacion extends javax.swing.JPanel {

    List<Factura> listaFacturas = new ArrayList<>();
    ServicioGenerarFactura servicioFactura = new ServicioGenerarFactura();

    public JP_Facturacion() {
        initComponents();
    }

    public void cargarFacturas() {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    listaFacturas = Instancias.factura_db.findFacturaEntities();
                    DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
                    modelo.setRowCount(0);
                    for (Factura f : listaFacturas) {
                        Object[] fila = {
                            f.getNumeroFactura(),
                            f.getPedido() != null ? f.getPedido().getTiquete() : "",
                            f.getNitCi(),
                            f.getRazonSocial(),
                            f.getMontoTotal(),
                            f.getCodigoControl(),
                            Util.formato(f.getFechaEmision(), 12),
                            f.getEstado()
                        };
                        modelo.addRow(fila);
                    }
                } catch (Exception e) {
                    Util.error(e, "Error al cargar facturas");
                }
                return null;
            }
        };
        tarea.execute();
    }

    public void generarFacturaDesdePedido() {
        try {
            String input = javax.swing.JOptionPane.showInputDialog(this,
                "Ingrese el N° de Tiquete (Pedido):", "Generar Factura",
                javax.swing.JOptionPane.PLAIN_MESSAGE);
            if (input == null || input.trim().isEmpty()) return;

            int tiquete = Integer.parseInt(input.trim());
            Pedido pedido = Instancias.pedidos_db.getPedido(tiquete);
            if (pedido == null) {
                Util.mostrarMensaje_Tray("No se encontró el pedido con tiquete: " + tiquete);
                return;
            }
            if (!Boolean.TRUE.equals(pedido.getFinalizado())) {
                Util.mostrarMensaje_Tray("El pedido aún no está finalizado");
                return;
            }
            Factura existente = Instancias.factura_db.findByIdPedido(pedido.getId());
            if (existente != null) {
                Util.mostrarMensaje_Tray("Este pedido ya tiene una factura: N° " + existente.getNumeroFactura());
                return;
            }

            Factura factura = servicioFactura.generarFactura(pedido);
            if (factura != null) {
                cargarFacturas();
            }
        } catch (NumberFormatException e) {
            Util.mostrarMensaje_Tray("Debe ingresar un número válido");
        } catch (Exception e) {
            Util.error(e, "Error al generar factura");
        }
    }

    public void verDetalleFactura() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1 || fila >= listaFacturas.size()) return;
        Factura factura = listaFacturas.get(fila);
        StringBuilder sb = new StringBuilder();
        sb.append("=== FACTURA ===\n");
        sb.append("N° Factura: ").append(factura.getNumeroFactura()).append("\n");
        sb.append("NIT/CI: ").append(factura.getNitCi()).append("\n");
        sb.append("Cliente: ").append(factura.getRazonSocial()).append("\n");
        sb.append("N° Autorización: ").append(factura.getNumeroAutorizacion()).append("\n");
        sb.append("Código Control: ").append(factura.getCodigoControl()).append("\n");
        sb.append("CUF: ").append(factura.getCuf()).append("\n");
        sb.append("Total: Bs ").append(factura.getMontoTotal()).append("\n");
        sb.append("Fecha: ").append(Util.formato(factura.getFechaEmision(), 12)).append("\n");
        sb.append("Estado: ").append(factura.getEstado()).append("\n");
        sb.append("Leyenda: ").append(factura.getLeyenda()).append("\n");

        if (factura.getFacturaDetalleList() != null) {
            sb.append("\n--- DETALLE ---\n");
            for (FacturaDetalle d : factura.getFacturaDetalleList()) {
                sb.append(d.getPosicion()).append(". ")
                  .append(d.getDescripcion()).append(" x")
                  .append(d.getCantidad()).append(" = Bs ")
                  .append(d.getSubtotal()).append("\n");
            }
        }
        javax.swing.JTextArea ta = new javax.swing.JTextArea(sb.toString(), 20, 50);
        ta.setEditable(false);
        ta.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        javax.swing.JOptionPane.showMessageDialog(this, new javax.swing.JScrollPane(ta), "Detalle Factura", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    public void anularFactura() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1 || fila >= listaFacturas.size()) return;
        Factura factura = listaFacturas.get(fila);
        if (!"VALIDA".equals(factura.getEstado())) {
            Util.mostrarMensaje_Tray("La factura ya está " + factura.getEstado());
            return;
        }
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this,
            "¿Anular factura N° " + factura.getNumeroFactura() + "?",
            "Confirmar Anulación", javax.swing.JOptionPane.YES_NO_OPTION);
        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            if (Instancias.factura_db.anularFactura(factura.getId())) {
                Util.mostrarMensaje_Tray("Factura anulada exitosamente");
                cargarFacturas();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        btnGenerar = new com.xzq.osc.JocHyperlink();
        btnDetalle = new com.xzq.osc.JocHyperlink();
        btnAnular = new com.xzq.osc.JocHyperlink();
        btnRefrescar = new com.xzq.osc.JocHyperlink();

        jTable1.setFont(new java.awt.Font("Arial Narrow", 0, 18));
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][] {},
            new String[] { "N° Factura", "Tiquete", "NIT/CI", "Cliente", "Total", "Código Control", "Fecha", "Estado" }
        ) {
            boolean[] canEdit = new boolean[] { false, false, false, false, false, false, false, false };
            public boolean isCellEditable(int rowIndex, int columnIndex) { return canEdit[columnIndex]; }
        });
        jTable1.setRowHeight(30);
        jTable1.setShowHorizontalLines(false);
        jTable1.setShowVerticalLines(false);
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) verDetalleFactura();
            }
        });
        jScrollPane1.setViewportView(jTable1);

        btnGenerar.setText("Generar Factura");
        btnGenerar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                generarFacturaDesdePedido();
            }
        });

        btnDetalle.setText("Ver Detalle");
        btnDetalle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                verDetalleFactura();
            }
        });

        btnAnular.setText("Anular");
        btnAnular.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                anularFactura();
            }
        });

        btnRefrescar.setText("Refrescar");
        btnRefrescar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cargarFacturas();
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnGenerar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnAnular, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnRefrescar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGenerar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAnular, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefrescar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 900, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE))
        );
    }

    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private com.xzq.osc.JocHyperlink btnGenerar;
    private com.xzq.osc.JocHyperlink btnDetalle;
    private com.xzq.osc.JocHyperlink btnAnular;
    private com.xzq.osc.JocHyperlink btnRefrescar;
}
