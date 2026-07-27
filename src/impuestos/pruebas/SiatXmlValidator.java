package impuestos.pruebas;

import java.io.File;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.xml.sax.SAXException;

public class SiatXmlValidator {

    private static final String XSD_DIR;

    static {
        String base = new File(".").getAbsolutePath();
        File xsdDir = new File(base, "siat_xsd");
        if (!xsdDir.exists()) {
            xsdDir = new File(base, "../siat_xsd");
        }
        XSD_DIR = xsdDir.getAbsolutePath();
    }

    public static class Resultado {
        public final boolean valido;
        public final List<String> errores;

        public Resultado(boolean valido, List<String> errores) {
            this.valido = valido;
            this.errores = errores;
        }
    }

    public static Resultado validar(String xml, int codigoDocumentoSector, int modalidad) {
        boolean electronica = (modalidad == 1);
        List<String> errores = new ArrayList<>();

        try {
            String xsdFile;
            if (codigoDocumentoSector == 1) {
                String pref = electronica ? "facturaElectronica" : "facturaComputarizada";
                xsdFile = XSD_DIR + File.separator + pref + "CompraVenta.xsd";
            } else {
                return new Resultado(false, java.util.Arrays.asList(
                    "Sector " + codigoDocumentoSector + " no implementado aun"));
            }

            File xsd = new File(xsdFile);
            if (!xsd.exists()) {
                return new Resultado(false, java.util.Arrays.asList(
                    "XSD no encontrado: " + xsdFile));
            }

            SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);

            Source[] sources;
            if (electronica) {
                File sigXsd = new File(XSD_DIR, "SignatureSchema.xsd");
                if (!sigXsd.exists()) {
                    return new Resultado(false, java.util.Arrays.asList(
                        "SignatureSchema.xsd no encontrado"));
                }
                sources = new Source[]{
                    new StreamSource(sigXsd),
                    new StreamSource(xsd)
                };
            } else {
                sources = new Source[]{new StreamSource(xsd)};
            }

            Schema schema = sf.newSchema(sources);
            Validator validator = schema.newValidator();
            validator.validate(new StreamSource(new StringReader(xml)));

            return new Resultado(true, errores);

        } catch (SAXException e) {
            errores.add(e.getMessage());
            Throwable cause = e.getCause();
            while (cause != null) {
                errores.add("  -> " + cause.getMessage());
                cause = cause.getCause();
            }
            return new Resultado(false, errores);
        } catch (Exception e) {
            errores.add(e.getClass().getSimpleName() + ": " + e.getMessage());
            return new Resultado(false, errores);
        }
    }
}
