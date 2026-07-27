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
 * @author usuario
 */
@Embeddable
public class ReservaPK implements Serializable {

    @Basic(optional = false)
    @Temporal(TemporalType.DATE)
    private Date fecha;
    @Basic(optional = false)
    @Column(name = "id_cuarto")
    private int idCuarto;
    @Basic(optional = false)
    @Column(name = "hr_inicio")
    @Temporal(TemporalType.TIMESTAMP)
    private Date hrInicio;

    public ReservaPK() {
    }

    public ReservaPK(Date fecha, int idCuarto, Date hrInicio) {
        this.fecha = fecha;
        this.idCuarto = idCuarto;
        this.hrInicio = hrInicio;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public int getIdCuarto() {
        return idCuarto;
    }

    public void setIdCuarto(int idCuarto) {
        this.idCuarto = idCuarto;
    }

    public Date getHrInicio() {
        return hrInicio;
    }

    public void setHrInicio(Date hrInicio) {
        this.hrInicio = hrInicio;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (fecha != null ? fecha.hashCode() : 0);
        hash += (int) idCuarto;
        hash += (hrInicio != null ? hrInicio.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ReservaPK)) {
            return false;
        }
        ReservaPK other = (ReservaPK) object;
        if ((this.fecha == null && other.fecha != null) || (this.fecha != null && !this.fecha.equals(other.fecha))) {
            return false;
        }
        if (this.idCuarto != other.idCuarto) {
            return false;
        }
        if ((this.hrInicio == null && other.hrInicio != null) || (this.hrInicio != null && !this.hrInicio.equals(other.hrInicio))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.clases.ReservaPK[ fecha=" + fecha + ", idCuarto=" + idCuarto + ", hrInicio=" + hrInicio + " ]";
    }
    
}
