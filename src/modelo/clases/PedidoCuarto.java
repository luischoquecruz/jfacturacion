/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.clases;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author usuario
 */
@Entity
@Table(name = "pedido_cuarto")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "PedidoCuarto.findAll", query = "SELECT p FROM PedidoCuarto p")
    , @NamedQuery(name = "PedidoCuarto.findByIdPedido", query = "SELECT p FROM PedidoCuarto p WHERE p.pedidoCuartoPK.idPedido = :idPedido")
    , @NamedQuery(name = "PedidoCuarto.findByIdCuarto", query = "SELECT p FROM PedidoCuarto p WHERE p.pedidoCuartoPK.idCuarto = :idCuarto")
    , @NamedQuery(name = "PedidoCuarto.findByHoraInicio", query = "SELECT p FROM PedidoCuarto p WHERE p.horaInicio = :horaInicio")
    , @NamedQuery(name = "PedidoCuarto.findByHoraFinal", query = "SELECT p FROM PedidoCuarto p WHERE p.horaFinal = :horaFinal")
    , @NamedQuery(name = "PedidoCuarto.findByCosto", query = "SELECT p FROM PedidoCuarto p WHERE p.costo = :costo")
    , @NamedQuery(name = "PedidoCuarto.findByObservaciones", query = "SELECT p FROM PedidoCuarto p WHERE p.observaciones = :observaciones")
    , @NamedQuery(name = "PedidoCuarto.findByHoras", query = "SELECT p FROM PedidoCuarto p WHERE p.horas = :horas")
    , @NamedQuery(name = "PedidoCuarto.findBySubtotal", query = "SELECT p FROM PedidoCuarto p WHERE p.subtotal = :subtotal")})
public class PedidoCuarto implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected PedidoCuartoPK pedidoCuartoPK;
    @Column(name = "hora_inicio")
    @Temporal(TemporalType.TIMESTAMP)
    private Date horaInicio;
    @Column(name = "hora_final")
    @Temporal(TemporalType.TIMESTAMP)
    private Date horaFinal;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    private Float costo;
    private String observaciones;
    private Float horas;
    private Float subtotal;

    @Temporal(TemporalType.TIME)
    private Date fecha;
    @JoinColumn(name = "id_cuarto", referencedColumnName = "id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private CuartoPrivado cuartoPrivado;
    @JoinColumn(name = "id_pedido", referencedColumnName = "id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Pedido pedido;

    public PedidoCuarto() {
    }

    public PedidoCuarto(PedidoCuartoPK pedidoCuartoPK) {
        this.pedidoCuartoPK = pedidoCuartoPK;
    }

    public PedidoCuarto(int idPedido, int idCuarto) {
        this.pedidoCuartoPK = new PedidoCuartoPK(idPedido, idCuarto);
    }

    public PedidoCuartoPK getPedidoCuartoPK() {
        return pedidoCuartoPK;
    }

    public void setPedidoCuartoPK(PedidoCuartoPK pedidoCuartoPK) {
        this.pedidoCuartoPK = pedidoCuartoPK;
    }

    public Date getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(Date horaInicio) {
        this.horaInicio = horaInicio;
    }

    public Date getHoraFinal() {
        return horaFinal;
    }

    public void setHoraFinal(Date horaFinal) {
        this.horaFinal = horaFinal;
    }

    public Float getCosto() {
        return costo;
    }

    public void setCosto(Float costo) {
        this.costo = costo;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Float getHoras() {
        return horas;
    }

    public void setHoras(Float horas) {
        this.horas = horas;
    }

    public Float getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Float subtotal) {
        this.subtotal = subtotal;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public CuartoPrivado getCuartoPrivado() {
        return cuartoPrivado;
    }

    public void setCuartoPrivado(CuartoPrivado cuartoPrivado) {
        this.cuartoPrivado = cuartoPrivado;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (pedidoCuartoPK != null ? pedidoCuartoPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof PedidoCuarto)) {
            return false;
        }
        PedidoCuarto other = (PedidoCuarto) object;
        if ((this.pedidoCuartoPK == null && other.pedidoCuartoPK != null) || (this.pedidoCuartoPK != null && !this.pedidoCuartoPK.equals(other.pedidoCuartoPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.clases.PedidoCuarto[ pedidoCuartoPK=" + pedidoCuartoPK + " ]";
    }

}
