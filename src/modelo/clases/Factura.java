package modelo.clases;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

@Entity
@Table(name = "factura")
@NamedQueries({
    @NamedQuery(name = "Factura.findAll", query = "SELECT f FROM Factura f ORDER BY f.fechaEmision DESC")
    , @NamedQuery(name = "Factura.findById", query = "SELECT f FROM Factura f WHERE f.id = :id")
    , @NamedQuery(name = "Factura.findByNumeroFactura", query = "SELECT f FROM Factura f WHERE f.numeroFactura = :numeroFactura")
    , @NamedQuery(name = "Factura.findByEstado", query = "SELECT f FROM Factura f WHERE f.estado = :estado")
    , @NamedQuery(name = "Factura.findByIdPedido", query = "SELECT f FROM Factura f WHERE f.pedido.id = :idPedido")
    , @NamedQuery(name = "Factura.findByFechaEmisionBetween", query = "SELECT f FROM Factura f WHERE f.fechaEmision BETWEEN :desde AND :hasta ORDER BY f.fechaEmision DESC")
    , @NamedQuery(name = "Factura.findByNitCi", query = "SELECT f FROM Factura f WHERE f.nitCi = :nitCi")})
public class Factura implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    private Integer id;

    @Column(name = "numero_factura")
    private Integer numeroFactura;

    @Column(name = "numero_autorizacion")
    private String numeroAutorizacion;

    @Column(name = "cuf")
    private String cuf;

    @Column(name = "codigo_control")
    private String codigoControl;

    @Column(name = "nit_ci")
    private String nitCi;

    @Column(name = "razon_social")
    private String razonSocial;

    @Column(name = "monto_total")
    private BigDecimal montoTotal;

    @Column(name = "monto_total_sujeto_iva")
    private BigDecimal montoTotalSujetoIva;

    @Column(name = "descuento")
    private BigDecimal descuento;

    @Column(name = "ice")
    private BigDecimal ice;

    @Column(name = "importe_excento")
    private BigDecimal importeExcento;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_emision")
    private Date fechaEmision;

    @Column(name = "estado")
    private String estado;

    @Column(name = "llave_dosificacion")
    private String llaveDosificacion;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_limite_emision")
    private Date fechaLimiteEmision;

    @Column(name = "leyenda")
    private String leyenda;

    @Column(name = "codigo_qr")
    private String codigoQr;

    @Column(name = "pdf_generado")
    private byte[] pdfGenerado;

    @Column(name = "xml_generado")
    private String xmlGenerado;

    @Column(name = "cufd")
    private String cufd;

    @Column(name = "cuis")
    private String cuis;

    @Column(name = "tipo_documento_sector")
    private Integer tipoDocumentoSector;

    @Column(name = "codigo_metodo_pago")
    private Integer codigoMetodoPago;

    @Column(name = "numero_tarjeta")
    private String numeroTarjeta;

    @Column(name = "tipo_documento_identidad")
    private Integer tipoDocumentoIdentidad;

    @Column(name = "complemento")
    private String complemento;

    @JoinColumn(name = "id_pedido", referencedColumnName = "id")
    @ManyToOne(optional = false)
    private Pedido pedido;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "factura")
    private List<FacturaDetalle> facturaDetalleList;

    public Factura() {
    }

    public Factura(Integer id) {
        this.id = id;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(Integer numeroFactura) { this.numeroFactura = numeroFactura; }
    public String getNumeroAutorizacion() { return numeroAutorizacion; }
    public void setNumeroAutorizacion(String numeroAutorizacion) { this.numeroAutorizacion = numeroAutorizacion; }
    public String getCuf() { return cuf; }
    public void setCuf(String cuf) { this.cuf = cuf; }
    public String getCodigoControl() { return codigoControl; }
    public void setCodigoControl(String codigoControl) { this.codigoControl = codigoControl; }
    public String getNitCi() { return nitCi; }
    public void setNitCi(String nitCi) { this.nitCi = nitCi; }
    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }
    public BigDecimal getMontoTotal() { return montoTotal; }
    public void setMontoTotal(BigDecimal montoTotal) { this.montoTotal = montoTotal; }
    public BigDecimal getMontoTotalSujetoIva() { return montoTotalSujetoIva; }
    public void setMontoTotalSujetoIva(BigDecimal montoTotalSujetoIva) { this.montoTotalSujetoIva = montoTotalSujetoIva; }
    public BigDecimal getDescuento() { return descuento; }
    public void setDescuento(BigDecimal descuento) { this.descuento = descuento; }
    public BigDecimal getIce() { return ice; }
    public void setIce(BigDecimal ice) { this.ice = ice; }
    public BigDecimal getImporteExcento() { return importeExcento; }
    public void setImporteExcento(BigDecimal importeExcento) { this.importeExcento = importeExcento; }
    public Date getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(Date fechaEmision) { this.fechaEmision = fechaEmision; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getLlaveDosificacion() { return llaveDosificacion; }
    public void setLlaveDosificacion(String llaveDosificacion) { this.llaveDosificacion = llaveDosificacion; }
    public Date getFechaLimiteEmision() { return fechaLimiteEmision; }
    public void setFechaLimiteEmision(Date fechaLimiteEmision) { this.fechaLimiteEmision = fechaLimiteEmision; }
    public String getLeyenda() { return leyenda; }
    public void setLeyenda(String leyenda) { this.leyenda = leyenda; }
    public String getCodigoQr() { return codigoQr; }
    public void setCodigoQr(String codigoQr) { this.codigoQr = codigoQr; }
    public byte[] getPdfGenerado() { return pdfGenerado; }
    public void setPdfGenerado(byte[] pdfGenerado) { this.pdfGenerado = pdfGenerado; }
    public String getXmlGenerado() { return xmlGenerado; }
    public void setXmlGenerado(String xmlGenerado) { this.xmlGenerado = xmlGenerado; }
    public String getCufd() { return cufd; }
    public void setCufd(String cufd) { this.cufd = cufd; }
    public String getCuis() { return cuis; }
    public void setCuis(String cuis) { this.cuis = cuis; }
    public Integer getTipoDocumentoSector() { return tipoDocumentoSector; }
    public void setTipoDocumentoSector(Integer tipoDocumentoSector) { this.tipoDocumentoSector = tipoDocumentoSector; }
    public Integer getCodigoMetodoPago() { return codigoMetodoPago; }
    public void setCodigoMetodoPago(Integer codigoMetodoPago) { this.codigoMetodoPago = codigoMetodoPago; }
    public String getNumeroTarjeta() { return numeroTarjeta; }
    public void setNumeroTarjeta(String numeroTarjeta) { this.numeroTarjeta = numeroTarjeta; }
    public Integer getTipoDocumentoIdentidad() { return tipoDocumentoIdentidad; }
    public void setTipoDocumentoIdentidad(Integer tipoDocumentoIdentidad) { this.tipoDocumentoIdentidad = tipoDocumentoIdentidad; }
    public String getComplemento() { return complemento; }
    public void setComplemento(String complemento) { this.complemento = complemento; }
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public List<FacturaDetalle> getFacturaDetalleList() { return facturaDetalleList; }
    public void setFacturaDetalleList(List<FacturaDetalle> facturaDetalleList) { this.facturaDetalleList = facturaDetalleList; }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Factura)) {
            return false;
        }
        Factura other = (Factura) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Factura #" + numeroFactura + " [" + estado + "]";
    }
}
