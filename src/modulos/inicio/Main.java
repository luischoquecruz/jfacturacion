/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.inicio;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.swing.UIManager;
import javax.swing.UIManager.LookAndFeelInfo;
import javax.swing.UnsupportedLookAndFeelException;
import org.jvnet.substance.SubstanceLookAndFeel;

import recursos.Util;

/**
 *
 * @author Lui
 */
public class Main {

    public static EntityManagerFactory emf = null;

    static final String UNIDAD_PERSISTENCIA = "JSaunaPU";
   
    static SubstanceLookAndFeel laf = null;

    public static void main(String[] args) {
        setLookanfeel_metal();
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
//                     Util.crear_log();
                     new Inicio().setVisible(true);

                } catch (Exception e) {
                    Util.error(e, "Error al iniciar el programa...");
                    System.exit(0);
                }

            }
        });
    }

    public static boolean crear_Unidad_Pesistencia() {
        boolean ret = false;
        try {
            if (emf == null) {
                emf = Persistence.createEntityManagerFactory(UNIDAD_PERSISTENCIA);
            } else if (!emf.isOpen()) {
                emf = Persistence.createEntityManagerFactory(UNIDAD_PERSISTENCIA);
            }
            if (emf != null) {
                if (emf.isOpen()) {
                    ret = true;
                }
            }
            
            //pruebas
            
           if(emf==null){
               Util.mostrarMensaje_Tray("Unidad de persistencia nula");
           }
                    
        } catch (Exception e) {
            Util.error(e, "Error al crear la unidad de persistencia");
            ret = false;
            //tratar de restablecer conexion...
        }
        return ret;
    }

    public static EntityManager crear_Entidad() {
        try {
            if (emf == null) {
                emf = Persistence.createEntityManagerFactory(UNIDAD_PERSISTENCIA);
            } else if (!emf.isOpen()) {
                emf.close();
                emf = Persistence.createEntityManagerFactory(UNIDAD_PERSISTENCIA);
            }

        } catch (Exception e) {
            Util.error(e, "Error al CREAR unidad de persistencia...");
            //tratar de restablecer conexion...
        }
        return emf.createEntityManager();
    }

    public static void setLookanfeel_defecto() {
        try {
            
           
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(JFPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(JFPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(JFPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(JFPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (Exception e) {
            System.out.println("Error al crear el skin... " + e.toString());
        }
        System.out.println("sking defecto: " + UIManager.getLookAndFeel().getName());
    }

    public static void setLookanfeel_substance() {
        try {
////            JFrame.setDefaultLookAndFeelDecorated(false);
////            JDialog.setDefaultLookAndFeelDecorated(false);
//
//            try {
//                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
//            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
//            }
//            laf = new SubstanceMistAquaLookAndFeel();
////                    laf = new SubstanceOfficeBlue2007LookAndFeel();
////                    laf = new SubstanceCremeLookAndFeel();
//            SubstanceLookAndFeel.setToUseConstantThemesOnDialogs(true);
//            UIManager.setLookAndFeel(laf);
//
//            System.out.println("set Lookanfeel-sking actual: " + UIManager.getLookAndFeel().getName());
        } catch (Exception e) {
            System.out.println("Error al crear el skin... " + e.toString());
        }
    }

    public static void setLookanFeelNimbus() {
        try {
//            JFrame.setDefaultLookAndFeelDecorated(true);
//            JDialog.setDefaultLookAndFeelDecorated(false);
            try {
//                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                for (LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
                Util.log("set setLookanFeelNimbus sking actual:" + UIManager.getLookAndFeel().getName());
            } catch (Exception ex) {
//                java.util.logging.Logger.getLogger(JFPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
            }
        } catch (Exception e) {
            Util.error(e, "Error al poner skin nimbus");
        }
    }

    public static void setLookanfeel_metal() {
        try {
//            JFrame.setDefaultLookAndFeelDecorated(false);
//            JDialog.setDefaultLookAndFeelDecorated(false);

            try {
//                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            }

            System.out.println("set lookanfeel metal-sking actual: " + UIManager.getLookAndFeel().getName());
        } catch (Exception e) {
            System.out.println("Error al crear el skin... " + e.toString());
        }
    }

}
