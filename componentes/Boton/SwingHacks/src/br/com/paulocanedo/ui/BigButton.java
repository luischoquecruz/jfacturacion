/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package br.com.paulocanedo.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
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
import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;

/**
 * Paulo Canedo 15/07/2009
 * http://www.paulocanedo.com.br
 *
 * Utilize livremente o codigo, mas por favor, nao retire os creditos :P
 *
 * @author paulocanedo
 */
public class BigButton extends JButton implements MouseListener, FocusListener {

    private enum STATE {

        MOUSE_OVER, MOUSE_PRESSED, NORMAL, FOCUSED, NOSE
    };
    private String description;
    private Color borderColorOverOut = Color.LIGHT_GRAY;
    private STATE atualState = STATE.NORMAL;
    private STATE tempState = STATE.NORMAL;
    private int tam_borde = 3;
    private float grosor_borde = 2.2f;
    private int tam_fuente = 22;
    private Font mifuente = getFont();
    private Shape mascara;

    {
        addMouseListener(this);
        addFocusListener(this);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public BigButton() {
    }

    public BigButton(String text, Icon icon, String description) {
        super(text, icon);
        setDescription(description);
    }

    public BigButton(String text, Icon icon) {
        super(text, icon);
    }

    public BigButton(ImageIcon imageIcon, String description) {
        super(imageIcon);
        setDescription(description);
    }

    public BigButton(ImageIcon imageIcon, String description, int bordeado, float sombra) {
        super(imageIcon);
        setDescription(description);
        setBorde(bordeado);
        setGrosor_borde(grosor_borde);
    }

    public BigButton(String txt, ImageIcon imageIcon, String description, int bordeado, float sombra) {
        super(txt, imageIcon);
        setDescription(description);
        setBorde(bordeado);
        setGrosor_borde(grosor_borde);
    }

    public BigButton(String txt, ImageIcon imageIcon, String description, int bordeado, float sombra, int tamTexto) {
        super(txt, imageIcon);
        setDescription(description);
        setBorde(bordeado);
        setGrosor_borde(grosor_borde);
        setTam_fuente(tamTexto);
    }

    public BigButton(Action a) {
        super(a);
    }

    public BigButton(String text) {
        super(text);
    }

    public BigButton(Icon icon) {
        super(icon);
    }

    @Override
    public void setIcon(Icon defaultIcon) {
        super.setIcon(defaultIcon);
    }

    public BigButton(int borde) {
        setBorde(borde);
    }

    public BigButton(float grosor_sombra) {
        setGrosor_borde(grosor_borde);
    }

    public BigButton(Font miFuente_) {
        setFont(miFuente_);
        setMifuente(miFuente_);
    }

    @Override
    protected void paintBorder(Graphics g) {
//        repaint();
        int x = 4, y = 4;
        int w = getWidth() - 9, h = getHeight() - 9;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setStroke(new BasicStroke(getGrosor_borde()));
        g2.setColor(borderColorOverOut);
//        g2.drawRoundRect(x, y, w, h, h / 3, h / 3);
        g2.drawRoundRect(x, y, w, h, tam_borde, tam_borde);

        g2.setStroke(new BasicStroke(.45f));
        g2.setColor(Color.WHITE);
//        g2.drawRoundRect(x + 2, y + 2, w - 4, h - 4, h / 3, h / 3);
        g2.drawRoundRect(x + 2, y + 2, w - 4, h - 4, tam_borde, tam_borde);
        mascara = new Area(new RoundRectangle2D.Double(x,y,
                w+getGrosor_borde(),h+getGrosor_borde(),
                tam_borde,tam_borde));
        
        g2.dispose();
    }

    public Shape getMascara() {
        return mascara;
    }

    @Override
    protected void paintComponent(Graphics g) {
//        repaint();
        int x = 7, y = 7;
        int w = getWidth() - 11, h = getHeight() - 11;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        Action action = getAction();
        String text = getText();
        Icon icon = getIcon();
        if (text == null && action != null) {
            text = (String) action.getValue(Action.NAME);
        }
        if (icon == null && action != null) {
            icon = (Icon) action.getValue(Action.LARGE_ICON_KEY);
        }

        Color topColor = getBackground();
        Color bottomColor = getBackground();
//         GradientPaint gp1 = new GradientPaint(w / 3, 0, topColor, w / 3, h, bottomColor);
        GradientPaint gp1 = new GradientPaint(tam_borde, 0, topColor, tam_borde, h, bottomColor);
        g2.setPaint(gp1);
        switch (atualState) {
            case MOUSE_OVER: {
                bottomColor = getBackground().brighter().brighter();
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
        g2.fillRoundRect(x, y, w - 2, h - 3, tam_borde, tam_borde);
//        g2.fillRoundRect(x, y, w - 3, h - 3, getHeight() / 4, h / 4);

        if (icon != null) {
            icon.paintIcon(this, g2, 15, y + (h / 2) - (icon.getIconHeight() / 2));
        }
        g2.setColor(getForeground());

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        int titleHeightPosition = y;
        if (text != null) {
            titleHeightPosition = y + (h / 2) + (g2.getFontMetrics().getLeading() / 2);
//            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 22));
            g2.setFont(getMifuente());
            g2.drawString(text,
                    (icon == null ? x : icon.getIconWidth()) + 25,
                    titleHeightPosition);
        }

        g2.setFont(getFont().deriveFont(Font.PLAIN, getFont().getSize() - (int) (getFont().getSize() * 0.4)));
        if (getDescription() != null) {
            g2.drawString(getDescription(),
                    (icon == null ? x : icon.getIconWidth()) + 25,
                    g2.getFontMetrics().getHeight() + titleHeightPosition);
        }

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
        atualState = STATE.MOUSE_PRESSED;
    }

    public void mouseReleased(MouseEvent e) {
        atualState = STATE.NORMAL;
    }

    public void mouseEntered(MouseEvent e) {
        tempState = atualState;
        atualState = STATE.MOUSE_OVER;
    }

    public void mouseExited(MouseEvent e) {
        atualState = tempState;
    }

    public void focusGained(FocusEvent e) {
//        atualState = STATE.FOCUSED;
    }

    public void focusLost(FocusEvent e) {
        atualState = STATE.NORMAL;
    }
//    @Override
//    public boolean mouseMove(Event evt, int x, int y) {
//        paintBorder(getGraphics());
//        paintComponent(getGraphics());
//        return true;
//    }
}
