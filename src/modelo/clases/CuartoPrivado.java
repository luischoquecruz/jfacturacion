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
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 *
 * @author usuario
 */
@Entity
@Table(name = "cuarto_privado")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "CuartoPrivado.findAll", query = "SELECT c FROM CuartoPrivado c")
    , @NamedQuery(name = "CuartoPrivado.findById", query = "SELECT c FROM CuartoPrivado c WHERE c.id = :id")
    , @NamedQuery(name = "CuartoPrivado.findByDisponible", query = "SELECT c FROM CuartoPrivado c WHERE c.disponible = :disponible")
    , @NamedQuery(name = "CuartoPrivado.findByHoraDisponible", query = "SELECT c FROM CuartoPrivado c WHERE c.horaDisponible = :horaDisponible")
    , @NamedQuery(name = "CuartoPrivado.findByAsignado", query = "SELECT c FROM CuartoPrivado c WHERE c.asignado = :asignado")
    , @NamedQuery(name = "CuartoPrivado.findByDescripcion", query = "SELECT c FROM CuartoPrivado c WHERE c.descripcion = :descripcion")
    , @NamedQuery(name = "CuartoPrivado.findByPrecio", query = "SELECT c FROM CuartoPrivado c WHERE c.precio = :precio")})
public class CuartoPrivado implements Serializable,Cloneable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    private Integer id;
    private Boolean disponible;
    @Column(name = "hora_disponible")
    @Temporal(TemporalType.TIMESTAMP)
    private Date horaDisponible;
    private String asignado;
    private String descripcion;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    private Float precio;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "cuartoPrivado")
    private List<PedidoCuarto> pedidoCuartoList;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "cuartoPrivado")
    private List<Reserva> reservaList;

    public CuartoPrivado() {
    }

    public CuartoPrivado(Integer id) {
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

    public Date getHoraDisponible() {
        return horaDisponible;
    }

    public void setHoraDisponible(Date horaDisponible) {
        this.horaDisponible = horaDisponible;
    }

    public String getAsignado() {
        return asignado;
    }

    public void setAsignado(String asignado) {
        this.asignado = asignado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Float getPrecio() {
        return precio;
    }

    public void setPrecio(Float precio) {
        this.precio = precio;
    }

    @XmlTransient
    public List<PedidoCuarto> getPedidoCuartoList() {
        return pedidoCuartoList;
    }

    public void setPedidoCuartoList(List<PedidoCuarto> pedidoCuartoList) {
        this.pedidoCuartoList = pedidoCuartoList;
    }

    @XmlTransient
    public List<Reserva> getReservaList() {
        return reservaList;
    }

    public void setReservaList(List<Reserva> reservaList) {
        this.reservaList = reservaList;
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
        if (!(object instanceof CuartoPrivado)) {
            return false;
        }
        CuartoPrivado other = (CuartoPrivado) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.clases.CuartoPrivado[ id=" + id + " ]";
    }
    @Override
    public Object clone() {
        CuartoPrivado ret = null;
        try {
            ret = (CuartoPrivado) super.clone();
        } catch (Exception e) {
        }
        return ret;
    }
	
}
