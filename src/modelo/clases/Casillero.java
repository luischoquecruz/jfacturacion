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
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 *
 * @author usuario
 */
@Entity
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Casillero.findAll", query = "SELECT c FROM Casillero c")
    , @NamedQuery(name = "Casillero.findById", query = "SELECT c FROM Casillero c WHERE c.id = :id")
    , @NamedQuery(name = "Casillero.findByDisponible", query = "SELECT c FROM Casillero c WHERE c.disponible = :disponible")
    , @NamedQuery(name = "Casillero.findByAsignado", query = "SELECT c FROM Casillero c WHERE c.asignado = :asignado")})
public class Casillero implements Serializable,Cloneable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    private Integer id;
    private Boolean disponible;
    private String asignado;
    @JoinTable(name = "pedido_casillero", joinColumns = {
        @JoinColumn(name = "id_casillero", referencedColumnName = "id")}, inverseJoinColumns = {
        @JoinColumn(name = "id_pedido", referencedColumnName = "id")})
    @ManyToMany
    private List<Pedido> pedidoList;

    public Casillero() {
    }

    public Casillero(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }

    public String getAsignado() {
        return asignado;
    }

    public void setAsignado(String asignado) {
        this.asignado = asignado;
    }

    @XmlTransient
    public List<Pedido> getPedidoList() {
        return pedidoList;
    }

    public void setPedidoList(List<Pedido> pedidoList) {
        this.pedidoList = pedidoList;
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
        if (!(object instanceof Casillero)) {
            return false;
        }
        Casillero other = (Casillero) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "" + id + " ";
    }
    @Override
    public Object clone() {
        Casillero ret = null;
        try {
            ret = (Casillero) super.clone();
        } catch (Exception e) {
        }
        return ret;
    }
	
}
