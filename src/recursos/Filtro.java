/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package recursos;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.filechooser.FileFilter;
import recursos.Util;

/**
 *
 * @author DELL
 */
public class Filtro extends FileFilter {
    
    List<String> imgs = new ArrayList<>();
    List<String> docs = new ArrayList<>();
    private boolean documentos = false;
    private boolean imagenes = false;
    
    public Filtro() {
        imgs.add("jpg");
        imgs.add("jpeg");
        imgs.add("bmp");
        imgs.add("png");
        imgs.add("gif");
        
        docs.add("doc");
        docs.add("docx");
        docs.add("pdf");
        docs.add("rtf");
        docs.add("ppt");
        docs.add("pptx");
        docs.add("xls");
        docs.add("xlsx");
    }
    
    @Override
    public boolean accept(File f) {
        if (f.isDirectory()) {
            return true;
        }
        String extension = f.getName().substring(f.getName().lastIndexOf('.') + 1);
        if (extension != null) {
            if (documentos && imagenes) {
                return docs.contains(extension) || imgs.contains(extension);
            } else if (documentos) {
                return docs.contains(extension);
            } else if (imagenes) {
                return imgs.contains(extension);
            } else {
                return false;
            }
        }
        return false;
    }
    //The description of this filter

    @Override
    public String getDescription() {
        return (documentos ? "Documentos(doc,docx,pdf)" : " ") + (imagenes ? "Imágenes(*.jpg,jpeg,png,bmp)" : " ");
    }
    
    public void setDocumentos(boolean documentos) {
        this.documentos = documentos;
    }
    
    public void setImagenes(boolean imagenes) {
        this.imagenes = imagenes;
    }
    
    public boolean esImagen(String extension) {
        Util.log("Verificando si es imagen ?" + imgs.contains(extension));
        return imgs.contains(extension);
    }

    public boolean esDocumento(String extension) {
        Util.log("Verificando si es otro documento ?" + docs.contains(extension));
        return docs.contains(extension);
    }
    
}
