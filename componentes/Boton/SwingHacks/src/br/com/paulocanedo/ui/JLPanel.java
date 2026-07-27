/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package br.com.paulocanedo.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/**
 * Paulo Canedo 15/07/2009
 * http://www.paulocanedo.com.br
 *
 * Utilize livremente o codigo, mas por favor, nao retire os creditos :P
 *
 * @author paulocanedo
 */
public class JLPanel extends JPanel implements MouseListener, FocusListener {

    private enum STATE {

        MOUSE_OVER, MOUSE_PRESSED, NORMAL, FOCUSED, NOSE
    };
    private String description;
    private Color borderColorOverOut = Color.LIGHT_GRAY;
    private STATE atualState = STATE.NORMAL;
    private STATE tempState = STATE.NORMAL;
    private int tam_borde = 3;
    private float grosor_borde = 1.8f;
    private int tam_fuente = 22;
    private Font mifuente = getFont();
    private Shape mascara;

    {
        addMouseListener(this);
        addFocusListener(this);
//        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public JLPanel() {
    }

    public JLPanel(int bordeado, float sombra) {
        setBorde(bordeado);
        setGrosor_borde(grosor_borde);
    }

    public JLPanel(int borde) {
        setBorde(borde);
    }

    public JLPanel(float grosor_sombra) {
        setGrosor_borde(grosor_borde);
    }

    public JLPanel(Font miFuente_) {
        setFont(miFuente_);
        setMifuente(miFuente_);
    }

    @Override
    protected void paintBorder(Graphics g) {
//        repaint();

        int x = 0, y = 0;
        int w = super.getWidth() , h = super.getHeight();

//        Graphics2D g2 = (Graphics2D) g.create();
//        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
//                RenderingHints.VALUE_ANTIALIAS_ON);
//
//        g2.setStroke(new BasicStroke(getGrosor_borde()));
//        g2.setColor(borderColorOverOut);
////        g2.drawRoundRect(x, y, w, h, h / 3, h / 3);
//        g2.drawRoundRect(x, y, w, h, tam_borde, tam_borde);
//
////        g2.setStroke(new BasicStroke(.45f));
////        g2.setColor(Color.WHITE);
        mascara = new Area(new RoundRectangle2D.Double(x,y,
                w+getGrosor_borde(),h+getGrosor_borde(),
                tam_borde,tam_borde));
//
//        g2.dispose();
    }

    public Shape getMascara() {
        return mascara;
    }

    @Override
    protected void paintComponent(Graphics g) {
//        repaint();
        int x = 0, y = 0;
        int w = super.getWidth(), h = super.getHeight();

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        Color topColor = getBackground();
        Color bottomColor = getBackground().brighter().brighter();
         GradientPaint gp1 = new GradientPaint(w / 3, 0, topColor, w / 3, h, bottomColor);
//        GradientPaint gp1 = new GradientPaint(tam_borde, 0, topColor, tam_borde, h, bottomColor);
        g2.setPaint(gp1);
        switch (atualState) {
            case MOUSE_OVER: {
                bottomColor = getBackground().brighter().brighter().brighter().brighter().brighter();
                topColor = getBackground();
                break;
            }
            case MOUSE_PRESSED: {
                topColor = new Color(0xaa4433);
                bottomColor = topColor.brighter().brighter();
                break;
            }
            case FOCUSED: {
                topColor = new Color(0x9999ca);
                bottomColor = topColor.brighter().brighter();
                break;
            }
            case NORMAL: {
                topColor = getBackground().brighter().brighter();
                bottomColor = getBackground();
//                bottomColor = Color.RED;
            }
        }
        if (!isEnabled()) {
            topColor = getBackground().brighter().brighter();
            bottomColor = getBackground();
        }

        GradientPaint gp = new GradientPaint(tam_borde, 0, topColor, tam_borde, h, bottomColor);
//        GradientPaint gp = new GradientPaint(w / 3, 0, topColor, w / 3, h, bottomColor);
        g2.setPaint(gp);
        g2.fillRoundRect(x, y, w, h, tam_borde, tam_borde);
        g2.setColor(getForeground());
      
        g2.setFont(getFont().deriveFont(Font.PLAIN, getFont().getSize() - (int) (getFont().getSize() * 0.4)));

        g2.dispose();

    }

    @Override
    public void setFont(Font font) {
        super.setFont(font);
        setMifuente(font);
        setTam_fuente(font.getSize());
    }

    @Override
    public Font getFont() {
        return getMifuente();
    }

//:::::::::::::::::::::::::::::::::::::::::::::::::::::::
    public Font getMifuente() {
        return mifuente;
    }

    public void setMifuente(Font mifuente) {
        this.mifuente = mifuente;
    }

    public void setBorde(int size) {
        tam_borde = size;
    }

    public int getBorde() {
        return tam_borde;
    }

    public float getGrosor_borde() {
        return grosor_borde;
    }

    public void setGrosor_borde(float grosor_borde) {
        this.grosor_borde = grosor_borde;
    }

    public int getTam_fuente() {
        return tam_fuente;
    }

    public void setTam_fuente(int tam_fuente) {
        this.tam_fuente = tam_fuente;
    }

//::::::::::::::::::::::::::::::::::::::::::::::::::::::::
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void mouseClicked(MouseEvent e) {
//        atualState = STATE.FOCUSED;
    }

    public void mousePressed(MouseEvent e) {
//        atualState = STATE.MOUSE_PRESSED;
    }

    public void mouseReleased(MouseEvent e) {
        atualState = STATE.NORMAL;
    }

    public void mouseEntered(MouseEvent e) {
//        tempState = atualState;
//        atualState = STATE.MOUSE_OVER;
    }

    public void mouseExited(MouseEvent e) {
//        atualState = tempState;
    }

    public void focusGained(FocusEvent e) {
        atualState = STATE.FOCUSED;
    }

    public void focusLost(FocusEvent e) {
        atualState = STATE.NORMAL;
    }

}
