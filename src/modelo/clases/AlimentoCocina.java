/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.clases;

import java.io.Serializable;
import java.util.List;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

/**
 *
 * @author usuario
 */
@Entity
@Table(name = "alimento_cocina")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "AlimentoCocina.findAll", query = "SELECT a FROM AlimentoCocina a")
    , @NamedQuery(name = "AlimentoCocina.findById", query = "SELECT a FROM AlimentoCocina a WHERE a.id = :id")
    , @NamedQuery(name = "AlimentoCocina.findByNombre", query = "SELECT a FROM AlimentoCocina a WHERE a.nombre = :nombre")
    , @NamedQuery(name = "AlimentoCocina.findByDescripcion", query = "SELECT a FROM AlimentoCocina a WHERE a.descripcion = :descripcion")
    , @NamedQuery(name = "AlimentoCocina.findByPrecio", query = "SELECT a FROM AlimentoCocina a WHERE a.precio = :precio")
    , @NamedQuery(name = "AlimentoCocina.findByCategoria", query = "SELECT a FROM AlimentoCocina a WHERE a.categoria = :categoria")
    , @NamedQuery(name = "AlimentoCocina.findByHabilitado", query = "SELECT a FROM AlimentoCocina a WHERE a.habilitado = :habilitado")})
public class AlimentoCocina implements Serializable,Cloneable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    private Integer id;
    private String nombre;
    private String descripcion;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    private Float precio;
    private String categoria;
    private Boolean habilitado;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "alimentoCocina")
    private List<PedidoAlimento> pedidoAlimentoList;

    public AlimentoCocina() {
    }

    public AlimentoCocina(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public Boolean getHabilitado() {
        return habilitado;
    }

    public void setHabilitado(Boolean habilitado) {
        this.habilitado = habilitado;
    }

    @XmlTransient
    public List<PedidoAlimento> getPedidoAlimentoList() {
        return pedidoAlimentoList;
    }

    public void setPedidoAlimentoList(List<PedidoAlimento> pedidoAlimentoList) {
        this.pedidoAlimentoList = pedidoAlimentoList;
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
        if (!(object instanceof AlimentoCocina)) {
            return false;
        }
        AlimentoCocina other = (AlimentoCocina) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.clases.AlimentoCocina[ id=" + id + " ]";
    }
    
    @Override
    public Object clone() {
        AlimentoCocina ret = null;
        try {
            ret = (AlimentoCocina) super.clone();
        } catch (Exception e) {
        }
        return ret;
    }
	
}
