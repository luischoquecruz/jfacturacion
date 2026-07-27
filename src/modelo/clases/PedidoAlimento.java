/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.clases;

import java.io.Serializable;
import java.util.Date;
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
 * @author Luis
 */
@Entity
@Table(name = "pedido_alimento")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "PedidoAlimento.findAll", query = "SELECT p FROM PedidoAlimento p")
    , @NamedQuery(name = "PedidoAlimento.findByIdPedido", query = "SELECT p FROM PedidoAlimento p WHERE p.pedidoAlimentoPK.idPedido = :idPedido")
    , @NamedQuery(name = "PedidoAlimento.findByIdAlimento", query = "SELECT p FROM PedidoAlimento p WHERE p.pedidoAlimentoPK.idAlimento = :idAlimento")
    , @NamedQuery(name = "PedidoAlimento.findByCantidad", query = "SELECT p FROM PedidoAlimento p WHERE p.cantidad = :cantidad")
    , @NamedQuery(name = "PedidoAlimento.findByPrecio", query = "SELECT p FROM PedidoAlimento p WHERE p.precio = :precio")
    , @NamedQuery(name = "PedidoAlimento.findBySubtotal", query = "SELECT p FROM PedidoAlimento p WHERE p.subtotal = :subtotal")
    , @NamedQuery(name = "PedidoAlimento.findByObservacion", query = "SELECT p FROM PedidoAlimento p WHERE p.observacion = :observacion")
    , @NamedQuery(name = "PedidoAlimento.findByEstado", query = "SELECT p FROM PedidoAlimento p WHERE p.estado = :estado")
    , @NamedQuery(name = "PedidoAlimento.findByEntregado", query = "SELECT p FROM PedidoAlimento p WHERE p.entregado = :entregado")})
public class PedidoAlimento implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected PedidoAlimentoPK pedidoAlimentoPK;
    private Integer cantidad;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    private Float precio;
    private Float subtotal;
    private String observacion;
    private String estado;
    private Boolean entregado=false;//valor por defecto
    @Temporal(TemporalType.TIME)
    private Date fecha;
    @JoinColumn(name = "id_alimento", referencedColumnName = "id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private AlimentoCocina alimentoCocina;
    @JoinColumn(name = "id_pedido", referencedColumnName = "id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Pedido pedido;

    public PedidoAlimento() {
    }

    public PedidoAlimento(PedidoAlimentoPK pedidoAlimentoPK) {
        this.pedidoAlimentoPK = pedidoAlimentoPK;
    }

    public PedidoAlimento(int idPedido, int idAlimento) {
        this.pedidoAlimentoPK = new PedidoAlimentoPK(idPedido, idAlimento);
    }

    public PedidoAlimentoPK getPedidoAlimentoPK() {
        return pedidoAlimentoPK;
    }

    public void setPedidoAlimentoPK(PedidoAlimentoPK pedidoAlimentoPK) {
        this.pedidoAlimentoPK = pedidoAlimentoPK;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Float getPrecio() {
        return precio;
    }

    public void setPrecio(Float precio) {
        this.precio = precio;
    }

    public Float getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Float subtotal) {
        this.subtotal = subtotal;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Boolean getEntregado() {
        return entregado;
    }

    public void setEntregado(Boolean entregado) {
        this.entregado = entregado;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public AlimentoCocina getAlimentoCocina() {
        return alimentoCocina;
    }

    public void setAlimentoCocina(AlimentoCocina alimentoCocina) {
        this.alimentoCocina = alimentoCocina;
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
        hash += (pedidoAlimentoPK != null ? pedidoAlimentoPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof PedidoAlimento)) {
            return false;
        }
        PedidoAlimento other = (PedidoAlimento) object;
        if ((this.pedidoAlimentoPK == null && other.pedidoAlimentoPK != null) || (this.pedidoAlimentoPK != null && !this.pedidoAlimentoPK.equals(other.pedidoAlimentoPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.clases.PedidoAlimento[ pedidoAlimentoPK=" + pedidoAlimentoPK + " ]";
    }

}
