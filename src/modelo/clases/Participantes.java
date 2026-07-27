/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.clases;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Luis
 */
@Entity
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Participantes.findAll", query = "SELECT p FROM Participantes p")
    , @NamedQuery(name = "Participantes.findByCiCliente", query = "SELECT p FROM Participantes p WHERE p.participantesPK.ciCliente = :ciCliente")
    , @NamedQuery(name = "Participantes.findByIdCurso", query = "SELECT p FROM Participantes p WHERE p.participantesPK.idCurso = :idCurso")
    , @NamedQuery(name = "Participantes.findByFechaRegistro", query = "SELECT p FROM Participantes p WHERE p.fechaRegistro = :fechaRegistro")
    , @NamedQuery(name = "Participantes.findByBaja", query = "SELECT p FROM Participantes p WHERE p.baja = :baja")})
public class Participantes implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected ParticipantesPK participantesPK;
    @Column(name = "fecha_registro")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaRegistro;
    private Boolean baja;
    @Column(name = "notificacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date notificacion;
    @JoinColumn(name = "ci_cliente", referencedColumnName = "ci", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Cliente cliente;
    @JoinColumn(name = "id_curso", referencedColumnName = "id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Curso curso;

    public Participantes() {
    }

    public Participantes(ParticipantesPK participantesPK) {
        this.participantesPK = participantesPK;
    }

    public Participantes(String ciCliente, int idCurso) {
        this.participantesPK = new ParticipantesPK(ciCliente, idCurso);
    }

    public ParticipantesPK getParticipantesPK() {
        return participantesPK;
    }

    public void setParticipantesPK(ParticipantesPK participantesPK) {
        this.participantesPK = participantesPK;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Boolean getBaja() {
        return baja;
    }

    public void setBaja(Boolean baja) {
        this.baja = baja;
    }
    public Date getNotificacion() {
        return notificacion;
    }

    public void setNotificacion(Date notificacion) {
        this.notificacion = notificacion;
    }
    
    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Curso getCurso() {
        return curso;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (participantesPK != null ? participantesPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Participantes)) {
            return false;
        }
        Participantes other = (Participantes) object;
        if ((this.participantesPK == null && other.participantesPK != null) || (this.participantesPK != null && !this.participantesPK.equals(other.participantesPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "ejemplo.Participantes[ participantesPK=" + participantesPK + " ]";
    }


}
