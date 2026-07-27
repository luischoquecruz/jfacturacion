/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.pedidos;

import com.jidesoft.swing.AutoCompletion;
import com.jidesoft.swing.ComboBoxSearchable;
import com.jidesoft.swing.SearchableUtils;
import ds.desktop.notify.DesktopNotify;
import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import jcmouse.materialdesign.TextInput;
import modelo.clases.AlimentoCocina;
import modelo.clases.Casillero;
import modelo.clases.Cliente;
import modelo.clases.CuartoPrivado;
import modelo.clases.Mensualidad;
import modelo.clases.Pedido;
import modelo.clases.PedidoAlimento;
import modelo.clases.PedidoCuarto;
import modelo.clases.PedidoHistorial;
import modelo.clases.PedidoProducto;
import modelo.clases.Producto;
import modelo.clases.Promocion;
import modelo.control.UsuarioJpaController;
import modulos.informes.Reportes;
import modulos.inicio.Instancias;
import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;
import recursos.Util;

/**
 *
 * @author Luis
 */
public final class JP_Cesta extends javax.swing.JPanel {

    /**
     * Creates new form JP_Cesta
     */
    public static Pedido pedido;
    List<Object> detalle = new ArrayList<>();
    List<PedidoProducto> ingresos = new ArrayList<>();
    List<PedidoProducto> productos = new ArrayList<>();
    List<PedidoCuarto> cuartos = new ArrayList<>();
    List<Casillero> casilleros = new ArrayList<>();
    List<PedidoAlimento> alimentos = new ArrayList<>();
    List<PedidoHistorial> historial = new ArrayList<>();
    boolean buscando = false;
    boolean cargando_pedidos = false;

    List<Pedido> pedidos = new ArrayList<>();

    boolean ocupado = false;
    boolean ocupado_remplazar = false;
    boolean set_pedido = false;
    boolean ocupado_registrando = false;

    public JP_Cesta() {
        try {
            initComponents();
//            AutoCompleteDecorator.decorate(jComboBox_NUMERO);
//            AutoCompleteDecorator.decorate(jComboBox_NOMBRES);
//            nuevo_pedido();
//            ((JTextField) textInput_CI.getComponent(1)).
//                    addKeyListener(new java.awt.event.KeyAdapter() {
//                       
//                        public void keyReleased(java.awt.event.KeyEvent evt) {
//                            if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
//                                buscar_cliente(textInput_CI.getText().trim());
//                            }
//                        }
//                    });

//            AutoCompleteDecorator.decorate(jComboBox_CASILLERO);
//            SearchableUtils.installSearchable(jComboBox_CASILLERO);
//            ComboBoxSearchable searchable = new ComboBoxSearchable(jComboBox_CASILLERO);
//            searchable.setRefreshPopupDuringSearching(true);
//            searchable.setShowPopupDuringSearching(true);
//            searchable.setCaseSensitive(false);
            // searchable.set
            try {
                JComboBox combo = jComboBox_CASILLERO;
                boolean wasEditable = combo.isEditable();
                combo.setEditable(false);
                ComboBoxSearchable searchable = SearchableUtils.installSearchable(combo);
                searchable.setCaseSensitive(false);
                searchable.setWildcardEnabled(false);
                searchable.setCountMatch(true);
                searchable.setShowPopupDuringSearching(true);
                searchable.setRefreshPopupDuringSearching(true);
                AutoCompletion autoCompletion = new AutoCompletion(combo, searchable) {
                    @Override
                    protected AutoCompletionDocument createDocument() {
                        return super.createDocument();
                    }
                };
                autoCompletion.setStrict(false);
                autoCompletion.setStrictCompletion(false);
                autoCompletion.installListeners();
//                combo.setEditable(wasEditable);
            } catch (Exception e) {
            }

            Capturar_teclado(textInput_CI);
            Capturar_tecladoTelf(textInput_TELF);
            Capturar_tecladoOBS(textInput_OBS);
            por_Defecto();
            cargar_lista_pedidos();
        } catch (Exception e) {
            Util.error(e, "Error al crear jp_cesta");
        }

    }

    public void Capturar_teclado(TextInput p) {

////        ((JTextField) p.getComponent(1)).getDocument().addUndoableEditListener(undoManejador);
//        ((JTextField) p.getComponent(1)).getDocument().addDocumentListener(new DocumentListener() {
//
//            public void insertUpdate(DocumentEvent e) {
//                Util.log("i:" + p.getText() + ":" + p.getName());
//                buscar_cliente(p.getText().trim());
//            }
//
//            public void removeUpdate(DocumentEvent e) {
//                Util.log("r:" + p.getText() + ":" + p.getName());
//                buscar_cliente(p.getText().trim());
//            }
//
//            public void changedUpdate(DocumentEvent e) {
//            }
//
//        });
        ((JTextField) p.getComponent(1)).
                addKeyListener(new java.awt.event.KeyAdapter() {

                    public void keyReleased(java.awt.event.KeyEvent evt) {
                        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
                            buscar_cliente(textInput_CI.getText().trim());
                        }
                    }
                });
    }

    public void Capturar_tecladoTelf(TextInput p) {

        ((JTextField) p.getComponent(1)).
                addKeyListener(new java.awt.event.KeyAdapter() {

                    public void keyReleased(java.awt.event.KeyEvent evt) {
                        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
                            actualizar_telefono();
                        }
                    }
                });
    }

    public void Capturar_tecladoOBS(TextInput p) {

        ((JTextField) p.getComponent(1)).
                addKeyListener(new java.awt.event.KeyAdapter() {

                    public void keyReleased(java.awt.event.KeyEvent evt) {
                        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
                            actualizar_observacion();
                        }
                    }
                });
    }

    public void por_Defecto() {
        try {

            pedido = null;
            textInput_CI.setText("");
            textInput_NOMBRE.setText("");
            textInput_TELF.setText("");
            textInput_OBS.setText("");
            detalle = new ArrayList<>();
            ingresos = new ArrayList<>();
            productos = new ArrayList<>();
            cuartos = new ArrayList<>();
            casilleros = new ArrayList<>();
            alimentos = new ArrayList<>();

            jComboBox_NUMERO.setSelectedItem(null);
            jComboBox_NOMBRES.setSelectedItem(null);
            jComboBox_CASILLERO.setSelectedItem(null);

            jocHyperlink_FINALIZAR.setVisible(false);
            jLabel_PROMOCION.setText("");
            Cargar_Tabla_Detalle();
//            cargar_lista_pedidos();

        } catch (Exception e) {
            Util.error(e, "Error al reiniciar los valores");
        }

    }

    public void nuevo_pedido() {
        try {
            por_Defecto();
            jocHyperlink_FINALIZAR.setVisible(false);
            jocHyperlink_REGISTRAR_PEDIDO.setText("Registrar Pedido");
            jocHyperlink_REGISTRAR_PEDIDO.setVisible(true);
            jocHyperlink_ANULAR.setVisible(false);
//            while (Instancias.jp_ventas != null) {
//                Thread.sleep(900);
//            }
//            Instancias.jp_ventas.cargar_todos();
            Instancias.jp_ventas.seleccionar_ingreso();
            textInput_CI.requestFocusInWindow();
        } catch (Exception e) {
            Util.error(e, "Error al crear nuevo pedido");
        }

    }

    public boolean Quitar() {
        if (!Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.REGISTRAR_VENTAS)) {
            return false;
        }
        boolean ret = true;
        if (pedido != null) {//restringe los pedidos ya finalizados
            if (pedido.getFinalizado()) {
                Util.mostrarMensaje_Tray("El pedido " + pedido.getTiquete() + " ya fué finalizado, no se puede modificar", DesktopNotify.WARNING);
                return false;
            }
        }
        try {
            int op = JOptionPane.showConfirmDialog(this, "Desea quitar el elemento seleccionado?", "Quitar", JOptionPane.YES_NO_OPTION);
            if (op == 0) {
                int selecion = jTable1.getSelectedRow();
                if (selecion != -1) {
                    //quitar de la lista del detalle del pedido
                    int index = -1;
                    Object obj_sel = detalle.get(selecion);
                    detalle.remove(selecion);
                    Cargar_Tabla_Detalle();
                    if (pedido != null) {
                        ret = Instancias.pedidos_db.eliminar(obj_sel, pedido);

                    }

                    if (obj_sel instanceof PedidoProducto) {
                        if (((PedidoProducto) obj_sel).getProducto().getCategoria().equalsIgnoreCase("ingreso")) {
                            for (PedidoProducto pp : ingresos) {
                                index++;
                                if (pp.getProducto().getId().compareTo(((PedidoProducto) obj_sel).getProducto().getId()) == 0) {
                                    ingresos.remove(index);
                                    break;
                                }
                            }
                        } else {
                            for (PedidoProducto pp : productos) {
                                index++;
                                if (pp.getProducto().getId().compareTo(((PedidoProducto) obj_sel).getProducto().getId()) == 0) {
                                    productos.remove(index);
                                    break;
                                }
                            }
                        }
                        Instancias.jp_ventas.refrescar_Estado(((PedidoProducto) obj_sel).getProducto());
                    } else if (obj_sel instanceof PedidoAlimento) {
                        for (PedidoAlimento pp : alimentos) {
                            index++;
                            if (pp.getAlimentoCocina().getId().compareTo(((PedidoAlimento) obj_sel).getAlimentoCocina().getId()) == 0) {
                                alimentos.remove(index);
                                Instancias.jp_ventas.refrescar_Estado(((PedidoAlimento) obj_sel).getAlimentoCocina());
                                break;
                            }
                        }
                    } else if (obj_sel instanceof PedidoCuarto) {
                        for (PedidoCuarto pp : cuartos) {
                            index++;
                            if (pp.getCuartoPrivado().getId().compareTo(((PedidoCuarto) obj_sel).getCuartoPrivado().getId()) == 0) {

                                Instancias.jp_ventas.refrescar_Estado(((PedidoCuarto) obj_sel).getCuartoPrivado());
                                cuartos.remove(index);
                                if (pedido != null) {
                                    Instancias.cuartos_db.eliminar_Reserva(Instancias.cuartos_db.get_Reserva(pedido.getId(), pp.getCuartoPrivado().getId()));
                                }
                                Instancias.jd_alerta.actualizar();//actualizar el estado de los cuartos!
                                break;
                            }
                        }
                    } else if (obj_sel instanceof Casillero) {
                        for (Casillero pp : casilleros) {
                            index++;
                            if (pp.getId().compareTo(((Casillero) obj_sel).getId()) == 0) {

                                Instancias.jp_ventas.refrescar_Estado(((Casillero) obj_sel));
                                casilleros.remove(index);
                                break;
                            }
                        }
                    }
                    if (pedido != null && ret) {
//                            Instancias.jp_ventas.cargar_todos();
//                       Actualizar el nuevo pedido con los valores reales
                        set_Pedido(Instancias.pedidos_db.findPedido(pedido.getId()));

                    }

                }
            }

        } catch (Exception e) {
            Util.error(e, "Error al quitar elemento");
        }
        return ret;
    }

    public void Anular_Pedido() {

    }

    public void Cargar_Tabla_Detalle() {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                int selec = jTable1.getSelectedRow();
                try {

                    while (ocupado) {
//                        Util.mostrarMensaje_Tray("Espere estamos trabajando cargano la  tabla detalle de pedidos");
                        Thread.sleep(1000);
//                        return null;
                    }
                    ocupado = true;

                    jTable1.clearSelection();
                    DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
                    modelo.setNumRows(get_total_contenido());

                    detalle = new ArrayList<>();
                    int fila = 0;
                    for (Object o : ingresos) {
                        modelo.setValueAt(getPedido_Producto(o).getFecha() != null ? Util.formato(getPedido_Producto(o).getFecha(), 18) : "", fila, 0);
                        modelo.setValueAt(getDetalle(o), fila, 1);
                        modelo.setValueAt(getPedido_Producto(o).getCantidad(), fila, 2);
                        modelo.setValueAt(getPedido_Producto(o).getSubtotal(), fila, 3);
                        fila++;
                        detalle.add(o);
                    }
                    for (Object o : casilleros) {
                        modelo.setValueAt("", fila, 0);
                        modelo.setValueAt(getDetalle(o), fila, 1);
                        modelo.setValueAt("", fila, 2);
                        modelo.setValueAt("", fila, 3);
                        fila++;
                        detalle.add(o);
                    }
                    for (Object o : cuartos) {
                        modelo.setValueAt(getPedido_Cuarto(o).getFecha() != null ? Util.formato(getPedido_Cuarto(o).getFecha(), 18) : "", fila, 0);
                        modelo.setValueAt(getDetalle(o) + " " + Util.formato(getPedido_Cuarto(o).getHoraInicio(), 7) + " - " + Util.formato(getPedido_Cuarto(o).getHoraFinal(), 7), fila, 1);
                        modelo.setValueAt(getPedido_Cuarto(o).getHoras() + " Hrs", fila, 2);
                        modelo.setValueAt(getPedido_Cuarto(o).getSubtotal(), fila, 3);
                        fila++;
                        detalle.add(o);
                    }
                    for (Object o : alimentos) {
                        modelo.setValueAt(getPedido_Alimento(o).getFecha() != null ? Util.formato(getPedido_Alimento(o).getFecha(), 18) : "", fila, 0);
                        modelo.setValueAt(getDetalle(o), fila, 1);
                        modelo.setValueAt(getPedido_Alimento(o).getCantidad(), fila, 2);
                        modelo.setValueAt(getPedido_Alimento(o).getSubtotal(), fila, 3);
                        fila++;
                        detalle.add(o);
                    }
                    for (Object o : productos) {
                        modelo.setValueAt(getPedido_Producto(o).getFecha() != null ? Util.formato(getPedido_Producto(o).getFecha(), 18) : "", fila, 0);
                        modelo.setValueAt(getDetalle(o), fila, 1);
                        modelo.setValueAt(getPedido_Producto(o).getCantidad(), fila, 2);
                        modelo.setValueAt(getPedido_Producto(o).getSubtotal(), fila, 3);
                        fila++;
                        detalle.add(o);
                    }

                } catch (Exception e) {
                    Util.error(e, "Error al cargar la cesta...");
                }
                seleccionar_fila(selec);
                ocupado = false;
                jLabel_Total.setText("" + get_Total() + " Bs.-");
                cargar_historial();
                return null;
            }
        };
        tarea.run();
    }

    void buscar_Cliente() {
        new JD_Buscar_ClienteP().setVisible(true);
    }

    public void seleccionar_fila(int fila) {
        try {

            if (fila != -1) {
                Util.log("Seleccionando la tabla " + fila);
                jTable1.setRowSelectionInterval(fila, fila);
                jTable1.scrollRectToVisible(jTable1.getCellRect(fila, 0, true));
            }
        } catch (Exception e) {
        }
    }

    public int get_total_contenido() {
        return ingresos.size() + productos.size() + cuartos.size() + casilleros.size() + alimentos.size();
    }

    public String getDetalle(Object obj) {
        String ret = "";
        try {
            if (getPedido_Producto(obj) != null) {
                ret = ((getPedido_Producto(obj).getProducto().getCategoria().equalsIgnoreCase("ingreso")) ? "Ingreso " : "") + getPedido_Producto(obj).getProducto().getNombre();
            } else if (getPedido_Cuarto(obj) != null) {
                ret = "Cuarto " + getPedido_Cuarto(obj).getCuartoPrivado().getId() + " finaliza:";//revisar para poner la hora final
            } else if (getPedido_Casillero(obj) != null) {
                ret = "Casillero Nº " + getPedido_Casillero(obj).getId();
            } else if (getPedido_Alimento(obj) != null) {
                String estado=getPedido_Alimento(obj).getEstado();
                ret = "" + getPedido_Alimento(obj).getAlimentoCocina().getNombre()+(estado!=null?(" |"+estado):"");
            }
        } catch (Exception e) {
            Util.error(e, "Error al get Detalle");
        }
        return ret;
    }

    public Float get_Total() {
        float ret = 0f;
        try {
            for (PedidoProducto o : ingresos) {
                ret += o.getCantidad() * o.getPrecio();
            }

            for (PedidoCuarto o : cuartos) {
                ret += o.getHoras() * o.getCosto();
            }
            for (PedidoAlimento o : alimentos) {
                ret += o.getCantidad() * o.getPrecio();
            }
            for (PedidoProducto o : productos) {
                ret += o.getCantidad() * o.getPrecio();
            }
        } catch (Exception e) {
            Util.error(e, "Error al obtener el subtotal...");
        }
        return ret;
    }

    public Cliente getCliente() {
        Cliente ret = null;
        try {
            textInput_CI.setErrorEnabled(false);
            textInput_NOMBRE.setErrorEnabled(false);
            if (textInput_CI.getText().trim().isEmpty()) {
                textInput_CI.setErrorEnabled(true);
                textInput_CI.setError("Ingrese el CI");
            } else if (textInput_NOMBRE.getText().trim().isEmpty()) {
                textInput_NOMBRE.setErrorEnabled(true);
                textInput_NOMBRE.setError("Ingrese el NOMBRE del cliente");
            } else {
                ret = new Cliente();
                ret.setCi(textInput_CI.getText().toUpperCase().trim());
                ret.setNombre(textInput_NOMBRE.getText().toUpperCase().trim());
                ret.setTelefono(textInput_TELF.getText().trim());
                ret.setObservacion(textInput_OBS.getText().trim());//---------------------- OBSERVACION

            }
        } catch (Exception e) {
            Util.error(e, "Error al obtener la información del cliente!");
        }
        return ret;
    }

    public void ver_historial_pedido() {
        try {
            if (pedido != null) {
                new Reportes().Mostrar_Historial_Pedido(pedido);
            } else {
                Util.mostrarMensaje_Tray("seleccione un pedido ya registrado ", DesktopNotify.INFORMATION);
            }
        } catch (Exception e) {
        }

    }

    //---------------------------------------------------------------------------
    public void Guardar() {

        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {

                try {
                    if (!Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.REGISTRAR_VENTAS)) {
                        return null;
                    }
                    jocHyperlink_REGISTRAR_PEDIDO.setEnabled(false);
                    if (pedido == null) {
                        ocupado_registrando = true;
                        if (getCliente() == null) {
                            Util.mostrarMensaje_Tray("Ingrese los datos del cliente", DesktopNotify.ERROR);
                            jocHyperlink_REGISTRAR_PEDIDO.setEnabled(true);
                            return null;
                        } else if (detalle.isEmpty()) {
                            Util.mostrarError(jTable1, "Debe agregar ELEMENTOS a la cesta ", null);
                            jocHyperlink_REGISTRAR_PEDIDO.setEnabled(true);
                            return null;
                        } else if (ingresos.isEmpty() && cuartos.isEmpty()) {
                            Instancias.jp_ventas.seleccionar_ingreso();
                            Util.mostrarError(jTable1, "El ingreso o cuarto privado del cliente no figura en la CESTA!", null);
                            jocHyperlink_REGISTRAR_PEDIDO.setEnabled(true);
                            return null;
                        }

                        pedido = new Pedido();
                        pedido.setAnulado(false);
                        pedido.setFinalizado(false);
                        pedido.setEfectivo(0f);
                        pedido.setCambio(0f);
                        pedido.setDescuento(0f);
                        pedido.setSubtotal(get_Total());
                        pedido.setTotal(pedido.getSubtotal());

                        pedido.setCliente(getCliente());

                        if (Instancias.pedidos_db.nuevo(pedido, detalle)) {
                            Instancias.jp_ventas.cargar_todos();
                            cargar_lista_pedidos();
//                                seleccionar_ultimo_pedido();
                            nuevo_pedido();

                        } else {
                            Util.mostrarMensaje_Tray("Error al registrar pedido");
                        }

                    } else {
                        //EL PEDIDO SE ACTUALIZA DE MANERA CONSTANTE EN CADA ACCION
                    }

                } catch (Exception e) {
                    Util.error(e, "Error gui al registrar nuevo pedido...");
                }

                jocHyperlink_REGISTRAR_PEDIDO.setEnabled(true);
                Util.log("fin guardar pedido!");
                return null;
            }

        };
        tarea.run();
    }

    public void set_Pedido(Pedido ped) {
        try {
            pedido = null;
            textInput_CI.setText("");
            textInput_NOMBRE.setText("");
            textInput_TELF.setText("");
            textInput_OBS.setText("");
            detalle = new ArrayList<>();
            ingresos = new ArrayList<>();
            productos = new ArrayList<>();
            cuartos = new ArrayList<>();
            casilleros = new ArrayList<>();
            alimentos = new ArrayList<>();
            jLabel_PROMOCION.setText("");
            detalle = new ArrayList<>();
            pedido = ped;

            if (ped.getCasilleroList() != null) {
                casilleros = ped.getCasilleroList();
            }
            if (ped.getPedidoCuartoList() != null) {
                cuartos = ped.getPedidoCuartoList();
            }
            if (ped.getPedidoAlimentoList() != null) {
                alimentos = ped.getPedidoAlimentoList();
            }
            if (ped.getPedidoProductoList() != null) {
                for (PedidoProducto pp : ped.getPedidoProductoList()) {
                    if (pp.getProducto().getCategoria().equalsIgnoreCase("ingreso")) {
                        ingresos.add(pp);
                    } else {
                        productos.add(pp);
                    }
                }
            }
            textInput_CI.setText(pedido.getCliente().getCi());
            textInput_NOMBRE.setText(pedido.getCliente().getNombre());
            textInput_TELF.setText(pedido.getCliente().getTelefono());
            textInput_OBS.setText(pedido.getCliente().getObservacion());//----------------------OBSERVACIONES
            Promocion promo = Instancias.promociones_db.get_Promocion_Disponible(true);
            jLabel_PROMOCION.setText("");
            if (promo != null) {
                if (promo.getVigente()) {
                    if (pedido.getCliente().getVisitas() != null) {
                        if (pedido.getCliente().getVisitas() >= promo.getCantidad()) {
                            jLabel_PROMOCION.setText("Visitas superadas:" + pedido.getCliente().getVisitas() + ": " + promo.getDescripcion());
                        } else {
                            jLabel_PROMOCION.setText("Visitas:" + pedido.getCliente().getVisitas() + ": " + promo.getDescripcion());
                        }
                    }
                }

            } else {
                List<Pedido> mis_pedidos = pedido.getCliente().getPedidoList();
                String fecha = "";
                if (!mis_pedidos.isEmpty()) {
                    if (mis_pedidos.size() >= 1) {
                        fecha = Util.formato(mis_pedidos.get(mis_pedidos.size() - 2).getFecha(), 0);
                    }
                }
                jLabel_PROMOCION.setText("°N visitas: " + pedido.getCliente().getVisitas() + (fecha.isEmpty() ? " Cliente nuevo " : ("  Ultima fecha: " + fecha)));

            }
            Cargar_Tabla_Detalle();

            jocHyperlink_FINALIZAR.setVisible(!pedido.getFinalizado());
            jocHyperlink_REGISTRAR_PEDIDO.setVisible(pedido == null);
            jocHyperlink_REGISTRAR_PEDIDO.setText("Guardar Cambios");

            jocHyperlink_ANULAR.setVisible(true);

            this.repaint();
        } catch (Exception e) {
            Util.error(e, "Error al set pedido busqueda");
        }

    }

    public void seleccionar_ultimo_pedido() {
        try {
            jComboBox_NUMERO.setSelectedIndex(pedidos.size() - 1);
        } catch (Exception e) {
            Util.error(e, "Error al selccionar pedido");
        }
    }

    public void buscar(Object tiquete, Object cliente) {
        try {

            while (buscando) {
                Util.mostrarMensaje_Tray("Espere estamos trabajando buscando el pedido");
                Thread.sleep(1000);

            }
            buscando = true;
            Pedido ped_bus = null;
            if (tiquete != null) {
                if (tiquete.toString().trim().isEmpty()) {
                    return;
                }
//                Util.mostrarMensaje_Tray("Buscando pedido por el numero de tiquete");
                ped_bus = Instancias.pedidos_db.getPedido(Integer.valueOf(tiquete.toString()));
            } else if (cliente != null) {
//                Util.mostrarMensaje_Tray("Buscando pedido por el nombre del cliente");
                if (cliente.toString().trim().isEmpty()) {
                    return;
                }
                ped_bus = Instancias.pedidos_db.getPedido(cliente.toString().split(":")[0]);
            }
            pedido = ped_bus;
            if (ped_bus != null) {
                set_Pedido(ped_bus);
//                Util.mostrarMensaje_Tray("Se ha cargado el pedido N°: " + ped_bus.getTiquete());
            } else {
                Util.mostrarMensaje_Tray("El pedido que busca no se encuentra");
            }
        } catch (Exception e) {
            Util.error(e, "Error al buscar el pedido...");
        }
        buscando = false;

    }

    public void seleccionar_pedido_casillero() {
        if (jComboBox_CASILLERO.getSelectedItem() != null) {
//            pedido = (Pedido) jComboBox_CASILLERO.getSelectedItem();
// ---- cambiado 
            for (Pedido pp : pedidos) {
                for (Casillero c : pp.getCasilleroList()) {
                    if (c.getId().compareTo(((Casillero) jComboBox_CASILLERO.getSelectedItem()).getId()) == 0) {
                        Instancias.jp_ventas.get_Cesta().set_Pedido(pp);
                        break;
                    }
                }
            }
//----fin cambio
            if (pedido != null) {
                set_Pedido(pedido);
            }
        }
    }

    public void seleccionar_pedido_casillero(Casillero casillero) {
        try {

        } catch (Exception e) {
        }
    }
//objeto es de clse PRODUCTO, CASILLERO CUARTOPRIVADO Y ALIMENTOCOCINA

    public int get_posElemento(Object obj) {
        int ret = -1;
        try {
            int pos = -1;
            for (Object o : detalle) {
                pos++;
                Util.log("----- buscanco.." + o.toString());
                try {
                    if (obj instanceof Producto && getPedido_Producto(o) != null) {
                        if (getPedido_Producto(o).getProducto().getId().compareTo(((Producto) obj).getId()) == 0) {
                            ret = pos;
                            break;
                        }
                    }
                    if (obj instanceof Casillero && getPedido_Casillero(o) != null) {
                        if (getPedido_Casillero(o).getId().compareTo(((Casillero) obj).getId()) == 0) {
                            ret = pos;
                            break;
                        }
                    }
                    if (obj instanceof CuartoPrivado && getPedido_Cuarto(o) != null) {
                        if (getPedido_Cuarto(o).getCuartoPrivado().getId().compareTo(((CuartoPrivado) obj).getId()) == 0) {
                            ret = pos;
                            break;
                        }
                    }
                    if (obj instanceof AlimentoCocina && getPedido_Alimento(o) != null) {
                        if (getPedido_Alimento(o).getAlimentoCocina().getId().compareTo(((AlimentoCocina) obj).getId()) == 0) {
                            ret = pos;
                            break;
                        }
                    }
                } catch (Exception err) {
                    Util.error(err, "Error al buscar elemento en la cesta...");
                }

            }

        } catch (Exception e) {
            Util.error(e, "Error al buscar un objeto en la cesta...");
        }
        Util.log("Elemento encontrado en la posicion: " + ret);
        return ret;
    }

    public PedidoProducto getPedido_Producto(Object objeto) {
        if (objeto instanceof PedidoProducto) {
            return (PedidoProducto) objeto;
        } else {
            return null;
        }
    }

    public PedidoCuarto getPedido_Cuarto(Object objeto) {
        if (objeto instanceof PedidoCuarto) {
            return (PedidoCuarto) objeto;
        } else {
//            Util.error("el objeto no es un PEDIDO_CUARTO");
            return null;
        }
    }

    public PedidoAlimento getPedido_Alimento(Object objeto) {
        if (objeto instanceof PedidoAlimento) {
            return (PedidoAlimento) objeto;
        } else {
            return null;
        }
    }

    public Casillero getPedido_Casillero(Object objeto) {
        if (objeto instanceof Casillero) {
            return (Casillero) objeto;
        } else {
//            Util.error("el objeto no es un casillero");
            return null;
        }
    }

    //agrega un objeto tipo PRODUCTO,CASILLERO, ETC
    public void agregar_elemento(Object objeto) {
        try {
            if (pedido != null) {//restringe los pedidos ya finalizados
                if (pedido.getFinalizado()) {
                    Util.mostrarMensaje_Tray("El pedido " + pedido.getTiquete() + " ya fué finalizado, no se puede modificar", DesktopNotify.WARNING);
                    return;
                }
            }
            int pos_busqueda = get_posElemento(objeto);

            if (pos_busqueda == -1) {
                //agregar al final de la lista 
                add_nuevo(objeto);
            } else {
                //el producto ya esta en la cesta , modificar los valores 
                add_existente(pos_busqueda, objeto);
            }

            Cargar_Tabla_Detalle();
            Instancias.jp_ventas.refrescar_Estado(objeto);
        } catch (Exception e) {
            Util.error(e, "Error al agregar un elemento a la cesta...");
        }

    }

    private void add_nuevo(Object obj) {
        try {
            boolean nuevo_pedido = pedido == null;

            if (obj instanceof Producto) {
                PedidoProducto pp = new PedidoProducto();
                pp.setCantidad(1);
                pp.setProducto((Producto) obj);
                pp.setPrecio(pp.getProducto().getPrecio());
                pp.setSubtotal(pp.getCantidad() * pp.getPrecio());

                if (!nuevo_pedido) {
                    Instancias.pedidos_db.agregar_Pedido_Producto(pp, pedido);
                    pp.setPedido(pedido);
                }
                if (((Producto) obj).getCategoria().equalsIgnoreCase("ingreso")) {
                    ingresos.add(pp);
                } else {
                    productos.add(pp);
                }
            } else if (obj instanceof Casillero) {
                Casillero cc = (Casillero) obj;
                if (!nuevo_pedido) {
                    Instancias.pedidos_db.agregar_Pedido_Casillero(cc, pedido);
                }
                casilleros.add(cc);
            } else if (obj instanceof CuartoPrivado) {
                PedidoCuarto pc = new PedidoCuarto();
                pc.setHoras(1f);
                pc.setHoraInicio(Util.get_Fecha_Server());
                Calendar cale = Calendar.getInstance();
                cale.add(Calendar.HOUR, 1);
                pc.setHoraFinal(cale.getTime());
                pc.setCuartoPrivado((CuartoPrivado) obj);
                pc.setCosto(pc.getCuartoPrivado().getPrecio());
                pc.setSubtotal(pc.getHoras() * pc.getCosto());
                // los campos de hora ini y final se registran una ves exista el pedido

                if (!nuevo_pedido) {
                    Instancias.pedidos_db.agregar_Pedido_Cuarto(pc, pedido);
                    pc.setPedido(pedido);
                }
                cuartos.add(pc);
            } else if (obj instanceof AlimentoCocina) {
                PedidoAlimento pa = new PedidoAlimento();
                pa.setCantidad(1);
                pa.setAlimentoCocina((AlimentoCocina) obj);
                pa.setPrecio(pa.getAlimentoCocina().getPrecio());
                pa.setSubtotal(pa.getCantidad() * pa.getPrecio());

                if (!nuevo_pedido) {
                    Instancias.pedidos_db.agregar_Pedido_Alimento(pa, pedido);
                    pa.setPedido(pedido);
                }
                alimentos.add(pa);
            } else {
                Util.mostrarMensaje_Tray("El objeto no existe..." + obj.toString(), DesktopNotify.FAIL);
            }
            //REFRESCAR LA RELACION DE STOCK Y ETADO DE LOS PRODUCTOS AGREGADOS EN LA CESTA
        } catch (Exception e) {
            Util.error(e, "Error al add nuevo objeto a la cesta...");
        }
    }

    private void add_existente(int pos, Object obj) {
        try {

            boolean nuevo_p = pedido == null;
            if (obj instanceof Producto) {
                PedidoProducto pp = getPedido_Producto(detalle.get(pos));
                int cantidad_aux = pp.getCantidad() + 1;
                pp.setCantidad(cantidad_aux);
                pp.setSubtotal(cantidad_aux * pp.getPrecio());

                reemplazar(obj, pp);
                if (!nuevo_p) {
                    pp.setPedido(pedido);
                    Instancias.pedidos_db.actualizar_Pedido_Producto(pp);

                    if (pp.getProducto().getControlStock()) {// se aumenta el stock por retirar de la cesta
                        Instancias.productos_db.retirar_stock(pp.getProducto(), 1);
                    }

                }
            } else if (obj instanceof Casillero) {
                Util.mostrarMensaje_Tray("El casillero " + ((Casillero) obj).getId() + " ya esta asignado", DesktopNotify.WARNING);
            } else if (obj instanceof CuartoPrivado) {
//                Util.mostrarMensaje_Tray("El cuarto " + ((CuartoPrivado) obj).getId() + " ya esta asignado", DesktopNotify.WARNING);
                PedidoCuarto pc = getPedido_Cuarto(detalle.get(pos));
                float horas_aux = pc.getHoras() + 1f;
                pc.setHoras(horas_aux);
                pc.setSubtotal(horas_aux * pc.getCosto());
                Util.error(" aumentando cuarto privado..." + pc.toString());
                reemplazar(obj, pc);
                if (!nuevo_p) {
                    pc.setPedido(pedido);
                    Instancias.pedidos_db.actualizar_Pedido_Cuarto(pc);
                }
            } else if (obj instanceof AlimentoCocina) {
                PedidoAlimento pa = getPedido_Alimento(detalle.get(pos));
                int cantidad_aux = pa.getCantidad() + 1;
                pa.setCantidad(cantidad_aux);
                pa.setPrecio(pa.getAlimentoCocina().getPrecio());
                pa.setSubtotal(cantidad_aux * pa.getPrecio());

                reemplazar(obj, pa);
                if (!nuevo_p) {
                    pa.setPedido(pedido);
                    Instancias.pedidos_db.actualizar_Pedido_Alimento(pa);
                }
            } else {
                Util.mostrarMensaje_Tray("El objeto no existe..." + obj.toString(), DesktopNotify.FAIL);
            }
            //REFRESCAR LA RELACION DE STOCK Y ETADO DE LOS PRODUCTOS AGREGADOS EN LA CESTA
        } catch (Exception e) {
            Util.error(e, "Error al add  objeto existente a la cesta...");
        }
    }
    // reemplaza el objto de tipo pedido_producto,pedido_alimento,

    public void reemplazar(Object obj_antiguo, Object clase_nueva) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    while (ocupado_remplazar) {
                        Thread.sleep(300);
                    }
                    ocupado_remplazar = true;
                    int index = -1;
                    if (obj_antiguo instanceof Producto) {
                        if (((Producto) obj_antiguo).getCategoria().equalsIgnoreCase("ingreso")) {
                            for (PedidoProducto pp : ingresos) {
                                index++;
                                if (pp.getProducto().getId().compareTo(((Producto) obj_antiguo).getId()) == 0) {
                                    ingresos.set(index, (PedidoProducto) clase_nueva);
                                    break;
                                }
                            }
                        } else {
                            for (PedidoProducto pp : productos) {
                                index++;
                                if (pp.getProducto().getId().compareTo(((Producto) obj_antiguo).getId()) == 0) {

                                    productos.set(index, (PedidoProducto) clase_nueva);
                                    break;
                                }
                            }
                        }
                    } else if (obj_antiguo instanceof AlimentoCocina) {
                        for (PedidoAlimento pp : alimentos) {
                            index++;
                            if (pp.getAlimentoCocina().getId().compareTo(((AlimentoCocina) obj_antiguo).getId()) == 0) {
                                alimentos.set(index, (PedidoAlimento) clase_nueva);
                                break;
                            }
                        }
                    } else if (obj_antiguo instanceof CuartoPrivado) {
                        for (PedidoCuarto pp : cuartos) {
                            index++;
                            if (pp.getCuartoPrivado().getId().compareTo(((CuartoPrivado) obj_antiguo).getId()) == 0) {
                                cuartos.set(index, (PedidoCuarto) clase_nueva);
                                break;
                            }
                        }
                    }

                } catch (Exception e) {
                    Util.error(e, "Error al reemplazar objeto en la cesta...");
                }
                ocupado_remplazar = false;
                return null;
            }
        };
        tarea.run();

    }

    //-------------------------------------------------------
    public void seleccionar_cliente(Pedido ped) {
        try {
            int pos = -1;
            for (Pedido p : pedidos) {
                pos++;
                if (p.getId().compareTo(ped.getId()) == 0) {
                    Util.log("Usuario seleccionado de la lista de pedidos..." + p.getCliente().toString());
                    jComboBox_NOMBRES.setSelectedIndex(pos);
                    break;
                }
            }

        } catch (Exception e) {
            Util.error(e, "Error al seleccionar el cliente ...");
        }
    }

    public void refrescar_pedidos_casilleros() {
        try {
//            pedidos = Instancias.pedidos_db.listar();

            List<Casillero> casilleros_ocupados = new ArrayList<>();
            for (Pedido p : pedidos) {
                casilleros_ocupados.addAll(p.getCasilleroList());
            }
            int fila = jComboBox_CASILLERO.getSelectedIndex();

            jComboBox_CASILLERO.removeAllItems();
            jComboBox_CASILLERO.setSelectedItem(null);
            jComboBox_CASILLERO.setModel(new javax.swing.DefaultComboBoxModel(casilleros_ocupados.toArray()));
            jComboBox_CASILLERO.setSelectedItem(null);
            jComboBox_CASILLERO.setSelectedIndex(fila);
        } catch (Exception e) {
        }
    }

    public void cargar_lista_pedidos() {
//        SwingWorker tarea = new SwingWorker() {
//            @Override
//            protected Object doInBackground() throws Exception {
//        cargando_pedidos = true;
        pedidos = Instancias.pedidos_db.listar();
//                jComboBox_NUMERO.setSelectedItem(null);
//                jComboBox_NOMBRES.setSelectedItem(null);
        try {
            List<String> numeros = new ArrayList<>();
            List<String> nombres = new ArrayList<>();

            jComboBox_NUMERO.setSelectedItem(null);
            jComboBox_NOMBRES.setSelectedItem(null);

            jComboBox_NUMERO.removeAllItems();
            jComboBox_NOMBRES.removeAllItems();

//            AutoCompleteDecorator.decorate(this.jComboBox_NOMBRES);
            DefaultComboBoxModel m = new DefaultComboBoxModel();
            DefaultComboBoxModel m2 = new DefaultComboBoxModel();
            for (Pedido p : pedidos) {
                numeros.add(p.getTiquete() + "");
                nombres.add(p.getCliente().getNombre() + "  : N°" + p.getTiquete() + " ; CI:" + p.getCliente().getCi());

//                jComboBox_NUMERO.addItem(p.getTiquete() + "");
//                jComboBox_NOMBRES.addItem(p.getCiCliente().getCi() + ":  " + p.getCiCliente().getNombre() + "  : N°" + p.getTiquete());
//                m.addElement(p.getTiquete() + "");
                if (p.getFinalizado()) {
                    m2.addElement(Util.Html(p.getCliente().getNombre() + "  : N°" + p.getTiquete() + " ; CI:" + p.getCliente().getCi(), p.getFinalizado() ? Color.RED : jComboBox_NOMBRES.getForeground(), false, p.getFinalizado()));

                } else {
                    m2.addElement(p.getCliente().getNombre() + "  : N°" + p.getTiquete() + " ; CI:" + p.getCliente().getCi());
                }
            }
            jComboBox_NUMERO.setModel(new javax.swing.DefaultComboBoxModel(numeros.toArray()));

//            jComboBox_NOMBRES = new JComboBox(nombres.toArray());
//            jComboBox_NUMERO.setModel(m);
            jComboBox_NOMBRES.setModel(m2);

        } catch (Exception e) {
            Util.error(e, "Error al listar pedidos");
        }
        ComboBoxSearchable searchable = new ComboBoxSearchable(jComboBox_NOMBRES);

        jComboBox_NUMERO.setSelectedItem(null);
        jComboBox_NOMBRES.setSelectedItem(null);
        jComboBox_CASILLERO.setSelectedItem(null);

        refrescar_pedidos_casilleros();
        Util.mostrarMensaje_Tray(" En total hay " + pedidos.size() + " pedidos ");
//        cargando_pedidos = false;
//                return null;
//            }
//        };
//        tarea.execute();
    }

    public void finalizar_Pedido() {
        if (!Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.REGISTRAR_VENTAS)) {
            return;
        }
        if (pedido != null) {
            if (pedido.getId() != null) {
                if (ingresos.isEmpty() && cuartos.isEmpty()) {
                    Instancias.jp_ventas.seleccionar_ingreso();
                    Util.mostrarError(jTable1, "El ingreso o cuarto privado del cliente no figura en la CESTA!", null);
                    return;
                }
                // agrepar opcion de confirmacion ++++++++++++++++++++++++++++++++++++++++++++++++++
                int op = JOptionPane.showConfirmDialog(this, "Desea finalizar el pedido  " + pedido.getTiquete() + " ?", "Terminar", JOptionPane.YES_NO_OPTION);
                if (op == 0) {
                    if (Instancias.pedidos_db.finalizar(pedido, detalle)) {
                        Util.mostrarMensaje_Tray("Pedido finalizado");

                        int facturar = JOptionPane.showConfirmDialog(this,
                            "¿Desea generar factura para este pedido?", "Facturación",
                            JOptionPane.YES_NO_OPTION);
                        if (facturar == 0) {
                            try {
                                impuestos.ServicioGenerarFactura sgf = new impuestos.ServicioGenerarFactura();
                                modelo.clases.Factura factura = sgf.generarFactura(pedido);
                                if (factura != null) {
                                    Util.mostrarMensaje_Tray("Factura N° " + factura.getNumeroFactura() + " generada");
                                }
                            } catch (Exception ex) {
                                Util.error(ex, "Error al generar factura automática");
                            }
                        }

                        Instancias.jp_ventas.cargar_todos();
                        cargar_lista_pedidos();
                        nuevo_pedido();

                        Instancias.jd_alerta.actualizar();
                    }
                }
            }
        }
    }

    //aumenta y disminuye directamente de la cesta
    //revisar el stock
    public void aumentar(Object obj_detalle, boolean aumentar) {
        if (!Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.REGISTRAR_VENTAS)) {
            return;
        }
        try {
            if (pedido != null) {//restringe los pedidos ya finalizados
                if (pedido.getFinalizado()) {
                    Util.mostrarMensaje_Tray("El pedido " + pedido.getTiquete() + " ya fué finalizado, no se puede modificar", DesktopNotify.WARNING);
                    return;
                }
            }
            int sumar_restar = aumentar ? 1 : (-1);
            boolean nuevo = pedido == null;

            if (obj_detalle instanceof PedidoProducto) {
                PedidoProducto pp = getPedido_Producto(obj_detalle);
                if (aumentar) {//Validando al aumentar
                    if (!esCantidad_Valida(pp.getCantidad() + 1 * sumar_restar, pp.getProducto())) {
                        return;
                    }
                } else {
                    if (pp.getCantidad() == 1) {//ya no se puede REDUCIR cuando la cantidad es 1
                        return;
                    }
                }
                pp.setCantidad(pp.getCantidad() + 1 * sumar_restar);
                pp.setSubtotal(pp.getCantidad() * pp.getPrecio());
                reemplazar(pp.getProducto(), pp);
                if (!nuevo) {
                    pp.setPedido(pedido);
                    Instancias.pedidos_db.actualizar_Pedido_Producto(pp);

                    if (pp.getProducto().getControlStock()) {// se retira o aumenta el stock por retirar de la cesta
                        if (sumar_restar == 1) {
                            Instancias.productos_db.retirar_stock(pp.getProducto(), 1);
                        } else {
                            Instancias.productos_db.agregar_stock(pp.getProducto(), 1);
                        }
                    }
                }
                Instancias.jp_ventas.refrescar_Estado(pp.getProducto());
            } else if (obj_detalle instanceof Casillero) {
//                Util.mostrarMensaje_Tray("El casillero " + ((Casillero) obj_detalle).getId() + " ya esta asignado", DesktopNotify.WARNING);
            } else if (obj_detalle instanceof PedidoCuarto) {
//                Util.mostrarMensaje_Tray("El cuarto " + ((CuartoPrivado) obj).getId() + " ya esta asignado", DesktopNotify.WARNING);
                PedidoCuarto pc = getPedido_Cuarto(obj_detalle);
                if (!esCantidad_Valida(pc.getHoras().intValue() + 1 * sumar_restar, pc.getCuartoPrivado())) {
                    return;
                }
                pc.setHoras(pc.getHoras() + 1f * sumar_restar);
                pc.setSubtotal(pc.getHoras() * pc.getCosto());
                pc.setHoraFinal(Util.agregarHora(pc.getHoraInicio(), pc.getHoras().intValue() * sumar_restar, 0));
//                Util.error(" aumentando cuarto privado..." + pc.toString());
                reemplazar(pc.getCuartoPrivado(), pc);

                if (!nuevo) {
                    pc.setPedido(pedido);
                    Instancias.pedidos_db.actualizar_Pedido_Cuarto(pc);
                }
            } else if (obj_detalle instanceof PedidoAlimento) {
                PedidoAlimento pa = getPedido_Alimento(obj_detalle);
                if (!esCantidad_Valida(pa.getCantidad() + 1 * sumar_restar, pa.getAlimentoCocina())) {
                    return;
                }
                pa.setCantidad(pa.getCantidad() + 1 * sumar_restar);
                pa.setPrecio(pa.getAlimentoCocina().getPrecio());
                pa.setSubtotal(pa.getCantidad() * pa.getPrecio());

                //------------------------------- para las cantidades entregadas de la cocina!
                String num = pa.getEstado() == null ? "0" : pa.getEstado().split("-")[0];
                int entregado = Util.es_numero(num) ? Integer.parseInt(num) : 0;
                pa.setEntregado(entregado == pa.getCantidad());
                // fin entrega
                reemplazar(pa.getAlimentoCocina(), pa);
                if (!nuevo) {
                    pa.setPedido(pedido);
                    Instancias.pedidos_db.actualizar_Pedido_Alimento(pa);
                }
            } else {
                Util.mostrarMensaje_Tray("El objeto no existe..." + obj_detalle.toString(), DesktopNotify.FAIL);
            }

            Cargar_Tabla_Detalle();
        } catch (Exception e) {
            Util.error(e, "Error al aumentar o disminuir las cantidades");
        }
    }

    //valida cantidad minima y stock disponible de un producto =(PRODUCTO, CUARTO, CASILLERO, CUARTOPRIVADO)
    boolean esCantidad_Valida(int cantidad, Object objeto) {
        boolean ret = true;
        try {
            if (cantidad <= 0) {
                return false;
            }
            if (objeto instanceof AlimentoCocina) {
//                objeto = Instancias.alimentos_db.findAlimentoCocina(((AlimentoCocina) objeto).getId());

            } else if (objeto instanceof Producto) {

                if (!((Producto) objeto).getCategoria().equalsIgnoreCase("INGRESO")) {// se ovia al producto tipo ingreso eso no se controla la cantidad
                    Producto p = Instancias.productos_db.findProducto(((Producto) objeto).getId());
                    if (p.getControlStock()) {
                        int total_cesta = get_Total_Cesta_NoRegistrado(objeto);
                        int cantidad_disponible = Instancias.productos_db.getStock(p);
                        ret = cantidad_disponible > (total_cesta);

                        Instancias.jp_ventas.refrescar_Estado(objeto);
                    }
                }
            } else if (objeto instanceof CuartoPrivado) {
                //verificar rango
//                objeto = Instancias.cuartos_db.getCuarto(((CuartoPrivado) objeto).getId());
                //validar rango de fechas para cuarto privado
            } else if (objeto instanceof Casillero) {

            }

        } catch (Exception e) {
            Util.error(e, "Error al validad la cantidad y stock del producto desde la cesta...");
        }
        return ret;
    }

    //obj_detalle ES DE TIPO PEDIDO_xxx
    public void actualizar_detalle(Object obj_detalle) {
        try {
            if (obj_detalle instanceof PedidoProducto) {
                PedidoProducto pp = getPedido_Producto(obj_detalle);
                pp.setCantidad(pp.getCantidad());
                pp.setSubtotal(pp.getCantidad() * pp.getPrecio());
                reemplazar(pp.getProducto(), pp);
            } else if (obj_detalle instanceof Casillero) {
                Util.mostrarMensaje_Tray("El casillero " + ((Casillero) obj_detalle).getId() + " ya esta asignado", DesktopNotify.WARNING);
            } else if (obj_detalle instanceof PedidoCuarto) {
                PedidoCuarto pc = getPedido_Cuarto(obj_detalle);
                pc.setCosto(pc.getCosto());
                pc.setHoras(pc.getHoras());
                pc.setSubtotal(pc.getHoras() * pc.getCosto());
                reemplazar(pc.getCuartoPrivado(), pc);
                Instancias.jd_alerta.actualizar();
            } else if (obj_detalle instanceof PedidoAlimento) {
                PedidoAlimento pa = getPedido_Alimento(obj_detalle);
                pa.setPrecio(pa.getAlimentoCocina().getPrecio());
                pa.setSubtotal(pa.getCantidad() * pa.getPrecio());

                //------------------------------- para las cantidades entregadas de la cocina!
                String num = pa.getEstado() == null ? "0" : pa.getEstado().split("-")[0];
                int entregado = Util.es_numero(num) ? Integer.parseInt(num) : 0;
                pa.setEntregado(entregado == pa.getCantidad());
                // fin entrega
                reemplazar(pa.getAlimentoCocina(), pa);
            } else {
                Util.mostrarMensaje_Tray("El objeto no existe..." + obj_detalle.toString(), DesktopNotify.FAIL);
            }
            Cargar_Tabla_Detalle();
        } catch (Exception e) {
            Util.error(e, "Error al ACTUALIZAR detalle pedido");
        }
    }

    // se manda a editar tambien el pedido alimento para la cocina
    public void editar_cuarto_privado() {
        int index = jTable1.getSelectedRow();
        try {
            if (index != -1) {
                if (detalle.get(index) instanceof PedidoCuarto) {
                    new JD_EditCuartoPrivado(getPedido_Cuarto(detalle.get(index))).setVisible(true);
                } else if (detalle.get(index) instanceof PedidoAlimento) {
                    editar_pedido_cocina();
                }
            }
        } catch (Exception e) {
        }
    }

    public void buscar_cliente(String ci) {
        try {
//            Util.mostrarMensaje_Tray("Buscando cliente");
            if (!ci.trim().isEmpty()) {
                Cliente cl = Instancias.clientes_db.findCliente(ci);
                if (cl != null) {
                    textInput_CI.setText(cl.getCi());
                    textInput_NOMBRE.setText(cl.getNombre());
                    textInput_TELF.setText(cl.getTelefono());
                    textInput_OBS.setText(cl.getObservacion());

                    Promocion promo = Instancias.promociones_db.get_Promocion_Disponible(true);
                    jLabel_PROMOCION.setText("");
                    if (promo != null) {
                        if (cl.getVisitas() >= promo.getCantidad()) {
                            jLabel_PROMOCION.setText("Visitas superadas:" + cl.getVisitas() + ": " + promo.getDescripcion());
                        } else {
                            jLabel_PROMOCION.setText("Visitas:" + cl.getVisitas() + ": " + promo.getDescripcion());
                        }
                    }
                    Mensualidad men = Instancias.mensualidad_db.get_Mensualidad(cl);
                    if (men != null) {
                        if (!men.getBaja()) {
                            if (Util.get_Fecha_Server().compareTo(men.getNotificacion()) >= 0) {
                                Util.mostrarMensaje_Tray("Este cliente tiene una notificacion pendiente de pago mensual ", DesktopNotify.WARNING);
                            }
                        }
                    }

                } else {
                    textInput_NOMBRE.requestFocusInWindow();
                }
            }
        } catch (Exception e) {
            Util.error(e,"error al buscar el cliente "+ci);
        }
    }

    //-----------------------------------------------------------
    public int getTotal_Cesta(Object obj_tipo_detalle) {
        int ret = 0;
        try {
            if (obj_tipo_detalle instanceof PedidoProducto) {
                PedidoProducto pp = getPedido_Producto(obj_tipo_detalle);
                ret = pp.getCantidad();
            } else if (obj_tipo_detalle instanceof Casillero) {
                ret = 1;
            } else if (obj_tipo_detalle instanceof PedidoCuarto) {
                PedidoCuarto pc = getPedido_Cuarto(obj_tipo_detalle);
                ret = pc.getHoras().intValue();
            } else if (obj_tipo_detalle instanceof PedidoAlimento) {
                PedidoAlimento pa = getPedido_Alimento(obj_tipo_detalle);
                ret = pa.getCantidad();
            } else {
                Util.mostrarMensaje_Tray("El objeto no existe..." + obj_tipo_detalle.toString(), DesktopNotify.FAIL);
            }

        } catch (Exception e) {
            Util.error(e, "Error al verificar el total asignado en la cest, clase PEDIDO_XXX...");
        }
        return ret;
    }
    //obtiene la cantidad en la cesta actual params: OBJETO TIPO CLASE,PRODUCTO,ALIMIENTO_COCINA_CASILLERO,CUARTO

    public int get_Total_Cesta_NoRegistrado(Object objeto) {
        int ret = 0;
        try {
            if (pedido == null) {
                int pos = get_posElemento(objeto);
                ret = pos == -1 ? 0 : getTotal_Cesta(detalle.get(pos));
            } else {

                Util.log(" total en cesta  0 pues el pedido ya se registró");
            }

        } catch (Exception e) {
            Util.error(e, "Error al verificar el total asignado en la cesta clase objeto...");
        }
        return ret;

    }

    // obtiene la cantidad de productos en todos los pedidos del dia actual
    //objeto de tipo PRODUCTO, ALIMENTO COCINA, CUARTOPRIVADO
    public int get_Cantidad_Total(Object objeto) {
        int ret = 0;
        pedidos = Instancias.pedidos_db.listar();
        for (Pedido p : pedidos) {
            if (objeto instanceof Producto) {
                Producto pro = (Producto) objeto;
                int cantidad = 0;
                for (PedidoProducto pedp : p.getPedidoProductoList()) {
                    if (pro.getId().compareTo(pedp.getProducto().getId()) == 0) {
                        cantidad += pedp.getCantidad();
                        break;
                    }
                }
                Util.log("Pedido nro " + p.getTiquete() + "= " + cantidad + " productos");
                ret += cantidad;
            } else if (objeto instanceof AlimentoCocina) {
                AlimentoCocina pro = (AlimentoCocina) objeto;
                int cantidad = 0;
                for (PedidoAlimento pedp : p.getPedidoAlimentoList()) {
                    if (pro.getId().compareTo(pedp.getAlimentoCocina().getId()) == 0) {
                        cantidad += pedp.getCantidad();
                        break;
                    }
                }
                Util.log("Pedido nro " + p.getTiquete() + "= " + cantidad + " alimentos");
                ret += cantidad;
            } else if (objeto instanceof CuartoPrivado) {
                CuartoPrivado pro = (CuartoPrivado) objeto;
                int cantidad = 0;
                for (PedidoCuarto pedp : p.getPedidoCuartoList()) {
                    if (pro.getId().compareTo(pedp.getCuartoPrivado().getId()) == 0) {
                        cantidad += pedp.getHoras();
                        break;
                    }
                }
                Util.log("Pedido nro " + p.getTiquete() + "= " + cantidad + " cuarto privado");
                ret += cantidad;
            } else if (objeto instanceof Casillero) {
                Casillero pro = (Casillero) objeto;
                int cantidad = 0;
                for (Casillero pedp : p.getCasilleroList()) {
                    if (pro.getId().compareTo(pedp.getId()) == 0) {
                        cantidad += 1;
                        break;
                    }
                }
                Util.log("Pedido nro " + p.getTiquete() + "= " + cantidad + " casilleros");
                ret += cantidad;
            }
        }
        Util.log("Cantidad total:" + ret);

        return ret;
    }

    public void actualizar_telefono() {
        try {
            Cliente cl = getCliente();
            if (cl != null) {
                int op = JOptionPane.showConfirmDialog(this, "Desea actualizar el teléfono de contacto?", "Actualizar", JOptionPane.YES_NO_OPTION);
                if (op == 0) {
                    if (Instancias.clientes_db.actualizar(cl)) {
                        Util.mostrarMensaje_Tray("Se actualizó los datos del teléfono del cliente", DesktopNotify.SUCCESS);
                    } else {
                        Util.mostrarMensaje_Tray("No se actualizó los datos del teléfono del cliente", DesktopNotify.FAIL);
                    }
                }
            }
        } catch (Exception e) {
        }
    }

    public void actualizar_observacion() {
        try {
            Cliente cl = getCliente();
            if (cl != null) {
                int op = JOptionPane.showConfirmDialog(this, "Desea actualizar la observación del cliente?", "Actualizar", JOptionPane.YES_NO_OPTION);
                if (op == 0) {
                    if (Instancias.clientes_db.actualizar(cl)) {
                        Util.mostrarMensaje_Tray("Se actualizó correctamente", DesktopNotify.SUCCESS);
                    } else {
                        Util.mostrarMensaje_Tray("No se actualizó la observación", DesktopNotify.FAIL);
                    }
                }
            }
        } catch (Exception e) {
        }
    }

    void cargar_historial() {
        try {
            historial = new ArrayList<>();
            DefaultListModel modelo = new DefaultListModel();
            if (pedido != null) {
                historial = Instancias.pedidos_db.get_Historial(pedido);
            }
            jList_HISTORIAL.setModel(modelo);
            for (PedidoHistorial ph : historial) {
                modelo.addElement(formato(Util.formato(ph.getFecha(), 21) + " : " + ph.getDescripcion() + " - " + ph.getEstado(), ph));
            }
        } catch (Exception e) {
            Util.error(e, "Error al cargar el historial de acciones...");
        }
    }

    String formato(String txt, PedidoHistorial p) {
        if (p.getEstado().compareToIgnoreCase("Eliminado") == 0) {
            return Util.Html(txt, Color.RED, false, true, false);
        } else if (p.getEstado().compareToIgnoreCase("Actualizado") == 0) {
            return Util.Html(txt, Color.ORANGE, false, false, false);
        } else {
            return txt;
        }
    }

    public void imprimir_pedido_cocina() {
        try {
            if (!Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.REGISTRAR_VENTAS)) {
                return;
            }
            if (pedido != null) {//restringe los pedidos ya finalizados
                pedido=Instancias.pedidos_db.findPedido(pedido.getId());
                if (pedido.getFinalizado()) {
                    Util.mostrarMensaje_Tray("El pedido " + pedido.getTiquete() + " ya fué finalizado, no se puede modificar", DesktopNotify.WARNING);
                    return;
                }
            } else {
                Util.mostrarMensaje_Tray("El pedido tiene que ser registrado primero para poder generar el tiket para la cocina!", DesktopNotify.INFORMATION);
                return;
            }
            int[] seleccion = jTable1.getSelectedRows();
            try {
                List<Integer> sel = new ArrayList<>();
                for (int index : seleccion) {
                    if (detalle.get(index) instanceof PedidoAlimento) {
                        if (!((PedidoAlimento) detalle.get(index)).getEntregado()) {
                            sel.add(((PedidoAlimento) detalle.get(index)).getAlimentoCocina().getId());
                        } else {
                            Util.mostrarMensaje_Tray("Solo se puede imprimir aquellos productos que faltan entregar!", DesktopNotify.FAIL);
                        }
                    }
                }
                if (!sel.isEmpty()) {
                    new Reportes().Mostrar_Pedido_Cocina(pedido, sel);
                } else {
                    Util.mostrarMensaje_Tray("Seleccione solo los productos para la COCINA!", DesktopNotify.INFORMATION);
                }
            } catch (Exception e) {
                Util.error(e, "error al imprimir pedido cocina!");
            }
        } catch (Exception e) {
        }
    }

    //----------------------------------
    public void editar_pedido_cocina() {
        try {
            if (!Instancias.usuarios_db.tiene_permiso(Instancias.usuario, UsuarioJpaController.REGISTRAR_VENTAS)) {
                return;
            }
            if (pedido != null) {//restringe los pedidos ya finalizados
                if (pedido.getFinalizado()) {
                    Util.mostrarMensaje_Tray("El pedido " + pedido.getTiquete() + " ya fué finalizado, no se puede modificar", DesktopNotify.WARNING);
                    return;
                }
            }
            int fila = jTable1.getSelectedRow();
            if (fila != -1) {
                if (detalle.get(fila) instanceof PedidoAlimento) {
                    new JD_Estado_Alimento(getPedido_Alimento(detalle.get(fila))).setVisible(true);
                }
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

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        textInput_CI = new jcmouse.materialdesign.TextInput();
        textInput_NOMBRE = new jcmouse.materialdesign.TextInput();
        textInput_TELF = new jcmouse.materialdesign.TextInput();
        textInput_OBS = new jcmouse.materialdesign.TextInput();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel_Total = new javax.swing.JLabel();
        jocHyperlink6 = new com.xzq.osc.JocHyperlink();
        jocHyperlink_ANULAR = new com.xzq.osc.JocHyperlink();
        jocHyperlink5 = new com.xzq.osc.JocHyperlink();
        jocHyperlink7 = new com.xzq.osc.JocHyperlink();
        jocHyperlink8 = new com.xzq.osc.JocHyperlink();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jocHyperlink1 = new com.xzq.osc.JocHyperlink();
        jComboBox_NUMERO = new javax.swing.JComboBox<>();
        jComboBox_NOMBRES = new javax.swing.JComboBox<>();
        jocHyperlink2 = new com.xzq.osc.JocHyperlink();
        jComboBox_CASILLERO = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        jLabel_PROMOCION = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jocHyperlink_FINALIZAR = new com.xzq.osc.JocHyperlink();
        jocHyperlink_REGISTRAR_PEDIDO = new com.xzq.osc.JocHyperlink();
        jScrollPane3 = new javax.swing.JScrollPane();
        jList_HISTORIAL = new javax.swing.JList<>();
        jocHyperlink9 = new com.xzq.osc.JocHyperlink();

        setOpaque(false);
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });

        jScrollPane1.setOpaque(false);

        jTable1.setFont(new java.awt.Font("Arial Narrow", 0, 18)); // NOI18N
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Hr", "Descripción", "Cant", "Sub T"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setOpaque(false);
        jTable1.setRowHeight(25);
        jTable1.setShowVerticalLines(false);
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable1MouseClicked(evt);
            }
        });
        Util.dimensionar(jTable1, 0, 40, 50);
        Util.dimensionar(jTable1, 2, 40, 200);
        Util.dimensionar(jTable1, 3, 40, 200);
        jScrollPane1.setViewportView(jTable1);

        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 1, 0, 1, new java.awt.Color(255, 102, 0)));

        textInput_CI.setColorPrimary(new java.awt.Color(255, 102, 0));
        textInput_CI.setCounterEnabled(java.lang.Boolean.FALSE);
        textInput_CI.setFont(new java.awt.Font("Arial Narrow", 0, 18)); // NOI18N
        textInput_CI.setHint("CI");
        textInput_CI.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                textInput_CIKeyReleased(evt);
            }
        });

        textInput_NOMBRE.setColorPrimary(new java.awt.Color(255, 102, 0));
        textInput_NOMBRE.setCounterEnabled(java.lang.Boolean.FALSE);
        textInput_NOMBRE.setFont(new java.awt.Font("Arial Narrow", 0, 18)); // NOI18N
        textInput_NOMBRE.setHint("Nombres y Apellidos");

        textInput_TELF.setToolTipText("Presiona ENTER para actualizar el teléfono del cliente");
        textInput_TELF.setColorPrimary(new java.awt.Color(255, 102, 0));
        textInput_TELF.setCounterEnabled(java.lang.Boolean.FALSE);
        textInput_TELF.setFont(new java.awt.Font("Arial Narrow", 0, 18)); // NOI18N
        textInput_TELF.setHint("Teléfono / Celular");
        textInput_TELF.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                textInput_TELFKeyReleased(evt);
            }
        });

        textInput_OBS.setToolTipText("Presiona ENTER para actualizar la observación al cliente");
        textInput_OBS.setColorPrimary(new java.awt.Color(255, 102, 0));
        textInput_OBS.setCounterEnabled(java.lang.Boolean.FALSE);
        textInput_OBS.setFont(new java.awt.Font("Arial Narrow", 0, 18)); // NOI18N
        textInput_OBS.setHint("Observaciones");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(textInput_TELF, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(textInput_CI, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(textInput_NOMBRE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(textInput_OBS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(textInput_CI, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(textInput_NOMBRE, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(textInput_TELF, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(textInput_OBS, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 102, 0));
        jLabel1.setText("TOTAL A PAGAR:");

        jLabel_Total.setBackground(new java.awt.Color(204, 51, 0));
        jLabel_Total.setFont(new java.awt.Font("Arial Narrow", 1, 24)); // NOI18N
        jLabel_Total.setForeground(new java.awt.Color(255, 255, 255));
        jLabel_Total.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel_Total.setText("jLabel1");
        jLabel_Total.setOpaque(true);

        jocHyperlink6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/print_16px.png"))); // NOI18N
        jocHyperlink6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink6ActionPerformed(evt);
            }
        });

        jocHyperlink_ANULAR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/last_24_hours_50px.png"))); // NOI18N
        jocHyperlink_ANULAR.setText("Ver historial");
        jocHyperlink_ANULAR.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jocHyperlink_ANULAR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink_ANULARActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addComponent(jocHyperlink_ANULAR, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jocHyperlink6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel_Total, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel_Total, javax.swing.GroupLayout.DEFAULT_SIZE, 36, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jocHyperlink6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
            .addComponent(jocHyperlink_ANULAR, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jocHyperlink5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/24/cancel_24px.png"))); // NOI18N

        org.jdesktop.beansbinding.Binding binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink5, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink5ActionPerformed(evt);
            }
        });

        jocHyperlink7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/24/minus_24px.png"))); // NOI18N

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink7, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink7ActionPerformed(evt);
            }
        });

        jocHyperlink8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/24/add_24px.png"))); // NOI18N

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink8, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink8ActionPerformed(evt);
            }
        });

        jPanel3.setOpaque(false);

        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Tiquetes");

        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Lista de clientes");

        jocHyperlink1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/refresh_16px.png"))); // NOI18N
        jocHyperlink1.setText(" ");
        jocHyperlink1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink1ActionPerformed(evt);
            }
        });

        jComboBox_NUMERO.setBackground(new java.awt.Color(204, 204, 204));
        jComboBox_NUMERO.setFont(new java.awt.Font("Arial Narrow", 0, 18)); // NOI18N
        jComboBox_NUMERO.setForeground(new java.awt.Color(204, 51, 0));
        jComboBox_NUMERO.setMaximumRowCount(20);
        jComboBox_NUMERO.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox_NUMERO.setDoubleBuffered(true);
        jComboBox_NUMERO.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox_NUMEROActionPerformed(evt);
            }
        });

        jComboBox_NOMBRES.setBackground(new java.awt.Color(204, 204, 255));
        jComboBox_NOMBRES.setFont(new java.awt.Font("Arial Narrow", 0, 18)); // NOI18N
        jComboBox_NOMBRES.setForeground(new java.awt.Color(255, 102, 0));
        jComboBox_NOMBRES.setMaximumRowCount(20);
        jComboBox_NOMBRES.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox_NOMBRES.setDoubleBuffered(true);
        jComboBox_NOMBRES.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox_NOMBRESActionPerformed(evt);
            }
        });

        jocHyperlink2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/search_16px_1.png"))); // NOI18N
        jocHyperlink2.setText(" ");
        jocHyperlink2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink2ActionPerformed(evt);
            }
        });

        jComboBox_CASILLERO.setBackground(new java.awt.Color(102, 102, 102));
        jComboBox_CASILLERO.setFont(new java.awt.Font("Arial Narrow", 0, 18)); // NOI18N
        jComboBox_CASILLERO.setForeground(new java.awt.Color(204, 51, 0));
        jComboBox_CASILLERO.setMaximumRowCount(20);
        jComboBox_CASILLERO.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "0" }));
        jComboBox_CASILLERO.setAutoscrolls(true);
        jComboBox_CASILLERO.setDoubleBuffered(true);
        jComboBox_CASILLERO.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox_CASILLEROActionPerformed(evt);
            }
        });

        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Casilleros");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jComboBox_NUMERO, 0, 1, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jComboBox_CASILLERO, 0, 57, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jComboBox_NOMBRES, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)))
                    .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jComboBox_NOMBRES, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jComboBox_CASILLERO, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jComboBox_NUMERO, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jocHyperlink2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jLabel_PROMOCION.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        jLabel_PROMOCION.setText("jLabel4");

        jPanel4.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        jocHyperlink_FINALIZAR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/add_dollar_48px.png"))); // NOI18N
        jocHyperlink_FINALIZAR.setText("FINALIZAR");
        jocHyperlink_FINALIZAR.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jocHyperlink_FINALIZAR.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jocHyperlink_FINALIZAR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink_FINALIZARActionPerformed(evt);
            }
        });

        jocHyperlink_REGISTRAR_PEDIDO.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/add_shopping_cart_30px.png"))); // NOI18N
        jocHyperlink_REGISTRAR_PEDIDO.setText("Registrar Orden");
        jocHyperlink_REGISTRAR_PEDIDO.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jocHyperlink_REGISTRAR_PEDIDO.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jocHyperlink_REGISTRAR_PEDIDO.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink_REGISTRAR_PEDIDOActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jocHyperlink_REGISTRAR_PEDIDO, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jocHyperlink_FINALIZAR, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jocHyperlink_REGISTRAR_PEDIDO, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(jocHyperlink_FINALIZAR, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jScrollPane3.setAutoscrolls(true);

        jList_HISTORIAL.setBackground(new java.awt.Color(240, 240, 240));
        jList_HISTORIAL.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "info" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jList_HISTORIAL.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jList_HISTORIAL.setDoubleBuffered(true);
        jList_HISTORIAL.setLayoutOrientation(javax.swing.JList.VERTICAL_WRAP);
        jList_HISTORIAL.setOpaque(false);
        jScrollPane3.setViewportView(jList_HISTORIAL);

        jocHyperlink9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/24/print_24px.png"))); // NOI18N
        jocHyperlink9.setToolTipText("Imprime  TIQUET del producto para COCINA");

        binding = org.jdesktop.beansbinding.Bindings.createAutoBinding(org.jdesktop.beansbinding.AutoBinding.UpdateStrategy.READ_WRITE, jTable1, org.jdesktop.beansbinding.ELProperty.create("${selectedElement!=null}"), jocHyperlink9, org.jdesktop.beansbinding.BeanProperty.create("enabled"));
        bindingGroup.addBinding(binding);

        jocHyperlink9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink9ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jocHyperlink8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jocHyperlink7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jocHyperlink5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jocHyperlink9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel_PROMOCION, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 456, Short.MAX_VALUE))
                        .addGap(4, 4, 4))
                    .addComponent(jPanel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(38, 38, 38)
                        .addComponent(jocHyperlink8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jocHyperlink7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jocHyperlink5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 97, Short.MAX_VALUE)
                        .addComponent(jocHyperlink9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel_PROMOCION)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        bindingGroup.bind();
    }// </editor-fold>//GEN-END:initComponents

    private void jocHyperlink_REGISTRAR_PEDIDOActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink_REGISTRAR_PEDIDOActionPerformed
        // TODO add your handling code here:
        Guardar();
    }//GEN-LAST:event_jocHyperlink_REGISTRAR_PEDIDOActionPerformed

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        // TODO add your handling code here:

    }//GEN-LAST:event_formComponentShown

    private void jocHyperlink_FINALIZARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink_FINALIZARActionPerformed
        // TODO add your handling code here:
        finalizar_Pedido();
    }//GEN-LAST:event_jocHyperlink_FINALIZARActionPerformed

    private void jocHyperlink5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink5ActionPerformed
        // TODO add your handling code here:
        Quitar();
    }//GEN-LAST:event_jocHyperlink5ActionPerformed

    private void jocHyperlink7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink7ActionPerformed
        // TODO add your handling code here:
        aumentar(detalle.get(jTable1.getSelectedRow()), false);
    }//GEN-LAST:event_jocHyperlink7ActionPerformed

    private void jocHyperlink8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink8ActionPerformed
        // TODO add your handling code here:

        aumentar(detalle.get(jTable1.getSelectedRow()), true);

    }//GEN-LAST:event_jocHyperlink8ActionPerformed

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseClicked
        // TODO add your handling code here:
        if (evt.getClickCount() == 2) {
            editar_cuarto_privado();// desde aqui se edita tambien el pedido alimento
//            editar_pedido_cocina();
        }
    }//GEN-LAST:event_jTable1MouseClicked

    private void jocHyperlink6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink6ActionPerformed
        // TODO add your handling code here:
        new Reportes().Mostrar_Pedido(pedido);
    }//GEN-LAST:event_jocHyperlink6ActionPerformed

    private void jocHyperlink1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink1ActionPerformed
        // TODO add your handling code here:
        cargar_lista_pedidos();
        jComboBox_CASILLERO.setSelectedItem(null);
    }//GEN-LAST:event_jocHyperlink1ActionPerformed

    private void textInput_CIKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_textInput_CIKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_textInput_CIKeyReleased

    private void jComboBox_NUMEROActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox_NUMEROActionPerformed
        // TODO add your handling code here:
        if (jComboBox_NUMERO.isVisible() && jComboBox_NUMERO.getSelectedItem() != null) {
            buscar(jComboBox_NUMERO.getSelectedItem(), null);
            jComboBox_NOMBRES.setSelectedItem(jComboBox_NUMERO.getSelectedIndex());

        }
    }//GEN-LAST:event_jComboBox_NUMEROActionPerformed

    private void jComboBox_NOMBRESActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox_NOMBRESActionPerformed
        // TODO add your handling code here:
        if (jComboBox_NOMBRES.isVisible() && jComboBox_NOMBRES.getSelectedItem() != null) {
            buscar(pedidos.get(jComboBox_NOMBRES.getSelectedIndex()).getTiquete(), null);
            jComboBox_NUMERO.setSelectedItem(jComboBox_NOMBRES.getSelectedIndex());
        }
    }//GEN-LAST:event_jComboBox_NOMBRESActionPerformed

    private void jocHyperlink_ANULARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink_ANULARActionPerformed
        // TODO add your handling code here:
        ver_historial_pedido();
    }//GEN-LAST:event_jocHyperlink_ANULARActionPerformed

    private void jocHyperlink2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink2ActionPerformed
        // TODO add your handling code here:
        buscar_Cliente();
    }//GEN-LAST:event_jocHyperlink2ActionPerformed

    private void textInput_TELFKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_textInput_TELFKeyReleased
        // TODO add your handling code here:
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            actualizar_telefono();
        }
    }//GEN-LAST:event_textInput_TELFKeyReleased

    private void jocHyperlink9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink9ActionPerformed
        // TODO add your handling code here:
        imprimir_pedido_cocina();
    }//GEN-LAST:event_jocHyperlink9ActionPerformed

    private void jComboBox_CASILLEROActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox_CASILLEROActionPerformed
        // TODO add your handling code here:
        seleccionar_pedido_casillero();
    }//GEN-LAST:event_jComboBox_CASILLEROActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> jComboBox_CASILLERO;
    private javax.swing.JComboBox<String> jComboBox_NOMBRES;
    private javax.swing.JComboBox<String> jComboBox_NUMERO;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel_PROMOCION;
    private javax.swing.JLabel jLabel_Total;
    private javax.swing.JList<String> jList_HISTORIAL;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private com.xzq.osc.JocHyperlink jocHyperlink1;
    private com.xzq.osc.JocHyperlink jocHyperlink2;
    private com.xzq.osc.JocHyperlink jocHyperlink5;
    private com.xzq.osc.JocHyperlink jocHyperlink6;
    private com.xzq.osc.JocHyperlink jocHyperlink7;
    private com.xzq.osc.JocHyperlink jocHyperlink8;
    private com.xzq.osc.JocHyperlink jocHyperlink9;
    private com.xzq.osc.JocHyperlink jocHyperlink_ANULAR;
    private com.xzq.osc.JocHyperlink jocHyperlink_FINALIZAR;
    private com.xzq.osc.JocHyperlink jocHyperlink_REGISTRAR_PEDIDO;
    private jcmouse.materialdesign.TextInput textInput_CI;
    private jcmouse.materialdesign.TextInput textInput_NOMBRE;
    private jcmouse.materialdesign.TextInput textInput_OBS;
    private jcmouse.materialdesign.TextInput textInput_TELF;
    private org.jdesktop.beansbinding.BindingGroup bindingGroup;
    // End of variables declaration//GEN-END:variables
}
