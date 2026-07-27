/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package recursos.factura;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/**
 *
 * @author Dell
 */
public class parametros {
    private String numeroAutorizacion;
    private long numeroFactura;
    private String nitci;
    private Date fechaTransaccion;
    private String fechaTransaccionStr;
    private int monto;
    private String llaveDosificacion;
    CodigoControl7 cc7 ;

    public parametros(){
        
    }
            
    public parametros(String numeroAutorizacion,long numeroFactura,String nitci, String fechaTransaccionStr,int monto,String llaveDosificacion){
        try {
            this.numeroAutorizacion=numeroAutorizacion;
            this.numeroFactura=numeroFactura;
            this.nitci=nitci;
            this.fechaTransaccionStr=fechaTransaccionStr;           
            this.monto=monto;
            this.llaveDosificacion=llaveDosificacion;
            
            cc7 = new CodigoControl7();
            cc7.setNumeroAutorizacion(numeroAutorizacion);
            cc7.setNumeroFactura(numeroFactura);
            cc7.setNitci(nitci);
            Date fecha = new Date();
            String formato = "yyyyMMdd";
            SimpleDateFormat sdf = new SimpleDateFormat(formato);
            fecha = sdf.parse(fechaTransaccionStr);
            cc7.setFechaTransaccion(fecha);
            cc7.setMonto(monto);
            cc7.setLlaveDosificacion(llaveDosificacion);
            //System.out.println("resultado:"+cc7.obtener());       
        } catch (Exception e) {
        }
  
    }
    public void iniDatos(){
        try {
            ArrayList<parametros> listaDatos=new ArrayList<parametros>();
            //listaDatos.add(new parametros(numeroAutorizacion, numeroFactura, nitci, fechaTransaccionStr, monto, llaveDosificacion));
            listaDatos.add(new parametros("7904006306693",	876814,	"1665979"	,"20080519",	35959	,"zZ7Z]xssKqkEf_6K9uH(EcV+%x+u[Cca9T%+_$kiLjT8(zr3T9b5Fx2xG-D+_EBS"));
            listaDatos.add(new parametros("8004005263848",	673173,	"1666188",	"20080810",	51330	,"PNRU4cgz7if)[tr#J69j=yCS57i=uVZ$n@nv6wxaRFP+AUf*L7Adiq3TT[Hw-@wt"));
            listaDatos.add(new parametros("7904006098968",	165657,	"1666615",	"20080630",	96459	,"m3dcSc)Dg#SN}prtK=9xn[m+pgAxL%N67G}QfwNZM+)IzCnvP$T*qjEKhmJnaDHm"));
//            listaDatos.add(new parametros("7904004313753",	826384,	"1666982",	"20080622",	61103	,"Ebs[$c2d2NCg5FYj@6nU5y##a5d]eDVz%]xW6bzcd}Kd)\w\=c+)dZHneF#bqVL@"));
            listaDatos.add(new parametros("1904008691195",	978256,	"0",	"20080201",	26006	,"pPgiFS%)v}@N4W3aQqqXCEHVS2[aDw_n%3)pFyU%bEB9)YXt%xNBub4@PZ4S9)ct"));
            listaDatos.add(new parametros("1904002787435",	996859,	"1671665",	"20080528",	16455	,"5]T9cGiW$r-w%+=7$xnSnEujuWSpPUk=3SgHA6GHyBi*n(bZRwnn)-_xQtwziFI@"));
//            listaDatos.add(new parametros("200400853354",	742625,	"1672430",	"20070423",	4619	,"WT+uL}d[Ie=IZpjQJtkr*py\B5gXD\A7DBy%-M\q\RnFrRGF[(xf*+NfWSBY{n%U"));
            listaDatos.add(new parametros("8004009597732",	897257,	"1675845",	"20081110",	70809	,"-C)B}zh]f%yUVnTaFL)9}2p]6cKh28R]u*KXUsu7%pQX$URQ)*6#{Sd{nAs}--=J"));
//            listaDatos.add(new parametros("6004002578983",	890986,	"1678842",	"20070331",	25090	,"hsKS\KhKG-YmMGA5sTUKN[CEYhEQFC8KS=4$Wi9*uQGh[L)e78eF4V{@JXrFVqeh"));
//            listaDatos.add(new parametros("6004004541556",	565398,	"1679177",	"20080505",	77257	,"#Vti+GE\sdnsdHf4JjKtC*ImSWzyIsct[yqQUGVmb)AEV]rxC$Cua@#F*bR4-rti"));
            listaDatos.add(new parametros("1004006752661",	921113,	"1680744",	"20080521",	85419	,"dg(nz6+#pZIWaD5+A]Gz_gt73w#QciAb99A5W{8mKr2{5TQNwMa+JgneLs{Lm]Pw"));
//            listaDatos.add(new parametros("1004004682156",	446338,	"1684254",	"20080919",	88940	,"vKrw9QxcsaATIq64dz_Aq*iQ\RyW]_WUgz6a8nXHIJ{)CAZM*%i9qa2vjYC3HD)J"));
            listaDatos.add(new parametros("500400945523",	867204,	"1686656",	"20071013",	14266	,"2k3$(6)SJ+_y5wcQUDJTrA6FE8@n5wWihVWHSZW@c7Gm)u+7w=afdG4Es2j_*M]*"));
//            listaDatos.add(new parametros("7904001512631",	857700,	"1689353",	"20070531",	84658	,"v+#=uf)V\+MnKe{=Fbg#Unv4c]xN{MuXb)W%kVLI-+H(bdIDrV@J#i4GviBp*i+b"));
            listaDatos.add(new parametros("800400944012",	843713,	"1692823",	"20081219",	86734	,"{3Z*{YGI+MKmDV@p_+5LNwEKCJx6kdj[J9pyI+rtnyYjU[C434UCv546KG(f{zA5"));
            listaDatos.add(new parametros("6004007615890",	373578,	"1695741",	"20081222",	69811	,"[E2keCp@)Mn5abS3f4=z74jBA}Lt4gUPKgK[*DyPQBLxNjJN(ggZ3N43ALNgs3NA"));
//            listaDatos.add(new parametros("8004001302748",	890658,	"1696233",	"20081109",	66117	,"(N}]%4\is-vXpwt-P8D%k7]c2]v@TJaK[WfWYwS)nrj$M%FspA9c\jY(Hr[RMa+j"));
//            listaDatos.add(new parametros("1004008785778",	854518,	"0",	"20080908",	38932	,"djRi+X*i7AKj$*YH7X6\@@7tTfASI8k)d3]b%hJML7K9x5K8F9-(#aG)BZ]4dVXh"));
//            listaDatos.add(new parametros("200400116727",	951089,	"1703310",	"20080721",	91112	,"yAT){jfC+\%J(YW5\FU@9Yk+DkxU-@U}MfY{B{ZCLv}ZhJ*4Ui25HeB]u9J+i_97"));                        
            
            for(parametros px:listaDatos){
                System.out.println(" cod control="+px.cc7.obtener());
            }
            
            
            
            
        } catch (Exception e) {
        }
    }
     public static void main(String arg[]){
         parametros param=new parametros();
         param.iniDatos();
     }        
    public String getNumeroAutorizacion() {
        return numeroAutorizacion;
    }

    public void setNumeroAutorizacion(String numeroAutorizacion) {
        this.numeroAutorizacion = numeroAutorizacion;
    }

    public long getNumeroFactura() {
        return numeroFactura;
    }

    public void setNumeroFactura(long numeroFactura) {
        this.numeroFactura = numeroFactura;
    }

    public String getNitci() {
        return nitci;
    }

    public void setNitci(String nitci) {
        this.nitci = nitci;
    }

    public Date getFechaTransaccion() {
        return fechaTransaccion;
    }

    public void setFechaTransaccion(Date fechaTransaccion) {
        this.fechaTransaccion = fechaTransaccion;
    }

    public String getFechaTransaccionStr() {
        return fechaTransaccionStr;
    }

    public void setFechaTransaccionStr(String fechaTransaccionStr) {
        this.fechaTransaccionStr = fechaTransaccionStr;
    }

    public int getMonto() {
        return monto;
    }

    public void setMonto(int monto) {
        this.monto = monto;
    }

    public String getLlaveDosificacion() {
        return llaveDosificacion;
    }

    public void setLlaveDosificacion(String llaveDosificacion) {
        this.llaveDosificacion = llaveDosificacion;
    }
    
    
            
}
