/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo.clases;

import java.io.Serializable;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 *
 * @author usuario
 */
@Embeddable
public class PedidoCuartoPK implements Serializable {

    @Basic(optional = false)
    @Column(name = "id_pedido")
    private int idPedido;
    @Basic(optional = false)
    @Column(name = "id_cuarto")
    private int idCuarto;

    public PedidoCuartoPK() {
    }

    public PedidoCuartoPK(int idPedido, int idCuarto) {
        this.idPedido = idPedido;
        this.idCuarto = idCuarto;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getIdCuarto() {
        return idCuarto;
    }

    public void setIdCuarto(int idCuarto) {
        this.idCuarto = idCuarto;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) idPedido;
        hash += (int) idCuarto;
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof PedidoCuartoPK)) {
            return false;
        }
        PedidoCuartoPK other = (PedidoCuartoPK) object;
        if (this.idPedido != other.idPedido) {
            return false;
        }
        if (this.idCuarto != other.idCuarto) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.clases.PedidoCuartoPK[ idPedido=" + idPedido + ", idCuarto=" + idCuarto + " ]";
    }
    
}
