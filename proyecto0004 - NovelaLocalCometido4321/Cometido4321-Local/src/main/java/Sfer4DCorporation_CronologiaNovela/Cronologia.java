package Sfer4DCorporation_CronologiaNovela;

import java.io.File;
import java.io.IOException;
import java.util.List;

import javax.swing.JComboBox;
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
	private int numInicial, numFinal;
	private File jsonSalida;
	private XWPFTable tabla;
    private JComboBox<String> selectCronologia = new JComboBox<>();	
    private Object seleccionado;
    
	//1.3) CLASE FICHERO JSON
	public Cronologia()
	{
		
	}

	public Cronologia(JPanel PanelHallNovela,int numInicial,int numFinal,int selectorOpcion, JComboBox<String> selectCronologia)
	{
	  //0) ALMACENAJE DEL SELECTOR DE LA IMPRESION DE LA CRONOLOGIA
		this.setSelectCronologia(selectCronologia);
		
	  //1) PASO PRIMERO: recepcion del fichero JSON
		new FaseTresFicheroJSON().informacionExtraida(PanelHallNovela, numInicial,numFinal,selectorOpcion,this);

		// 10) Finalmente avisamos de cronologia realizada
		JOptionPane.showMessageDialog(null, "La cronología se ha completado.");
	}
	public void escribirCronologia(DocumentoNovelaJSON documento,File fichero, XWPFDocument documentoWORD, String colorGranate)
	{
	  //SE RECOGERA EL VALOR DEL SELECTOR ELEGIDO
		this.seleccionado = this.getSelectCronologia().getSelectedItem();
		setSeleccionado(this.seleccionado);   //SE GUARDA EL VALOR DEL ELEMENTO SELECCIONADO
		
	  if (seleccionado != null) 
	  {
	    String opcion = seleccionado.toString();
	    if (opcion.equals("ID + TITULOS + FECHAS")) 
		    {    //OPCION 1: ID + TITULOS + FECHAS
				//1) CREA LA TABLA DE UNA FILA Y CUATRO COLUMNAS
				this.tabla = documentoWORD.createTable(1, 3);
		
				//2) OBTIENE LA PRIMERA DE LAS FILAS
				XWPFTableRow fila = tabla.getRow(0);
				
				//3) PONE EL TITULO DE LAS CABECERAS DE LAS COLUMNAS
				String[] titulos = {"ID","TITULO","FECHA"};
				
				for (int i = 0; i < 3; i++) 
				{
				    //3.1) OBTENER CELDA
				    XWPFTableCell celda = fila.getCell(i);
		
				    if(i==1)
				    {
					    //3.2) CENTRADO VERTICUAL
					    celda.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
			
					    //3.3) OBTENER PARRAFO DE LA CELDA
					    XWPFParagraph parrafo = celda.getParagraphs().get(0);
			
					    //3.4) CENTRADO HORIZONTAL
					    parrafo.setAlignment(ParagraphAlignment.LEFT); 
					    
					    //3.5) CREAR TEXTO CON FORMATO
					    XWPFRun texto = parrafo.createRun();
					    texto.setText(titulos[i]);
					    texto.setFontFamily("Garamond");
					    texto.setFontSize(14);
					    texto.setBold(true);
					    texto.setColor("800020");
				    }
				    else
				    {
					    //3.2) CENTRADO VERTICUAL
					    celda.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
			
					    //3.3) OBTENER PARRAFO DE LA CELDA
					    XWPFParagraph parrafo = celda.getParagraphs().get(0);
			
					    //3.4) CENTRADO HORIZONTAL
					    parrafo.setAlignment(ParagraphAlignment.CENTER);	
					    
					    //3.5) CREAR TEXTO CON FORMATO
					    XWPFRun texto = parrafo.createRun();
					    texto.setText(titulos[i]);
					    texto.setFontFamily("Garamond");
					    texto.setFontSize(14);
					    texto.setBold(true);
					    texto.setColor("800020");
				    }
				}
				//4) ELIMINA TODOS LOS BORDES
				tabla.removeBorders();
				
			    //5) RECEPCION DEL FICHERO JSON
			    File jsonSalida = new File(fichero.getParent()+ File.separator + "ficheroJSON.json");
			    //6) LEER EL FICHERO JSON CON JACKSON
			    ObjectMapper mapper = new ObjectMapper();
			    try {
			        documento = mapper.readValue(jsonSalida, DocumentoNovelaJSON.class);
			    }
			    catch (IOException e) {
			        e.printStackTrace();
			        return;
			    }
			    //7) RECUPERAR LAS DIAPOSITIVAS
			    List<InformacionDiapositivasNovela> diapositivas =documento.getDiapositivas();
		
			    //8) COMPROBAR LA TABLA Y LAS DIAPOSITIVAS
			    if (this.tabla == null || diapositivas == null) 
			    {
			        return;
			    }
			    //9) RECORRER LAS DIAPOSITIVAS
			    int filtradorIndice = 0;
			    for (InformacionDiapositivasNovela diapositiva : diapositivas)
			    {
			        if (filtradorIndice >= 2)
			        {
			            // LLAMADA AL METODO EXTERNO
			            this.escribirFilasCronologia(
			                diapositiva, colorGranate,1   //EL 1 ES EL SELECTOR PRIMERO: "ID + TITULOS + FECHAS"
			            );
			        }
			        filtradorIndice++;
			    }
			    //10) ACTIVAR AJUSTE AUTOMATICO
			    CTTblLayoutType ajuste = this.tabla.getCTTbl()
			        .getTblPr()
			        .isSetTblLayout()
			            ? this.tabla.getCTTbl().getTblPr().getTblLayout()
			            : this.tabla.getCTTbl().getTblPr().addNewTblLayout();
			    ajuste.setType(STTblLayoutType.AUTOFIT);		    
		    } 
	    else if (opcion.equals("ID + FECHAS + ARGUMENTO"))
			{	//OPCION 2: ID + FECHAS + ARGUMENTO
	    		//1) CREA LA TABLA DE UNA FILA Y CUATRO COLUMNAS
				this.tabla = documentoWORD.createTable(1, 2);  //ID Y FECHA
				
				//2) OBTIENE LA PRIMERA DE LAS FILAS
				XWPFTableRow fila = tabla.getRow(0);
				
				//3) PONE EL TITULO DE LAS CABECERAS DE LAS COLUMNAS
				String[] titulos = {"ID", "FECHA"};		
				
				for (int i = 0; i < 2; i++)   //SOLO COLOCARA ID Y FECHA 
				{
				    //3.1) OBTENER CELDA
				    XWPFTableCell celda = fila.getCell(i);
				    
				    //3.2) CENTRADO VERTICUAL
				    celda.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
		
				    //3.3) OBTENER PARRAFO DE LA CELDA
				    XWPFParagraph parrafo = celda.getParagraphs().get(0);
				    
				    if(i==0 || i==1)
				    {
					    //3.4) CENTRADO HORIZONTAL
					    parrafo.setAlignment(ParagraphAlignment.LEFT);
			
					    //3.5) CREAR TEXTO CON FORMATO
					    XWPFRun texto = parrafo.createRun();
					    texto.setText(titulos[i]);
					    texto.setFontFamily("Garamond");
					    texto.setFontSize(14);
					    texto.setBold(true);
					    texto.setColor("800020");	
				    }
				    else
				    {
					    //3.4) CENTRADO HORIZONTAL
					    parrafo.setAlignment(ParagraphAlignment.CENTER);
			
					    //3.5) CREAR TEXTO CON FORMATO
					    XWPFRun texto = parrafo.createRun();
					    texto.setText(titulos[i]);
					    texto.setFontFamily("Garamond");
					    texto.setFontSize(14);
					    texto.setBold(true);
					    texto.setColor("800020");
				    }
				}
				//4) ELIMINA TODOS LOS BORDES
				tabla.removeBorders();
				
			    //5) RECEPCION DEL FICHERO JSON
			    File jsonSalida = new File(fichero.getParent()+ File.separator + "ficheroJSON.json");
			    //6) LEER EL FICHERO JSON CON JACKSON
			    ObjectMapper mapper = new ObjectMapper();
			    try {
			        documento = mapper.readValue(jsonSalida, DocumentoNovelaJSON.class);
			    }
			    catch (IOException e) {
			        e.printStackTrace();
			        return;
			    }
			    //7) RECUPERAR LAS DIAPOSITIVAS
			    List<InformacionDiapositivasNovela> diapositivas =documento.getDiapositivas();
		
			    //8) COMPROBAR LA TABLA Y LAS DIAPOSITIVAS
			    if (this.tabla == null || diapositivas == null) 
			    {
			        return;
			    }
			    //9) RECORRER LAS DIAPOSITIVAS
			    int filtradorIndice = 0;
			    for (InformacionDiapositivasNovela diapositiva : diapositivas)
			    {
			        if (filtradorIndice >= 2)
			        {
			            // LLAMADA AL METODO EXTERNO
			            this.escribirFilasCronologia(
			                diapositiva, colorGranate,2   //EL 2 ES EL SELECTOR PRIMERO: "ID + FECHAS + ARGUMENTO"
			            );
			        }
			        filtradorIndice++;
			    }
			    //10) ACTIVAR AJUSTE AUTOMATICO
			    CTTblLayoutType ajuste = this.tabla.getCTTbl()
			        .getTblPr()
			        .isSetTblLayout()
			            ? this.tabla.getCTTbl().getTblPr().getTblLayout()
			            : this.tabla.getCTTbl().getTblPr().addNewTblLayout();
			    ajuste.setType(STTblLayoutType.AUTOFIT);	
				
		    } 
	    else 
		    {	//OPCION 3: ID + TITULOS + FECHAS + ARGUMENTO
				//1) CREA LA TABLA DE UNA FILA Y CUATRO COLUMNAS
				this.tabla = documentoWORD.createTable(1, 3);
		
				//2) OBTIENE LA PRIMERA DE LAS FILAS
				XWPFTableRow fila = tabla.getRow(0);
		
				//3) PONE EL TITULO DE LAS CABECERAS DE LAS COLUMNAS
				String[] titulos = {"ID","TITULO","FECHA","ARGUMENTO"};
		
				for (int i = 0; i < 3; i++) 
				{
				    //3.1) OBTENER CELDA
				    XWPFTableCell celda = fila.getCell(i);
		
				    //3.2) CENTRADO VERTICUAL
				    celda.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
		
				    //3.3) OBTENER PARRAFO DE LA CELDA
				    XWPFParagraph parrafo = celda.getParagraphs().get(0);
		
				    if(i==1)
				    {
					    //3.4) CENTRADO HORIZONTAL
					    parrafo.setAlignment(ParagraphAlignment.LEFT);	
				    }
				    else
				    {
					    //3.4) CENTRADO HORIZONTAL
					    parrafo.setAlignment(ParagraphAlignment.CENTER);
				    }
		
				    //3.5) CREAR TEXTO CON FORMATO
				    XWPFRun texto = parrafo.createRun();
				    texto.setText(titulos[i]);
				    texto.setFontFamily("Garamond");
				    texto.setFontSize(14);
				    texto.setBold(true);
				    texto.setColor("800020");
				}
				//4) ELIMINA TODOS LOS BORDES
				tabla.removeBorders();
		
			    //5) RECEPCION DEL FICHERO JSON
			    File jsonSalida = new File(fichero.getParent()+ File.separator + "ficheroJSON.json");
			    //6) LEER EL FICHERO JSON CON JACKSON
			    ObjectMapper mapper = new ObjectMapper();
			    try {
			        documento = mapper.readValue(jsonSalida, DocumentoNovelaJSON.class);
			    }
			    catch (IOException e) {
			        e.printStackTrace();
			        return;
			    }
			    //7) RECUPERAR LAS DIAPOSITIVAS
			    List<InformacionDiapositivasNovela> diapositivas =documento.getDiapositivas();
		
			    //8) COMPROBAR LA TABLA Y LAS DIAPOSITIVAS
			    if (this.tabla == null || diapositivas == null) 
			    {
			        return;
			    }
			    //9) RECORRER LAS DIAPOSITIVAS
			    int filtradorIndice = 0;
			    for (InformacionDiapositivasNovela diapositiva : diapositivas)
			    {
			        if (filtradorIndice >= 2)
			        {
			            // LLAMADA AL METODO EXTERNO
			            this.escribirFilasCronologia(
			                diapositiva, colorGranate,3
			            );
			        }
			        filtradorIndice++;
			    }
			    //10) ACTIVAR AJUSTE AUTOMATICO
			    CTTblLayoutType ajuste = this.tabla.getCTTbl()
			        .getTblPr()
			        .isSetTblLayout()
			            ? this.tabla.getCTTbl().getTblPr().getTblLayout()
			            : this.tabla.getCTTbl().getTblPr().addNewTblLayout();
			    ajuste.setType(STTblLayoutType.AUTOFIT);
		 }
	   }  //LLAVE DE CIERRE DEL IF DE COMPROBACION QUE EL ELEMENTO RECIBIDO NO ES NULL
	}
	private void escribirFilasCronologia(InformacionDiapositivasNovela diapositiva,String colorGranate,int eleccionCronologia)
	{
	    // 1) CREAR PRIMERA FILA
	    XWPFTableRow fila = this.tabla.createRow();
	
	    String id = String.valueOf(
	        diapositiva.getNumeroDiapositiva() - 2
	    );
	
	    String titulo = diapositiva.getTextoTitulo() != null
	        ? diapositiva.getTextoTitulo() : "";
	
	    String fecha = diapositiva.getTextoPie() != null
	        ? this.getFechaDiapositiva(diapositiva.getTextoPie())
	        : "";
	
	    String[] datos;
	    // 2) SELECCIONAR LAS COLUMNAS
	    switch (eleccionCronologia)
	    {
	        case 1:
	            // ID + TITULO + FECHA
	            datos = new String[]{id, titulo, fecha};
	            break;
	
	        case 2:
	            // ID + FECHA
	            datos = new String[]{id, fecha};
	            break;
	
	        case 3:
	            // ID + TITULO + FECHA
	            datos = new String[]{id, titulo, fecha};
	            break;
	
	        default:
	            return;
	    }
	    // 3) RELLENAR PRIMERA FILA
	    for (int i = 0; i < datos.length; i++)
	    {
	        XWPFTableCell celda = fila.getCell(i);
	
	        XWPFParagraph parrafo =
	            celda.getParagraphs().get(0);
	        if(i==0 || i==1)
	        {
	        	parrafo.setAlignment(ParagraphAlignment.LEFT);	
	        	// Anchura en twips
	        	if(i==0)
	        	{
	        		
	        		if(this.getSeleccionado().equals("ID + FECHAS + ARGUMENTO"))
	        		{
			        	parrafo.setAlignment(ParagraphAlignment.LEFT);
			        	celda.setWidth("1701");
	        		}
	        		else
	        		{
			        	parrafo.setAlignment(ParagraphAlignment.CENTER);
			        	celda.setWidth("1701");
	        		}
		        	// Las medidas están expresadas en twips:
		        	//  567 twips ≈ 1 cm.
		        	//  1134 twips ≈ 2 cm.
		        	//  1701 twips ≈ 3 cm.
		        	//  2835 twips ≈ 5 cm.	
	        	}
	        }
	        else
	        {
		        parrafo.setAlignment(ParagraphAlignment.LEFT); 	
	        }
	
	        celda.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
	
	        XWPFRun texto = parrafo.createRun();
	
	        texto.setText(datos[i]);
	        texto.setFontFamily("Garamond");
	        texto.setFontSize(12);
	        texto.setColor("000000");
	
	        // TITULO Y FECHA EN NEGRITA
	        texto.setBold(i != 0);
	    }
	
	    // 4) ARGUMENTO SOLO EN OPCIONES 2 Y 3
	    if (eleccionCronologia == 2 || eleccionCronologia == 3)
	    {
	        XWPFTableRow filaArgumento =this.tabla.createRow();
	
	        this.fusionarCeldas(filaArgumento,datos.length);
	
	        XWPFTableCell celdaArgumento =
	            filaArgumento.getCell(0);
	
	        XWPFParagraph parrafoArgumento =
	            celdaArgumento.getParagraphs().get(0);
	
	        if(eleccionCronologia==3)
	        {
		        parrafoArgumento.setAlignment(
			            ParagraphAlignment.CENTER
			        );
	        }
	        else
	        {
		        parrafoArgumento.setAlignment(
			            ParagraphAlignment.LEFT
			        );
	        }

	        celdaArgumento.setVerticalAlignment(
		            XWPFTableCell.XWPFVertAlign.CENTER
		        );
	        parrafoArgumento.setSpacingAfter(200);
	
	        // ETIQUETA
	        XWPFRun etiqueta =
	            parrafoArgumento.createRun();
	
	        etiqueta.setText("ARGUMENTO: ");
	        etiqueta.setFontFamily("Garamond");
	        etiqueta.setFontSize(12);
	        etiqueta.setBold(true);
	
	        // CONTENIDO
	        XWPFRun argumento =
	            parrafoArgumento.createRun();
	
	        argumento.setText(
	            diapositiva.getTextoFigura() != null
	                ? diapositiva.getTextoFigura()
	                : ""
	        );
	        argumento.setFontFamily("Garamond");
	        argumento.setFontSize(12);
	        argumento.setColor("000000");
	        argumento.setBold(false);
	    }
	}
	private void fusionarCeldas(XWPFTableRow fila, int columnas)
	{
	    XWPFTableCell celda = fila.getCell(0);

	    if (celda.getCTTc().getTcPr() == null)
	    {
	        celda.getCTTc().addNewTcPr();
	    }

	    celda.getCTTc()
	         .getTcPr()
	         .addNewGridSpan()
	         .setVal(BigInteger.valueOf(columnas));

	    for (int i = columnas - 1; i >= 1; i--)
	    {
	        fila.removeCell(i);
	    }
	}
	@SuppressWarnings("unused")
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
		        restoTexto = textoPie.substring(posicion + 2).trim();
		    } else 
		    {
		        // Si no existe separador, conservar el texto
		        restoTexto = textoPie.trim();
		    }
	   }
		return fecha.toLowerCase();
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

	public File getJsonSalida() 
	{
		return jsonSalida;
	}
	public void setJsonSalida(File jsonSalida) 
	{
		this.jsonSalida = jsonSalida;
	}
	public JComboBox<String> getSelectCronologia() {
		return selectCronologia;
	}
	public void setSelectCronologia(JComboBox<String> selectCronologia) {
		this.selectCronologia = selectCronologia;
	}
	public Object getSeleccionado() {
		return seleccionado;
	}

	public void setSeleccionado(Object seleccionado) {
		this.seleccionado = seleccionado;
	}
}