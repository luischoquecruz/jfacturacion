package impuestos;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import modelo.clases.Cliente;
import modelo.clases.Factura;
import modelo.clases.FacturaDetalle;
import modelo.clases.Pedido;
import modelo.clases.Venta;
import modelo.clases.impuestos.Empresa;
import modelo.clases.impuestos.Parametros;
import modulos.inicio.Instancias;
import recursos.Util;
import recursos.factura.CodigoControl7;

public class ServicioGenerarFactura {

    private static final String LEYENDA_DEFECTO = "Ley N° 453: El proveedor debe informar al consumidor sobre el valor adicional que corresponde al uso de servicios digitales y otros, conforme a normativa vigente.";

    public Factura generarFactura(Pedido pedido) {
        Factura factura = new Factura();
        try {
            Empresa empresa = Instancias.empresa_db.getEmpresa();
            Parametros p_autorizacion = Instancias.parametros_db.get("numero_autorizacion");
            Parametros p_llave = Instancias.parametros_db.get("llave_dosificacion");
            Parametros p_fecha_limite = Instancias.parametros_db.get("fecha_limite_emision");
            Parametros p_leyenda = Instancias.parametros_db.get("leyenda");
            Parametros p_cuis = Instancias.parametros_db.get("cuis");
            Parametros p_cufd = Instancias.parametros_db.get("cufd");

            int numeroFactura = Instancias.factura_db.getSiguienteNumeroFactura();

            factura.setNumeroFactura(numeroFactura);
            factura.setNumeroAutorizacion(p_autorizacion != null ? p_autorizacion.getValor() : "");
            factura.setCuis(p_cuis != null ? p_cuis.getValor() : "");
            factura.setCufd(p_cufd != null ? p_cufd.getValor() : "");

            factura.setCuf(generarCUF(empresa, factura));

            Cliente cliente = pedido.getCliente();
            factura.setNitCi(cliente != null ? cliente.getCi() : "0");
            factura.setRazonSocial(cliente != null ? cliente.getNombre() : "");
            factura.setTipoDocumentoIdentidad(cliente != null ? cliente.getTipoDocumentoIdentidad() : null);
            factura.setComplemento(cliente != null ? cliente.getComplemento() : null);

            BigDecimal total = pedido.getTotal() != null
                ? BigDecimal.valueOf(pedido.getTotal()).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
            BigDecimal descuento = pedido.getDescuento() != null
                ? BigDecimal.valueOf(pedido.getDescuento()).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

            factura.setMontoTotal(total);
            factura.setDescuento(descuento);

            BigDecimal totalSujetoIva = total.subtract(descuento);
            if (totalSujetoIva.compareTo(BigDecimal.ZERO) < 0) totalSujetoIva = BigDecimal.ZERO;
            factura.setMontoTotalSujetoIva(totalSujetoIva);
            factura.setIce(BigDecimal.ZERO);
            factura.setImporteExcento(BigDecimal.ZERO);

            factura.setLlaveDosificacion(p_llave != null ? p_llave.getValor() : "");
            if (p_fecha_limite != null && p_fecha_limite.getVigencia() != null) {
                factura.setFechaLimiteEmision(p_fecha_limite.getVigencia());
            }

            String leyenda = p_leyenda != null ? p_leyenda.getValor() : LEYENDA_DEFECTO;
            factura.setLeyenda(leyenda);

            factura.setFechaEmision(new Date());
            factura.setEstado("VALIDA");
            factura.setTipoDocumentoSector(1);
            factura.setCodigoMetodoPago(1);
            factura.setPedido(pedido);

            String codigoControl = generarCodigoControl(factura);
            factura.setCodigoControl(codigoControl);

            factura.setCodigoQr(generarQRData(empresa, factura));

            List<FacturaDetalle> detalles = new ArrayList<>();
            List<Venta> ventas = pedido.getVentaList();
            if (ventas != null) {
                int pos = 1;
                for (Venta v : ventas) {
                    FacturaDetalle det = new FacturaDetalle();
                    det.setFactura(factura);
                    det.setPosicion(pos++);
                    det.setDescripcion(v.getDescripcion());
                    det.setCantidad(v.getCantidad() != null ? BigDecimal.valueOf(v.getCantidad()) : BigDecimal.ONE);
                    det.setPrecioUnitario(v.getPrecio() != null ? BigDecimal.valueOf(v.getPrecio()) : BigDecimal.ZERO);
                    det.setMontoDescuento(v.getDescuento() != null ? BigDecimal.valueOf(v.getDescuento()) : BigDecimal.ZERO);
                    det.setSubtotal(v.getSubtotal() != null ? BigDecimal.valueOf(v.getSubtotal()) : BigDecimal.ZERO);
                    detalles.add(det);
                }
            }
            factura.setFacturaDetalleList(detalles);

            Instancias.factura_db.create(factura);
            Instancias.factura_db.edit(factura);

            Util.mostrarMensaje_Tray("Factura N° " + numeroFactura + " generada exitosamente");
        } catch (Exception e) {
            Util.error(e, "Error al generar factura");
            return null;
        }
        return factura;
    }

    public String generarCodigoControl(Factura factura) {
        try {
            CodigoControl7 cc7 = new CodigoControl7();
            cc7.setNumeroAutorizacion(factura.getNumeroAutorizacion());
            cc7.setNumeroFactura(factura.getNumeroFactura().longValue());
            cc7.setNitci(factura.getNitCi());
            cc7.setFechaTransaccion(factura.getFechaEmision());
            cc7.setMonto(factura.getMontoTotal().multiply(BigDecimal.valueOf(100)).intValue());
            cc7.setLlaveDosificacion(factura.getLlaveDosificacion());
            return cc7.obtener();
        } catch (Exception e) {
            Util.error(e, "Error al generar código de control");
            return "";
        }
    }

    public String generarCUF(Empresa empresa, Factura factura) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            String nit = empresa.getNit() != null ? empresa.getNit().replaceAll("\\D", "") : "0";
            nit = String.format("%013d", Long.parseLong(nit));
            String nroFactura = String.format("%010d", factura.getNumeroFactura());
            String modalidad = Instancias.parametros_db.get("codigo_modalidad") != null
                ? Instancias.parametros_db.get("codigo_modalidad").getValor() : "1";
            String ambiente = Instancias.parametros_db.get("codigo_ambiente") != null
                ? Instancias.parametros_db.get("codigo_ambiente").getValor() : "2";
            String emision = factura.getFechaEmision() != null
                ? sdf.format(factura.getFechaEmision()) : sdf.format(new Date());
            String cufd = factura.getCufd() != null ? factura.getCufd() : "";
            String cufBase = nit + nroFactura + modalidad + ambiente + emision + cufd;
            StringBuilder cuf = new StringBuilder();
            for (int i = 0; i < cufBase.length() && cuf.length() < 40; i++) {
                char c = cufBase.charAt(i);
                if (Character.isLetterOrDigit(c)) {
                    cuf.append(c);
                }
            }
            while (cuf.length() < 40) {
                cuf.append('0');
            }
            return cuf.substring(0, 40).toUpperCase();
        } catch (Exception e) {
            Util.error(e, "Error al generar CUF");
            return "";
        }
    }

    public String generarQRData(Empresa empresa, Factura factura) {
        try {
            String nit = empresa.getNit() != null ? empresa.getNit() : "0";
            String cuf = factura.getCuf() != null ? factura.getCuf() : "";
            String nroFactura = factura.getNumeroFactura() != null
                ? factura.getNumeroFactura().toString() : "0";
            return "nit=" + nit
                + "&cuf=" + cuf
                + "&nroFactura=" + nroFactura
                + "&t=1";
        } catch (Exception e) {
            Util.error(e, "Error al generar QR");
            return "";
        }
    }
}
