/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package util;

import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.SwingWorker;
import org.jdesktop.swingx.JXBusyLabel;

/**
 *
 * @author jorgaf
 */
public class Tarea extends SwingWorker<Boolean, Void> {
    private JXBusyLabel etiqueta;
    private JButton boton;

    public Tarea(JXBusyLabel etiqueta, JButton boton) {
        this.etiqueta = etiqueta;
        this.boton = boton;
    }


    @Override
    protected Boolean doInBackground() throws Exception {
        int i = 0;

        while(i < 100 && !isCancelled()){
            Thread.sleep(100);
            i ++;
        }
        return true;
    }

    @Override
    public void done(){
        try {
            etiqueta.setBusy(!get());
            boton.setEnabled(get());
        } catch (InterruptedException ex) {
            Logger.getLogger(Tarea.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ExecutionException ex) {
            Logger.getLogger(Tarea.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

}
