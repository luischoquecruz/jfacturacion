/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.clases;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 *
 * @author usuario
 */
@Entity
@Table(name = "pedido_historial")
@NamedQueries({
    @NamedQuery(name = "PedidoHistorial.findAll", query = "SELECT p FROM PedidoHistorial p")
    , @NamedQuery(name = "PedidoHistorial.findByFecha", query = "SELECT p FROM PedidoHistorial p WHERE p.fecha = :fecha")
    , @NamedQuery(name = "PedidoHistorial.findByDescripcion", query = "SELECT p FROM PedidoHistorial p WHERE p.descripcion = :descripcion")
    , @NamedQuery(name = "PedidoHistorial.findByCantidad", query = "SELECT p FROM PedidoHistorial p WHERE p.cantidad = :cantidad")
    , @NamedQuery(name = "PedidoHistorial.findByPrecio", query = "SELECT p FROM PedidoHistorial p WHERE p.precio = :precio")
    , @NamedQuery(name = "PedidoHistorial.findByDescuento", query = "SELECT p FROM PedidoHistorial p WHERE p.descuento = :descuento")
    , @NamedQuery(name = "PedidoHistorial.findBySubtotal", query = "SELECT p FROM PedidoHistorial p WHERE p.subtotal = :subtotal")
    , @NamedQuery(name = "PedidoHistorial.findByTipo", query = "SELECT p FROM PedidoHistorial p WHERE p.tipo = :tipo")
    , @NamedQuery(name = "PedidoHistorial.findByEstado", query = "SELECT p FROM PedidoHistorial p WHERE p.estado = :estado")})
public class PedidoHistorial implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date fecha;
    private String descripcion;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    private Float cantidad;
    private Float precio;
    private Float descuento;
    private Float subtotal;
    private String tipo;
    private String estado;
    @JoinColumn(name = "id_pedido", referencedColumnName = "id")
    @ManyToOne(optional = false)
    private Pedido pedido;
    @JoinColumn(name = "id_usuario", referencedColumnName = "id")
    @ManyToOne
    private Usuario usuario;

    public PedidoHistorial() {
    }

    public PedidoHistorial(Date fecha) {
        this.fecha = fecha;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Float getCantidad() {
        return cantidad;
    }

    public void setCantidad(Float cantidad) {
        this.cantidad = cantidad;
    }

    public Float getPrecio() {
        return precio;
    }

    public void setPrecio(Float precio) {
        this.precio = precio;
    }

    public Float getDescuento() {
        return descuento;
    }

    public void setDescuento(Float descuento) {
        this.descuento = descuento;
    }

    public Float getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Float subtotal) {
        this.subtotal = subtotal;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (fecha != null ? fecha.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof PedidoHistorial)) {
            return false;
        }
        PedidoHistorial other = (PedidoHistorial) object;
        if ((this.fecha == null && other.fecha != null) || (this.fecha != null && !this.fecha.equals(other.fecha))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.clases.PedidoHistorial[ fecha=" + fecha + " ]";
    }
    
}
