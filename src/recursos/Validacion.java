/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package recursos;

import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JTextPane;

/**
 *
 * @author Administrador
 */
public class Validacion {

    public Validacion() {
    }

    public static void ConfT(final JTextField c,
            final boolean ABC, final boolean NombresPropios, final boolean Numeros, final int MaxCaracteres, final List<Character> except) {
        c.addKeyListener(new java.awt.event.KeyAdapter() {

            @Override
            public void keyTyped(KeyEvent e) {
                try {
                    int cod = (int) e.getKeyChar();
                    
                    boolean especial = false;
                    if (!except.isEmpty()) {
                        for (char ss : except) {
                            if ((int) e.getKeyChar() == (int) ss) {
                                especial = true;
                                System.out.println("si es un Caracter especiall [" + c.getText() + "]->(" + cod + ")[" + ss + "]");
                                break;
                            }
                        }
                    }

                    boolean acentos = cod == 225 || cod == 193 || cod == 233 || cod == 201 || cod == 237
                            || cod == 205 || cod == 243 || cod == 211 || cod == 250 || cod == 218 || cod == 241 || cod == 209;

                    if (((cod >= 65 && cod <= 90)
                            || (cod >= 97 && cod <= 122)
                            || (cod >= 48 && cod <= 57)
                            || cod == 180 || cod == 32)
                            || (!except.isEmpty() && especial == true) || acentos) {

                        boolean correcto = false;

                        boolean esNumero = (cod >= 48 && cod <= 57);
                        boolean esLetra = (cod >= 65 && cod <= 90)
                                || (cod >= 97 && cod <= 122)
                                || cod == 180 || cod == 32
                                || acentos;

                        if (ABC && !Numeros) {
                            correcto = esLetra || (!except.isEmpty() && especial == true);
                        } else if (Numeros && !ABC) {
                            correcto = esNumero || (!except.isEmpty() && especial == true);
                        } else if (ABC && Numeros) {
                            correcto = esLetra || esNumero || (!except.isEmpty() && especial == true);
                        }

                        boolean limite = false;
                        if (MaxCaracteres > 0 && correcto) {
                            limite = c.getText().length() > MaxCaracteres - 1 ? true : false;
                        }
                        if (!correcto || limite == true) {
                            e.setKeyChar((char) KeyEvent.VK_ESCAPE);
                        } else {
                            if (cod == 180) {
                                System.out.println("Acento esperando vocal...");
                            } else {
                                if (NombresPropios && Character.isLetter(e.getKeyChar())) {
                                    correcto = true;
                                    String txt = c.getText();
                                    try {
                                        e.setKeyChar(Character.toLowerCase(e.getKeyChar()));
                                        int pos = c.getText().isEmpty() ? -1 : c.getText().length();
                                        if (pos == -1) {
                                            char s = Character.toUpperCase(e.getKeyChar());
                                            e.setKeyChar(s);
                                        } else if (txt.substring(txt.length() - 1).equals(" ")) {
                                            char s = Character.toUpperCase(e.getKeyChar());
                                            e.setKeyChar(s);
                                        }
                                    } catch (Exception exp) {
                                        System.out.println("error al nombres propios.. " + exp.toString());
                                    }
                                } else {
                                    e.setKeyChar(e.getKeyChar());
                                }
                            }
                        }
                    } else {
                        e.setKeyChar((char) KeyEvent.VK_ESCAPE);
                    }

                } catch (Exception ex) {
                    System.out.println("Error al validar:: " + ex.toString());
                }
            }
        });
    }

    public static void ConfP(final JPasswordField c,
            final boolean ABC, final boolean NombresPropios, final boolean Numeros, final int MaxCaracteres, final List<Character> except) {
        c.addKeyListener(new java.awt.event.KeyAdapter() {

            @Override
            public void keyTyped(KeyEvent e) {
                try {
                    int cod = (int) e.getKeyChar();
                    boolean especial = false;
                    if (!except.isEmpty()) {
                        for (char ss : except) {
                            if ((int) e.getKeyChar() == (int) ss) {
                                especial = true;
                                System.out.println("si es un Caracter especiall [" + c.getText() + "]->(" + cod + ")[" + ss + "]");
                                break;
                            }
                        }
                    }

                    boolean acentos = cod == 225 || cod == 193 || cod == 233 || cod == 201 || cod == 237
                            || cod == 205 || cod == 243 || cod == 211 || cod == 250 || cod == 218;

                    if (((cod >= 65 && cod <= 90)
                            || (cod >= 97 && cod <= 122)
                            || (cod >= 48 && cod <= 57)
                            || cod == 180 || cod == 32)
                            || (!except.isEmpty() && especial == true) || acentos) {

                        boolean correcto = false;

                        boolean esNumero = (cod >= 48 && cod <= 57);
                        boolean esLetra = (cod >= 65 && cod <= 90)
                                || (cod >= 97 && cod <= 122)
                                || cod == 180 || cod == 32
                                || acentos;

                        if (ABC && !Numeros) {
                            correcto = esLetra || (!except.isEmpty() && especial == true);
                        } else if (Numeros && !ABC) {
                            correcto = esNumero;
                        } else if (ABC && Numeros) {
                            correcto = esLetra || esNumero || (!except.isEmpty() && especial == true);
                        }

                        boolean limite = false;
                        if (MaxCaracteres > 0 && correcto) {
                            limite = c.getText().length() > MaxCaracteres - 1 ? true : false;
                        }
                        if (!correcto || limite == true) {
                            e.setKeyChar((char) KeyEvent.VK_ESCAPE);
                        } else {
                            if (cod == 180) {
                                System.out.println("Acento esperando vocal...");
                            } else {
                                if (NombresPropios && Character.isLetter(e.getKeyChar())) {
                                    correcto = true;
                                    String txt = c.getText();
                                    try {
                                        e.setKeyChar(Character.toLowerCase(e.getKeyChar()));
                                        int pos = c.getText().isEmpty() ? -1 : c.getText().length();
                                        if (pos == -1) {
                                            char s = Character.toUpperCase(e.getKeyChar());
                                            e.setKeyChar(s);
                                        } else if (txt.substring(txt.length() - 1).equals(" ")) {
                                            char s = Character.toUpperCase(e.getKeyChar());
                                            e.setKeyChar(s);
                                        }
                                    } catch (Exception exp) {
                                        System.out.println("error al nombres propios.. " + exp.toString());
                                    }
                                } else {
                                    e.setKeyChar(e.getKeyChar());
                                }
                            }
                        }
                    } else {
                        e.setKeyChar((char) KeyEvent.VK_ESCAPE);
                    }

                } catch (Exception ex) {
                    System.out.println("Error al validar:: " + ex.toString());
                }
            }
        });
    }

    public static void ConfC(final JComboBox c,
            final boolean ABC, final boolean Numeros, final int MaxCaracteres, final boolean aMayusculas) {
        c.addKeyListener(new java.awt.event.KeyAdapter() {

            @Override
            public void keyTyped(KeyEvent e) {
                if (aMayusculas) {
                    char s = Character.toUpperCase(e.getKeyChar());
                    e.setKeyChar(s);
                }
                int cod = (int) e.getKeyChar();
//                System.out.println("codigo: " + cod);
                if (e.getKeyChar() != '\'' && e.getKeyChar() != '\\' && e.getKeyChar() != '/' && e.getKeyCode() != KeyEvent.CHAR_UNDEFINED
                        && ((cod >= 65 && cod <= 90)
                        || (cod >= 97 && cod <= 122)
                        || (cod >= 48 && cod <= 57) || cod == 180 || cod == 32)) {
                    boolean correcto = false;
                    if (ABC && Numeros) {
                        correcto = true;
                    } else if (ABC && !Numeros) {
                        correcto = (cod >= 65 && cod <= 90) || (cod >= 97 && cod <= 122) || cod == 180 || cod == 32;
                    } else if (Numeros && !ABC) {
                        correcto = (cod >= 48 && cod <= 57);
                    }
                    if (MaxCaracteres > 0 && correcto) {
                        correcto = c.getSelectedItem().toString().length() > MaxCaracteres ? false : true;
                    }
                    if (!correcto) {
                        e.setKeyCode(KeyEvent.VK_ACCEPT);
                        e.setKeyChar((char) e.getKeyCode());
                    }
                } else {
                    e.setKeyCode(KeyEvent.VK_ACCEPT);
                    e.setKeyChar((char) e.getKeyCode());
                }
            }
        });
    }

    public static void ConfTx(final JTextPane c,
            final boolean ABC, final boolean NombresPropios, final boolean Numeros, final int MaxCaracteres, final List<Character> except) {
        c.addKeyListener(new java.awt.event.KeyAdapter() {

            @Override
            public void keyTyped(KeyEvent e) {
                try {
                    int cod = (int) e.getKeyChar();
                    boolean especial = false;
                    if (!except.isEmpty()) {
                        for (char ss : except) {
                            if ((int) e.getKeyChar() == (int) ss) {
                                especial = true;
                                System.out.println("si es un Caracter especiall [" + c.getText() + "]->(" + cod + ")[" + ss + "]");
                                break;
                            }
                        }
                    }

                    boolean acentos = cod == 225 || cod == 193 || cod == 233 || cod == 201 || cod == 237
                            || cod == 205 || cod == 243 || cod == 211 || cod == 250 || cod == 218 || cod == 241 || cod == 209;

                    if (((cod >= 65 && cod <= 90)
                            || (cod >= 97 && cod <= 122)
                            || (cod >= 48 && cod <= 57)
                            || cod == 180 || cod == 32)
                            || (!except.isEmpty() && especial == true) || acentos) {

                        boolean correcto = false;

                        boolean esNumero = (cod >= 48 && cod <= 57);
                        boolean esLetra = (cod >= 65 && cod <= 90)
                                || (cod >= 97 && cod <= 122)
                                || cod == 180 || cod == 32
                                || acentos;

                        if (ABC && !Numeros) {
                            correcto = esLetra || (!except.isEmpty() && especial == true);
                        } else if (Numeros && !ABC) {
                            correcto = esNumero;
                        } else if (ABC && Numeros) {
                            correcto = esLetra || esNumero || (!except.isEmpty() && especial == true);
                        }

                        boolean limite = false;
                        if (MaxCaracteres > 0 && correcto) {
                            limite = c.getText().length() > MaxCaracteres - 1 ? true : false;
                        }
                        if (!correcto || limite == true) {
                            e.setKeyChar((char) KeyEvent.VK_ESCAPE);
                        } else {
                            if (cod == 180) {
                                System.out.println("Acento esperando vocal...");
                            } else {
                                if (NombresPropios && Character.isLetter(e.getKeyChar())) {
                                    correcto = true;
                                    String txt = c.getText().toUpperCase();
                                    try {
                                        e.setKeyChar(Character.toUpperCase(e.getKeyChar()));
                                        int pos = c.getText().isEmpty() ? -1 : c.getText().length();
                                        if (pos == -1) {
                                            char s = Character.toUpperCase(e.getKeyChar());
                                            e.setKeyChar(s);
                                        } else if (txt.substring(txt.length() - 1).equals(" ")) {
                                            char s = Character.toUpperCase(e.getKeyChar());
                                            e.setKeyChar(s);
                                        }
                                    } catch (Exception exp) {
                                        System.out.println("error al nombres propios.. " + exp.toString());
                                    }
                                } else {
                                    e.setKeyChar(e.getKeyChar());
                                }
                            }
                        }
                    } else {
                        e.setKeyChar((char) KeyEvent.VK_ESCAPE);
                    }

                } catch (Exception ex) {
                    System.out.println("Error al validar:: " + ex.toString());
                }
            }
        });
    }

    public static boolean DatosValidosUsuario(final JFrame f, Usuario us) {

        boolean ret = true;
        try {
            if (us.getLogin().length() < 7 || us.getLogin().length() > 15) {
                ret = false;
                JOptionPane.showMessageDialog(f, "Usuario no válido");
            } else if (us.getPass().length() < 7 || us.getPass().length() > 15) {
                ret = false;
                JOptionPane.showMessageDialog(f, "Usuario no válido");
            } else {
                int abc = 0;
                int num = 0;
                for (char v : us.getPass().toCharArray()) {
                    num += Character.isDigit(v) ? 1 : 0;
                    abc += Character.isLetter(v) ? 1 : 0;
                }
                System.out.println("Verificando la contraseña: abc=" + abc + "  num=" + num);
                if (abc == 0 || num == 0) {
                    ret = false;
                    JOptionPane.showMessageDialog(f, "Usuario no válido");
                }
            }

        } catch (Exception e) {
            System.out.println("Error la verificar datos validos usuaqrio.. " + e.toString());
        }
        return ret;
    }

    public static boolean DatosValidosUsuario2(final JFrame f, Usuario us) {

        boolean ret = true;
        try {
            if (us.getLogin().length() < 7 || us.getLogin().length() > 15) {
                ret = false;
                JOptionPane.showMessageDialog(null, "El login debe tener entre 7 y 15 caracteres");
            } else if (us.getPass().length() < 7 || us.getPass().length() > 15) {
                ret = false;
                JOptionPane.showMessageDialog(null, "La contraseña debe tener entre 7 y 15 caracteres");
            } else {
                int abc = 0;
                int num = 0;
                for (char v : us.getPass().toCharArray()) {
                    num += Character.isDigit(v) ? 1 : 0;
                    abc += Character.isLetter(v) ? 1 : 0;
                }
                System.out.println("Verificando la contraseña: abc=" + abc + "  num=" + num);
                if (abc == 0 || num == 0) {
                    ret = false;
                    JOptionPane.showMessageDialog(null, "Para mayor seguridad ingrese la contraseña\n"
                            + "tanto con letras y números");
                }
            }

        } catch (Exception e) {
            System.out.println("Error la verificar datos validos usuaqrio.. " + e.toString());
        }
        return ret;
    }
}

class Usuario {

    public Usuario() {
    }
    private String Login;
    private String Pass;

    public String getLogin() {
        return Login;
    }

    public void setLogin(String Login) {
        this.Login = Login;
    }

    public String getPass() {
        return Pass;
    }

    public void setPass(String Pass) {
        this.Pass = Pass;
    }
}
