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

public class TestRunnerItoIV {

    private static Servicios_Impuestos serv;

    public static void main(String[] args) {
        try {
            System.out.println("=== INICIALIZACION ===");
            System.out.println("Inicializando JPA...");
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

            // --- ETAPA I: CUIS ---
            System.out.println("\n=== ETAPA I: OBTENER CUIS ===");
            ejecutarEtapaI();

            // --- ETAPA II: SINCRONIZACION DE CATALOGOS ---
            System.out.println("\n=== ETAPA II: SINCRONIZAR CATALOGOS ===");
            ejecutarEtapaII();

            // --- ETAPA III: CUFD ---
            System.out.println("\n=== ETAPA III: OBTENER CUFD ===");
            ejecutarEtapaIII();

            // --- ETAPA IV: EMISION DE FACTURAS ---
            System.out.println("\n=== ETAPA IV: EMITIR FACTURAS ===");
            ejecutarEtapaIV(emf);

            System.out.println("\n=== TODAS LAS ETAPAS COMPLETADAS ===");
        } catch (Exception e) {
            System.err.println("FATAL: " + e.toString());
            e.printStackTrace();
        }
    }

    private static void ejecutarEtapaI() throws Exception {
        String[] puntos = {"1", "0"};
        for (String punto : puntos) {
            Parametros p = serv.get_Parametro("punto_venta", true);
            p.setValor(punto);
            Instancias.parametros_db.editar(p);
            Instancias.jp_parametros.refrescar();
            String cuis = serv.get_CUIS();
            System.out.println("  PuntoVenta=" + punto + " CUIS=" + (cuis.isEmpty() ? "ERROR" : cuis + " - OK"));
        }
        // Restaurar punto_venta=1
        Parametros p = serv.get_Parametro("punto_venta", true);
        p.setValor("1");
        Instancias.parametros_db.editar(p);
        Instancias.jp_parametros.refrescar();
    }

    private static void ejecutarEtapaII() throws Exception {
        String[] metodos = {
            "LISTADO TOTAL DE ACTIVIDADES",
            "FECHA HORA ACTUAL",
            "LISTADO TOTAL DE ACTIVIDADES DOCUMENTO SECTOR",
            "LISTADO TOTAL DE LEYENDAS DE FACTURAS",
            "LISTADO TOTAL DE MENSAJES DE SERVICIOS",
            "LISTADO TOTAL DE PRODUCTOS Y SERVICIOS",
            "LISTADO TOTAL DE EVENTOS SIGNIFICATIVOS",
            "LISTADO TOTAL DE MOTIVO DE ANULACION",
            "LISTADO TOTAL DE PAISES",
            "LISTADO TOTAL DE TIPOS DE DOCUMENTO DE IDENTIDAD",
            "LISTADO TOTAL DE TIPOS DE DOCUMENTO SECTOR",
            "LISTADO TOTAL DE TIPO EMISION",
            "LISTADO TOTAL DE TIPO HABITACION",
            "LISTADO TOTAL DE METODO DE PAGO",
            "LISTADO TOTAL DE TIPOS DE MONEDA",
            "LISTADO TOTAL DE TIPOS DE PUNTO DE VENTA",
            "LISTADO TOTAL DE TIPOS DE FACTURA",
            "LISTADO TOTAL DE UNIDAD DE MEDIDA"
        };
        int pv = serv.getPuntoVenta();
        serv.get_CUIS();
        for (String metodo : metodos) {
            int cont = serv.sincronizar(metodo, pv);
            System.out.println("  " + metodo + ": " + cont + " registros sincronizados");
        }
    }

    private static void ejecutarEtapaIII() throws Exception {
        int total = 100;
        int ok = 0;
        for (int j = 0; j < total; j++) {
            String cufd = serv.get_CUFD();
            if (!cufd.isEmpty()) {
                ok++;
            }
        }
        System.out.println("  Resumen: " + ok + "/" + total + " CUFD obtenidos correctamente");
    }

    private static void ejecutarEtapaIV(EntityManagerFactory emf) throws Exception {
        serv.get_CUIS();
        serv.get_CUFD();

        Parametros pact = serv.get_Parametro("actividad_economica", true);
        pact.setValor("4651100");
        Instancias.parametros_db.editar(pact);
        Parametros pprod = serv.get_Parametro("codigo_producto_sin", true);
        pprod.setValor("1001967");
        Instancias.parametros_db.editar(pprod);
        Parametros pmod = serv.get_Parametro("codigo_modalidad", true);
        pmod.setValor("2");
        Instancias.parametros_db.editar(pmod);
        Parametros pem = serv.get_Parametro("codigo_emision", true);
        pem.setValor("1");
        Instancias.parametros_db.editar(pem);
        Instancias.jp_parametros.refrescar();

        System.out.println("  Actividad=" + serv.getStrParam("actividad_economica")
            + " Producto=" + serv.getStrParam("codigo_producto_sin"));

        System.out.println("  Sincronizando data SIAT...");
        int pv = serv.getPuntoVenta();
        serv.syncActividadesDescripcion(pv);
        serv.syncActividadesDocSector(pv);
        serv.syncProductos(pv);

        Pedido pedidoTest = obtenerPedido(emf);

        int ok = 0, total = 10, maxOk = 1;
        System.out.println("  Emitiendo hasta " + total + " facturas (buscar 1 recepcion exitosa) ---");
        long t0 = System.currentTimeMillis();

        for (int j = 0; j < total && ok < maxOk; j++) {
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
            f.setCodigoMetodoPago(1);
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
            det.setFactura(f);
            f.setFacturaDetalleList(new java.util.ArrayList<>());
            f.getFacturaDetalleList().add(det);

            String cod = serv.emitirFactura(f);
            if (cod != null) {
                ok++;
            }
            System.out.println("  [" + (j+1) + "/" + total + "] "
                + (cod != null ? "OK cod=" + cod : "ERROR"));
        }

        long t1 = System.currentTimeMillis();
        System.out.println("  Resumen: " + ok + "/" + total + " correctos (" + (t1-t0)/1000 + "s)");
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
