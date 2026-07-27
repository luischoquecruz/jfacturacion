package impuestos.pruebas;

import impuestos.Servicios_Impuestos;
import impuestos.Servicios_Impuestos.ConfigPruebaIV;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import modulos.inicio.Instancias;
import modelo.control.FacturaJpaController;
import modelo.control.PedidoJpaController;
import modelo.control.impuestos.EmpresaJpaController;
import modelo.control.impuestos.ParametrosJpaController;
import recursos.Util;

public class BuscarDocSector2 {

    public static void main(String[] args) {
        try {
            System.out.println("Inicializando...");
            EntityManagerFactory emf = Persistence.createEntityManagerFactory("JSaunaPU");
            Instancias.parametros_db = new ParametrosJpaController(emf);
            Instancias.factura_db = new FacturaJpaController(emf);
            Instancias.pedidos_db = new PedidoJpaController(emf);
            Instancias.empresa_db = new EmpresaJpaController(emf);
            Instancias.jp_parametros = new modulos.facturacion.admin.JP_Parametros();

            Servicios_Impuestos serv = new Servicios_Impuestos();
            serv.crear_servicios();
            serv.cargar_configuracion();
            serv.get_CUIS();
            serv.get_CUFD();

            System.out.println("\n--- Actividades con documentoSector=2 ---");
            int pv = serv.getPuntoVenta();
            serv.syncActividadesDescripcion(pv);
            int n = serv.syncActividadesDocSector(pv);
            System.out.println("Total actividades sincronizadas: " + n);

            boolean found = false;
            for (impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto a : serv.getCachedActividades()) {
                if (a.getCodigoDocumentoSector() != null && a.getCodigoDocumentoSector() == 2) {
                    String desc = serv.getDescripcionActividad(a.getCodigoActividad());
                    System.out.println("  Actividad: " + a.getCodigoActividad() + " - " + (desc != null ? desc : ""));
                    found = true;
                }
            }
            if (!found) {
                System.out.println("  NO HAY ACTIVIDADES con documentoSector=2 para este NIT.");
            }

            System.out.println("\n--- Todas las actividades con su documentoSector ---");
            for (impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto a : serv.getCachedActividades()) {
                String desc = serv.getDescripcionActividad(a.getCodigoActividad());
                System.out.println("  Act=" + a.getCodigoActividad()
                    + " DS=" + a.getCodigoDocumentoSector()
                    + " " + (desc != null ? desc : ""));
            }

            System.out.println("\n--- Buscando actividad con DS=2 via buscarActividadParaSector ---");
            String act = serv.buscarActividadParaSector(2);
            System.out.println("  Resultado: " + (act.isEmpty() ? "NINGUNA" : act));

        } catch (Exception e) {
            System.err.println("ERROR: " + e.toString());
            e.printStackTrace();
        }
    }
}
