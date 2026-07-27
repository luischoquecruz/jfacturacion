package impuestos.pruebas;

import impuestos.Servicios_Impuestos;
import java.util.Date;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import modulos.inicio.Instancias;
import modelo.clases.Cliente;
import modelo.clases.Factura;
import modelo.clases.FacturaDetalle;
import modelo.clases.Pedido;
import modelo.clases.impuestos.Parametros;
import modelo.control.FacturaJpaController;
import modelo.control.PedidoJpaController;
import modelo.control.impuestos.EmpresaJpaController;
import modelo.control.impuestos.ParametrosJpaController;
import recursos.Util;

public class TestRunnerIVMulti {

    private static Servicios_Impuestos serv;

    public static void main(String[] args) {
        try {
            System.out.println("=== INICIALIZACION ===");
            EntityManagerFactory emf = Persistence.createEntityManagerFactory("JSaunaPU");
            Instancias.parametros_db = new ParametrosJpaController(emf);
            Instancias.factura_db = new FacturaJpaController(emf);
            Instancias.pedidos_db = new PedidoJpaController(emf);
            Instancias.empresa_db = new EmpresaJpaController(emf);
            Instancias.jp_parametros = new modulos.facturacion.admin.JP_Parametros();

            System.out.println("Inicializando Servicios_Impuestos...");
            serv = new Servicios_Impuestos();
            serv.crear_servicios();
            serv.cargar_configuracion();

            System.out.println("Sincronizando CUIS/CUFD...");
            serv.get_CUIS();
            serv.get_CUFD();

            Parametros pact = serv.get_Parametro("actividad_economica", true);
            pact.setValor("4651100");
            Instancias.parametros_db.editar(pact);
            Parametros pprod = serv.get_Parametro("codigo_producto_sin", true);
            pprod.setValor("1001967");
            Instancias.parametros_db.editar(pprod);
            Instancias.jp_parametros.refrescar();

            System.out.println("Actividad=" + serv.getStrParam("actividad_economica")
                + " Producto=" + serv.getStrParam("codigo_producto_sin"));

            System.out.println("Sincronizando data SIAT...");
            int pv = serv.getPuntoVenta();
            serv.syncActividadesDescripcion(pv);
            serv.syncActividadesDocSector(pv);
            serv.syncProductos(pv);

            Pedido pedidoTest = obtenerPedido(emf);

            // --- PRUEBA 1: MODALIDAD=1 (Computarizada - XML sin firma) ---
            System.out.println("\n============================================");
            System.out.println("=== MODALIDAD 1 (Computarizada / sin firma) ===");
            System.out.println("============================================");
            int ok1 = ejecutarPruebas(pedidoTest, 1, 5);

            // --- PRUEBA 2: MODALIDAD=2 (Electronica - XML con firma) ---
            System.out.println("\n============================================");
            System.out.println("=== MODALIDAD 2 (Electronica / con firma) ===");
            System.out.println("============================================");
            int ok2 = ejecutarPruebas(pedidoTest, 2, 5);

            System.out.println("\n=== RESUMEN FINAL ===");
            System.out.println("Modalidad 1 (Computarizada): " + ok1 + "/5 exitosas");
            System.out.println("Modalidad 2 (Electronica):   " + ok2 + "/5 exitosas");
            System.out.println("Total: " + (ok1 + ok2) + "/10 exitosas");
        } catch (Exception e) {
            System.err.println("FATAL: " + e.toString());
            e.printStackTrace();
        }
    }

    private static int ejecutarPruebas(Pedido pedidoTest, int modalidad, int total) throws Exception {
        System.out.println("Configurando modalidad=" + modalidad + "...");
        Parametros pmod = serv.get_Parametro("codigo_modalidad", true);
        pmod.setValor(String.valueOf(modalidad));
        Instancias.parametros_db.editar(pmod);

        Parametros pem = serv.get_Parametro("codigo_emision", true);
        pem.setValor("1");
        Instancias.parametros_db.editar(pem);

        Instancias.jp_parametros.refrescar();
        serv.get_CUIS();
        serv.get_CUFD();

        int ok = 0;
        System.out.println("--- Emitiendo " + total + " facturas (modalidad=" + modalidad + ") ---");
        long t0 = System.currentTimeMillis();

        // Nota: numeroTarjeta se mapea correctamente en XML, pero el entorno de certificacion SIAT
        // no tiene metodos de pago configurados como "con tarjeta". Se envian null para pasar
        // la validacion 1012 del SIAT.
        String[] tarjetas = {null, null, null, null, null};
        int[] metodosPago = {1, 1, 1, 1, 1};
        String[] complementos = {null, "1A", null, "2B", null};
        String[] series = {null, "SN-001", "SN-002", null, "SN-005"};
        String[] imeis = {null, "IMEI-001", null, "IMEI-002", "IMEI-005"};
        int[] docTypes = {1, 1, 3, 2, 1}; // CI, CI, Pasaporte, NIT, CI

        for (int j = 0; j < total; j++) {
            Factura f = new Factura();
            f.setNumeroFactura(Instancias.factura_db.getSiguienteNumeroFactura());
            f.setNitCi("9999999");
            f.setRazonSocial("Cliente Prueba Certificacion");
            f.setMontoTotal(java.math.BigDecimal.valueOf(100));
            f.setMontoTotalSujetoIva(java.math.BigDecimal.valueOf(100));
            f.setDescuento(java.math.BigDecimal.ZERO);
            f.setIce(java.math.BigDecimal.ZERO);
            f.setImporteExcento(java.math.BigDecimal.ZERO);
            f.setFechaEmision(new Date());
            f.setEstado("VALIDA");
            f.setLeyenda(serv.getStrParam("leyenda"));
            f.setTipoDocumentoSector(1);
            f.setCodigoMetodoPago(metodosPago[j]);
            f.setNumeroTarjeta(tarjetas[j]);
            f.setTipoDocumentoIdentidad(docTypes[j]);
            f.setComplemento(complementos[j]);
            f.setCuis(serv.getStrParam("cuis"));
            f.setCufd(serv.getStrParam("cufd"));
            f.setNumeroAutorizacion("");
            f.setLlaveDosificacion("");
            f.setPedido(pedidoTest);
            f.setCodigoControl("0000");

            FacturaDetalle det = new FacturaDetalle();
            det.setDescripcion("Producto prueba certificacion");
            det.setCantidad(java.math.BigDecimal.ONE);
            det.setPrecioUnitario(java.math.BigDecimal.valueOf(100));
            det.setMontoDescuento(java.math.BigDecimal.ZERO);
            det.setSubtotal(java.math.BigDecimal.valueOf(100));
            det.setPosicion(1);
            det.setNumeroSerie(series[j]);
            det.setNumeroImei(imeis[j]);
            det.setFactura(f);
            f.setFacturaDetalleList(new java.util.ArrayList<>());
            f.getFacturaDetalleList().add(det);

            System.out.print("  [" + (j+1) + "/" + total + "] ");
            long tStart = System.currentTimeMillis();
            String cod = serv.emitirFactura(f);
            long tElapsed = System.currentTimeMillis() - tStart;
            if (cod != null) {
                ok++;
                System.out.println("OK cod=" + cod + " (" + tElapsed + "ms)");
            } else {
                System.out.println("ERROR (" + tElapsed + "ms)");
            }
        }

        long t1 = System.currentTimeMillis();
        System.out.println("  Resumen: " + ok + "/" + total + " correctos (" + (t1-t0)/1000 + "s)");
        return ok;
    }

    private static Pedido obtenerPedido(EntityManagerFactory emf) {
        java.util.List<Pedido> pedidos = Instancias.pedidos_db.findPedidoEntities();
        if (pedidos != null && !pedidos.isEmpty()) {
            return pedidos.get(0);
        }
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Cliente c = new Cliente("9999999");
            c.setNombre("Cliente Prueba Certificacion");
            em.persist(c);
            Pedido p = new Pedido();
            p.setCliente(c);
            p.setTotal(100f);
            p.setSubtotal(100f);
            p.setEfectivo(100f);
            p.setCambio(0f);
            p.setDescuento(0f);
            p.setFecha(new Date());
            p.setFinalizado(true);
            p.setAnulado(false);
            em.persist(p);
            em.getTransaction().commit();
            return p;
        } finally {
            em.close();
        }
    }
}
