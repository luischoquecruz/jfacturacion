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

/**
 *
 * @author usuario
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "Reserva.findAll", query = "SELECT r FROM Reserva r")
    , @NamedQuery(name = "Reserva.findByFecha", query = "SELECT r FROM Reserva r WHERE r.reservaPK.fecha = :fecha")
    , @NamedQuery(name = "Reserva.findByIdCuarto", query = "SELECT r FROM Reserva r WHERE r.reservaPK.idCuarto = :idCuarto")
    , @NamedQuery(name = "Reserva.findByHrInicio", query = "SELECT r FROM Reserva r WHERE r.reservaPK.hrInicio = :hrInicio")
    , @NamedQuery(name = "Reserva.findByHrFinal", query = "SELECT r FROM Reserva r WHERE r.hrFinal = :hrFinal")
    , @NamedQuery(name = "Reserva.findByHoras", query = "SELECT r FROM Reserva r WHERE r.horas = :horas")
    , @NamedQuery(name = "Reserva.findByObservacion", query = "SELECT r FROM Reserva r WHERE r.observacion = :observacion")
    , @NamedQuery(name = "Reserva.findByIdPedido", query = "SELECT r FROM Reserva r WHERE r.idPedido = :idPedido")})
public class Reserva implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected ReservaPK reservaPK;
    @Column(name = "hr_final")
    @Temporal(TemporalType.TIMESTAMP)
    private Date hrFinal;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    private Float horas;
    private String observacion;
    @Column(name = "id_pedido")
    private Integer idPedido;
    @JoinColumn(name = "id_cliente", referencedColumnName = "ci")
    @ManyToOne
    private Cliente cliente;
    @JoinColumn(name = "id_cuarto", referencedColumnName = "id", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private CuartoPrivado cuartoPrivado;
    @JoinColumn(name = "id_usuario", referencedColumnName = "id")
    @ManyToOne
    private Usuario usuario;

    public Reserva() {
    }

    public Reserva(ReservaPK reservaPK) {
        this.reservaPK = reservaPK;
    }

    public Reserva(Date fecha, int idCuarto, Date hrInicio) {
        this.reservaPK = new ReservaPK(fecha, idCuarto, hrInicio);
    }

    public ReservaPK getReservaPK() {
        return reservaPK;
    }

    public void setReservaPK(ReservaPK reservaPK) {
        this.reservaPK = reservaPK;
    }

    public Date getHrFinal() {
        return hrFinal;
    }

    public void setHrFinal(Date hrFinal) {
        this.hrFinal = hrFinal;
    }

    public Float getHoras() {
        return horas;
    }

    public void setHoras(Float horas) {
        this.horas = horas;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public Integer getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(Integer idPedido) {
        this.idPedido = idPedido;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public CuartoPrivado getCuartoPrivado() {
        return cuartoPrivado;
    }

    public void setCuartoPrivado(CuartoPrivado cuartoPrivado) {
        this.cuartoPrivado = cuartoPrivado;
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
        hash += (reservaPK != null ? reservaPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Reserva)) {
            return false;
        }
        Reserva other = (Reserva) object;
        if ((this.reservaPK == null && other.reservaPK != null) || (this.reservaPK != null && !this.reservaPK.equals(other.reservaPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.clases.Reserva[ reservaPK=" + reservaPK + " ]";
    }
    
}
