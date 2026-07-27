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
@Table(name = "pedido_producto")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "PedidoProducto.findAll", query = "SELECT p FROM PedidoProducto p")
    , @NamedQuery(name = "PedidoProducto.findByIdPedido", query = "SELECT p FROM PedidoProducto p WHERE p.pedidoProductoPK.idPedido = :idPedido")
    , @NamedQuery(name = "PedidoProducto.findByIdProducto", query = "SELECT p FROM PedidoProducto p WHERE p.pedidoProductoPK.idProducto = :idProducto")
    , @NamedQuery(name = "PedidoProducto.findByCantidad", query = "SELECT p FROM PedidoProducto p WHERE p.cantidad = :cantidad")
    , @NamedQuery(name = "PedidoProducto.findByPrecio", query = "SELECT p FROM PedidoProducto p WHERE p.precio = :precio")
    , @NamedQuery(name = "PedidoProducto.findBySubtotal", query = "SELECT p FROM PedidoProducto p WHERE p.subtotal = :subtotal")
    , @NamedQuery(name = "PedidoProducto.findByObservacion", query = "SELECT p FROM PedidoProducto p WHERE p.observacion = :observacion")})
public class PedidoProducto implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected PedidoProductoPK pedidoProductoPK;
    private Integer cantidad;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    private Float precio;
    private Float subtotal;
    private String observacion;
    @Temporal(TemporalType.TIME)
    private Date fecha;
    @JoinColumn(name = "id_pedido", referencedColumnName = "id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Pedido pedido;
    @JoinColumn(name = "id_producto", referencedColumnName = "id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Producto producto;

    public PedidoProducto() {
    }

    public PedidoProducto(PedidoProductoPK pedidoProductoPK) {
        this.pedidoProductoPK = pedidoProductoPK;
    }

    public PedidoProducto(int idPedido, int idProducto) {
        this.pedidoProductoPK = new PedidoProductoPK(idPedido, idProducto);
    }

    public PedidoProductoPK getPedidoProductoPK() {
        return pedidoProductoPK;
    }

    public void setPedidoProductoPK(PedidoProductoPK pedidoProductoPK) {
        this.pedidoProductoPK = pedidoProductoPK;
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

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (pedidoProductoPK != null ? pedidoProductoPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof PedidoProducto)) {
            return false;
        }
        PedidoProducto other = (PedidoProducto) object;
        if ((this.pedidoProductoPK == null && other.pedidoProductoPK != null) || (this.pedidoProductoPK != null && !this.pedidoProductoPK.equals(other.pedidoProductoPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.clases.PedidoProducto[ pedidoProductoPK=" + pedidoProductoPK + " ]";
    }

}
