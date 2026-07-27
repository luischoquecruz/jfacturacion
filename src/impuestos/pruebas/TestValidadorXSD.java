package impuestos.pruebas;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

public class TestValidadorXSD {

    private static final String XML_DIR = "CompraVentaXML";

    public static void main(String[] args) throws Exception {
        System.out.println("=== VALIDADOR DE XML CONTRA XSDs OFICIALES SIAT ===\n");

        String[] archivos = {
            "facturaElectronicaCompraVenta.xml",
            "facturaComputarizadaCompraVenta.xml"
        };

        int[] modalidades = {1, 2};

        for (int i = 0; i < archivos.length; i++) {
            File f = new File(XML_DIR, archivos[i]);
            if (!f.exists()) {
                System.out.println("SKIP: " + archivos[i] + " no encontrado");
                continue;
            }

            String xml = new String(Files.readAllBytes(f.toPath()));
            int modalidad = modalidades[i];
            System.out.println("--- Validando: " + archivos[i]
                + " (modalidad=" + modalidad + ") ---");

            SiatXmlValidator.Resultado r = SiatXmlValidator.validar(xml, 1, modalidad);

            if (r.valido) {
                System.out.println("  OK: XML valido contra XSD\n");
            } else {
                System.out.println("  ERRORES (" + r.errores.size() + "):");
                for (String err : r.errores) {
                    System.out.println("    - " + err);
                }
                System.out.println();
            }
        }
    }
}
