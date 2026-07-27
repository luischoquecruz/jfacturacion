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
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author usuario
 */
@Entity
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Tiket.findAll", query = "SELECT t FROM Tiket t")
    , @NamedQuery(name = "Tiket.findByFecha", query = "SELECT t FROM Tiket t WHERE t.fecha = :fecha")
    , @NamedQuery(name = "Tiket.findByConteo", query = "SELECT t FROM Tiket t WHERE t.conteo = :conteo")})
public class Tiket implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @Basic(optional = false)
    @Temporal(TemporalType.DATE)
    private Date fecha;
    private Integer conteo;

    public Tiket() {
    }

    public Tiket(Date fecha) {
        this.fecha = fecha;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Integer getConteo() {
        return conteo;
    }

    public void setConteo(Integer conteo) {
        this.conteo = conteo;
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
        if (!(object instanceof Tiket)) {
            return false;
        }
        Tiket other = (Tiket) object;
        if ((this.fecha == null && other.fecha != null) || (this.fecha != null && !this.fecha.equals(other.fecha))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.clases.Tiket[ fecha=" + fecha + " ]";
    }
    
}
