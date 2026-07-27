/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.alarma;

import java.awt.Color;
import java.io.FileInputStream;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.SwingWorker;
import javazoom.jl.player.Player;
import modelo.clases.PedidoCuarto;
import recursos.Util;

/**
 *
 * @author usuario
 */
public final class JPanel_Alarma extends javax.swing.JPanel {

    /**
     * Creates new form JPanel_Alarma
     */
    public JPanel_Alarma() {
        initComponents();
        tiempo = 0f;
//        defecto();
    }
    public PedidoCuarto pedido_cuarto;

    protected int segundos = 0; //tiempo actual  
    private String cuarto = "";
    private Float tiempo = 0f; // tiempo en numero 
    private int total_segundos=0;

    //control de temporizador
    private Timer temporizador;

    //tarea del temporizador
    private TimerTask tarea;
    // clase para reproducir audio
    private Player reproductor;
    FileInputStream archivoMp3;
    public boolean detener_alarma = false;

    public void set_CuartoPrivado(PedidoCuarto c) {
        try {
            this.pedido_cuarto = c;
            tiempo = c.getHoras();
            total_segundos=convertir_a_segundos(tiempo);
            cuarto = c.getCuartoPrivado().getId() + "";
            labelRound1.setText(cuarto);
            defecto();
            this.setVisible(true);
            iniciar();
        } catch (Exception e) {
            Util.error(e, cuarto);
        }

    }

    public void defecto() {
        try {
            Float horas = tiempo;
//            Float horas = pedido_cuarto == null ? tiempo : Util.DiferenciaHrs(Util.get_Fecha_Server(), pedido_cuarto.getHoraFinal());
            Float minutos = 0f;
            Float seg = 0f;

//            this.segundos = convertir_a_segundos();
            if (tiempo - tiempo.intValue() > 0f) {
                minutos = ((tiempo - tiempo.intValue()) * 60);
            }
            if (minutos - minutos.intValue() > 0f) {
                seg = ((minutos - minutos.intValue()) * 60);
            }
//            labelCustom1.setText(cuarto);
            jTextField_HORAS.setText(horas.intValue() + "");
            jTextField_MINUTOS.setText(minutos.intValue() + "");
            jTextField_SEGUNDOS.setText(seg.intValue() + "");

            jProgressBar1.setMinimum(0);
            jProgressBar1.setMaximum(100);
//            segundos = convertir_a_segundos();
            segundos = (pedido_cuarto == null) ? convertir_a_segundos(tiempo) : convertir_a_segundos(Util.DiferenciaHrs(Util.get_Fecha_Server(), pedido_cuarto.getHoraFinal()));
            segundos+=40;
            Refrescar_valores();
        } catch (Exception e) {
            Util.error(e, "Error al poner valor por defecto alarma");
        }

    }

    public void Refrescar_valores() {
        try {
            Float porcentaje =  (segundos*1f / total_segundos*1f)*100 ;
            jProgressBar1.setValue(porcentaje.intValue());
            jProgressBar1.setString(calcular_tiempo_restante() );

            
//            Util.log("val :" + segundos+"/"+total_segundos+" = "+(segundos/total_segundos)*100f);
            this.updateUI();
        } catch (Exception e) {
            Util.error(e, "Error al refrescar valores ");
        }

    }

    public String get_Info() {
        if (pedido_cuarto == null) {
            return "";
        } else {
            return   Util.formato(pedido_cuarto.getHoraInicio(), 18) + " - " + Util.formato(pedido_cuarto.getHoraFinal(), 18);
        }
    }

    public String calcular_tiempo_restante() {

        String ret = "";
        try {
            int seg, min, horas, dias;
            // condicional anidado
            dias = (segundos >= 86400) ? (int) (segundos / 86400) : 0;
            horas = (segundos >= 3600) ? (int) ((segundos - (dias * 86400)) / 3600) : 0;
            min = (segundos >= 60) ? (int) ((segundos - (dias * 86400) - (horas * 3600)) / 60) : 0;
            seg = (int) (segundos - (min * 60) - (horas * 3600) - (dias * 86400));

//          ret = "    Quedan " + (horas) + " horas, " + (min) + " minutos y " + (seg) + " segundos";
            ret += get_Info();
            ret += (segundos <= 0 ? " " : "  Quedan ") + (horas != 0 ? (horas + " Horas") : "") + " : " + (min != 0 ? (min + " minutos ") : "") + (seg != 0 ? (seg + " segundos") : "");
        } catch (Exception e) {
            Util.error(e, "Error al calcular tiempo restante ");
        }
        return ret;
    }

//    public int convertir_a_segundos() {
//        int seg = 0;
//
//        try {
//            seg += (3600 * Integer.parseInt(jTextField_HORAS.getText()));
//            seg += (60 * Integer.parseInt(jTextField_MINUTOS.getText()));
//            seg += Integer.parseInt(jTextField_SEGUNDOS.getText());
//
//        } catch (Exception e) {
//            Util.error(e, "Error al convertir a segundos");
//        }
//        Util.log("segundos :" + seg);
//        return seg;
//
//    }

    public int convertir_a_segundos(Float tiempo) {
        int ret = 0;

        try {

            Float horas = tiempo;
            Float minutos = 0f;
            Float seg = 0f;
            if (horas - horas.intValue() > 0f) {
                minutos = ((horas - horas.intValue()) * 60);
            }
            if (minutos - minutos.intValue() > 0f) {
                seg = ((minutos - minutos.intValue()) * 60);
            }
            ret += (3600 * horas.intValue());
            ret += (60 * minutos);
            ret += seg;

            Util.error("Tiempo restante en  segundos ... " + ret);
        } catch (Exception e) {
            Util.error(e, "Error al convertir a segundos de " + tiempo);
        }
        Util.log("segundos float:" + ret);
        return ret;

    }

    public void alternar_colores() {

        SwingWorker tarea = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                int b = 1;
                jProgressBar1.setString("Finalizado! ");
                while (!detener_alarma) {
                    jProgressBar1.setColorDeTexto(b == 1 ? Color.RED : Color.WHITE);
                    Thread.sleep(1000);
                    b = b == 1 ? 0 : 1;
                }
                return null;
            }
        };
        tarea.run();
    }

    public void mostrar_alarma() {

        try {

//            alternar_colores();
            SwingWorker tarea = new SwingWorker() {
                @Override
                protected Object doInBackground() throws Exception {
                    archivoMp3 = new FileInputStream(getClass().getResource("alarma.mp3").getPath());
                    reproductor = new Player(archivoMp3);
                    while (!detener_alarma) {
                        while (true) {
                            if (!reproductor.play(1) | detener_alarma) {
                                reproductor.close();
                                break;
                            }
                        }
                        mostrar_alarma();
                    }

                    return null;
                }
            };
            tarea.run();
        } catch (Exception e) {
            Util.error(e, "Error al mostrar alarma");
        }
    }

    public void iniciar() {
        temporizador = new Timer();
        tarea = new TimerTask() {

            @Override
            public void run() {

                //se actualizan el tiempo restante y la ventana
                Refrescar_valores();
                if (segundos == 0) {//si se acabo el tiempo...                      
//                    temporizador.cancel();
//                   
                    mostrar_alarma();
                } else {
                    segundos--;
                }
                if (detener_alarma) {
                    temporizador.cancel();
                }
            }

        };

        temporizador.schedule(tarea, 0, 1000);//repetir tarea cada segundo
    }

    public void finalizar() {
        try {
            temporizador.purge();
            tarea.cancel();
        } catch (Exception e) {
        }

    }

    public PedidoCuarto get_Cuarto() {
        return pedido_cuarto;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        labelRound1 = new org.edisoncor.gui.label.LabelRound();
        jPanel1 = new javax.swing.JPanel();
        jTextField_HORAS = new javax.swing.JTextField();
        jTextField_MINUTOS = new javax.swing.JTextField();
        jTextField_SEGUNDOS = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jocHyperlink1 = new com.xzq.osc.JocHyperlink();

        setOpaque(false);
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        labelRound1.setBackground(new java.awt.Color(232, 232, 232));
        labelRound1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelRound1.setText("0");
        labelRound1.setBorde(true);
        labelRound1.setColorDeBorde(new java.awt.Color(255, 153, 0));
        labelRound1.setColorDeSombra(new java.awt.Color(255, 51, 0));
        labelRound1.setFont(new java.awt.Font("Arial", 0, 48)); // NOI18N
        add(labelRound1, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 0, 80, 60));

        jPanel1.setOpaque(false);

        jTextField_HORAS.setEditable(false);
        jTextField_HORAS.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField_HORAS.setText("jTextField1");
        jTextField_HORAS.setBorder(null);
        jTextField_HORAS.setOpaque(false);

        jTextField_MINUTOS.setEditable(false);
        jTextField_MINUTOS.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField_MINUTOS.setText("jTextField2");
        jTextField_MINUTOS.setBorder(null);
        jTextField_MINUTOS.setOpaque(false);

        jTextField_SEGUNDOS.setEditable(false);
        jTextField_SEGUNDOS.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField_SEGUNDOS.setText("jTextField3");
        jTextField_SEGUNDOS.setBorder(null);
        jTextField_SEGUNDOS.setOpaque(false);

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel1.setText("Hrs");

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel2.setText("Min");

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel3.setText("Segundos");

        jocHyperlink1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/img/productos/mix/cancel_24px.png"))); // NOI18N
        jocHyperlink1.setText("Detener Alarma");
        jocHyperlink1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jocHyperlink1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTextField_HORAS, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField_MINUTOS, javax.swing.GroupLayout.DEFAULT_SIZE, 27, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField_SEGUNDOS, javax.swing.GroupLayout.DEFAULT_SIZE, 29, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addGap(255, 255, 255)
                .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField_HORAS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField_MINUTOS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField_SEGUNDOS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(jocHyperlink1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 4, Short.MAX_VALUE))
        );

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 630, 30));

        jProgressBar1.setForeground(new java.awt.Color(102, 102, 102));
        jProgressBar1.setValue(90);
        jProgressBar1.setBorde(0.8F);
        jProgressBar1.setColorDeBorde(new java.awt.Color(255, 153, 51));
        jProgressBar1.setColorDeSombra(new java.awt.Color(153, 153, 153));
        jProgressBar1.setColorDeTexto(new java.awt.Color(255, 153, 0));
        jProgressBar1.setDireccionDeSombra(0);
        jProgressBar1.setDistanciaDeSombra(0);
        jProgressBar1.setDoubleBuffered(true);
        jProgressBar1.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jProgressBar1.setStringPainted(true);
        add(jProgressBar1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 10, 660, 42));
    }// </editor-fold>//GEN-END:initComponents

    private void jocHyperlink1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jocHyperlink1ActionPerformed
        // TODO add your handling code here:
        detener_alarma = true;
    }//GEN-LAST:event_jocHyperlink1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private final org.edisoncor.gui.progressBar.ProgressBarRound jProgressBar1 = new org.edisoncor.gui.progressBar.ProgressBarRound();
    private javax.swing.JTextField jTextField_HORAS;
    private javax.swing.JTextField jTextField_MINUTOS;
    private javax.swing.JTextField jTextField_SEGUNDOS;
    private com.xzq.osc.JocHyperlink jocHyperlink1;
    private org.edisoncor.gui.label.LabelRound labelRound1;
    // End of variables declaration//GEN-END:variables
}
