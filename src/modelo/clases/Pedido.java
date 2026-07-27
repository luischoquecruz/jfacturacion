/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.clases;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 *
 * @author usuario
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "Pedido.findAll", query = "SELECT p FROM Pedido p")
    , @NamedQuery(name = "Pedido.findById", query = "SELECT p FROM Pedido p WHERE p.id = :id")
    , @NamedQuery(name = "Pedido.findByFecha", query = "SELECT p FROM Pedido p WHERE p.fecha = :fecha")
    , @NamedQuery(name = "Pedido.findByFinalizado", query = "SELECT p FROM Pedido p WHERE p.finalizado = :finalizado")
    , @NamedQuery(name = "Pedido.findByAnulado", query = "SELECT p FROM Pedido p WHERE p.anulado = :anulado")
    , @NamedQuery(name = "Pedido.findByTotal", query = "SELECT p FROM Pedido p WHERE p.total = :total")
    , @NamedQuery(name = "Pedido.findByDescuento", query = "SELECT p FROM Pedido p WHERE p.descuento = :descuento")
    , @NamedQuery(name = "Pedido.findBySubtotal", query = "SELECT p FROM Pedido p WHERE p.subtotal = :subtotal")
    , @NamedQuery(name = "Pedido.findByEfectivo", query = "SELECT p FROM Pedido p WHERE p.efectivo = :efectivo")
    , @NamedQuery(name = "Pedido.findByCambio", query = "SELECT p FROM Pedido p WHERE p.cambio = :cambio")
    , @NamedQuery(name = "Pedido.findByTiquete", query = "SELECT p FROM Pedido p WHERE p.tiquete = :tiquete")})
public class Pedido implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    private Integer id;
    @Temporal(TemporalType.TIMESTAMP)
    private Date fecha;
    private Boolean finalizado;
    private Boolean anulado;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    private Float total;
    private Float descuento;
    private Float subtotal;
    private Float efectivo;
    private Float cambio;
    private Integer tiquete;
    @ManyToMany(mappedBy = "pedidoList")
    private List<Casillero> casilleroList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "pedido")
    private List<PedidoAlimento> pedidoAlimentoList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "pedido")
    private List<PedidoCuarto> pedidoCuartoList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "pedido")
    private List<Venta> ventaList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "pedido")
    private List<PedidoProducto> pedidoProductoList;
    @JoinColumn(name = "ci_cliente", referencedColumnName = "ci")
    @ManyToOne
    private Cliente cliente;
    @JoinColumn(name = "id_usuario", referencedColumnName = "id")
    @ManyToOne
    private Usuario usuario;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "pedido")
    private List<PedidoHistorial> pedidoHistorialList;

    public Pedido() {
    }

    public Pedido(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Boolean getFinalizado() {
        return finalizado;
    }

    public void setFinalizado(Boolean finalizado) {
        this.finalizado = finalizado;
    }

    public Boolean getAnulado() {
        return anulado;
    }

    public void setAnulado(Boolean anulado) {
        this.anulado = anulado;
    }

    public Float getTotal() {
        return total;
    }

    public void setTotal(Float total) {
        this.total = total;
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

    public Float getEfectivo() {
        return efectivo;
    }

    public void setEfectivo(Float efectivo) {
        this.efectivo = efectivo;
    }

    public Float getCambio() {
        return cambio;
    }

    public void setCambio(Float cambio) {
        this.cambio = cambio;
    }

    public Integer getTiquete() {
        return tiquete;
    }

    public void setTiquete(Integer tiquete) {
        this.tiquete = tiquete;
    }

    public List<Casillero> getCasilleroList() {
        return casilleroList;
    }

    public void setCasilleroList(List<Casillero> casilleroList) {
        this.casilleroList = casilleroList;
    }

    public List<PedidoAlimento> getPedidoAlimentoList() {
        return pedidoAlimentoList;
    }

    public void setPedidoAlimentoList(List<PedidoAlimento> pedidoAlimentoList) {
        this.pedidoAlimentoList = pedidoAlimentoList;
    }

    public List<PedidoCuarto> getPedidoCuartoList() {
        return pedidoCuartoList;
    }

    public void setPedidoCuartoList(List<PedidoCuarto> pedidoCuartoList) {
        this.pedidoCuartoList = pedidoCuartoList;
    }

    public List<Venta> getVentaList() {
        return ventaList;
    }

    public void setVentaList(List<Venta> ventaList) {
        this.ventaList = ventaList;
    }

    public List<PedidoProducto> getPedidoProductoList() {
        return pedidoProductoList;
    }

    public void setPedidoProductoList(List<PedidoProducto> pedidoProductoList) {
        this.pedidoProductoList = pedidoProductoList;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public List<PedidoHistorial> getPedidoHistorialList() {
        return pedidoHistorialList;
    }

    public void setPedidoHistorialList(List<PedidoHistorial> pedidoHistorialList) {
        this.pedidoHistorialList = pedidoHistorialList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Pedido)) {
            return false;
        }
        Pedido other = (Pedido) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        String s="";
        for(Casillero c:casilleroList){
            s+=c.getId()+"|";
        }
        if(s.trim().isEmpty()){
            s="-";
        }
        return s;
    }
    
}
