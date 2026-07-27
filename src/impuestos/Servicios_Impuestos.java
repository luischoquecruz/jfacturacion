package impuestos;

import impuestos.soap.codigos.MensajeServicio;
import impuestos.soap.codigos.ObjectFactory;
import impuestos.soap.codigos.RespuestaCufd;
import impuestos.soap.codigos.RespuestaCuis;
import impuestos.soap.codigos.ServicioFacturacionCodigos;
import impuestos.soap.codigos.ServicioFacturacionCodigos_Service;
import impuestos.soap.codigos.SolicitudCufd;
import impuestos.soap.codigos.SolicitudCuis;
import impuestos.soap.compraventa.RespuestaRecepcion;
import impuestos.soap.compraventa.ServicioFacturacion;
import impuestos.soap.compraventa.ServicioFacturacion_Service;
import impuestos.soap.compraventa.SolicitudAnulacion;
import impuestos.soap.compraventa.SolicitudRecepcionFactura;
import impuestos.soap.compraventa.SolicitudRecepcionMasiva;
import impuestos.soap.compraventa.SolicitudRecepcionPaquete;
import impuestos.soap.compraventa.SolicitudReversionAnulacion;
import impuestos.soap.compraventa.SolicitudValidacionRecepcion;
import impuestos.soap.compraventa.SolicitudVerificacionEstado;
import impuestos.soap.operaciones.PuntosVentasDto;
import impuestos.soap.operaciones.RespuestaConsultaPuntoVenta;
import impuestos.soap.operaciones.RespuestaListaEventos;
import impuestos.soap.operaciones.RespuestaRegistroPuntoVenta;
import impuestos.soap.operaciones.ServicioFacturacionOperaciones;
import impuestos.soap.operaciones.ServicioFacturacionOperaciones_Service;
import impuestos.soap.operaciones.SolicitudConsultaPuntoVenta;
import impuestos.soap.operaciones.SolicitudEventoSignificativo;
import impuestos.soap.operaciones.SolicitudRegistroPuntoVenta;
import impuestos.soap.sincronizacion.ServicioFacturacionSincronizacion;
import impuestos.soap.sincronizacion.ServicioFacturacionSincronizacion_Service;
import impuestos.soap.sincronizacion.SolicitudSincronizacion;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.Unmarshaller;
import javax.swing.SwingWorker;
import javax.swing.table.TableModel;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.namespace.QName;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.ws.BindingProvider;
import javax.xml.ws.Dispatch;
import javax.xml.ws.Service;
import javax.xml.ws.Service.Mode;
import javax.xml.ws.handler.MessageContext;
import modelo.clases.Factura;
import modelo.clases.impuestos.Parametros;
import modulos.inicio.Instancias;
import recursos.Util;

public final class Servicios_Impuestos {

    ServicioFacturacionCodigos codigos_servicio;
    ServicioFacturacionSincronizacion sincro_servicios;
    ServicioFacturacionOperaciones oper_servicios;
    ServicioFacturacion fact_servicios;
    Dispatch<Source> dispatchHidrocarburos;

    List<Parametros> parametros;
    Long NIT = Long.valueOf(Instancias.empresa_db.getEmpresa().getNit());

    // Cached sync data for dynamic Etapa IV dialog
    private java.util.List<impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto> cachedActividades = new java.util.ArrayList<>();
    private java.util.List<impuestos.soap.sincronizacion.ActividadesDto> cachedActividadesDesc = new java.util.ArrayList<>();
    private java.util.List<impuestos.soap.sincronizacion.ProductosDto> cachedProductos = new java.util.ArrayList<>();

    public Servicios_Impuestos() {
    }

    public void iniciar() {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    parametros = Instancias.parametros_db.listar();
                    crear_servicios();
                    cargar_configuracion();
                    prueba_comunicacion();
                } catch (Exception e) {
                    Util.error(e, "Error al iniciar los servicios de impuestos...");
                }
                return null;
            }
        };
        tarea.execute();
    }

    public void crear_servicios() {
        try {
            ServicioFacturacionCodigos_Service sc = new ServicioFacturacionCodigos_Service();
            this.codigos_servicio = sc.getServicioFacturacionCodigosPort();

            ServicioFacturacionSincronizacion_Service ss = new ServicioFacturacionSincronizacion_Service();
            this.sincro_servicios = ss.getServicioFacturacionSincronizacionPort();

            ServicioFacturacionOperaciones_Service so = new ServicioFacturacionOperaciones_Service();
            this.oper_servicios = so.getServicioFacturacionOperacionesPort();

            ServicioFacturacion_Service sf = new ServicioFacturacion_Service();
            this.fact_servicios = sf.getServicioFacturacionPort();
            setApiKeyHeaders();
        } catch (Exception e) {
            Util.error(e, "Error al crear los servicios...");
        }
    }

    private void setApiKeyHeaders() {
        try {
            if (parametros == null) {
                parametros = Instancias.parametros_db.listar();
            }
            Map<String, List<String>> headers = new HashMap<>();
            String token = "TokenApi " + get_Parametro("api_key", false).getValor();
            headers.put("apikey", Arrays.asList(token));
            headers.put("ApiKey", Arrays.asList(token));
            for (Object svc : new Object[]{codigos_servicio, sincro_servicios, oper_servicios, fact_servicios, dispatchHidrocarburos}) {
                if (svc != null) {
                    BindingProvider bp = (BindingProvider) svc;
                    bp.getRequestContext().put(MessageContext.HTTP_REQUEST_HEADERS, headers);
                }
            }
        } catch (Exception e) {
            Util.error(e, "Error al configurar API Key headers");
        }
    }

    public void cargar_configuracion() {
        setApiKeyHeaders();
    }

    private Dispatch<Source> getHidrocarburosDispatch() {
        if (dispatchHidrocarburos == null) {
            try {
                URL wsdl = new URL("https://pilotosiatservicios.impuestos.gob.bo/v2/ServicioFacturacionHidrocarburos?wsdl");
                QName svcQName = new QName("https://siat.impuestos.gob.bo/ServicioFacturacionHidrocarburos", "ServicioFacturacion");
                QName portQName = new QName("https://siat.impuestos.gob.bo/ServicioFacturacionHidrocarburos", "ServicioFacturacionPort");
                Service svc = Service.create(wsdl, svcQName);
                dispatchHidrocarburos = svc.createDispatch(portQName, Source.class, Mode.PAYLOAD);
                Map<String, List<String>> headers = new HashMap<>();
                headers.put("apikey", Arrays.asList("TokenApi " + getStrParam("api_key")));
                dispatchHidrocarburos.getRequestContext().put(MessageContext.HTTP_REQUEST_HEADERS, headers);
            } catch (Exception e) {
                Util.error(e, "Error al crear dispatch hidrocarburos");
            }
        }
        return dispatchHidrocarburos;
    }

    private InputStream sourceToInputStream(Source src) throws Exception {
        if (src instanceof javax.xml.transform.stream.StreamSource) {
            javax.xml.transform.stream.StreamSource ss = (javax.xml.transform.stream.StreamSource) src;
            if (ss.getInputStream() != null) {
                return ss.getInputStream();
            }
            if (ss.getReader() != null) {
                java.io.StringWriter sw = new java.io.StringWriter();
                char[] buf = new char[4096];
                int n;
                while ((n = ss.getReader().read(buf)) > 0) {
                    sw.write(buf, 0, n);
                }
                return new java.io.ByteArrayInputStream(sw.toString().getBytes(StandardCharsets.UTF_8));
            }
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer t = tf.newTransformer();
        t.transform(src, new StreamResult(baos));
        return new java.io.ByteArrayInputStream(baos.toByteArray());
    }

    private <T, R> R invokeYPFB(String opName, T request, Class<R> responseClass, Class<?>... extraClasses) {
        try {
            java.util.ArrayList<Class<?>> types = new java.util.ArrayList<>();
            types.add(request.getClass());
            types.add(responseClass);
            for (Class<?> c : extraClasses) {
                types.add(c);
            }
            JAXBContext ctx = JAXBContext.newInstance(types.toArray(new Class<?>[0]));

            QName opQName = new QName("https://siat.impuestos.gob.bo/", opName);
            JAXBElement<T> reqElem = new JAXBElement<>(opQName, (Class<T>) request.getClass(), request);

            java.io.StringWriter sw = new java.io.StringWriter();
            ctx.createMarshaller().marshal(reqElem, sw);
            Source respSrc = getHidrocarburosDispatch().invoke(new StreamSource(new StringReader(sw.toString())));

            org.w3c.dom.Document respDoc = javax.xml.parsers.DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder().parse(sourceToInputStream(respSrc));

            org.w3c.dom.NodeList children = respDoc.getDocumentElement().getChildNodes();
            Unmarshaller u = ctx.createUnmarshaller();
            for (int i = 0; i < children.getLength(); i++) {
                org.w3c.dom.Node child = children.item(i);
                if (child.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                    JAXBElement<R> respElem = u.unmarshal(child, responseClass);
                    return respElem.getValue();
                }
            }
        } catch (Exception e) {
            Util.error(e, "Error en " + opName + " (YPFB)");
        }
        return null;
    }

    private boolean tienePuntoVenta1() {
        return getPuntoVenta() == 1;
    }

    private int getIntParam(String id) {
        Parametros p = get_ParametroCreado(id);
        if (p != null && p.getValor() != null && !p.getValor().isEmpty()) {
            return Integer.parseInt(p.getValor());
        }
        return 0;
    }

    public String getStrParam(String id) {
        Parametros p = get_ParametroCreado(id);
        return p != null ? p.getValor() : "";
    }

    public int getPuntoVenta() {
        Parametros p = get_ParametroCreado("punto_venta");
        if (p != null && p.getValor() != null && !p.getValor().isEmpty()) {
            return Integer.parseInt(p.getValor());
        }
        return 0;
    }

    private Parametros get_ParametroCreado(String id) {
        Parametros p = get_Parametro(id, true);
        if (p == null) {
            p = get_Parametro(id, false);
        }
        if (p == null) {
            p = crearParametroDefault(id);
        } else if (p.getValor() == null || p.getValor().isEmpty()) {
            String defaultVal = defaultParametro(id);
            if (defaultVal != null && !defaultVal.isEmpty()) {
                p.setValor(defaultVal);
                try {
                    Instancias.parametros_db.editar(p);
                } catch (Exception e) {
                    Util.error(e, "Error al actualizar parametro: " + id);
                }
            }
        }
        return p;
    }

    private String defaultParametro(String id) {
        switch (id) {
            case "codigo_ambiente":
                return "2";
            case "codigo_emision":
                return "1";
            case "codigo_modalidad":
                return "2";
            case "codigo_sucursal":
                return "0";
            case "punto_venta":
                return "0";
            case "codigo_documento_sector":
                return "1";
            case "tipo_factura_documento":
                return "1";
            case "codigo_producto_sin":
                return "49111";
            case "actividad_economica":
                return "7420200";
            default:
                return null;
        }
    }

    private Parametros crearParametroDefault(String id) {
        String valor = "";
        switch (id) {
            case "codigo_ambiente":
                valor = "2";
                break;
            case "codigo_emision":
                valor = "1";
                break;
            case "codigo_modalidad":
                valor = "2";
                break;
            case "codigo_sucursal":
                valor = "0";
                break;
            case "punto_venta":
                valor = "0";
                break;
            case "codigo_documento_sector":
                valor = "1";
                break;
            case "tipo_factura_documento":
                valor = "1";
                break;
            case "codigo_producto_sin":
                valor = "49111";
                break;
            case "actividad_economica":
                valor = "7420200";
                break;
            case "cuis":
            case "cufd":
            case "api_key":
            case "nit":
            case "codigo_sistema":
            case "certificado_p12":
            case "certificado_password":
            case "numero_autorizacion":
            case "llave_dosificacion":
                valor = "";
                break;
            default:
                return null;
        }
        try {
            Parametros np = new Parametros(id);
            np.setValor(valor);
            np.setDescripcion("Creado automaticamente");
            Instancias.parametros_db.create(np);
            if (parametros == null) {
                parametros = new java.util.ArrayList<>();
            }
            parametros.add(np);
            return np;
        } catch (Exception e) {
            Util.error(e, "Error al crear parametro por defecto: " + id);
            return null;
        }
    }

    public Parametros get_Parametro(String id, boolean directo_db) {
        Parametros ret = null;
        if (directo_db) {
            ret = Instancias.parametros_db.findParametros(id);
        } else {
            try {
                for (Parametros p : parametros) {
                    if (p.getId().equalsIgnoreCase(id)) {
                        return p;
                    }
                }
            } catch (Exception e) {
                Util.error(e, "Error al obtener el parametro del SIN");
            }
        }
        return ret;
    }

    public boolean prueba_comunicacion() {
        boolean ret = false;
        try {
            for (impuestos.soap.codigos.MensajeServicio s : codigos_servicio.verificarComunicacion().getMensajesList()) {
                Util.log("msg comunicacion codigos:" + s.getCodigo() + "-" + s.getDescripcion());
                ret = s.getCodigo().compareTo(926) == 0;
            }
            for (impuestos.soap.sincronizacion.MensajeServicio s : sincro_servicios.verificarComunicacion().getMensajesList()) {
                Util.log("msg comunicacion sincro:" + s.getCodigo() + "-" + s.getDescripcion());
            }
            for (impuestos.soap.operaciones.MensajeServicio s : oper_servicios.verificarComunicacion().getMensajesList()) {
                Util.log("msg comunicacion operaciones:" + s.getCodigo() + "-" + s.getDescripcion());
            }
            for (impuestos.soap.compraventa.MensajeServicio s : fact_servicios.verificarComunicacion().getMensajesList()) {
                Util.log("msg comunicacion compraventa:" + s.getCodigo() + "-" + s.getDescripcion());
            }
        } catch (Exception e) {
            Util.error(e, "Error al verificar la comunicacion");
        }
        return ret;
    }

    // --- CUIS ---
    public String get_CUIS() {
        String ret = "";

        try {

            ObjectFactory factory = new ObjectFactory();
            SolicitudCuis cuis = factory.createSolicitudCuis();
            cuis.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            cuis.setCodigoModalidad(getIntParam("codigo_modalidad"));
            cuis.setCodigoSistema(getStrParam("codigo_sistema"));
            cuis.setCodigoSucursal(getIntParam("codigo_sucursal"));
            cuis.setNit(NIT);
            if (tienePuntoVenta1()) {
                cuis.setCodigoPuntoVenta(factory.createSolicitudCuisCodigoPuntoVenta(getPuntoVenta()));
            }

            RespuestaCuis resp = codigos_servicio.cuis(cuis);
            for (MensajeServicio s : resp.getMensajesList()) {
                Util.log("msg cuis: " + s.getDescripcion());
            }
            ret = resp.getCodigo();
            Parametros p_cuis = get_Parametro("cuis", false);
            p_cuis.setValor(ret);
            if (resp.getFechaVigencia() != null) {
                p_cuis.setVigencia(resp.getFechaVigencia().toGregorianCalendar().getTime());
            }
            Instancias.parametros_db.editar(p_cuis);
            Instancias.jp_parametros.refrescar();
//            Util.mostrarMensaje_Tray("CUIS: " + ret);
        } catch (Exception e) {
            Util.error(e, "Error al obtener CUIS");
        }
        return ret;
    }

    // --- Verificar vigencia CUIS ---
    public String verificarVigenciaCUIS() {
        try {
            Parametros p_cuis = get_Parametro("cuis", false);
            if (p_cuis != null && p_cuis.getVigencia() != null && p_cuis.getVigencia().after(Util.get_Fecha_Server())) {
                Util.log("CUIS vigente: " + p_cuis.getValor());
                return p_cuis.getValor();
            }
            Util.log("CUIS expirado o no encontrado, obteniendo nuevo...");
            return get_CUIS();
        } catch (Exception e) {
            Util.error(e, "Error al verificar vigencia CUIS");
            return "";
        }
    }

    // --- CUFD ---
    public String get_CUFD() {
        String ret = "";
        try {
            ObjectFactory factory = new ObjectFactory();
            SolicitudCufd cufd = factory.createSolicitudCufd();
            cufd.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            cufd.setCodigoModalidad(getIntParam("codigo_modalidad"));
            cufd.setCodigoSistema(getStrParam("codigo_sistema"));
            cufd.setCodigoSucursal(getIntParam("codigo_sucursal"));
            Parametros p_cuis = get_Parametro("cuis", false);
            if (p_cuis.getVigencia().before(Util.get_Fecha_Server())) {
                cufd.setCuis(getStrParam("cuis"));
            } else {
                cufd.setCuis(get_CUIS());
            }
            cufd.setNit(NIT);
            if (tienePuntoVenta1()) {
                cufd.setCodigoPuntoVenta(factory.createSolicitudCufdCodigoPuntoVenta(getPuntoVenta()));
            }

            RespuestaCufd resp = codigos_servicio.cufd(cufd);
            for (MensajeServicio s : resp.getMensajesList()) {
                Util.log("msg cufd: " + s.getDescripcion());
            }
            ret = resp.getCodigo();
            Parametros p_cufd = get_Parametro("cufd", false);
            p_cufd.setValor(ret);
            for (MensajeServicio s : resp.getMensajesList()) {
//                Util.log("msg cufd: " + s.getDescripcion());
                p_cufd.setDescripcion(s.getDescripcion() != null ? s.getDescripcion() : "");
            }
            if (resp.getFechaVigencia() != null) {
                p_cufd.setVigencia(resp.getFechaVigencia().toGregorianCalendar().getTime());
            }
            Instancias.parametros_db.editar(p_cufd);
            // Guardar código de control del CUFD (necesario para generar CUF)
            if (resp.getCodigoControl() != null) {
                Parametros p_cc = get_Parametro("cufd_control", false);
                p_cc.setValor(resp.getCodigoControl());
                Instancias.parametros_db.editar(p_cc);
            }
            Instancias.jp_parametros.refrescar();
//            Util.mostrarMensaje_Tray("CUFD: " + ret);
        } catch (Exception e) {
            Util.error(e, "Error al obtener CUFD");
        }
        return ret;
    }

    // --- Sincronizacion ---
    public int sincronizar(String metodo, int puntoVenta) {
        int ok = 0;
        try {
            impuestos.soap.sincronizacion.ObjectFactory factory = new impuestos.soap.sincronizacion.ObjectFactory();
            SolicitudSincronizacion s = factory.createSolicitudSincronizacion();
            s.setCuis(getStrParam("cuis"));
            s.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            s.setCodigoSistema(getStrParam("codigo_sistema"));
            s.setCodigoSucursal(getIntParam("codigo_sucursal"));
            s.setNit(NIT);

            if (puntoVenta > 0) {
                s.setCodigoPuntoVenta(factory.createSolicitudSincronizacionCodigoPuntoVenta(puntoVenta));
            }

            Util.log("--- Sincronizar: " + metodo + " ---");
            Util.log("  CUIS=" + getStrParam("cuis") + " ambiente=" + getIntParam("codigo_ambiente")
                    + " sistema=" + getStrParam("codigo_sistema") + " sucursal=" + getIntParam("codigo_sucursal")
                    + " NIT=" + NIT + " puntoVenta=" + puntoVenta);

            impuestos.soap.sincronizacion.RespuestaConfiguracion resp = null;

            switch (metodo) {
                case "LISTADO TOTAL DE ACTIVIDADES":
                    resp = sincro_servicios.sincronizarActividades(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaActividades) resp).getListaActividades() != null ? 1 : 0;
                    if (ok > 0) {
                        int cnt = 0;
                        for (impuestos.soap.sincronizacion.ActividadesDto act
                                : ((impuestos.soap.sincronizacion.RespuestaListaActividades) resp).getListaActividades()) {
                            Util.log("  Actividad: " + act.getCodigoCaeb() + " - " + act.getDescripcion());
                            if (++cnt >= 100) {
                                Util.log("  ... y mas actividades (limitado a 100)");
                                break;
                            }
                        }
                    }
                    break;
                case "FECHA HORA ACTUAL":
                    resp = sincro_servicios.sincronizarFechaHora(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaFechaHora) resp).getFechaHora() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE ACTIVIDADES DOCUMENTO SECTOR":
                    resp = sincro_servicios.sincronizarListaActividadesDocumentoSector(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaActividadesDocumentoSector) resp).getListaActividadesDocumentoSector() != null ? 1 : 0;
                    if (ok > 0) {
                        for (impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto act
                                : ((impuestos.soap.sincronizacion.RespuestaListaActividadesDocumentoSector) resp).getListaActividadesDocumentoSector()) {
                            Util.log("  Actividad: " + act.getCodigoActividad() + " (docSector=" + act.getCodigoDocumentoSector() + ")");
                        }
                    }
                    break;
                case "LISTADO TOTAL DE LEYENDAS DE FACTURAS":
                    resp = sincro_servicios.sincronizarListaLeyendasFactura(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricasLeyendas) resp).getListaLeyendas() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE MENSAJES DE SERVICIOS":
                    resp = sincro_servicios.sincronizarListaMensajesServicios(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE PRODUCTOS Y SERVICIOS":
                    resp = sincro_servicios.sincronizarListaProductosServicios(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaProductos) resp).getListaCodigos() != null ? 1 : 0;
                    if (ok > 0) {
                        for (impuestos.soap.sincronizacion.ProductosDto prod
                                : ((impuestos.soap.sincronizacion.RespuestaListaProductos) resp).getListaCodigos()) {
                            if (prod.getCodigoActividad() != null) {
                                Util.log("  Producto: act=" + prod.getCodigoActividad() + " cod=" + prod.getCodigoProducto() + " - " + prod.getDescripcionProducto());
                            }
                        }
                    }
                    break;
                case "LISTADO TOTAL DE EVENTOS SIGNIFICATIVOS":
                    resp = sincro_servicios.sincronizarParametricaEventosSignificativos(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE MOTIVO DE ANULACIÓN":
                    resp = sincro_servicios.sincronizarParametricaMotivoAnulacion(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE PAÍSES":
                    resp = sincro_servicios.sincronizarParametricaPaisOrigen(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE TIPOS DE DOCUMENTO DE IDENTIDAD":
                    resp = sincro_servicios.sincronizarParametricaTipoDocumentoIdentidad(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE TIPOS DE DOCUMENTO SECTOR":
                    resp = sincro_servicios.sincronizarParametricaTipoDocumentoSector(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE TIPO EMISIÓN":
                    resp = sincro_servicios.sincronizarParametricaTipoEmision(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE TIPO HABITACIÓN":
                    resp = sincro_servicios.sincronizarParametricaTipoHabitacion(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE MÉTODO DE PAGO":
                    resp = sincro_servicios.sincronizarParametricaTipoMetodoPago(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE TIPOS DE MONEDA":
                    resp = sincro_servicios.sincronizarParametricaTipoMoneda(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE TIPOS DE PUNTO DE VENTA":
                    resp = sincro_servicios.sincronizarParametricaTipoPuntoVenta(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE TIPOS DE FACTURA":
                    resp = sincro_servicios.sincronizarParametricaTiposFactura(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
                case "LISTADO TOTAL DE UNIDAD DE MEDIDA":
                    resp = sincro_servicios.sincronizarParametricaUnidadMedida(s);
                    ok = ((impuestos.soap.sincronizacion.RespuestaListaParametricas) resp).getListaCodigos() != null ? 1 : 0;
                    break;
            }

            if (resp != null) {
                StringBuilder sb = new StringBuilder();
                sb.append("  ").append(metodo).append(": ").append(ok == 1 ? "OK" : "FALLO");
                if (resp.isTransaccion() != null) {
                    sb.append(" transaccion=").append(resp.isTransaccion());
                }
                Util.log(sb.toString());
                for (impuestos.soap.sincronizacion.MensajeServicio m : resp.getMensajesList()) {
                    Util.log("    msg " + m.getCodigo() + " - " + m.getDescripcion());
                }
            }
        } catch (Exception e) {
            Util.log("Error sincronizar " + metodo + ": " + e.getMessage());
        }
        return ok;
    }

    // --- Generación CUF según algoritmo SIAT oficial ---
    private String generarCUF(Factura f) {
        try {
            String nit = String.format("%013d", NIT);
            java.util.Date fe = f.getFechaEmision() != null ? f.getFechaEmision() : new java.util.Date();
            String fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmssSSS").format(fe);
            String sucursal = String.format("%04d", getIntParam("codigo_sucursal"));
            String modalidad = String.valueOf(getIntParam("codigo_modalidad"));
            String tipoEmision = String.valueOf(getIntParam("codigo_emision"));
            String tipoFactura = String.valueOf(getIntParam("tipo_factura_documento"));
            String docSector = String.format("%02d", f.getTipoDocumentoSector() != null ? f.getTipoDocumentoSector() : 1);
            String nroFactura = String.format("%010d", f.getNumeroFactura());
            int pv = tienePuntoVenta1() ? getPuntoVenta() : 0;
            String puntoVenta = String.format("%04d", pv);

            String cadena = nit + fecha + sucursal + modalidad + tipoEmision + tipoFactura + docSector + nroFactura + puntoVenta;
            int modulo11 = calcularModulo11(cadena);
            String cadenaCheck = cadena + modulo11;
            String base16 = new java.math.BigInteger(cadenaCheck, 10).toString(16).toUpperCase();
            String codigoControl = getStrParam("cufd_control");
            Util.log("CUF debug: nit=" + nit + " fecha=" + fecha + " suc=" + sucursal + " mod=" + modalidad + " em=" + tipoEmision + " tf=" + tipoFactura + " ds=" + docSector + " nf=" + nroFactura + " pv=" + puntoVenta);
            Util.log("CUF debug: cadena=" + cadena + " m11=" + modulo11 + " base16=" + base16 + " ctrl=" + codigoControl);
            return base16 + codigoControl;
        } catch (Exception e) {
            Util.error(e, "Error generando CUF");
            return "";
        }
    }

    private int calcularModulo11(String cadena) {
        int suma = 0, peso = 2;
        for (int i = cadena.length() - 1; i >= 0; i--) {
            suma += (cadena.charAt(i) - '0') * peso;
            if (++peso > 9) {
                peso = 2;
            }
        }
        int digito = suma % 11;
        if (digito == 10) {
            return 1;
        }
        if (digito == 11) {
            return 0;
        }
        return digito;
    }

    // --- Emisión de Factura (Etapa IV) ---
    public String emitirFactura(Factura factura) {
        try {
            String cuf = generarCUF(factura);
            factura.setCuf(cuf);
            Util.log("emitirFactura: CUF recalculado=" + cuf);
            String xmlFactura = generarXMLFactura(factura);
            Util.log("XML: " + xmlFactura);

            int modalidad = getIntParam("codigo_modalidad");
            if (modalidad == 1) {
                // Solo Electronica requiere firma digital
                String certPath = getStrParam("certificado_p12");
                String certPass = getStrParam("certificado_password");
                if (!certPath.isEmpty() && !certPass.isEmpty()) {
                    xmlFactura = firmarXML(xmlFactura, certPath, certPass);
                    Util.log("XML firmado con certificado configurado");
                } else {
                    java.io.File jksFile = new java.io.File(System.getProperty("java.io.tmpdir") + "/opencode/siat-test2.jks");
                    if (!jksFile.exists()) {
                        jksFile = new java.io.File("siat-test2.jks");
                    }
                    if (jksFile.exists()) {
                        certPath = jksFile.getAbsolutePath();
                        certPass = "changeit";
                        xmlFactura = firmarXML(xmlFactura, certPath, certPass);
                        Util.log("XML firmado con JKS legacy: " + certPath);
                    } else {
                        xmlFactura = firmarXMLGenerado(xmlFactura);
                        Util.log("XML firmado con certificado auto-generado");
                    }
                }
                Util.log("XML firmado: " + xmlFactura);
            } else {
                Util.log("Modalidad 2 (Computarizada): XML sin firma");
            }
            byte[] xmlBytes = xmlFactura.getBytes(StandardCharsets.UTF_8);

            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            try (java.util.zip.GZIPOutputStream gz = new java.util.zip.GZIPOutputStream(baos)) {
                gz.write(xmlBytes);
            }
            byte[] compressed = baos.toByteArray();

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(compressed);
            StringBuilder hexHash = new StringBuilder();
            for (byte b : hash) {
                hexHash.append(String.format("%02X", b));
            }

            String fechaEnvio = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS").format(new Date());

            int docSector = factura.getTipoDocumentoSector() != null ? factura.getTipoDocumentoSector() : 1;
            int codigoEmision = getIntParam("codigo_emision");

            impuestos.soap.compraventa.ObjectFactory cvf = new impuestos.soap.compraventa.ObjectFactory();
            SolicitudRecepcionFactura sol = cvf.createSolicitudRecepcionFactura();
            sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            sol.setCodigoDocumentoSector(docSector);
            sol.setCodigoEmision(codigoEmision);
            sol.setCodigoModalidad(getIntParam("codigo_modalidad"));
            sol.setCodigoPuntoVenta(tienePuntoVenta1() ? getPuntoVenta() : null);
            sol.setCodigoSistema(getStrParam("codigo_sistema"));
            sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
            sol.setCufd(getStrParam("cufd"));
            sol.setCuis(getStrParam("cuis"));
            sol.setNit(NIT);
            sol.setTipoFacturaDocumento(getIntParam("tipo_factura_documento"));
            sol.setArchivo(compressed);
            sol.setFechaEnvio(fechaEnvio);
            sol.setHashArchivo(hexHash.toString());

            // Extraer CUF del XML firmado para verificar
            String cufFromXml = "";
            try {
                javax.xml.parsers.DocumentBuilderFactory dbf2 = javax.xml.parsers.DocumentBuilderFactory.newInstance();
                org.w3c.dom.Document doc2 = dbf2.newDocumentBuilder().parse(new java.io.ByteArrayInputStream(xmlFactura.getBytes(StandardCharsets.UTF_8)));
                cufFromXml = doc2.getElementsByTagName("cuf").item(0).getTextContent();
            } catch (Exception e) {
            }
            Util.log("emitirFactura: CUF en XML=" + cufFromXml + " CUF objeto=" + factura.getCuf());

            RespuestaRecepcion resp = fact_servicios.recepcionFactura(sol);
            for (impuestos.soap.compraventa.MensajeServicio msg : resp.getMensajesList()) {
                Util.log("emitirFactura: " + msg.getCodigo() + " - " + msg.getDescripcion());
            }
            if (resp.isTransaccion() != null && resp.isTransaccion()) {
                factura.setEstado("ENVIADA");
                Instancias.factura_db.edit(factura);
                return resp.getCodigoRecepcion();
            }
        } catch (Exception e) {
            Util.error(e, "Error al emitir factura SIAT");
        }
        return null;
    }

    // --- Anulación (Etapa VII) ---
    public boolean anularFactura(String cuf, int codigoMotivo) {
        try {
            impuestos.soap.compraventa.ObjectFactory cvf = new impuestos.soap.compraventa.ObjectFactory();
            SolicitudAnulacion sol = cvf.createSolicitudAnulacion();
            sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            sol.setCodigoDocumentoSector(1);
            sol.setCodigoEmision(1);
            sol.setCodigoModalidad(getIntParam("codigo_modalidad"));
            sol.setCodigoPuntoVenta(tienePuntoVenta1() ? getPuntoVenta() : null);
            sol.setCodigoSistema(getStrParam("codigo_sistema"));
            sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
            sol.setCufd(getStrParam("cufd"));
            sol.setCuis(getStrParam("cuis"));
            sol.setNit(NIT);
            sol.setTipoFacturaDocumento(1);
            sol.setCuf(cuf);
            sol.setCodigoMotivo(codigoMotivo);

            RespuestaRecepcion resp = fact_servicios.anulacionFactura(sol);
            for (impuestos.soap.compraventa.MensajeServicio msg : resp.getMensajesList()) {
                Util.log("anularFactura: " + msg.getCodigo() + " - " + msg.getDescripcion());
            }
            return resp.isTransaccion() != null && resp.isTransaccion();
        } catch (Exception e) {
            Util.error(e, "Error al anular factura");
        }
        return false;
    }

    // --- Reversión Anulación (Etapa XI) ---
    public boolean revertirAnulacion(String cuf) {
        try {
            impuestos.soap.compraventa.ObjectFactory cvf = new impuestos.soap.compraventa.ObjectFactory();
            SolicitudReversionAnulacion sol = cvf.createSolicitudReversionAnulacion();
            sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            sol.setCodigoDocumentoSector(1);
            sol.setCodigoEmision(1);
            sol.setCodigoModalidad(getIntParam("codigo_modalidad"));
            sol.setCodigoPuntoVenta(tienePuntoVenta1() ? getPuntoVenta() : null);
            sol.setCodigoSistema(getStrParam("codigo_sistema"));
            sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
            sol.setCufd(getStrParam("cufd"));
            sol.setCuis(getStrParam("cuis"));
            sol.setNit(NIT);
            sol.setTipoFacturaDocumento(1);
            sol.setCuf(cuf);

            RespuestaRecepcion resp = fact_servicios.reversionAnulacionFactura(sol);
            for (impuestos.soap.compraventa.MensajeServicio msg : resp.getMensajesList()) {
                Util.log("revertirAnulacion: " + msg.getCodigo() + " - " + msg.getDescripcion());
            }
            return resp.isTransaccion() != null && resp.isTransaccion();
        } catch (Exception e) {
            Util.error(e, "Error al revertir anulacion");
        }
        return false;
    }

    // --- Evento Significativo (Etapa V) ---
    public Long registrarEventoSignificativo(int codigoMotivo, String descripcion, Date inicio, Date fin) {
        try {
            impuestos.soap.operaciones.ObjectFactory opf = new impuestos.soap.operaciones.ObjectFactory();
            SolicitudEventoSignificativo sol = opf.createSolicitudEventoSignificativo();
            sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            sol.setCodigoMotivoEvento(codigoMotivo);
            if (tienePuntoVenta1()) {
                sol.setCodigoPuntoVenta(opf.createSolicitudEventoSignificativoCodigoPuntoVenta(getPuntoVenta()));
            }
            sol.setCodigoSistema(getStrParam("codigo_sistema"));
            sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
            sol.setCufd(getStrParam("cufd"));
            sol.setCufdEvento(getStrParam("cufd"));
            sol.setCuis(getStrParam("cuis"));
            sol.setDescripcion(descripcion);
            sol.setNit(NIT);

            DatatypeFactory dtf = DatatypeFactory.newInstance();
            if (inicio != null) {
                java.util.GregorianCalendar gc = new java.util.GregorianCalendar();
                gc.setTime(inicio);
                sol.setFechaHoraInicioEvento(dtf.newXMLGregorianCalendar(gc));
            }
            if (fin != null) {
                java.util.GregorianCalendar gc = new java.util.GregorianCalendar();
                gc.setTime(fin);
                sol.setFechaHoraFinEvento(dtf.newXMLGregorianCalendar(gc));
            }

            RespuestaListaEventos resp = oper_servicios.registroEventoSignificativo(sol);
            for (impuestos.soap.operaciones.MensajeServicio msg : resp.getMensajesList()) {
                Util.log("eventoSignificativo: " + msg.getCodigo() + " - " + msg.getDescripcion());
            }
            if (resp.isTransaccion() != null && resp.isTransaccion()) {
                return resp.getCodigoRecepcionEventoSignificativo();
            }
        } catch (Exception e) {
            Util.error(e, "Error al registrar evento significativo");
        }
        return null;
    }

    // --- Paquete Contingencia (Etapa VI) ---
    public String enviarPaqueteContingencia(String cuf, long codigoEvento, int cantidadFacturas, String archivoB64, String hash) {
        try {
            impuestos.soap.compraventa.ObjectFactory cvf = new impuestos.soap.compraventa.ObjectFactory();
            SolicitudRecepcionPaquete sol = cvf.createSolicitudRecepcionPaquete();
            sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            sol.setCodigoDocumentoSector(1);
            sol.setCodigoEmision(2);
            sol.setCodigoModalidad(getIntParam("codigo_modalidad"));
            sol.setCodigoPuntoVenta(tienePuntoVenta1() ? getPuntoVenta() : null);
            sol.setCodigoSistema(getStrParam("codigo_sistema"));
            sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
            sol.setCufd(getStrParam("cufd"));
            sol.setCuis(getStrParam("cuis"));
            sol.setNit(NIT);
            sol.setTipoFacturaDocumento(1);
            sol.setCafc("");
            sol.setCantidadFacturas(cantidadFacturas);
            sol.setCodigoEvento(codigoEvento);
            sol.setArchivo(archivoB64.getBytes(StandardCharsets.UTF_8));
            sol.setFechaEnvio(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS").format(new Date()));
            sol.setHashArchivo(hash);

            RespuestaRecepcion resp = fact_servicios.recepcionPaqueteFactura(sol);
            for (impuestos.soap.compraventa.MensajeServicio msg : resp.getMensajesList()) {
                Util.log("paqueteContingencia: " + msg.getCodigo() + " - " + msg.getDescripcion());
            }
            if (resp.isTransaccion() != null && resp.isTransaccion()) {
                return resp.getCodigoRecepcion();
            }
        } catch (Exception e) {
            Util.error(e, "Error al enviar paquete contingencia");
        }
        return null;
    }

    // --- Recepción Masiva (Etapa IX) ---
    public String recepcionMasivaFactura(String xmlFactura, int cantidadFacturas) {
        try {
            byte[] xmlBytes = xmlFactura.getBytes(StandardCharsets.UTF_8);
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            try (java.util.zip.GZIPOutputStream gz = new java.util.zip.GZIPOutputStream(baos)) {
                gz.write(xmlBytes);
            }
            byte[] compressed = baos.toByteArray();
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(compressed);
            StringBuilder hexHash = new StringBuilder();
            for (byte b : hash) {
                hexHash.append(String.format("%02x", b));
            }

            impuestos.soap.compraventa.ObjectFactory cvf = new impuestos.soap.compraventa.ObjectFactory();
            SolicitudRecepcionMasiva sol = cvf.createSolicitudRecepcionMasiva();
            sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            sol.setCodigoDocumentoSector(getIntParam("codigo_documento_sector"));
            sol.setCodigoEmision(getIntParam("codigo_emision"));
            sol.setCodigoModalidad(getIntParam("codigo_modalidad"));
            sol.setCodigoPuntoVenta(tienePuntoVenta1() ? getPuntoVenta() : null);
            sol.setCodigoSistema(getStrParam("codigo_sistema"));
            sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
            sol.setCufd(getStrParam("cufd"));
            sol.setCuis(getStrParam("cuis"));
            sol.setNit(NIT);
            sol.setTipoFacturaDocumento(getIntParam("tipo_factura_documento"));
            sol.setArchivo(compressed);
            sol.setFechaEnvio(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS").format(new Date()));
            sol.setHashArchivo(hexHash.toString());
            sol.setCantidadFacturas(cantidadFacturas);

            RespuestaRecepcion resp = fact_servicios.recepcionMasivaFactura(sol);
            for (impuestos.soap.compraventa.MensajeServicio msg : resp.getMensajesList()) {
                Util.log("recepcionMasivaFactura: " + msg.getCodigo() + " - " + msg.getDescripcion());
            }
            if (resp.isTransaccion() != null && resp.isTransaccion()) {
                return resp.getCodigoRecepcion();
            }
        } catch (Exception e) {
            Util.error(e, "Error en recepcion masiva factura");
        }
        return null;
    }

    // --- Validación Recepción Masiva (Etapa IX) ---
    public RespuestaRecepcion validacionRecepcionMasivaFactura(String codigoRecepcion) {
        try {
            impuestos.soap.compraventa.ObjectFactory cvf = new impuestos.soap.compraventa.ObjectFactory();
            SolicitudValidacionRecepcion sol = cvf.createSolicitudValidacionRecepcion();
            sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            sol.setCodigoDocumentoSector(getIntParam("codigo_documento_sector"));
            sol.setCodigoEmision(getIntParam("codigo_emision"));
            sol.setCodigoModalidad(getIntParam("codigo_modalidad"));
            sol.setCodigoPuntoVenta(tienePuntoVenta1() ? getPuntoVenta() : null);
            sol.setCodigoSistema(getStrParam("codigo_sistema"));
            sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
            sol.setCufd(getStrParam("cufd"));
            sol.setCuis(getStrParam("cuis"));
            sol.setNit(NIT);
            sol.setTipoFacturaDocumento(getIntParam("tipo_factura_documento"));
            sol.setCodigoRecepcion(codigoRecepcion);

            return fact_servicios.validacionRecepcionMasivaFactura(sol);
        } catch (Exception e) {
            Util.error(e, "Error en validacion recepcion masiva");
        }
        return null;
    }

    // --- Validación Recepción Paquete ---
    public RespuestaRecepcion validacionRecepcionPaqueteFactura(String codigoRecepcion) {
        try {
            impuestos.soap.compraventa.ObjectFactory cvf = new impuestos.soap.compraventa.ObjectFactory();
            SolicitudValidacionRecepcion sol = cvf.createSolicitudValidacionRecepcion();
            sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            sol.setCodigoDocumentoSector(getIntParam("codigo_documento_sector"));
            sol.setCodigoEmision(getIntParam("codigo_emision"));
            sol.setCodigoModalidad(getIntParam("codigo_modalidad"));
            sol.setCodigoPuntoVenta(tienePuntoVenta1() ? getPuntoVenta() : null);
            sol.setCodigoSistema(getStrParam("codigo_sistema"));
            sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
            sol.setCufd(getStrParam("cufd"));
            sol.setCuis(getStrParam("cuis"));
            sol.setNit(NIT);
            sol.setTipoFacturaDocumento(getIntParam("tipo_factura_documento"));
            sol.setCodigoRecepcion(codigoRecepcion);

            return fact_servicios.validacionRecepcionPaqueteFactura(sol);
        } catch (Exception e) {
            Util.error(e, "Error en validacion recepcion paquete");
        }
        return null;
    }

    // --- Verificar Estado Factura ---
    public RespuestaRecepcion verificarEstadoFactura(String cuf) {
        try {
            SolicitudVerificacionEstado sol = new SolicitudVerificacionEstado();
            sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            sol.setCodigoDocumentoSector(1);
            sol.setCodigoEmision(1);
            sol.setCodigoModalidad(getIntParam("codigo_modalidad"));
            sol.setCodigoPuntoVenta(tienePuntoVenta1() ? getPuntoVenta() : null);
            sol.setCodigoSistema(getStrParam("codigo_sistema"));
            sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
            sol.setCufd(getStrParam("cufd"));
            sol.setCuis(getStrParam("cuis"));
            sol.setNit(NIT);
            sol.setTipoFacturaDocumento(1);
            sol.setCuf(cuf);
            return fact_servicios.verificacionEstadoFactura(sol);
        } catch (Exception e) {
            Util.error(e, "Error al verificar estado factura");
        }
        return null;
    }

    // --- YPFB / Hidrocarburos (Etapa X) ---
    public RespuestaRecepcion recepcionMasivaContratosYPFB(SolicitudRecepcionMasiva request) {
        return invokeYPFB("recepcionMasivaContratosYPFB", request, RespuestaRecepcion.class, SolicitudValidacionRecepcion.class);
    }

    public RespuestaRecepcion validacionRecepcionMasivaFacturaYPFB(SolicitudValidacionRecepcion request) {
        return invokeYPFB("validacionRecepcionMasivaFacturaYPFB", request, RespuestaRecepcion.class, SolicitudRecepcionMasiva.class);
    }

    // --- XML Factura (cumple XSD SIAT modalidad electrónica) ---
    private String generarXMLFactura(Factura f) {
        try {
            String razonSocialEmisor = "";
            String direccion = "";
            String telefono = "";
            String municipio = "";
            try {
                modelo.clases.impuestos.Empresa emp = Instancias.empresa_db.getEmpresa();
                if (emp != null) {
                    razonSocialEmisor = emp.getRazon() != null ? emp.getRazon() : "";
                    direccion = getStrParam("direccion");
                    telefono = getStrParam("telefono");
                    municipio = getStrParam("municipio");
                }
            } catch (Exception e) {
            }

            int codSucursal = getIntParam("codigo_sucursal");
            int codPv = getPuntoVenta();
            String fechaStr = f.getFechaEmision() != null
                    ? new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS").format(f.getFechaEmision())
                    : new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS").format(new java.util.Date());

            String nill = " xsi:nil=\"true\"";
            if (municipio.isEmpty()) {
                municipio = "La Paz";
            }
            if (direccion.isEmpty()) {
                direccion = "Sin direccion";
            }
            if (razonSocialEmisor.isEmpty()) {
                razonSocialEmisor = String.valueOf(NIT);
            }

            int modalidad = getIntParam("codigo_modalidad");
            boolean esElectronica = (modalidad == 1);
            String rootTag = esElectronica ? "facturaElectronicaCompraVenta" : "facturaComputarizadaCompraVenta";

            StringBuilder xml = new StringBuilder();
            xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
            xml.append("<").append(rootTag);
            xml.append(" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"");
            xml.append(" xsi:noNamespaceSchemaLocation=\"").append(rootTag).append(".xsd\">");
            xml.append("<cabecera>");
            xml.append("<nitEmisor>").append(String.valueOf(NIT)).append("</nitEmisor>");
            xml.append("<razonSocialEmisor>").append(escXml(razonSocialEmisor)).append("</razonSocialEmisor>");
            xml.append("<municipio>").append(escXml(municipio)).append("</municipio>");
            xml.append(telefono.isEmpty() ? "<telefono" + nill + "/>" : "<telefono>" + escXml(telefono) + "</telefono>");
            xml.append("<numeroFactura>").append(f.getNumeroFactura()).append("</numeroFactura>");
            xml.append("<cuf>").append(escXml(f.getCuf())).append("</cuf>");
            Util.log("CUF en XML: " + f.getCuf());
            xml.append("<cufd>").append(escXml(f.getCufd())).append("</cufd>");
            xml.append("<codigoSucursal>").append(codSucursal).append("</codigoSucursal>");
            xml.append("<direccion>").append(escXml(direccion)).append("</direccion>");
            xml.append(codPv > 0 ? "<codigoPuntoVenta>" + codPv + "</codigoPuntoVenta>" : "<codigoPuntoVenta" + nill + "/>");
            xml.append("<fechaEmision>").append(fechaStr).append("</fechaEmision>");
            xml.append("<nombreRazonSocial>").append(escXml(f.getRazonSocial())).append("</nombreRazonSocial>");
            int td = f.getTipoDocumentoIdentidad() != null ? f.getTipoDocumentoIdentidad() : 1;
            xml.append("<codigoTipoDocumentoIdentidad>").append(td).append("</codigoTipoDocumentoIdentidad>");
            xml.append("<numeroDocumento>").append(escXml(f.getNitCi())).append("</numeroDocumento>");
            String comp = f.getComplemento();
            xml.append(comp != null && !comp.isEmpty() ? "<complemento>" + escXml(comp) + "</complemento>" : "<complemento" + nill + "/>");
            xml.append("<codigoCliente>").append(escXml(f.getNitCi())).append("</codigoCliente>");
            xml.append("<codigoMetodoPago>").append(f.getCodigoMetodoPago() != null ? f.getCodigoMetodoPago() : 1).append("</codigoMetodoPago>");
            String nt = f.getNumeroTarjeta();
            xml.append(nt != null && !nt.isEmpty() ? "<numeroTarjeta>" + escXml(nt) + "</numeroTarjeta>" : "<numeroTarjeta" + nill + "/>");
            xml.append("<montoTotal>").append(f.getMontoTotal()).append("</montoTotal>");
            xml.append("<montoTotalSujetoIva>").append(f.getMontoTotalSujetoIva() != null ? f.getMontoTotalSujetoIva() : f.getMontoTotal()).append("</montoTotalSujetoIva>");
            xml.append("<codigoMoneda>1</codigoMoneda>");
            xml.append("<tipoCambio>1</tipoCambio>");
            xml.append("<montoTotalMoneda>").append(f.getMontoTotal()).append("</montoTotalMoneda>");
            xml.append("<montoGiftCard" + nill + "/>");
            java.math.BigDecimal da = f.getDescuento();
            xml.append(da != null && da.compareTo(java.math.BigDecimal.ZERO) > 0
                    ? "<descuentoAdicional>" + da + "</descuentoAdicional>"
                    : "<descuentoAdicional" + nill + "/>");
            xml.append("<codigoExcepcion" + nill + "/>");
            xml.append("<cafc" + nill + "/>");
            String leyenda = f.getLeyenda() != null && !f.getLeyenda().isEmpty() ? f.getLeyenda() : "Ley N° 453: Derecho a recibir informacion sobre los servicios";
            xml.append("<leyenda>").append(escXml(leyenda)).append("</leyenda>");
            xml.append("<usuario>PRUEBAS</usuario>");
            xml.append("<codigoDocumentoSector>").append(f.getTipoDocumentoSector() != null ? f.getTipoDocumentoSector() : 1).append("</codigoDocumentoSector>");
            xml.append("</cabecera>");
            if (f.getFacturaDetalleList() != null) {
                for (modelo.clases.FacturaDetalle d : f.getFacturaDetalleList()) {
                    xml.append("<detalle>");
                    String actEco = getStrParam("actividad_economica");
                    if (actEco.isEmpty()) {
                        actEco = "7420200";
                    }
                    String codProdSin = getStrParam("codigo_producto_sin");
                    if (codProdSin.isEmpty()) {
                        codProdSin = "49111";
                    }
                    xml.append("<actividadEconomica>").append(actEco).append("</actividadEconomica>");
                    xml.append("<codigoProductoSin>").append(codProdSin).append("</codigoProductoSin>");
                    xml.append("<codigoProducto>").append(codProdSin).append("</codigoProducto>");
                    xml.append("<descripcion>").append(escXml(d.getDescripcion())).append("</descripcion>");
                    xml.append("<cantidad>").append(d.getCantidad()).append("</cantidad>");
                    xml.append("<unidadMedida>1</unidadMedida>");
                    xml.append("<precioUnitario>").append(d.getPrecioUnitario()).append("</precioUnitario>");
                    xml.append(d.getMontoDescuento() != null && d.getMontoDescuento().compareTo(java.math.BigDecimal.ZERO) > 0
                            ? "<montoDescuento>" + d.getMontoDescuento() + "</montoDescuento>"
                            : "<montoDescuento" + nill + "/>");
                    xml.append("<subTotal>").append(d.getSubtotal()).append("</subTotal>");
                    String ns = d.getNumeroSerie();
                    xml.append(ns != null && !ns.isEmpty() ? "<numeroSerie>" + escXml(ns) + "</numeroSerie>" : "<numeroSerie" + nill + "/>");
                    String ni = d.getNumeroImei();
                    xml.append(ni != null && !ni.isEmpty() ? "<numeroImei>" + escXml(ni) + "</numeroImei>" : "<numeroImei" + nill + "/>");
                    xml.append("</detalle>");
                }
            }
            xml.append("</").append(rootTag).append(">");
            return xml.toString();
        } catch (Exception e) {
            Util.error(e, "Error generando XML factura");
            return "";
        }
    }

    private String escXml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    // ---------- ETAPAS DE CERTIFICACIÓN ----------
    public void EtapaI(List<String> puntos, TableModel modelo) {
//        SwingWorker tarea = new SwingWorker() {
//            @Override
//            protected Object doInBackground() throws Exception {
        try {
            int i = 0;
            for (String punto : puntos) {
                Parametros p = get_Parametro("punto_venta", true);
                p.setValor(punto);
                Instancias.parametros_db.edit(p);
                String s = get_CUIS();
                modelo.setValueAt((s.isEmpty() ? "Error" : s + " - Exito"), i, 2);
                i++;
            }
        } catch (Exception e) {
            Util.error(e, "Error al ejecutar etapa I");
        }
//                return null;
//            }
//        };
//        tarea.execute();
    }

    public void EtapaII(TableModel modelo) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    for (int i = 0; i < modelo.getRowCount(); i++) {
                        int cont = 0;
                        int total = Integer.parseInt(modelo.getValueAt(i, 2).toString());
                        int pv = Integer.parseInt(modelo.getValueAt(i, 1).toString());
                        Parametros punto_venta = get_Parametro("punto_venta", true);
                        punto_venta.setValor(pv + "");
                        Instancias.parametros_db.editar(punto_venta);
                        Instancias.jp_parametros.refrescar();
                        get_CUIS();

                        String metodo = modelo.getValueAt(i, 0).toString();
                        for (int j = 0; j < total; j++) {
                            cont += sincronizar(metodo, pv);
                            modelo.setValueAt(cont + " correctos", i, 3);
                        }
                    }
                } catch (Exception e) {
                    Util.error(e, "Error al ejecutar etapa II");
                }
                return null;
            }
        };
        tarea.execute();
    }

    public void EtapaIII(TableModel modelo) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    int total = 0, ok = 0;
                    for (int i = 0; i < modelo.getRowCount(); i++) {
                        total = Integer.parseInt(modelo.getValueAt(i, 1).toString());
                        ok = 0;

                        Parametros punto_venta = get_Parametro("punto_venta", true);
                        punto_venta.setValor(i + "");
                        Instancias.parametros_db.editar(punto_venta);
                        Instancias.jp_parametros.refrescar();
                        get_CUIS();
                        for (int j = 0; j < total; j++) {
                            String cufd = get_CUFD();
                            if (!cufd.isEmpty()) {
                                ok++;
                            }
                            modelo.setValueAt(ok + " correctos", i, 2);
                        }
                    }
                } catch (Exception e) {
                    Util.error(e, "Error al ejecutar etapa III");
                }
                return null;
            }
        };
        tarea.execute();
    }

    public void EtapaIV(TableModel modelo) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    int[][] casos = {
                        {1, 1, 1}, // caso 1: PV=1, DocSec=1, TipoFact=1
                        {0, 1, 1}, // caso 2: PV=0, DocSec=1, TipoFact=1
                        {1, 2, 1}, // caso 3: PV=1, DocSec=2, TipoFact=1
                        {0, 2, 1}, // caso 4: PV=0, DocSec=2, TipoFact=1
                        {1, 6, 2}, // caso 5: PV=1, DocSec=6, TipoFact=2
                        {0, 6, 2}, // caso 6: PV=0, DocSec=6, TipoFact=2
                        {1, 7, 2}, // caso 7: PV=1, DocSec=7, TipoFact=2
                        {0, 7, 2}, // caso 8: PV=0, DocSec=7, TipoFact=2
                        {1, 11, 1}, // caso 9: PV=1, DocSec=11, TipoFact=1
                        {0, 11, 1}, // caso 10: PV=0, DocSec=11, TipoFact=1
                        {1, 12, 1}, // caso 11: PV=1, DocSec=12, TipoFact=1
                        {0, 12, 1}, // caso 12: PV=0, DocSec=12, TipoFact=1
                        {1, 16, 1}, // caso 13: PV=1, DocSec=16, TipoFact=1
                        {0, 16, 1}, // caso 14: PV=0, DocSec=16, TipoFact=1
                        {1, 17, 1}, // caso 15: PV=1, DocSec=17, TipoFact=1
                        {0, 17, 1}, // caso 16: PV=0, DocSec=17, TipoFact=1
                        {1, 22, 1}, // caso 17: PV=1, DocSec=22, TipoFact=1
                        {0, 22, 1}, // caso 18: PV=0, DocSec=22, TipoFact=1
                    };
                    modelo.clases.Pedido pedidoTest = null;
                    java.util.List<modelo.clases.Pedido> pedidos = Instancias.pedidos_db.findPedidoEntities();
                    if (pedidos != null && !pedidos.isEmpty()) {
                        pedidoTest = pedidos.get(0);
                    } else {
                        javax.persistence.EntityManager em = Instancias.factura_db.getEntityManager();
                        try {
                            em.getTransaction().begin();
                            modelo.clases.Cliente c = new modelo.clases.Cliente("9999999");
                            c.setNombre("Cliente Prueba Certificacion");
                            em.persist(c);
                            pedidoTest = new modelo.clases.Pedido();
                            pedidoTest.setCliente(c);
                            pedidoTest.setTotal(100f);
                            pedidoTest.setSubtotal(100f);
                            pedidoTest.setEfectivo(100f);
                            pedidoTest.setCambio(0f);
                            pedidoTest.setDescuento(0f);
                            pedidoTest.setFecha(new java.util.Date());
                            pedidoTest.setFinalizado(true);
                            pedidoTest.setAnulado(false);
                            em.persist(pedidoTest);
                            em.getTransaction().commit();
                        } finally {
                            em.close();
                        }
                    }
                    for (int i = 0; i < modelo.getRowCount() && i < casos.length; i++) {
                        int total = Integer.parseInt(modelo.getValueAt(i, 1).toString());
                        int ok = 0;
                        int pv = casos[i][0];
                        int docSec = casos[i][1];
                        int tipoFact = casos[i][2];
                        Parametros ppv = get_Parametro("punto_venta", true);
                        ppv.setValor(String.valueOf(pv));
                        Instancias.parametros_db.editar(ppv);
                        Parametros ptf = get_Parametro("tipo_factura_documento", true);
                        ptf.setValor(String.valueOf(tipoFact));
                        Instancias.parametros_db.editar(ptf);
                        Parametros pds = get_Parametro("codigo_documento_sector", true);
                        pds.setValor(String.valueOf(docSec));
                        Instancias.parametros_db.editar(pds);
                        // Auto-seleccionar actividad y producto desde cache SIAT
                        String actEco = buscarActividadParaSector(docSec);
                        if (actEco.isEmpty()) {
                            actEco = "7420200";
                        }
                        Parametros pact = get_Parametro("actividad_economica", true);
                        pact.setValor(actEco);
                        Instancias.parametros_db.editar(pact);
                        String codProdSin = buscarProductoParaActividad(actEco);
                        if (codProdSin.isEmpty()) {
                            codProdSin = "49111";
                        }
                        Parametros pprod = get_Parametro("codigo_producto_sin", true);
                        pprod.setValor(codProdSin);
                        Instancias.parametros_db.editar(pprod);
                        Util.log("Caso " + (i + 1) + ": DocSec=" + docSec + " Act=" + actEco + " ProdSin=" + codProdSin);
                        Instancias.jp_parametros.refrescar();
                        get_CUIS();
                        get_CUFD();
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
                            f.setFechaEmision(new java.util.Date());
                            f.setEstado("VALIDA");
                            f.setLeyenda(getStrParam("leyenda"));
                            f.setTipoDocumentoSector(docSec);
                            f.setCodigoMetodoPago(1);
                            f.setCuis(getStrParam("cuis"));
                            f.setCufd(getStrParam("cufd"));
                            f.setNumeroAutorizacion("");
                            f.setLlaveDosificacion("");
                            f.setPedido(pedidoTest);
                            java.util.List<modelo.clases.FacturaDetalle> detalles = new java.util.ArrayList<>();
                            modelo.clases.FacturaDetalle det = new modelo.clases.FacturaDetalle();
                            det.setDescripcion("Producto prueba certificacion");
                            det.setCantidad(java.math.BigDecimal.ONE);
                            det.setPrecioUnitario(java.math.BigDecimal.valueOf(100));
                            det.setMontoDescuento(java.math.BigDecimal.ZERO);
                            det.setSubtotal(java.math.BigDecimal.valueOf(100));
                            det.setPosicion(1);
                            det.setFactura(f);
                            detalles.add(det);
                            f.setFacturaDetalleList(detalles);
                            f.setCuf(generarCUF(f));
                            f.setCodigoControl("0000");
                            String cod = emitirFactura(f);
                            if (cod != null) {
                                ok++;
                            }
                            modelo.setValueAt(ok + " correctos", i, 2);
                        }
                    }
                } catch (Exception e) {
                    Util.error(e, "Error al ejecutar etapa IV");
                }
                return null;
            }
        };
        tarea.execute();
    }

    public void EtapaV(TableModel modelo) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    Instancias.jp_parametros.refrescar();
                    get_CUIS();
                    get_CUFD();
                    for (int i = 0; i < modelo.getRowCount(); i++) {
                        int total = Integer.parseInt(modelo.getValueAt(i, 2).toString());
                        int ok = 0;
                        for (int j = 0; j < total; j++) {
                            Long id = registrarEventoSignificativo(1, "Prueba certificacion evento " + (j + 1), new Date(), new Date());
                            if (id != null) {
                                ok++;
                            }
                            modelo.setValueAt(ok + " correctos", i, 2);
                        }
                    }
                } catch (Exception e) {
                    Util.error(e, "Error al ejecutar etapa V");
                }
                return null;
            }
        };
        tarea.execute();
    }

    public void EtapaVI(TableModel modelo) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    Instancias.jp_parametros.refrescar();
                    get_CUIS();
                    get_CUFD();
                    for (int i = 0; i < modelo.getRowCount(); i++) {
                        int total = Integer.parseInt(modelo.getValueAt(i, 2).toString());
                        int ok = 0;
                        for (int j = 0; j < total; j++) {
                            String cod = enviarPaqueteContingencia("", 1, 1, "dGVzdA==", "hash");
                            if (cod != null) {
                                ok++;
                            }
                            modelo.setValueAt(ok + " correctos", i, 2);
                        }
                    }
                } catch (Exception e) {
                    Util.error(e, "Error al ejecutar etapa VI");
                }
                return null;
            }
        };
        tarea.execute();
    }

    public void EtapaVII(TableModel modelo) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    Instancias.jp_parametros.refrescar();
                    get_CUIS();
                    get_CUFD();
                    for (int i = 0; i < modelo.getRowCount(); i++) {
                        int total = Integer.parseInt(modelo.getValueAt(i, 2).toString());
                        int ok = 0;
                        for (int j = 0; j < total; j++) {
                            Factura f = Instancias.factura_db.findFactura(j + 1);
                            if (f != null && f.getCuf() != null) {
                                boolean r = anularFactura(f.getCuf(), 1);
                                if (r) {
                                    ok++;
                                }
                            }
                            modelo.setValueAt(ok + " correctos", i, 2);
                        }
                    }
                } catch (Exception e) {
                    Util.error(e, "Error al ejecutar etapa VII");
                }
                return null;
            }
        };
        tarea.execute();
    }

    public void EtapaVIII(TableModel modelo) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    String certPath = getStrParam("certificado_p12");
                    String certPass = getStrParam("certificado_password");
                    if (certPath.isEmpty() || certPass.isEmpty()) {
                        Util.mostrarMensaje_Tray("Configure certificado_p12 y certificado_password en parametros SIN");
                        return null;
                    }
                    Instancias.jp_parametros.refrescar();
                    get_CUIS();
                    get_CUFD();
                    for (int i = 0; i < modelo.getRowCount(); i++) {
                        int total = Integer.parseInt(modelo.getValueAt(i, 2).toString());
                        int ok = 0;
                        for (int j = 0; j < total; j++) {
                            Factura f = Instancias.factura_db.findFactura(j + 1);
                            if (f != null) {
                                String xml = generarXMLFactura(f);
                                String xmlFirmado = firmarXML(xml, certPath, certPass);
                                byte[] xmlBytes = xmlFirmado.getBytes(StandardCharsets.UTF_8);
                                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                                try (java.util.zip.GZIPOutputStream gz = new java.util.zip.GZIPOutputStream(baos)) {
                                    gz.write(xmlBytes);
                                }
                                byte[] compressed = baos.toByteArray();
                                MessageDigest md = MessageDigest.getInstance("SHA-256");
                                byte[] hash = md.digest(compressed);
                                StringBuilder hexHash = new StringBuilder();
                                for (byte b : hash) {
                                    hexHash.append(String.format("%02x", b));
                                }

                                impuestos.soap.compraventa.ObjectFactory cvf = new impuestos.soap.compraventa.ObjectFactory();
                                SolicitudRecepcionFactura sol = cvf.createSolicitudRecepcionFactura();
                                sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
                                sol.setCodigoDocumentoSector(f.getTipoDocumentoSector() != null ? f.getTipoDocumentoSector() : 1);
                                sol.setCodigoEmision(getIntParam("codigo_emision"));
                                sol.setCodigoModalidad(getIntParam("codigo_modalidad"));
                                sol.setCodigoPuntoVenta(tienePuntoVenta1() ? getPuntoVenta() : null);
                                sol.setCodigoSistema(getStrParam("codigo_sistema"));
                                sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
                                sol.setCufd(getStrParam("cufd"));
                                sol.setCuis(getStrParam("cuis"));
                                sol.setNit(NIT);
                                sol.setTipoFacturaDocumento(f.getTipoDocumentoSector() != null ? f.getTipoDocumentoSector() : 1);
                                sol.setArchivo(compressed);
                                sol.setFechaEnvio(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS").format(new Date()));
                                sol.setHashArchivo(hexHash.toString());

                                RespuestaRecepcion resp = fact_servicios.recepcionFactura(sol);
                                if (resp.isTransaccion() != null && resp.isTransaccion()) {
                                    ok++;
                                }
                            }
                            modelo.setValueAt(ok + " correctos", i, 2);
                        }
                    }
                } catch (Exception e) {
                    Util.error(e, "Error al ejecutar etapa VIII");
                }
                return null;
            }
        };
        tarea.execute();
    }

    private String firmarXML(String xml, String certPath, String password) {
        try {
            Util.log("firmarXML: certPath=" + certPath + " password=" + password.replaceAll(".", "*"));
            String ksType = certPath.toLowerCase().endsWith(".p12") || certPath.toLowerCase().endsWith(".pfx") ? "PKCS12" : "JKS";
            Util.log("firmarXML: ksType=" + ksType);
            java.security.KeyStore ks = java.security.KeyStore.getInstance(ksType);
            try (java.io.FileInputStream fis = new java.io.FileInputStream(certPath)) {
                ks.load(fis, password.toCharArray());
            }
            String alias = ks.aliases().nextElement();
            Util.log("firmarXML: alias=" + alias);
            java.security.PrivateKey pk = (java.security.PrivateKey) ks.getKey(alias, password.toCharArray());
            java.security.cert.X509Certificate cert = (java.security.cert.X509Certificate) ks.getCertificate(alias);

            javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            javax.xml.parsers.DocumentBuilder db = dbf.newDocumentBuilder();
            org.w3c.dom.Document doc = db.parse(new java.io.ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

            javax.xml.crypto.dsig.XMLSignatureFactory sigFactory = javax.xml.crypto.dsig.XMLSignatureFactory.getInstance("DOM");
            java.util.List<javax.xml.crypto.dsig.Transform> transforms = new java.util.ArrayList<>();
            transforms.add(sigFactory.newTransform("http://www.w3.org/2000/09/xmldsig#enveloped-signature", (javax.xml.crypto.dsig.spec.TransformParameterSpec) null));
            javax.xml.crypto.dsig.Reference ref = sigFactory.newReference("", sigFactory.newDigestMethod(javax.xml.crypto.dsig.DigestMethod.SHA256, null), transforms, null, null);
            javax.xml.crypto.dsig.CanonicalizationMethod cm = sigFactory.newCanonicalizationMethod(javax.xml.crypto.dsig.CanonicalizationMethod.INCLUSIVE, (javax.xml.crypto.dsig.spec.C14NMethodParameterSpec) null);
            javax.xml.crypto.dsig.SignatureMethod sm = sigFactory.newSignatureMethod("http://www.w3.org/2001/04/xmldsig-more#rsa-sha256", null);
            javax.xml.crypto.dsig.SignedInfo si = sigFactory.newSignedInfo(cm, sm, java.util.Collections.singletonList(ref));
            javax.xml.crypto.dsig.keyinfo.KeyInfoFactory kif = sigFactory.getKeyInfoFactory();
            javax.xml.crypto.dsig.keyinfo.X509Data xd = kif.newX509Data(java.util.Collections.singletonList(cert));
            javax.xml.crypto.dsig.keyinfo.KeyInfo ki = kif.newKeyInfo(java.util.Collections.singletonList(xd));

            javax.xml.crypto.dsig.dom.DOMSignContext dsc = new javax.xml.crypto.dsig.dom.DOMSignContext(pk, doc.getDocumentElement());
            sigFactory.newXMLSignature(si, ki).sign(dsc);

            javax.xml.transform.TransformerFactory tf = javax.xml.transform.TransformerFactory.newInstance();
            javax.xml.transform.Transformer t = tf.newTransformer();
            t.setOutputProperty(javax.xml.transform.OutputKeys.OMIT_XML_DECLARATION, "yes");
            t.setOutputProperty(javax.xml.transform.OutputKeys.ENCODING, "UTF-8");
            t.setOutputProperty(javax.xml.transform.OutputKeys.INDENT, "no");
            java.io.StringWriter sw = new java.io.StringWriter();
            t.transform(new javax.xml.transform.dom.DOMSource(doc), new javax.xml.transform.stream.StreamResult(sw));
            Util.log("firmarXML: firma exitosa");
            String xmlFirmado = sw.toString().replace("&#13;", "");
            return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" + xmlFirmado;
        } catch (Exception e) {
            Util.log("firmarXML ERROR: " + e.toString());
            Util.error(e, "Error al firmar XML");
            return xml;
        }
    }

    private String firmarXMLGenerado(String xml) {
        try {
            // Generar KeyPair RSA auto-firmado en memoria
            java.security.KeyPairGenerator kpg = java.security.KeyPairGenerator.getInstance("RSA");
            kpg.initialize(2048);
            java.security.KeyPair kp = kpg.generateKeyPair();

            // Generar certificado X509 auto-firmado valido por 1 dia
            org.w3c.dom.Document docCert = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            java.security.cert.X509Certificate cert = generarCertificado(kp, docCert);

            javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            javax.xml.parsers.DocumentBuilder db = dbf.newDocumentBuilder();
            org.w3c.dom.Document doc = db.parse(new java.io.ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

            javax.xml.crypto.dsig.XMLSignatureFactory sigFactory = javax.xml.crypto.dsig.XMLSignatureFactory.getInstance("DOM");
            java.util.List<javax.xml.crypto.dsig.Transform> transforms = new java.util.ArrayList<>();
            transforms.add(sigFactory.newTransform("http://www.w3.org/2000/09/xmldsig#enveloped-signature", (javax.xml.crypto.dsig.spec.TransformParameterSpec) null));
            javax.xml.crypto.dsig.Reference ref = sigFactory.newReference("", sigFactory.newDigestMethod(javax.xml.crypto.dsig.DigestMethod.SHA256, null), transforms, null, null);
            javax.xml.crypto.dsig.CanonicalizationMethod cm = sigFactory.newCanonicalizationMethod(javax.xml.crypto.dsig.CanonicalizationMethod.INCLUSIVE, (javax.xml.crypto.dsig.spec.C14NMethodParameterSpec) null);
            javax.xml.crypto.dsig.SignatureMethod sm = sigFactory.newSignatureMethod("http://www.w3.org/2001/04/xmldsig-more#rsa-sha256", null);
            javax.xml.crypto.dsig.SignedInfo si = sigFactory.newSignedInfo(cm, sm, java.util.Collections.singletonList(ref));
            javax.xml.crypto.dsig.keyinfo.KeyInfoFactory kif = sigFactory.getKeyInfoFactory();
            javax.xml.crypto.dsig.keyinfo.X509Data xd = kif.newX509Data(java.util.Collections.singletonList(cert));
            javax.xml.crypto.dsig.keyinfo.KeyInfo ki = kif.newKeyInfo(java.util.Collections.singletonList(xd));

            javax.xml.crypto.dsig.dom.DOMSignContext dsc = new javax.xml.crypto.dsig.dom.DOMSignContext(kp.getPrivate(), doc.getDocumentElement());
            sigFactory.newXMLSignature(si, ki).sign(dsc);

            javax.xml.transform.TransformerFactory tf = javax.xml.transform.TransformerFactory.newInstance();
            javax.xml.transform.Transformer t = tf.newTransformer();
            t.setOutputProperty(javax.xml.transform.OutputKeys.OMIT_XML_DECLARATION, "yes");
            t.setOutputProperty(javax.xml.transform.OutputKeys.ENCODING, "UTF-8");
            t.setOutputProperty(javax.xml.transform.OutputKeys.INDENT, "no");
            java.io.StringWriter sw = new java.io.StringWriter();
            t.transform(new javax.xml.transform.dom.DOMSource(doc), new javax.xml.transform.stream.StreamResult(sw));
            Util.log("firmarXMLGenerado: firma exitosa");
            String xmlFirmado = sw.toString().replace("&#13;", "");
            return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" + xmlFirmado;
        } catch (Exception e) {
            Util.log("firmarXMLGenerado ERROR: " + e.toString());
            Util.error(e, "Error al firmar XML generado");
            return xml;
        }
    }

    private java.security.cert.X509Certificate generarCertificado(java.security.KeyPair kp, org.w3c.dom.Document doc) throws Exception {
        // Usar BouncyCastle-style approach via standard Sun APIs
        java.security.cert.CertificateFactory cf = java.security.cert.CertificateFactory.getInstance("X.509");
        // Construir certificado autofirmado usando sun.security.x509 (disponible en JDK 8)
        sun.security.x509.X500Name issuer = new sun.security.x509.X500Name("CN=SIAT Auto-Generado, O=Pruebas, L=La Paz, C=BO");
        sun.security.x509.X500Name subject = issuer;
        java.math.BigInteger serial = java.math.BigInteger.valueOf(System.currentTimeMillis());
        java.util.Date notBefore = new java.util.Date();
        java.util.Date notAfter = new java.util.Date(System.currentTimeMillis() + 86400000L);
        sun.security.x509.X509CertInfo info = new sun.security.x509.X509CertInfo();
        info.set(sun.security.x509.X509CertInfo.VERSION, new sun.security.x509.CertificateVersion(sun.security.x509.CertificateVersion.V3));
        info.set(sun.security.x509.X509CertInfo.SERIAL_NUMBER, new sun.security.x509.CertificateSerialNumber(serial));
        info.set(sun.security.x509.X509CertInfo.ALGORITHM_ID, new sun.security.x509.CertificateAlgorithmId(sun.security.x509.AlgorithmId.get("SHA256withRSA")));
        info.set(sun.security.x509.X509CertInfo.SUBJECT, subject);
        info.set(sun.security.x509.X509CertInfo.ISSUER, issuer);
        info.set(sun.security.x509.X509CertInfo.KEY, new sun.security.x509.CertificateX509Key(kp.getPublic()));
        info.set(sun.security.x509.X509CertInfo.VALIDITY, new sun.security.x509.CertificateValidity(notBefore, notAfter));
        sun.security.x509.X509CertImpl cert = new sun.security.x509.X509CertImpl(info);
        cert.sign(kp.getPrivate(), "SHA256withRSA");
        return cert;
    }

    public void EtapaIX(TableModel modelo) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    Instancias.jp_parametros.refrescar();
                    get_CUIS();
                    get_CUFD();
                    for (int i = 0; i < modelo.getRowCount(); i++) {
                        int total = Integer.parseInt(modelo.getValueAt(i, 2).toString());
                        int ok = 0;
                        for (int j = 0; j < total; j++) {
                            Factura f = Instancias.factura_db.findFactura(j + 1);
                            if (f != null) {
                                String xml = generarXMLFactura(f);
                                String cod = recepcionMasivaFactura(xml, 1);
                                if (cod != null) {
                                    ok++;
                                }
                            }
                            modelo.setValueAt(ok + " correctos", i, 2);
                        }
                    }
                } catch (Exception e) {
                    Util.error(e, "Error al ejecutar etapa IX");
                }
                return null;
            }
        };
        tarea.execute();
    }

    public void EtapaX(TableModel modelo) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    Instancias.jp_parametros.refrescar();
                    get_CUIS();
                    get_CUFD();
                    impuestos.soap.compraventa.ObjectFactory cvf = new impuestos.soap.compraventa.ObjectFactory();
                    for (int i = 0; i < modelo.getRowCount(); i++) {
                        int total = Integer.parseInt(modelo.getValueAt(i, 2).toString());
                        int ok = 0;
                        for (int j = 0; j < total; j++) {
                            Factura f = Instancias.factura_db.findFactura(j + 1);
                            if (f != null && f.getIce() != null && f.getIce().compareTo(java.math.BigDecimal.ZERO) > 0) {
                                SolicitudRecepcionMasiva sol = cvf.createSolicitudRecepcionMasiva();
                                sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
                                sol.setCodigoDocumentoSector(getIntParam("codigo_documento_sector"));
                                sol.setCodigoEmision(getIntParam("codigo_emision"));
                                sol.setCodigoModalidad(getIntParam("codigo_modalidad"));
                                sol.setCodigoPuntoVenta(tienePuntoVenta1() ? getPuntoVenta() : null);
                                sol.setCodigoSistema(getStrParam("codigo_sistema"));
                                sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
                                sol.setCufd(getStrParam("cufd"));
                                sol.setCuis(getStrParam("cuis"));
                                sol.setNit(NIT);
                                sol.setTipoFacturaDocumento(getIntParam("tipo_factura_documento"));

                                String xml = generarXMLFactura(f);
                                byte[] xmlBytes = xml.getBytes(StandardCharsets.UTF_8);
                                MessageDigest md = MessageDigest.getInstance("SHA-256");
                                byte[] hash = md.digest(xmlBytes);
                                StringBuilder hexHash = new StringBuilder();
                                for (byte b : hash) {
                                    hexHash.append(String.format("%02x", b));
                                }
                                sol.setArchivo(xmlBytes);
                                sol.setFechaEnvio(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS").format(new Date()));
                                sol.setHashArchivo(hexHash.toString());
                                sol.setCantidadFacturas(1);

                                RespuestaRecepcion resp = recepcionMasivaContratosYPFB(sol);
                                if (resp != null && resp.isTransaccion() != null && resp.isTransaccion()) {
                                    ok++;
                                }
                            }
                            modelo.setValueAt(ok + " correctos", i, 2);
                        }
                    }
                } catch (Exception e) {
                    Util.error(e, "Error al ejecutar etapa X");
                }
                return null;
            }
        };
        tarea.execute();
    }

    public void EtapaXI(TableModel modelo) {
        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    Instancias.jp_parametros.refrescar();
                    get_CUIS();
                    get_CUFD();
                    for (int i = 0; i < modelo.getRowCount(); i++) {
                        int total = Integer.parseInt(modelo.getValueAt(i, 2).toString());
                        int ok = 0;
                        for (int j = 0; j < total; j++) {
                            Factura f = Instancias.factura_db.findFactura(j + 1);
                            if (f != null && f.getCuf() != null) {
                                boolean r = revertirAnulacion(f.getCuf());
                                if (r) {
                                    ok++;
                                }
                            }
                            modelo.setValueAt(ok + " correctos", i, 2);
                        }
                    }
                } catch (Exception e) {
                    Util.error(e, "Error al ejecutar etapa XI");
                }
                return null;
            }
        };
        tarea.execute();
    }

    private void setModeloValue(TableModel modelo, int row, int col, Object val) {
        SwingWorker sw = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                modelo.setValueAt(val, row, col);
                return null;
            }
        };
        sw.execute();
    }

    public void crear_punto_venta(int numero) {
        try {
            impuestos.soap.operaciones.ObjectFactory factory = new impuestos.soap.operaciones.ObjectFactory();
            SolicitudRegistroPuntoVenta sol = factory.createSolicitudRegistroPuntoVenta();
            sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            sol.setCodigoModalidad(getIntParam("codigo_modalidad"));
            sol.setCodigoSistema(getStrParam("codigo_sistema"));
            sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
            sol.setCodigoTipoPuntoVenta(numero);
            sol.setCuis(verificarVigenciaCUIS());
            sol.setDescripcion("Punto de venta " + numero);
            sol.setNit(NIT);
            sol.setNombrePuntoVenta("PV-" + numero);

            RespuestaRegistroPuntoVenta resp = oper_servicios.registroPuntoVenta(sol);
            for (impuestos.soap.operaciones.MensajeServicio s : resp.getMensajesList()) {
                Util.log("msg registro punto venta: " + s.getCodigo() + " - " + s.getDescripcion());
            }
            if (resp.isTransaccion() != null && resp.isTransaccion()) {
                Util.log("Punto de venta registrado exitosamente, codigo: " + resp.getCodigoPuntoVenta());
            } else {
                Util.log("Error: la transaccion no fue exitosa");
            }
        } catch (Exception e) {
            Util.error(e, "Error al crear sucursal/punto de venta");
        }
    }

    public String listarPuntosVenta() {
        StringBuilder sb = new StringBuilder();
        try {
            impuestos.soap.operaciones.ObjectFactory factory = new impuestos.soap.operaciones.ObjectFactory();
            SolicitudConsultaPuntoVenta sol = factory.createSolicitudConsultaPuntoVenta();
            sol.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            sol.setCodigoSistema(getStrParam("codigo_sistema"));
            sol.setCodigoSucursal(getIntParam("codigo_sucursal"));
            sol.setCuis(verificarVigenciaCUIS());
            sol.setNit(NIT);

            RespuestaConsultaPuntoVenta resp = oper_servicios.consultaPuntoVenta(sol);
            for (impuestos.soap.operaciones.MensajeServicio s : resp.getMensajesList()) {
                Util.log("msg consulta punto venta: " + s.getCodigo() + " - " + s.getDescripcion());
            }
            if (resp.isTransaccion() != null && resp.isTransaccion()) {
                for (PuntosVentasDto pv : resp.getListaPuntosVentas()) {
                    String line = "Cod: " + pv.getCodigoPuntoVenta() + " | Nombre: " + pv.getNombrePuntoVenta() + " | Tipo: " + pv.getTipoPuntoVenta();
                    Util.log(line);
                    sb.append(line).append("\n");
                }
            } else {
                Util.log("No se pudieron listar los puntos de venta");
            }
        } catch (Exception e) {
            Util.error(e, "Error al listar puntos de venta");
        }
        return sb.toString();
    }

    public void guardarSucursal(int numero) {
        try {
            Parametros p = Instancias.parametros_db.findParametros("codigo_sucursal");
            if (p == null) {
                p = new Parametros("codigo_sucursal");
                p.setValor(String.valueOf(numero));
                p.setDescripcion("Codigo de sucursal asignado por SIN");
                Instancias.parametros_db.create(p);
            } else {
                p.setValor(String.valueOf(numero));
                Instancias.parametros_db.editar(p);
            }
            Instancias.jp_parametros.refrescar();
            parametros = Instancias.parametros_db.listar();
            Util.log("Sucursal guardada: codigo_sucursal = " + numero);
        } catch (Exception e) {
            Util.error(e, "Error al guardar sucursal");
        }
    }

    // --- Public sync methods for dynamic Etapa IV dialog ---
    public java.util.List<impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto> getCachedActividades() {
        return cachedActividades;
    }

    public java.util.List<impuestos.soap.sincronizacion.ActividadesDto> getCachedActividadesDesc() {
        return cachedActividadesDesc;
    }

    public String getDescripcionActividad(String codigoActividad) {
        for (impuestos.soap.sincronizacion.ActividadesDto a : cachedActividadesDesc) {
            if (codigoActividad != null && codigoActividad.equals(a.getCodigoCaeb())) {
                return a.getDescripcion() != null ? a.getDescripcion() : "";
            }
        }
        return "";
    }

    public java.util.List<impuestos.soap.sincronizacion.ProductosDto> getCachedProductos() {
        return cachedProductos;
    }

    public String buscarActividadParaSector(int docSector) {
        for (impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto a : cachedActividades) {
            if (a.getCodigoDocumentoSector() != null && a.getCodigoDocumentoSector() == docSector) {
                return a.getCodigoActividad();
            }
        }
        return "";
    }

    public String buscarProductoParaActividad(String actCod) {
        for (impuestos.soap.sincronizacion.ProductosDto p : cachedProductos) {
            if (actCod != null && actCod.equals(p.getCodigoActividad())) {
                return String.valueOf(p.getCodigoProducto());
            }
        }
        return "";
    }

    public int syncActividadesDescripcion(int puntoVenta) {
        cachedActividadesDesc.clear();
        setApiKeyHeaders();
        try {
            impuestos.soap.sincronizacion.ObjectFactory factory = new impuestos.soap.sincronizacion.ObjectFactory();
            impuestos.soap.sincronizacion.SolicitudSincronizacion s = factory.createSolicitudSincronizacion();
            s.setCuis(getStrParam("cuis"));
            s.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            s.setCodigoSistema(getStrParam("codigo_sistema"));
            s.setCodigoSucursal(getIntParam("codigo_sucursal"));
            s.setNit(NIT);
            if (puntoVenta > 0) {
                s.setCodigoPuntoVenta(factory.createSolicitudSincronizacionCodigoPuntoVenta(puntoVenta));
            }

            impuestos.soap.sincronizacion.RespuestaListaActividades resp
                    = sincro_servicios.sincronizarActividades(s);
            if (resp != null && resp.getListaActividades() != null) {
                cachedActividadesDesc.addAll(resp.getListaActividades());
                Util.log("Actividades (con descripcion) sincronizadas: " + cachedActividadesDesc.size());
                for (impuestos.soap.sincronizacion.ActividadesDto act : cachedActividadesDesc) {
                    Util.log("  " + act.getCodigoCaeb() + " - " + act.getDescripcion());
                }
                return cachedActividadesDesc.size();
            }
        } catch (Exception e) {
            Util.error(e, "Error syncActividadesDescripcion");
        }
        return 0;
    }

    public int syncActividadesDocSector(int puntoVenta) {
        cachedActividades.clear();
        setApiKeyHeaders();
        try {
            impuestos.soap.sincronizacion.ObjectFactory factory = new impuestos.soap.sincronizacion.ObjectFactory();
            impuestos.soap.sincronizacion.SolicitudSincronizacion s = factory.createSolicitudSincronizacion();
            s.setCuis(getStrParam("cuis"));
            s.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            s.setCodigoSistema(getStrParam("codigo_sistema"));
            s.setCodigoSucursal(getIntParam("codigo_sucursal"));
            s.setNit(NIT);
            if (puntoVenta > 0) {
                s.setCodigoPuntoVenta(factory.createSolicitudSincronizacionCodigoPuntoVenta(puntoVenta));
            }

            impuestos.soap.sincronizacion.RespuestaListaActividadesDocumentoSector resp
                    = sincro_servicios.sincronizarListaActividadesDocumentoSector(s);
            if (resp != null && resp.getListaActividadesDocumentoSector() != null) {
                cachedActividades.addAll(resp.getListaActividadesDocumentoSector());
                Util.log("Actividades Doc.Sector sincronizadas: " + cachedActividades.size());
                for (impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto act : cachedActividades) {
                    String desc = getDescripcionActividad(act.getCodigoActividad());
                    Util.log("  Actividad: " + act.getCodigoActividad() + " (docSector=" + act.getCodigoDocumentoSector() + ") " + desc);
                }
                return cachedActividades.size();
            }
        } catch (Exception e) {
            Util.error(e, "Error syncActividadesDocSector");
        }
        return 0;
    }

    public int syncProductos(int puntoVenta) {
        cachedProductos.clear();
        setApiKeyHeaders();
        try {
            impuestos.soap.sincronizacion.ObjectFactory factory = new impuestos.soap.sincronizacion.ObjectFactory();
            impuestos.soap.sincronizacion.SolicitudSincronizacion s = factory.createSolicitudSincronizacion();
            s.setCuis(getStrParam("cuis"));
            s.setCodigoAmbiente(getIntParam("codigo_ambiente"));
            s.setCodigoSistema(getStrParam("codigo_sistema"));
            s.setCodigoSucursal(getIntParam("codigo_sucursal"));
            s.setNit(NIT);
            if (puntoVenta > 0) {
                s.setCodigoPuntoVenta(factory.createSolicitudSincronizacionCodigoPuntoVenta(puntoVenta));
            }

            impuestos.soap.sincronizacion.RespuestaListaProductos resp
                    = sincro_servicios.sincronizarListaProductosServicios(s);
            if (resp != null && resp.getListaCodigos() != null) {
                cachedProductos.addAll(resp.getListaCodigos());
                Util.log("Productos sincronizados: " + cachedProductos.size());
                for (impuestos.soap.sincronizacion.ProductosDto prod : cachedProductos) {
                    Util.log("  Producto: act=" + prod.getCodigoActividad() + " cod=" + prod.getCodigoProducto() + " - " + prod.getDescripcionProducto());
                }
                return cachedProductos.size();
            }
        } catch (Exception e) {
            Util.error(e, "Error syncProductos");
        }
        return 0;
    }

    /**
     * Run certification tests with the given configuration.
     */
    public void ejecutarPruebaIV(final java.util.List<ConfigPruebaIV> configs) {
        javax.swing.SwingWorker tarea = new javax.swing.SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    modelo.clases.Pedido pedidoTest = null;
                    java.util.List<modelo.clases.Pedido> pedidos = Instancias.pedidos_db.findPedidoEntities();
                    if (pedidos != null && !pedidos.isEmpty()) {
                        pedidoTest = pedidos.get(0);
                    } else {
                        javax.persistence.EntityManager em = Instancias.factura_db.getEntityManager();
                        try {
                            em.getTransaction().begin();
                            modelo.clases.Cliente c = new modelo.clases.Cliente("9999999");
                            c.setNombre("Cliente Prueba Certificacion");
                            em.persist(c);
                            pedidoTest = new modelo.clases.Pedido();
                            pedidoTest.setCliente(c);
                            pedidoTest.setTotal(100f);
                            pedidoTest.setSubtotal(100f);
                            pedidoTest.setEfectivo(100f);
                            pedidoTest.setCambio(0f);
                            pedidoTest.setDescuento(0f);
                            pedidoTest.setFecha(new java.util.Date());
                            pedidoTest.setFinalizado(true);
                            pedidoTest.setAnulado(false);
                            em.persist(pedidoTest);
                            em.getTransaction().commit();
                        } finally {
                            em.close();
                        }
                    }

                    for (ConfigPruebaIV cfg : configs) {
                        // Set parameters
                        Parametros ppv = get_Parametro("punto_venta", true);
                        ppv.setValor(String.valueOf(cfg.puntoVenta));
                        Instancias.parametros_db.editar(ppv);
                        Parametros pmod = get_Parametro("codigo_modalidad", true);
                        pmod.setValor(String.valueOf(cfg.modalidad));
                        Instancias.parametros_db.editar(pmod);
                        Parametros pem = get_Parametro("codigo_emision", true);
                        pem.setValor(String.valueOf(cfg.emision));
                        Instancias.parametros_db.editar(pem);
                        Parametros pds = get_Parametro("codigo_documento_sector", true);
                        pds.setValor(String.valueOf(cfg.documentoSector));
                        Instancias.parametros_db.editar(pds);
                        Parametros ptf = get_Parametro("tipo_factura_documento", true);
                        ptf.setValor(String.valueOf(cfg.tipoFactura));
                        Instancias.parametros_db.editar(ptf);
                        // Set actividad and producto for XML generation
                        Parametros pact = get_Parametro("actividad_economica", true);
                        pact.setValor(cfg.actividadEconomica);
                        Instancias.parametros_db.editar(pact);
                        Parametros pprod = get_Parametro("codigo_producto_sin", true);
                        pprod.setValor(cfg.codigoProductoSin);
                        Instancias.parametros_db.editar(pprod);

                        Instancias.jp_parametros.refrescar();
                        get_CUIS();
                        get_CUFD();
                        Util.log("--- Ejecutando prueba IV: Mod=" + cfg.modalidad + " Em=" + cfg.emision
                                + " PV=" + cfg.puntoVenta + " DocSec=" + cfg.documentoSector
                                + " TipoFact=" + cfg.tipoFactura + " Act=" + cfg.actividadEconomica
                                + " Prod=" + cfg.codigoProductoSin + " x" + cfg.cantidad);

                        int ok = 0;
                        for (int j = 0; j < cfg.cantidad; j++) {
                            Factura f = new Factura();
                            f.setNumeroFactura(Instancias.factura_db.getSiguienteNumeroFactura());
                            f.setNitCi("9999999");
                            f.setRazonSocial("Cliente Prueba Certificacion");
                            f.setMontoTotal(java.math.BigDecimal.valueOf(100));
                            f.setMontoTotalSujetoIva(java.math.BigDecimal.valueOf(100));
                            f.setDescuento(java.math.BigDecimal.ZERO);
                            f.setIce(java.math.BigDecimal.ZERO);
                            f.setImporteExcento(java.math.BigDecimal.ZERO);
                            f.setFechaEmision(new java.util.Date());
                            f.setEstado("VALIDA");
                            f.setLeyenda(getStrParam("leyenda"));
                            f.setTipoDocumentoSector(cfg.documentoSector);
                            f.setCodigoMetodoPago(1);
                            f.setCuis(getStrParam("cuis"));
                            f.setCufd(getStrParam("cufd"));
                            f.setNumeroAutorizacion("");
                            f.setLlaveDosificacion("");
                            f.setPedido(pedidoTest);
                            java.util.List<modelo.clases.FacturaDetalle> detalles = new java.util.ArrayList<>();
                            modelo.clases.FacturaDetalle det = new modelo.clases.FacturaDetalle();
                            det.setDescripcion("Producto prueba certificacion");
                            det.setCantidad(java.math.BigDecimal.ONE);
                            det.setPrecioUnitario(java.math.BigDecimal.valueOf(100));
                            det.setMontoDescuento(java.math.BigDecimal.ZERO);
                            det.setSubtotal(java.math.BigDecimal.valueOf(100));
                            det.setPosicion(1);
                            det.setFactura(f);
                            detalles.add(det);
                            f.setFacturaDetalleList(detalles);
                            f.setCodigoControl("0000");
                            String cod = emitirFactura(f);
                            if (cod != null) {
                                ok++;
                            }
                        }
                        Util.log("--- Resultado: " + ok + "/" + cfg.cantidad + " correctos");
                    }
                } catch (Exception e) {
                    Util.error(e, "Error en prueba IV");
                }
                return null;
            }
        };
        tarea.execute();
    }

    /**
     * Configuration for one test case in Etapa IV.
     */
    public static class ConfigPruebaIV {

        public String actividadEconomica;
        public String codigoProductoSin;
        public int puntoVenta;
        public int documentoSector;
        public int tipoFactura;
        public int cantidad;
        public int modalidad;
        public int emision;

        public ConfigPruebaIV(String actividadEconomica, String codigoProductoSin, int puntoVenta, int documentoSector, int tipoFactura, int cantidad) {
            this(actividadEconomica, codigoProductoSin, puntoVenta, documentoSector, tipoFactura, cantidad, 2, 1);
        }

        public ConfigPruebaIV(String actividadEconomica, String codigoProductoSin, int puntoVenta, int documentoSector, int tipoFactura, int cantidad, int modalidad, int emision) {
            this.actividadEconomica = actividadEconomica;
            this.codigoProductoSin = codigoProductoSin;
            this.puntoVenta = puntoVenta;
            this.documentoSector = documentoSector;
            this.tipoFactura = tipoFactura;
            this.cantidad = cantidad;
            this.modalidad = modalidad;
            this.emision = emision;
        }

        @Override
        public String toString() {
            return "Mod=" + modalidad + " Em=" + emision + " PV=" + puntoVenta + " DocSec=" + documentoSector
                    + " TipoFact=" + tipoFactura + " Act=" + actividadEconomica + " Prod=" + codigoProductoSin + " x" + cantidad;
        }
    }

    public java.util.List<Integer> getAvailableDocSectores() {
        java.util.Set<Integer> sectores = new java.util.LinkedHashSet<>();
        for (impuestos.soap.sincronizacion.ActividadesDocumentoSectorDto a : cachedActividades) {
            if (a.getCodigoDocumentoSector() != null) {
                sectores.add(a.getCodigoDocumentoSector());
            }
        }
        return new java.util.ArrayList<>(sectores);
    }
}
