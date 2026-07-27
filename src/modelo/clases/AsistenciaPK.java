/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.clases;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 *
 * @author Dell
 */
@Embeddable
public class AsistenciaPK implements Serializable {

    @Basic(optional = false)
    @Temporal(TemporalType.DATE)
    private Date fecha;
    @Basic(optional = false)
    @Column(name = "id_curso")
    private int idCurso;
    @Basic(optional = false)
    @Column(name = "ci_cliente")
    private String ciCliente;

    public AsistenciaPK() {
    }

    public AsistenciaPK(Date fecha, int idCurso, String ciCliente) {
        this.fecha = fecha;
        this.idCurso = idCurso;
        this.ciCliente = ciCliente;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public String getCiCliente() {
        return ciCliente;
    }

    public void setCiCliente(String ciCliente) {
        this.ciCliente = ciCliente;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (fecha != null ? fecha.hashCode() : 0);
        hash += (int) idCurso;
        hash += (ciCliente != null ? ciCliente.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof AsistenciaPK)) {
            return false;
        }
        AsistenciaPK other = (AsistenciaPK) object;
        if ((this.fecha == null && other.fecha != null) || (this.fecha != null && !this.fecha.equals(other.fecha))) {
            return false;
        }
        if (this.idCurso != other.idCurso) {
            return false;
        }
        if ((this.ciCliente == null && other.ciCliente != null) || (this.ciCliente != null && !this.ciCliente.equals(other.ciCliente))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.clases.AsistenciaPK[ fecha=" + fecha + ", idCurso=" + idCurso + ", ciCliente=" + ciCliente + " ]";
    }
    
}
