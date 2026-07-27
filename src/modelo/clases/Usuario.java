/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.clases;

import java.io.Serializable;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;

/**
 *
 * @author Cepi
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "Usuario.findAll", query = "SELECT u FROM Usuario u")
    , @NamedQuery(name = "Usuario.findById", query = "SELECT u FROM Usuario u WHERE u.id = :id")
    , @NamedQuery(name = "Usuario.findByClave", query = "SELECT u FROM Usuario u WHERE u.clave = :clave")
    , @NamedQuery(name = "Usuario.findByNombre", query = "SELECT u FROM Usuario u WHERE u.nombre = :nombre")
    , @NamedQuery(name = "Usuario.findByPermiso", query = "SELECT u FROM Usuario u WHERE u.permiso = :permiso")
    , @NamedQuery(name = "Usuario.findByCargo", query = "SELECT u FROM Usuario u WHERE u.cargo = :cargo")})
public class Usuario implements Serializable,Cloneable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    private String id;
    private String clave;
    private String nombre;
    private Boolean permiso;
    private String cargo;
    @ManyToMany(mappedBy = "usuarioList")
    private List<Rol> rolList;
    @OneToMany(mappedBy = "usuario")
    private List<Compra> compraList;
    @OneToMany(mappedBy = "usuario")
    private List<PagosClientes> pagosClientesList;
    @OneToMany(mappedBy = "usuario")
    private List<Inversion> inversionList;
    @OneToMany(mappedBy = "usuario")
    private List<Baja> bajaList;
    @OneToMany(mappedBy = "usuario")
    private List<Pedido> pedidoList;
    @OneToMany(mappedBy = "usuario")
    private List<Reserva> reservaList;
    @OneToMany(mappedBy = "usuario")
    private List<PedidoHistorial> pedidoHistorialList;
    @OneToMany(mappedBy = "usuario")
    private List<Mensualidad> mensualidadList;
    @OneToMany(mappedBy = "usuario")
    private List<Pagos> pagosList;
    @OneToMany(mappedBy = "usuario")
    private List<Recaudacion> recaudacionList;
    @OneToMany(mappedBy = "usuario1")
    private List<Recaudacion> recaudacionList1;

    public Usuario() {
    }

    public Usuario(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Boolean getPermiso() {
        return permiso;
    }

    public void setPermiso(Boolean permiso) {
        this.permiso = permiso;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public List<Rol> getRolList() {
        return rolList;
    }

    public void setRolList(List<Rol> rolList) {
        this.rolList = rolList;
    }

    public List<Compra> getCompraList() {
        return compraList;
    }

    public void setCompraList(List<Compra> compraList) {
        this.compraList = compraList;
    }

    public List<PagosClientes> getPagosClientesList() {
        return pagosClientesList;
    }

    public void setPagosClientesList(List<PagosClientes> pagosClientesList) {
        this.pagosClientesList = pagosClientesList;
    }

    public List<Inversion> getInversionList() {
        return inversionList;
    }

    public void setInversionList(List<Inversion> inversionList) {
        this.inversionList = inversionList;
    }

    public List<Baja> getBajaList() {
        return bajaList;
    }

    public void setBajaList(List<Baja> bajaList) {
        this.bajaList = bajaList;
    }

    public List<Pedido> getPedidoList() {
        return pedidoList;
    }

    public void setPedidoList(List<Pedido> pedidoList) {
        this.pedidoList = pedidoList;
    }

    public List<Reserva> getReservaList() {
        return reservaList;
    }

    public void setReservaList(List<Reserva> reservaList) {
        this.reservaList = reservaList;
    }

    public List<PedidoHistorial> getPedidoHistorialList() {
        return pedidoHistorialList;
    }

    public void setPedidoHistorialList(List<PedidoHistorial> pedidoHistorialList) {
        this.pedidoHistorialList = pedidoHistorialList;
    }

    public List<Mensualidad> getMensualidadList() {
        return mensualidadList;
    }

    public void setMensualidadList(List<Mensualidad> mensualidadList) {
        this.mensualidadList = mensualidadList;
    }

    public List<Pagos> getPagosList() {
        return pagosList;
    }

    public void setPagosList(List<Pagos> pagosList) {
        this.pagosList = pagosList;
    }

    public List<Recaudacion> getRecaudacionList() {
        return recaudacionList;
    }

    public void setRecaudacionList(List<Recaudacion> recaudacionList) {
        this.recaudacionList = recaudacionList;
    }

    public List<Recaudacion> getRecaudacionList1() {
        return recaudacionList1;
    }

    public void setRecaudacionList1(List<Recaudacion> recaudacionList1) {
        this.recaudacionList1 = recaudacionList1;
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
        if (!(object instanceof Usuario)) {
            return false;
        }
        Usuario other = (Usuario) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

     @Override
    public String toString() {
        return nombre;
    }

    @Override
    public Object clone() {
        Usuario ret = null;
        try {
            ret = (Usuario) super.clone();
        } catch (Exception e) {
        }
        return ret;
    }

    
}
