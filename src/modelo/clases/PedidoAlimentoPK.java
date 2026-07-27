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
 * @author Luis
 */
@Embeddable
public class PedidoAlimentoPK implements Serializable {

    @Basic(optional = false)
    @Column(name = "id_pedido")
    private int idPedido;
    @Basic(optional = false)
    @Column(name = "id_alimento")
    private int idAlimento;

    public PedidoAlimentoPK() {
    }

    public PedidoAlimentoPK(int idPedido, int idAlimento) {
        this.idPedido = idPedido;
        this.idAlimento = idAlimento;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getIdAlimento() {
        return idAlimento;
    }

    public void setIdAlimento(int idAlimento) {
        this.idAlimento = idAlimento;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) idPedido;
        hash += (int) idAlimento;
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof PedidoAlimentoPK)) {
            return false;
        }
        PedidoAlimentoPK other = (PedidoAlimentoPK) object;
        if (this.idPedido != other.idPedido) {
            return false;
        }
        if (this.idAlimento != other.idAlimento) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "modelo.clases.PedidoAlimentoPK[ idPedido=" + idPedido + ", idAlimento=" + idAlimento + " ]";
    }
    
}
