package Sfer4DCorporation_DisenioNovela;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.sl.usermodel.Placeholder;
import org.apache.poi.sl.usermodel.ShapeType;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFAutoShape;
import org.apache.poi.xslf.usermodel.XSLFNotes;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTextShape;

import com.fasterxml.jackson.databind.ObjectMapper;

public class FaseTresFicheroJSON 
{
	//1) PARA LA GESTION DE DIAPOSITIVAS
	private int diapositivaInicial;
	private int diapositivaFinal;

    //2) DECLARACION DE VARIABLE SELECTOR DE OPERACIÓN DEL BORRADOR Y DIAPOSITIVAS y PARA EL TRATAMIENTO DEL FICHERO JSON
    private boolean mensajeFueraRango=false;
    private Map<String,Integer> secciones = new LinkedHashMap<>();   //Para el guardado del nombre de la seccion y el numero de diapositivas
    
    //3) FICHERO JSON Y CONSUMO DE MEMORIA RAM Y DISCO
    	//3.1) FICHERO JSON
    	private FileWriter apuntador; 
    	private final ObjectMapper mapper = new ObjectMapper();   //Para el uso de JACKSON no JSON
    	private DocumentoNovelaJSON documento;                    //Para crear el fichero JSON
    	
    	//3.2) CONSUMO DE MEMORIA RAM Y DISCO
    	private FaseCuatroLecturaRAM cargaDatos= new FaseCuatroLecturaRAM();
    
    //4) VARIABLE DE CREACION DE FICHERO WORD
    private	FaseQuintaWORD ficheroNovelaWORD;
    	
	public FaseTresFicheroJSON()
	{
		
	}
	//BLOQUE A: FICHERO JSON
	public void informacionExtraida(JPanel PanelHallNovela, int numInicial,int numFinal,int selectorOpcion) 
	{
		//0) ALMACENAJE DE LAS VARIABLES DE LA DIAPOSITIVA INICIAL, FINAL Y FICHERO CREADO
		setDiapositivaInicial(numInicial);
		setDiapositivaFinal(numFinal);		
		File jsonSalida=null;
		// Solo se llama al Word cuando el JSON de esta ejecución ha quedado escrito
		boolean jsonGenerado=false;

		//1) Lecturas de RAM antes, durante y después. No se pinta la memoria máxima de la JVM.
		this.cargaDatos.mostrarRAM(PanelHallNovela,"ANTES DE PROCESAR PPT",1);

        //2) SE SOLICITA EL FICHERO QUE SE PROCESARA DE TIPO POWER POINT
	    File fichero = selectorURL(1);   //SE SELECCIONA EL NUMERO 1 PORQUE ES RECOGER LA RUTA DEL FICHERO POWER POINT

	    if (fichero == null) 
	    {   
	    	//SI NO HAY NINGUN FICHERO POWER POINT SE CANCELA EL METODO Y TERMINA
	        JOptionPane.showMessageDialog(null,"No se ha seleccionado ningún PowerPoint.");
	        return;
	    }
	    //3) PARA FICHEROS GRANDES SE AUMENTA EL LÍMITE DE SEGURIDAD
	    	ZipSecureFile.setMaxFileCount(50000);
	    	IOUtils.setByteArrayMaxOverride(500000000);
	    
	    //4) SE PROCEDE CON LA EXTRACCION DE LA INFORMACION
	    	List<InformacionDiapositivasNovela> diapositivas = null;  //DECLARACION DE LA COLECCION QUE ALMACENARA LOS DATOS
	    	
	    try (FileInputStream fis = new FileInputStream(fichero);
	         XMLSlideShow ppt = new XMLSlideShow(fis)) 
	    	{
		    	//EN EL CASO DE QUE SE HAYA SOLICITADO LA EXTRACCION DE LA NOVELA COMPLETA
				if((Integer)numInicial==0 && (Integer)numFinal==0)
				{
					//ACTUALIZA LOS VALORES PARA LOS CUALES COMPRENDEN LA DIAPOSITIVA INICIAL Y FINAL
					numInicial=1;   //Diapositiva INICIAL del POWER POINT
					numFinal=ppt.getSlides().size();  //Diapositiva FINAL del POWER POINT
					
					//Y GUARDA EN LOS METODOS LOS VALORES DEFINIDOS Y ACTUALIZADOS
					setDiapositivaInicial(numInicial);
					setDiapositivaFinal(numFinal);	
				}
	        diapositivas = new ArrayList<>();
	        int numSlide = 1;  //SE PONE COMO DIAPOSITIVA INICIAL AQUELLA ELEGIDA POR EL USUARIO
	        for(XSLFSlide slide : ppt.getSlides()) 
	        {
	            if((Integer)numInicial>ppt.getSlides().size() || (Integer)numFinal>ppt.getSlides().size())
	            {
	            	mensajeFueraRango=true;
	            	break;
	            }
	            if (numSlide<(Integer)numInicial)
	            {
	                numSlide++;
	                continue;    //ITERA EL BUCLE SIN EJECUTAR EL CODIGO INFERIOR
	            }
	            if (numSlide>(Integer)numFinal)
	            {
	                break;       //DETIENE EL BUCLE Y TERMINA
	            }
		            //4.1 TEXTO DEL TITULO
		            String titulo = slide.getTitle();
		            //4.2 TEXTO DEL CUERPO
		            StringBuilder cuerpo = new StringBuilder();
		            //4.3 TEXTO DE LA FIGURA AÑADIDA
		            String comentario="";
		            boolean figuraDetectada = false;

		            for (XSLFShape shape : slide.getShapes())
		            {
		                if (!(shape instanceof XSLFTextShape textShape)){continue;}
		                Placeholder tipo = textShape.getTextType();

		                if (tipo == Placeholder.TITLE || tipo == Placeholder.CENTERED_TITLE){continue;}
		                String texto = textShape.getText();
		                if (texto == null || texto.isBlank()){continue;}

		                if (!figuraDetectada && shape instanceof XSLFAutoShape autoShape && autoShape.getShapeType() == ShapeType.VERTICAL_SCROLL)
		                {
		                    comentario = texto.trim();
		                    figuraDetectada = true;
		                    continue;
		                }
		                cuerpo.append(texto.trim()).append("\n\n");
		            }
		            //4.4 TEXTO DE LAS NOTAS
		            String notasTexto = "";
		
		            XSLFNotes notas = slide.getNotes();
		
		            if (notas != null) 
		            {
		                StringBuilder sbNotas = new StringBuilder();
		                for (XSLFShape shape : notas.getShapes()) 
		                {
		                    if (shape instanceof XSLFTextShape textShape) 
		                    {
		                        String texto = textShape.getText();
		                        if (texto != null && !texto.isBlank()) 
		                        {
		                            sbNotas.append(texto).append("\n");
		                        }
		                    }
		                }
		                notasTexto = sbNotas.toString();   //CONVERTIR A STRING DESDE STRINGBUILDER
		            }
		            InformacionDiapositivasNovela diapositiva =
		                    new InformacionDiapositivasNovela(
		                            numSlide,
		                            titulo,
		                            cuerpo.toString(),
		                            notasTexto,
		                            comentario);
     		            diapositivas.add(diapositiva);
	    	        numSlide++;
		        }
		        if(mensajeFueraRango)
		        {
			        JOptionPane.showMessageDialog(null,"SELECTOR FUERA DE RANGO, CANCELANDO OPERACIÓN!",
			                "NOVELA COMETIDO 4321",
			                JOptionPane.WARNING_MESSAGE);
			        mensajeFueraRango=false;  //Se devuelve al valor original por si se ejecuta un segundo ciclo
		        }
		        else
		        {
		            ObjectMapper mapper = new ObjectMapper();
		            jsonSalida = new File(fichero.getParent()+File.separator+"ficheroJSON.json");

		            // OBTENER SECCIONES
		            this.secciones = this.getSeccionesPowerPoint(jsonSalida,fichero);

		            // CREAR OBJETO COMPLETO
		            this.documento = new DocumentoNovelaJSON(this.secciones,diapositivas);

		            // GUARDAR JSON
		            mapper.writerWithDefaultPrettyPrinter().writeValue(jsonSalida,documento);
		            jsonGenerado=true;
		            JOptionPane.showMessageDialog(null,"JSON generado correctamente.");
		        }
	       } catch (Exception e) {
	         e.printStackTrace();
	         JOptionPane.showMessageDialog(null,"Error al procesar el PowerPoint.");
	    }
	    
	    //6) MOSTRAR LA MEMORIA ANTES DE SER LIMPIADA TRAS EL PROCESO DE MOVER INFORMACION DEL POWER POINT AL FICHERO JSON
	     this.cargaDatos.mostrarRAM(PanelHallNovela,"ANTES DE LIMPIAR MEMORIA",2);
	     if (diapositivas != null)
	     {
	    	 // Si el PowerPoint falló antes de crear la lista, clear() sobre null cortaba el método y el Word no llegaba a ejecutarse
	    	 diapositivas.clear();
	     }
	     diapositivas = null;    //SE LIMPIA DEL TODO
	     System.gc();            //SE LIBERA LA MEMORIA DEL SISTEMA
	     try {
			Thread.sleep(3000);  //ESPERA 3 SEGUNDOS MIENTRAS TERMINA DE LIMPIARSE
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	    //7) ENVIO DE LA INFORMACION RELEVANTE A LAS DIAPOSITIVAS CONTABILIZADAS
	     this.cargaDatos.setDiapositivaFinal(numFinal);        //SE ENVIA LA DIAPOSITIVA INICIAL
	     this.cargaDatos.setDiapositivaInicial(numInicial);    //SE ENVIA LA DIAPOSITIVA FINAL
	      
	    //7) SE MOSTRARA LA MEMORIA UTILIZADA TRAS LA LIMPIEZA QUE DEBERA QUEDAR SIMILAR AL INICIO O IGUAL
	     this.cargaDatos.mostrarRAM(PanelHallNovela,"DESPUES DE LIMPIAR MEMORIA",3);
	    
	    //8) y 9) El Word solo se abre si esta pasada dejó un JSON. Un selector fuera de rango o un PowerPoint fallido no deben volver a leer el fichero.
	     if (jsonGenerado)
	     {
	    	 this.secciones=getSeccionesPowerPoint(jsonSalida,fichero);
		     try {
		    	 this.ficheroNovelaWORD=new FaseQuintaWORD(documento);
		    	 this.ficheroNovelaWORD.crearFicheroWord(fichero,selectorOpcion,this.getDiapositivaInicial(),this.getDiapositivaFinal());

				} catch (IOException e) {
					e.printStackTrace();
					System.out.println("ERROR CARGA FICHERO JSON");
				}
	     }
	}
	public Map<String,Integer> getSeccionesPowerPoint(File jsonSalida,File fichero)
	{
		//0) CCREA NUA VARIABLE QUE LUEGO SE ENVIARÁ TRAS FINALIZAR EL METODO
	     Map<String,Integer> seccionesDoc = new LinkedHashMap<>();
	     if (fichero == null)
	     {
	    	 return seccionesDoc;
	     }
	
		//1) CARGA DEL FICHERO DE POWER POINT. En Windows el ZIP hay que cerrarlo: si no, el pptx queda bloqueado.
			ZipFile zip=null;
			InputStream is=null;
			try {
				zip = new ZipFile(fichero);
				ZipEntry entrada = zip.getEntry("ppt/presentation.xml");
				if(entrada == null)
				{
					JOptionPane.showMessageDialog(null,"No se encontró presentation.xml en el PowerPoint.");
					return seccionesDoc;
				}
				is = zip.getInputStream(entrada);
				String xmlCompleto = new String(is.readAllBytes(),StandardCharsets.UTF_8);
				Pattern patronSeccion = Pattern.compile("<p14:section\\s+name=\"([^\"]+)\".*?<p14:sldIdLst>(.*?)</p14:sldIdLst>",Pattern.DOTALL);
				Matcher matcherSeccion = patronSeccion.matcher(xmlCompleto);
				while(matcherSeccion.find())
				{
				    String nombreSeccion = matcherSeccion.group(1);
				    String contenidoSeccion = matcherSeccion.group(2);
				    Pattern patronDiapositiva = Pattern.compile("<p14:sldId\\s+id=\"");

				    Matcher matcherDiapositiva = patronDiapositiva.matcher(contenidoSeccion);
				    int total = 0;
				    while(matcherDiapositiva.find())
				    {
				        total++;
				    }
				    seccionesDoc.put(nombreSeccion,total);
				}
			} catch (ZipException e) {
				e.printStackTrace();
				System.out.println("Fallo en APERTURA del ZIP correspondiente al POWER POINT");
			} catch (IOException e) {
				System.out.println("Fallo CARGA y TRATAMIENTO del fichero POWER POINT");
				e.printStackTrace();
			} finally {
				try {
					if (is != null)
					{
						is.close();
					}
				} catch (IOException e) {
					e.printStackTrace();
				}
				try {
					if (zip != null)
					{
						zip.close();
					}
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		return seccionesDoc;
	}
	public void setCargaDatos(FaseCuatroLecturaRAM cargaDatos)
	{
		if (cargaDatos != null)
		{
			this.cargaDatos = cargaDatos;
		}
	}
	//METODO PARA ELEGIR LA URL DEL FICHERO POR EL USUARIO
	public File selectorURL(int selector)
	{
		switch(selector)
		{
			case 1:
			{
			   //ELIGE LA UBICACION DEL POWER POINT PARA LEER SU CONTENIDO
				//1) SE DECLARA EL SELECTOR DE FICHERO
			    JFileChooser chooser = new JFileChooser();
			    
			    //2) SE INVOCA UNA VENTANA DEL NAVEGADOR PARA ELEGIR UNA RUTA
			    int resultado = chooser.showOpenDialog(null);
	
			    //3) SE APRUEBA QUE LA SELECCION REALIZADA COINCIDA CON EL FORMATO POWER POINT
			    if (resultado == JFileChooser.APPROVE_OPTION) {
			        return chooser.getSelectedFile();  //DEVUELVE LA RUTA GENERADA POR EL USUARIO
			    }
			  break;
			}
			case 2:
			{
			   //ELIGE LA UBICACION DE LA IMAGEN QUE SE QUIERE SELECCIONAR COMO PORTADA
				//1) SE DECLARA EL SELECTOR DE FICHERO
			    JFileChooser chooser = new JFileChooser();
			    
			    //2) SE INVOCA UNA VENTANA DEL NAVEGADOR PARA ELEGIR UNA RUTA
			    int resultado = chooser.showOpenDialog(null);
	
			    //3) SE APRUEBA QUE LA SELECCION REALIZADA COINCIDA CON EL FORMATO POWER POINT
			    if (resultado == JFileChooser.APPROVE_OPTION) {
			        return chooser.getSelectedFile();  //DEVUELVE LA RUTA GENERADA POR EL USUARIO
			    }
			  break;
			}
			default:
			{
				//NO HACE NADA
				break;
			}
		}
	    return null;
	}
	//METODO PARA CREAR
	public void crearJSON(File fichero) throws IOException
	{
		// CREACION FICHERO JSON
		apuntador=new FileWriter(fichero.getParent().toString()+File.separator +"ficheroJSON.json");
		apuntador.write("{\"diapositivas\":[");
	}
	//METODO PARA EDITAR, ACTUALIZAR Y GUARDAR LA INFORMACION EN UN FICHERO JSON
	public void escribirJSON(InformacionDiapositivasNovela diapositiva,boolean ultimaDiapositiva) throws IOException 
	{
	    apuntador.write(mapper.writeValueAsString(diapositiva));
	    if (!ultimaDiapositiva) 
	    {
	        apuntador.write(",\n");
	    }
	}
	//METODO PARA CERRAR EL FICHERO JSON
	public void cerrarJSON() throws IOException
	{
		apuntador.write("]}");
		apuntador.close();
	}
	public void setDiapositivaInicial(int diapositivaInicial)
    {
    	this.diapositivaInicial=diapositivaInicial;
    }
    public int getDiapositivaInicial()
    {
    	return this.diapositivaInicial;
    }
    public void setDiapositivaFinal(int diapositivaFinal)
    {
    	this.diapositivaFinal=diapositivaFinal;
    }
    public int getDiapositivaFinal()
    {
    	return this.diapositivaFinal;
    }
}
class InformacionDiapositivasNovela
{
	private int numeroDiapositiva;   //ZONA NUMERO DE LA DIAPOSITIVA
	private String textoTitulo;      //ZONA TEXTO DEL TITULO
	private String textoCuerpo;      //ZONA TEXTO DEL CUERPO GUARDADO COMO STRINBUILDER PARA POSTERIOR TRATAMIENTO DE TEXTO
	private String textoPie;         //ZONA INFERIOR COMENTARIOS
	private String textoFigura;		 //ZONA TEXTO UBICADO EN POSICIÓN SUPERIOR DERECHA
	
	public InformacionDiapositivasNovela()
	{

	}
	public InformacionDiapositivasNovela(int numeroDiapositiva,String textoTitulo, String textoCuerpo, String textoPie, String textoFigura)
	{
		this.numeroDiapositiva=numeroDiapositiva;
		this.textoTitulo=textoTitulo;
		this.textoCuerpo=textoCuerpo;
		this.textoPie=textoPie;
		this.textoFigura=textoFigura;
	}

	public int getNumeroDiapositiva() {
		return numeroDiapositiva;
	}

	public void setNumeroDiapositiva(int numeroDiapositiva) {
		this.numeroDiapositiva = numeroDiapositiva;
	}

	public String getTextoTitulo() {
		return textoTitulo;
	}

	public void setTextoTitulo(String textoTitulo) {
		this.textoTitulo = textoTitulo;
	}

	public String getTextoCuerpo() {
		return textoCuerpo;
	}

	public void setTextoCuerpo(String textoCuerpo) {
		this.textoCuerpo = textoCuerpo;
	}

	public String getTextoPie() {
		return textoPie;
	}

	public void setTextoPie(String textoPie) {
		this.textoPie = textoPie;
	}
	public String getTextoFigura() {
		return textoFigura;
	}

	public void setTextoFigura(String textoFigura) {
		this.textoFigura = textoFigura;
	}
}
class DocumentoNovelaJSON
{
    private Map<String,Integer> secciones;
    private List<InformacionDiapositivasNovela> diapositivas;

    public DocumentoNovelaJSON()
    {

    }

    public DocumentoNovelaJSON(Map<String,Integer> secciones,List<InformacionDiapositivasNovela> diapositivas)
    {
        this.secciones = secciones;
        this.diapositivas = diapositivas;
    }

    public Map<String,Integer> getSecciones()
    {
        return secciones;
    }

    public void setSecciones(Map<String,Integer> secciones)
    {
        this.secciones = secciones;
    }

    public List<InformacionDiapositivasNovela> getDiapositivas()
    {
        return diapositivas;
    }

    public void setDiapositivas(List<InformacionDiapositivasNovela> diapositivas)
    {
        this.diapositivas = diapositivas;
    }
}

