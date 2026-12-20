package Sfer4DCorporation_CronologiaNovela;

import java.io.File;
import java.io.IOException;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;

import com.fasterxml.jackson.databind.ObjectMapper;

import Sfer4DCorporation_DisenioNovela.*;

import java.math.BigInteger;

import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblLayoutType;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblLayoutType;

public class Cronologia 
{
	//1.1) CARGA DE VARIABLE DE LA CRONOLOGIA
	private JPanel PanelHallNovela;
	private JLabel nombreSectorND;
	private int numInicial, numFinal,selectorOpcion;
	private File jsonSalida;
	private XWPFTable tabla;
	
	//1.3) CLASE FICHERO JSON
	public Cronologia()
	{
		
	}
	public Cronologia(JPanel PanelHallNovela,int numInicial,int numFinal,int selectorOpcion)
	{
	  //1) PASO PRIMERO: recepcion del fichero JSON
		new FaseTresFicheroJSON().informacionExtraida(PanelHallNovela, numInicial,numFinal,selectorOpcion);

		// 10) Finalmente avisamos de cronologia realizada
		JOptionPane.showMessageDialog(null, "La cronología se ha completado.");
	}
	public void crearTablaCronologia(XWPFDocument documentoWORD)
	{
		//CREA LA TABLA DE UNA FILA Y CUATRO COLUMNAS
		this.tabla = documentoWORD.createTable(1, 3);

		//OBTIENE LA PRIMERA DE LAS FILAS
		XWPFTableRow fila = tabla.getRow(0);

		//PONE EL TITULO DE LAS CABECERAS DE LAS COLUMNAS
		String[] titulos = {"ID","TITULO","FECHA","ARGUMENTO"};

		for (int i = 0; i < 3; i++) 
		{
		    // OBTENER CELDA
		    XWPFTableCell celda = fila.getCell(i);

		    // CENTRADO VERTICUAL
		    celda.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);

		    // OBTENER PARRAFO DE LA CELDA
		    XWPFParagraph parrafo = celda.getParagraphs().get(0);

		    // CENTRADO HORIZONTAL
		    parrafo.setAlignment(ParagraphAlignment.CENTER);

		    // CREAR TEXTO CON FORMATO
		    XWPFRun texto = parrafo.createRun();
		    texto.setText(titulos[i]);
		    texto.setFontFamily("Garamond");
		    texto.setFontSize(14);
		    texto.setBold(true);
		    texto.setColor("800020");
		}
		// ELIMINA TODOS LOS BORDES
		tabla.removeBorders();
	}
	public void escribirCronologia(DocumentoNovelaJSON documento,File fichero, XWPFDocument documentoWORD, String colorGranate)
	{
	    // 1) RECEPCION DEL FICHERO JSON
	    File jsonSalida = new File(fichero.getParent()+ File.separator + "ficheroJSON.json");
	    // 2) LEER EL FICHERO JSON CON JACKSON
	    ObjectMapper mapper = new ObjectMapper();
	    try {
	        documento = mapper.readValue(jsonSalida, DocumentoNovelaJSON.class);
	    }
	    catch (IOException e) {
	        e.printStackTrace();
	        return;
	    }
	    // 3) RECUPERAR LAS DIAPOSITIVAS
	    List<InformacionDiapositivasNovela> diapositivas =documento.getDiapositivas();

	    // 4) COMPROBAR LA TABLA Y LAS DIAPOSITIVAS
	    if (this.tabla == null || diapositivas == null) 
	    {
	        return;
	    }
	    // 5) RECORRER LAS DIAPOSITIVAS
	    int filtradorIndice = 0;
	    for (InformacionDiapositivasNovela diapositiva : diapositivas)
	    {
	        if (filtradorIndice >= 2)
	        {
	            // LLAMADA AL METODO EXTERNO
	            this.escribirFilasCronologia(
	                diapositiva, colorGranate
	            );
	        }
	        filtradorIndice++;
	    }
	    // 6) ACTIVAR AJUSTE AUTOMATICO
	    CTTblLayoutType ajuste = this.tabla.getCTTbl()
	        .getTblPr()
	        .isSetTblLayout()
	            ? this.tabla.getCTTbl().getTblPr().getTblLayout()
	            : this.tabla.getCTTbl().getTblPr().addNewTblLayout();
	    ajuste.setType(STTblLayoutType.AUTOFIT);
	}
	private void escribirFilasCronologia(InformacionDiapositivasNovela diapositiva,String colorGranate)
	{
	    // =========================================
	    // 1) PRIMERA FILA: ID, TITULO Y FECHA
	    // =========================================
	    XWPFTableRow fila = this.tabla.createRow();
	    String[] datos = {
	        String.valueOf(diapositiva.getNumeroDiapositiva() - 2),
	        diapositiva.getTextoTitulo(),
	        diapositiva.getTextoPie() != null? this.getFechaDiapositiva(diapositiva.getTextoPie()): ""
	       };
	    // RELLENAR LAS TRES COLUMNAS
	    for (int i = 0; i < 3; i++)
	    {
	        XWPFTableCell celda = fila.getCell(i);
	        XWPFParagraph parrafo =celda.getParagraphs().get(0);
	        parrafo.setAlignment(ParagraphAlignment.CENTER);
	        celda.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
	        XWPFRun texto = parrafo.createRun();
	        texto.setText(datos[i] != null ? datos[i] : "");
	        texto.setFontFamily("Garamond");
	        texto.setFontSize(12);
	        texto.setColor("000000");
	        texto.setBold(false);
		        if(i!=0)    //Pone en negrita la fecha
		        {
			      texto.setBold(true);
		        }
	    }

	    // =========================================
	    // 2) SEGUNDA FILA: ARGUMENTO
	    // =========================================

	    XWPFTableRow filaArgumento = this.tabla.createRow();
	    // FUSIONAR LAS TRES CELDAS
	    this.fusionarCeldas(filaArgumento);
	    // RECUPERAR LA CELDA FUSIONADA
	    XWPFTableCell celdaArgumento = filaArgumento.getCell(0);
	    XWPFParagraph parrafoArgumento = celdaArgumento.getParagraphs().get(0);
	    // ALINEACION
	    parrafoArgumento.setAlignment(ParagraphAlignment.RIGHT);
	    celdaArgumento.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
	    // SEPARACION DESPUES DEL ARGUMENTO
	    parrafoArgumento.setSpacingAfter(200);

	    // =========================================
	    // 3) ETIQUETA ARGUMENTO
	    // =========================================

	    XWPFRun etiqueta = parrafoArgumento.createRun();
	    etiqueta.setText("ARGUMENTO: ");
	    etiqueta.setFontFamily("Garamond");
	    etiqueta.setFontSize(12);
	    etiqueta.setBold(false);

	    // =========================================
	    // 4) CONTENIDO DEL ARGUMENTO
	    // =========================================

	    XWPFRun argumento = parrafoArgumento.createRun();
	    argumento.setText(diapositiva.getTextoFigura() != null? diapositiva.getTextoFigura(): "");
	    argumento.setFontFamily("Garamond");
	    argumento.setFontSize(12);
	    argumento.setBold(false);
	    argumento.setColor("000000");
	}
	private void fusionarCeldas(XWPFTableRow fila)
	{
	    // 1) RECUPERAR LA PRIMERA CELDA
	    XWPFTableCell celda = fila.getCell(0);
	    // 2) COMPROBAR LAS PROPIEDADES
	    if (celda.getCTTc().getTcPr() == null)
	    {
	        celda.getCTTc().addNewTcPr();
	    }
	    // 3) ESTABLECER QUE OCUPE TRES COLUMNAS
	    celda.getCTTc()
	         .getTcPr()
	         .addNewGridSpan()
	         .setVal(BigInteger.valueOf(3));
	    // 4) ELIMINAR LAS OTRAS DOS CELDAS
	    fila.removeCell(2);
	    fila.removeCell(1);
	}
	public String getFechaDiapositiva(String textoDiapositiva)
	{
	  String textoPie = textoDiapositiva;
	  String fecha = "";
	  String restoTexto = "";
	   if (textoPie != null && !textoPie.isBlank()) 
	   {
	      int posicion = textoPie.indexOf("--");
		    if (posicion != -1) 
		    {
		        // Texto anterior al separador
		        fecha = textoPie.substring(0, posicion).trim();
		        // Texto posterior al separador
		        restoTexto = textoPie.substring(posicion + 4).trim();
		    } else 
		    {
		        // Si no existe separador, conservar el texto
		        restoTexto = textoPie.trim();
		    }
	   }
		return fecha;
	}
	public JPanel getPanelHallNovela() 
	{
		return PanelHallNovela;
	}
	public void setPanelHallNovela(JPanel panelHallNovela) 
	{
		PanelHallNovela = panelHallNovela;
	}
	public JLabel getNombreSectorND() 
	{
		return nombreSectorND;
	}
	public void setNombreSectorND(JLabel nombreSectorND) 
	{
		this.nombreSectorND = nombreSectorND;
	}
	public int getNumInicial() 
	{
		return numInicial;
	}
	public void setNumInicial(int numInicial) 
	{
		this.numInicial = numInicial;
	}
	public int getNumFinal() 
	{
		return numFinal;
	}
	public void setNumFinal(int numFinal) 
	{
		this.numFinal = numFinal;
	}
	public int getSelectorOpcion() 
	{
		return selectorOpcion;
	}
	public void setSelectorOpcion(int selectorOpcion) 
	{
		this.selectorOpcion = selectorOpcion;
	}

	public File getJsonSalida() 
	{
		return jsonSalida;
	}
	public void setJsonSalida(File jsonSalida) 
	{
		this.jsonSalida = jsonSalida;
	}
}