package Sfer4DCorporation_DisenioNovela;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import org.apache.poi.util.Units;
import org.apache.poi.wp.usermodel.HeaderFooterType;
import org.apache.poi.xwpf.usermodel.Borders;
import org.apache.poi.xwpf.usermodel.BreakType;
import org.apache.poi.xwpf.usermodel.LineSpacingRule;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFFooter;
import org.apache.poi.xwpf.usermodel.XWPFHeader;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFStyle;
import org.apache.poi.xwpf.usermodel.XWPFStyles;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTBorder;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTDecimalNumber;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTOnOff;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPPrGeneral;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageBorders;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSimpleField;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTString;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTStyle;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STPageBorderOffset;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STStyleType;

import com.fasterxml.jackson.databind.ObjectMapper;

import Sfer4DCorporation_CronologiaNovela.*;

public class FaseQuintaWORD 
{
	//DECALRACION DE LAS VARIABLES QUE SE USARAN EN LA CREACION DEL FICHERO WORD
	private String titulo="COMETIDO 4321";
	private String rutaImagen="";
    private String colorGranate = "5C0011";
    private String colorDorado= "6F700E";
    private DocumentoNovelaJSON documento;
    private int tamanioFuenteCompartido=0;

	public FaseQuintaWORD(DocumentoNovelaJSON documento)
	{
		this.documento=documento;
	}

	//BLOQUE B: FICHERO WORD
	
	public void crearFicheroWord(JPanel PanelHallNovela, File fichero, int selectorOpcion, int diapositivaInicial, int diapositivaFinal, Cronologia cronologia) throws IOException
	{
	  //0) ALMACENAJE DEL FICHERO DOCUMENTO JSON
		setDocumento(documento);
		
	  //1) RECEPCION DEL FICHERO JSON PARA PREPARARLO	
		File jsonSalida = new File(fichero.getParent() + File.separator + "ficheroJSON.json");  //SE CREA EL FICHERO JSON		

      //2) LEER EL FICHERO JSON CON JACKSON (EN UNA SOLA LINEA)
        ObjectMapper mapper = new ObjectMapper();
        documento = mapper.readValue(jsonSalida,DocumentoNovelaJSON.class);
        
      //3) SE GUARDAN LOS DATOS DE DIAPOSITIVAS Y DE LAS SECCIONES
        List<InformacionDiapositivasNovela> diapositivas = documento.getDiapositivas();
        Map<String,Integer> secciones = documento.getSecciones();
        
      //4) OBTENER EL DIRECTORIO PADRE DONDE ESTÁ EL FICHERO JSON Y DEFINIMOS EL FICHERO WORD
	     //4.1)CREACION DEL FICHERO DE WORD
	     	File wordSalida = null;  //SE INICIA LA VARIABLE FICHERO FILE
	     //4.2) NOMBRAMIENTO DEL FICHERO DE WORD
 			//4.2.1) Las diapositivas 1 y 2 del PowerPoint son el índice vacío. Se omiten al escribir, salvo que el usuario pida esa única página.
		     switch(selectorOpcion)
		     {
		     	case 1:
		     	{
		     		//ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE COINCIDEN: UNA SOLA PAGINA
		     		wordSalida = new File(jsonSalida.getParent(), "Novela COMETIDO4321 - Diapositiva "+diapositivaInicial+" - Novela Definitiva.docx");		
		     		break;
		     	}
		     	case 2:
		     	{
			    	// ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE COINCIDEN: VARIAS PAGINAS
		     		wordSalida = new File(jsonSalida.getParent(), "Novela COMETIDO4321 - Diapositivas "+diapositivaInicial+"-"+diapositivaFinal+" - Novela Definitiva.docx");		
		     		break;
		     	}
		     	case 3:
		     	{
		     		//ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE COINCIDEN: TODA LA NOVELA
		     		// Novela completa (selector 3 del menú): índice escrito en el propio documento y una página por sección.
		     		wordSalida = new File(jsonSalida.getParent(), "Novela COMETIDO4321 - Diapositivas "+diapositivaInicial+"-"+diapositivaFinal+" - Novela Definitiva.docx");		
		     		break;
		     	}
		     	case 4:
		     	{
		     		//CARGA DE FECHA PARA INCLUIR EN EL DOCUMENTO
		     		LocalDate fecha = LocalDate.now();   //DATO DE LA FECHA
		     		LocalTime hora = LocalTime.now();    //DATO DE LA HORA
					DateTimeFormatter formato = DateTimeFormatter.ofPattern("EEEE", new Locale("es", "ES"));
		            String diaSemana = fecha.format(formato);     //DATO DEL DIA DE LA SEMANA

		     		//ATENCION, EXTRACCION DE LA NOVELA COMPLETA
		     		//ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE COINCIDEN: CRONOLOGIA
		     		//Sólo en este caso el Word llevará, como primera página, el índice de secciones del JSON
		     		wordSalida = new File(jsonSalida.getParent(), "Novela COMETIDO4321 - CRONOLOGIA "+diaSemana+" - "+fecha+" - "+hora.getHour()+" horas.docx");		
		     		break;
		     	}
		     	default:
		     	{
		     		//No hace nada
		     	}
		     }
	     //5) CREAR EL DOCUMENTO DE WORD EN MEMORIA Y RELLENARLO CON EL JSON
	     	//5.0) Si el switch no reconoció la opción, no hay ruta de salida y no se continúa
	     	if (wordSalida == null)
	     	{
	     		// No existe un .docx que rellenar para un selector desconocido
	     		return;
	     	}
	     	//5.1) Color granate del marco y de las etiquetas (el mismo #5C0011 ya usado en este método)
	     	this.colorGranate = "5C0011";
	     	this.colorDorado= "6F700E";

	     	//5.2) El documento se arma en memoria: índice (solo caso 4), una página por diapositiva y el marco
	     	try (XWPFDocument documentoWORD = new XWPFDocument())
	     	{
	     		//5.2.0) Cambiar el autor por defecto ("Apache POI") antes de rellenar y escribir el .docx
	     		documentoWORD.getProperties().getCoreProperties().setCreator("Familia Wissangel Rousher");
	     		
	     		//5.2.1) Adiciona la portada del documento con su imagen y un titulo grande para el libro
		     		try {
		     			if(selectorOpcion!=4)   //PARA LA OPCION 4 ES LA CREACION DE LA CRONOLOGIA QUE NO NECESITA IMAGEN PORTADA
		     			{
							this.portadaProyectoLibro(documentoWORD,titulo,colorGranate);
		     			}
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
	     		
	     		//5.2.2) El índice escrito solo entra en la novela completa. El menú la envía como selector 3.
	     		if (selectorOpcion == 3)  //Selector 1 una pagina, 2 varias paginas, 3 novela completa, y 4 cronologia
	     		{
	     			this.asegurarEstiloHeading1(documentoWORD);
	     			this.escribirIndiceSecciones(documentoWORD, secciones, colorGranate);
	     		}
	     		else
	     		{
	     			// El intervalo y la página suelta también abren cada sección con Título 1, así que el estilo tiene que existir
	     			this.asegurarEstiloHeading1(documentoWORD);
	     		}

	     		//5.2.3) Recorre las diapositivas que el JSON guardó para la opción elegida en el switch
	     		boolean yaHayPaginaDeCapitulo = false;
	     		String seccionAnterior = null;
     			if(selectorOpcion!=4) //Para la OPCION de CRONOLOGIA solo necesita el contenido
     			{
	     			if (diapositivas != null)  
		     		{
		     			for (InformacionDiapositivasNovela diapositiva : diapositivas)
		     			{
		     				if (diapositiva == null)
		     				{
		     					continue;
		     				}
		     				int numero = diapositiva.getNumeroDiapositiva();
		     				if (numero < diapositivaInicial || numero > diapositivaFinal)
		     				{
		     					continue;
		     				}
		     				// Las dos primeras láminas son el índice vacío del PowerPoint. Una página suelta sí se imprime aunque sea la 1 o la 2.
		     				if (selectorOpcion != 1 && numero <= 2)
		     				{
		     					continue;
		     				}
		     				String nombreSeccion = this.nombreSeccionDeDiapositiva(secciones, numero);
		     				boolean cambiaSeccion = nombreSeccion != null
		     						&& !nombreSeccion.isBlank()
		     						&& !"Sin sección".equals(nombreSeccion)
		     						&& !nombreSeccion.equals(seccionAnterior);
	     					if (cambiaSeccion)
		     				{
		     					// Página propia de la sección. Solo lleva salto delante si ya se escribió otro capítulo; si no, la portada o el índice ya abrieron la hoja.
		     					this.escribirPaginaSeccion(documentoWORD, nombreSeccion, yaHayPaginaDeCapitulo);
		     					seccionAnterior = nombreSeccion;
		     					yaHayPaginaDeCapitulo = true;
		     					this.escribirDiapositivaWord(documentoWORD, diapositiva, secciones, colorGranate, false);
		     				}
		     				else
		     				{
		     					this.escribirDiapositivaWord(documentoWORD, diapositiva, secciones, colorGranate, yaHayPaginaDeCapitulo);
		     				}
		     				yaHayPaginaDeCapitulo = true;
		     			}
		     		}
     			}
     			else if (selectorOpcion == 4)
     			{
     			    // CRONOLOGIA: UTILIZAR EL SELECTOR ORIGINAL
     			    if (cronologia != null)
     			    {
     			        cronologia.escribirCronologia(documento,fichero,documentoWORD,colorGranate);
     			    }
     			    else
     			    {
     			        throw new IOException("No se ha recibido el selector de cronología.");
     			    }
     			}
	     		//5.2.4) El marco se aplica al final: en OOXML las propiedades de sección tienen que ser lo último del cuerpo
	     		this.aplicarMarcoGranate(documentoWORD, colorGranate);

	     		//5.2.5) Aplicación del ENCABEZADO y PIE de página
	     		this.encabezadoPiePagina(documentoWORD,colorGranate);

	     		// No se llama a enforceUpdateFields(). Esa orden escribe updateFields en el .docx
	     		// y Word, al abrirlo, pregunta si debe actualizar campos que pueden depender de otro fichero.
	     		// El JSON no queda enlazado: su texto ya está copiado dentro del documento.

	     		//5.2.6) Vuelca el documento ya relleno en la ruta que decidió el switch
	     		try (FileOutputStream salidaDocumento = new FileOutputStream(wordSalida))
	     		{
	     			// Escribe todos los párrafos, el índice y el marco en el .docx
	     			documentoWORD.write(salidaDocumento);
	     		}
	     	}
	     	//5.3) Aviso de que el Word de esta opción ya está escrito en disco
	     	JOptionPane.showMessageDialog(null, "Documento Word generado correctamente:\n" + wordSalida.getAbsolutePath());
	}
	public DocumentoNovelaJSON getDocumento() {
		return documento;
	}

	public void setDocumento(DocumentoNovelaJSON documento) {
		this.documento = documento;
	}
	//METODO PARA GENERAR LA PORTADA DEL FICHERO WORD
	private void portadaProyectoLibro(XWPFDocument documentoWORD,String titulo,String colorGranate) throws Exception 
	{
    //SE SOLICITA LA IMAGEN DE PORTADA. Si se cancela o no es una imagen, la portada sigue con el título y el salto de página.
	    File fichero = selectorURL(2);
	    String tipoFichero = null;
	    if (fichero != null)
	    {
	    	rutaImagen = fichero.getPath();
	    	tipoFichero = Files.probeContentType(fichero.toPath());
	    }
	    
	    if(fichero == null || rutaImagen == null || tipoFichero == null || !tipoFichero.startsWith("image/"))
	    {
	    	//NO HACE NADA SALTA EL PASO DE LA ADICION DE LA IMAGEN EN LA PORTADA
	    }
	    else
	    {
		    //PARRAFO PARA LA IMAGEN
		    XWPFParagraph parrafoImagen = documentoWORD.createParagraph();
		    parrafoImagen.setAlignment(ParagraphAlignment.CENTER);
	
		    try (FileInputStream fis = new FileInputStream(rutaImagen)) 
		    {
		    	if(tipoFichero.startsWith("image/png"))
		    	{
		        XWPFRun imagenRun = parrafoImagen.createRun();
		        imagenRun.addPicture(
		                fis,XWPFDocument.PICTURE_TYPE_PNG,rutaImagen,
		                Units.toEMU(450),
		                Units.toEMU(650));	
		    	}
		    	if(tipoFichero.startsWith("image/jpeg") || tipoFichero.startsWith("image/jpg"))
		    	{
		        XWPFRun imagenRun = parrafoImagen.createRun();
		        imagenRun.addPicture(
		                fis,XWPFDocument.PICTURE_TYPE_JPEG,rutaImagen,
		                Units.toEMU(450),
		                Units.toEMU(650));	    		
		    	}
		    }
	    }
    //TITULO NOVELA
	    XWPFParagraph parrafoTitulo = documentoWORD.createParagraph();
	    parrafoTitulo.setAlignment(ParagraphAlignment.CENTER);

	    XWPFRun tituloRun = parrafoTitulo.createRun();
		// Mismo granate que el marco de página
		tituloRun.setColor(colorGranate);
		// Fuente en mayúsculas
	    tituloRun.setText(titulo.toUpperCase());
	    // Fuente en negrita
	    tituloRun.setBold(true);
	    // Fuente en formato CALIBRI
	    tituloRun.setFontFamily("Rockwell Condensed");
	    // Fuente en tamanio de 36 puntos
	    tituloRun.setFontSize(36);

    //SALTO DE PAGINA OBLIGATORIO
	    XWPFParagraph saltoPagina = documentoWORD.createParagraph();
	    XWPFRun runSalto = saltoPagina.createRun();
	    runSalto.addBreak(BreakType.PAGE);
	}
	//METODO PARA PROOPORCIONAR ENCABEZADO Y PIE DE PAGINA DEL DOCUMENTO WORD
	private void encabezadoPiePagina(XWPFDocument documentoWORD,String colorGranate)
	{
		// Sin titlePg, Word ignora la cabecera de primera página y la portada saldría con el mismo encabezado que el resto
		CTSectPr sectPr = documentoWORD.getDocument().getBody().getSectPr();
		if (sectPr != null && !sectPr.isSetTitlePg())
		{
			sectPr.addNewTitlePg();
		}

		//1) CREA LA CABECERA DEL DOCUMENTO PARA TODO EL PROYECTO
		XWPFHeader cabecera = documentoWORD.createHeader(HeaderFooterType.DEFAULT);
			// Un solo run: cada createRun() nuevo dejaba la negrita y la fuente en un texto vacío
			XWPFParagraph tituloIndice = cabecera.createParagraph();
			tituloIndice.setAlignment(ParagraphAlignment.CENTER);
			XWPFRun textoCabecera = tituloIndice.createRun();
			textoCabecera.setText("COMETIDO 4321".toUpperCase());
			textoCabecera.setBold(true);
			textoCabecera.setFontFamily("Garamond");
			textoCabecera.setFontSize(14);
			textoCabecera.setColor(colorGranate);
		
		//2) SE REDEFINE LA CABECERA DEL DOCUMENTO PARA SOLO LA PRIMERA PAGINA
		cabecera = documentoWORD.createHeader(HeaderFooterType.FIRST);
			tituloIndice = cabecera.createParagraph();
			tituloIndice.setAlignment(ParagraphAlignment.CENTER);
			tituloIndice.createRun().setText("");
	
		//3) CREA EL PIE DEL DOCUMENTO PARA TODO EL PROYECTO
		    // Crear pie de página
		    XWPFFooter piePagina = documentoWORD.createFooter(HeaderFooterType.DEFAULT);

		    // Párrafo del pie
		    XWPFParagraph parrafoPie = piePagina.createParagraph();
		    parrafoPie.setAlignment(ParagraphAlignment.CENTER);

		    // Línea superior decorativa
		    parrafoPie.setBorderTop(Borders.SINGLE);

		    // Texto del pie
		    XWPFRun runPie = parrafoPie.createRun();
		    runPie.setText("Historia de la Familia Wissangel Rousher");
		    runPie.setFontFamily("Garamond");
		    runPie.setFontSize(14);
		    runPie.setColor(colorGranate);
		    runPie.setItalic(true);

		    // Salto de texto dentro del mismo pie
		    runPie.addBreak();

		    // Espacio para el número de página
		    XWPFRun runPagina = parrafoPie.createRun();
		    runPagina.setText("Página ");
		    runPagina.setFontFamily("Garamond");
		    runPagina.setFontSize(12);

		    // Aquí irá el campo PAGE
		    CTSimpleField numeroPagina = parrafoPie.getCTP().addNewFldSimple();
		    numeroPagina.setInstr("PAGE");
		    XWPFRun deRun = parrafoPie.createRun();
		    deRun.setText(" de ");
		    deRun.setFontFamily("Garamond");
		    deRun.setFontSize(12);
		    deRun.setColor(colorGranate);

		    CTSimpleField totalPaginas = parrafoPie.getCTP().addNewFldSimple();
		    totalPaginas.setInstr("NUMPAGES");
	}
	// Índice ya resuelto. Un campo TOC obligaría a Word a preguntar, al abrir, si actualiza datos de otro fichero.
	// Aquí los nombres salen del mapa de secciones y se guardan como texto del propio .docx.
	private void escribirIndiceSecciones(XWPFDocument documentoWORD, Map<String, Integer> secciones, String colorGranate)
	{
		XWPFParagraph tituloIndice = documentoWORD.createParagraph();
		tituloIndice.setAlignment(ParagraphAlignment.CENTER);
		tituloIndice.setSpacingAfter(400);

		XWPFRun tituloRun = tituloIndice.createRun();
		tituloRun.setText("ÍNDICE");
		tituloRun.setBold(true);
		tituloRun.setFontFamily("Calibri");
		tituloRun.setFontSize(22);
		tituloRun.setColor(colorGranate);

		if (secciones == null || secciones.isEmpty())
		{
			XWPFParagraph vacio = documentoWORD.createParagraph();
			XWPFRun sinSecciones = vacio.createRun();
			sinSecciones.setText("No hay secciones registradas en el JSON.");
			sinSecciones.setFontFamily("Calibri");
			sinSecciones.setFontSize(12);
		}
		else
		{
			// El entero de cada sección es cuántas diapositivas contiene: 2 cubre la 1 y la 2; el 5 siguiente, de la 3 a la 7.
			int inicioTramo = 1;
			for (Map.Entry<String, Integer> entrada : secciones.entrySet())
			{
				String nombre = entrada.getKey() == null ? "" : entrada.getKey().trim();
				int cantidad = entrada.getValue() == null ? 0 : entrada.getValue();
				int finTramo = inicioTramo + cantidad - 1;

				XWPFParagraph parrafoNombre = documentoWORD.createParagraph();
				parrafoNombre.setAlignment(ParagraphAlignment.LEFT);
				parrafoNombre.setIndentationLeft(400);
				parrafoNombre.setSpacingBefore(160);
				XWPFRun nombreRun = parrafoNombre.createRun();
				nombreRun.setText(nombre);
				nombreRun.setBold(true);
				nombreRun.setFontFamily("Calibri");
				nombreRun.setFontSize(14);
				nombreRun.setColor(colorGranate);

				String textoRango;
				if (cantidad <= 0)
				{
					textoRango = "Sin diapositivas en esta sección";
				}
				else if (inicioTramo == finTramo)
				{
					textoRango = "Diapositiva " + inicioTramo;
				}
				else
				{
					textoRango = "Diapositivas " + inicioTramo + " - " + finTramo;
				}

				XWPFParagraph parrafoRango = documentoWORD.createParagraph();
				parrafoRango.setIndentationLeft(400);
				XWPFRun rangoRun = parrafoRango.createRun();
				rangoRun.setText(textoRango);
				rangoRun.setFontFamily("Calibri");
				rangoRun.setFontSize(12);
				rangoRun.setColor("000000");

				if (cantidad > 0)
				{
					inicioTramo = finTramo + 1;
				}
			}
		}

		XWPFParagraph salto = documentoWORD.createParagraph();
		salto.createRun().addBreak(BreakType.PAGE);
	}
	// Página de sección pedida en el diseño: hoja casi en blanco, título en Heading1. El índice no depende de este estilo.
	private void escribirPaginaSeccion(XWPFDocument documentoWORD, String nombreSeccion, boolean saltoDelante)
	{
		XWPFParagraph parrafoSeccion = documentoWORD.createParagraph();
		parrafoSeccion.setPageBreak(saltoDelante);
		parrafoSeccion.setAlignment(ParagraphAlignment.LEFT);   //Colocacion de las secciones a la izquierda
		parrafoSeccion.setStyle("Heading1");
		parrafoSeccion.setSpacingBefore(0);    //Código Puntos:	setSpacingBefore(120) son 6 puntos, setSpacingBefore(240) son 12 puntos
		if (!parrafoSeccion.getCTP().isSetPPr())
		{
			parrafoSeccion.getCTP().addNewPPr();
		}
		// Nivel de esquema 0 deja el título como Título 1 dentro del documento, sin enlazarlo a otro fichero.
		parrafoSeccion.getCTP().getPPr().addNewOutlineLvl().setVal(BigInteger.ZERO);

		XWPFRun tituloSeccion = parrafoSeccion.createRun();
		tituloSeccion.setText(nombreSeccion == null ? "" : nombreSeccion);
		tituloSeccion.setBold(true);
		tituloSeccion.setFontFamily("Calibri");
		tituloSeccion.setFontSize(14);
		tituloSeccion.setColor(colorGranate);

		XWPFParagraph salto = documentoWORD.createParagraph();
		salto.createRun().addBreak(BreakType.PAGE);
	}
	// Registra Heading1 en el documento. Sin este estilo, setStyle("Heading1") apunta a un estilo que Word no tiene.
	private void asegurarEstiloHeading1(XWPFDocument documentoWORD)
	{
		try
		{
			XWPFStyles estilos = documentoWORD.getStyles();
			if (estilos == null)
			{
				estilos = documentoWORD.createStyles();
			}
			if (estilos.styleExist("Heading1"))
			{
				return;
			}
			CTStyle ctEstilo = CTStyle.Factory.newInstance();
			ctEstilo.setStyleId("Heading1");
			CTString nombre = CTString.Factory.newInstance();
			nombre.setVal("heading 1");
			ctEstilo.setName(nombre);
			CTDecimalNumber prioridad = CTDecimalNumber.Factory.newInstance();
			prioridad.setVal(BigInteger.valueOf(9));
			ctEstilo.setUiPriority(prioridad);
			CTDecimalNumber nivel = CTDecimalNumber.Factory.newInstance();
			nivel.setVal(BigInteger.ZERO);
			CTPPrGeneral propiedades = CTPPrGeneral.Factory.newInstance();
			propiedades.setOutlineLvl(nivel);
			ctEstilo.setPPr(propiedades);
			ctEstilo.setQFormat(CTOnOff.Factory.newInstance());
			XWPFStyle estilo = new XWPFStyle(ctEstilo);
			estilo.setType(STStyleType.PARAGRAPH);
			estilos.addStyle(estilo);
		}
		catch (Exception e)
		{
			// Si el estilo no puede registrarse, la página de sección sigue mostrando el nombre.
			e.printStackTrace();
		}
	}
	private void escribirDiapositivaWord(XWPFDocument documentoWORD, InformacionDiapositivasNovela diapositiva, Map<String, Integer> secciones, String colorGranate, boolean saltoDePagina)
	{
		// Título del capítulo pasado a minúsculas, en una sola línea
		String tituloMinuscula = this.tituloCapituloEnMinuscula(diapositiva.getTextoTitulo());
		// Sección a la que pertenece esta diapositiva, acumulando los enteros del JSON
		String nombreSeccion = this.nombreSeccionDeDiapositiva(secciones, diapositiva.getNumeroDiapositiva());
		// Fecha recortada de textoPie: se escribe solo lo que hay antes de "--"
		String fecha = this.extraerFechaCapitulo(diapositiva.getTextoPie());

		// Primer renglón. El salto de página, si toca, va en este párrafo para no dejar una hoja en blanco
		this.escribirLineaPresentacion(documentoWORD, "TÍTULO CAPÍTULO: ", tituloMinuscula, colorGranate, saltoDePagina);
		// Segundo renglón, en la misma página que el título
		this.escribirLineaPresentacion(documentoWORD, "SECCIÓN CAPÍTULO: ", nombreSeccion, colorGranate, false);
		// Tercer renglón, todavía dentro de la zona superior
		this.escribirLineaPresentacion(documentoWORD, "FECHA CAPÍTULO: ", fecha, colorGranate, false);
		// Cuarto renglón con epsacio es el Cuerpo, separado de la fecha y con un tamaño de letra que procura caber en el resto de la página
		this.escribirCuerpoDiapositiva(documentoWORD, diapositiva.getTextoCuerpo());
		// Quinto renglón con espacio para presentar la continuación con el resumen clave de la diapositiva
		this.escribirLineaPresentacion(documentoWORD, "RESUMEN CLAVE: ", diapositiva.getTextoFigura(), colorGranate, false);
	}
	//METODO PARA LAS LINEAS DE PRESENTACION: Un renglón de la zona superior: etiqueta en mayúsculas, granate y algo mayor, y el valor a continuación.
	private void escribirLineaPresentacion(XWPFDocument documentoWORD, String etiqueta, String valor, String colorGranate, boolean saltoDePagina)
	{
		// Párrafo único: etiqueta y valor comparten la misma línea y solo saltan de renglón si no caben
		XWPFParagraph parrafo = documentoWORD.createParagraph();
		// pageBreakBefore empieza este capítulo en una hoja nueva sin crear un párrafo vacío delante
		parrafo.setPageBreak(saltoDePagina);
		// Izquierda, para que se lea "ETIQUETA valor" de corrido
		parrafo.setAlignment(ParagraphAlignment.LEFT);
		// Las tres líneas de la cabecera van juntas, con poco espacio entre ellas
		parrafo.setSpacingBefore(0);
		parrafo.setSpacingAfter(60);

		// Run de la etiqueta (TÍTULO CAPÍTULO, SECCIÓN CAPÍTULO, FECHA CAPÍTULO o RESUMEN CLAVE)
		XWPFRun etiquetaRun = parrafo.createRun();
		// La etiqueta ya llega en mayúsculas; el espacio final la separa del valor
		etiquetaRun.setText(etiqueta);
		// Negrita para marcarla como rótulo
		etiquetaRun.setBold(false);
		// Familia del documento
		etiquetaRun.setFontFamily("Algerian");
		// Un poco mayor que el valor de la misma línea (16 frente a 13)
		etiquetaRun.setFontSize(14);
		// Granate, el mismo color del marco
		etiquetaRun.setColor(colorGranate);

			if(etiqueta.equals("RESUMEN CLAVE: "))  //En el caso de que se trata de resumen clave
			{
				// Primer salto de línea dentro del mismo párrafo y de la misma página mientras quepa
				etiquetaRun.addBreak();
				// Segundo salto de línea dentro del mismo párrafo y de la misma página mientras quepa
				etiquetaRun.addBreak();
				// Run del valor, inmediatamente después de la etiqueta y en el mismo párrafo
				XWPFRun valorRun = parrafo.createRun();
				// Un valor nulo se escribe como cadena vacía para no romper el renglón
				valorRun.setText(valor == null ? "" : valor);  		// Poner en mayúsculas los elementos asignados
				// El valor no va en negrita: así se distingue de la etiqueta
				valorRun.setBold(false);
				// Familia del documento
				valorRun.setFontFamily("Calibri");
				// Calcula el tamanio de la fuente segun como haya sido el tamnio del texto del cuepo
				valorRun.setFontSize(this.getTamanioFuenteCompartido());
				// Negro, para que el dato se lea sobre el granate de la etiqueta
				valorRun.setColor("000000");
			}
			else
			{
				// Run del valor, inmediatamente después de la etiqueta y en el mismo párrafo
				XWPFRun valorRun = parrafo.createRun();
				// Un valor nulo se escribe como cadena vacía para no romper el renglón
				valorRun.setText(valor == null ? "" : valor.toUpperCase());  		// Poner en mayúsculas los elementos asignados
				// El valor no va en negrita: así se distingue de la etiqueta
				valorRun.setBold(false);
				// Familia del documento
				valorRun.setFontFamily("Bahnschrift");
				// Ligeramente menor que la etiqueta
				valorRun.setFontSize(14);
				// Dorado, para que el dato se lea sobre el granate de la etiqueta
				valorRun.setColor(this.colorDorado);
			}
	}
	//METODO PARA ESCRIBIR EL DOCUMENTO WORD TEXTO CUERPO
	private void escribirCuerpoDiapositiva(XWPFDocument documentoWORD, String textoCuerpo)
	{
		// Párrafo que ocupa el resto de la página por debajo de la zona superior
		XWPFParagraph parrafo = documentoWORD.createParagraph();
		// El cuerpo se lee de izquierda a derecha, respetando los saltos que ya trae el JSON
		parrafo.setAlignment(ParagraphAlignment.LEFT);
		// Hueco entre FECHA CAPÍTULO y el primer renglón del capítulo
		parrafo.setSpacingBefore(400);
		// Sin espacio extra al cerrar: la página siguiente la abre el salto del capítulo que venga
		parrafo.setSpacingAfter(0);
		// Interlineado simple: es el que usa calcularTamanoLetraCuerpo para decidir si el texto cabe
		parrafo.setSpacingBetween(1.0, LineSpacingRule.AUTO);

		// Tamaño en puntos según cuántas líneas ocupará este textoCuerpo en una página A4
		int tamano = this.calcularTamanoLetraCuerpo(textoCuerpo);
	    	this.setTamanioFuenteCompartido(tamano);  //Se guardara el valor del tamanio de la fuente del texto cuerpo
		// Null se trata como texto vacío: la página conserva la cabecera y no revienta el run
		String texto = textoCuerpo == null ? "" : textoCuerpo;
		// \\R parte por cualquier salto de línea; el -1 conserva el último tramo aunque esté vacío
		String[] lineas = texto.split("\\R", -1);

		// Un solo run para todo el cuerpo: así el tamaño de letra vale para todas las líneas
		XWPFRun cuerpoRun = parrafo.createRun();
		// Familia del documento
		cuerpoRun.setFontFamily("Calibri");
		// El tamaño calculado para que el capítulo procure quedarse en esta página
		cuerpoRun.setFontSize(tamano);
		// Texto de lectura en negro
		cuerpoRun.setColor("000000");
		// El cuerpo no es un rótulo
		cuerpoRun.setBold(false);

		// Índice del elemento de texto dentro del run; cada línea nueva suma uno
		int posicionTexto = 0;
		// Se vuelcan las líneas en orden, con un salto de Word entre ellas
		for (int i = 0; i < lineas.length; i++)
		{
			// La primera línea no lleva salto delante: el spacingBefore ya separó la cabecera
			if (i > 0)
			{
				// Salto de línea dentro del mismo párrafo y de la misma página mientras quepa
				cuerpoRun.addBreak();
			}
			// Coloca esta línea en la posición de texto que le toca dentro del run
			cuerpoRun.setText(lineas[i], posicionTexto);
			// La siguiente línea del JSON ocupará el siguiente hueco de texto del run
			posicionTexto++;
		}
	}
	//METODO PARA PONER EL TITULO EN MINUSCULAS: Pasa el título del capítulo a minúsculas y a una sola línea, para ir junto a TÍTULO CAPÍTULO.
	private String tituloCapituloEnMinuscula(String textoTitulo)
	{
		// Sin título, el renglón muestra solo la etiqueta
		if (textoTitulo == null)
		{
			// Cadena vacía, no la palabra "null"
			return "";
		}
		// Los saltos que pudiera traer el título se convierten en espacios para no romper la cabecera
		String unaLinea = textoTitulo.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ').trim();
		// Minúsculas en español, para que Í, Ñ y las tildes bajen de caja bien
		return unaLinea.toLowerCase(Locale.forLanguageTag("es-ES"));
	}

	// Localiza la sección de una diapositiva acumulando el entero que el JSON guarda tras cada nombre.
	// Ese entero es la cantidad de láminas de la sección: 2 significa las diapositivas 1 y 2;
	// el 5 siguiente significa las diapositivas 3, 4, 5, 6 y 7. El número de la diapositiva
	// es su posición en el PowerPoint, y cae dentro del primer tramo acumulado que lo alcance.
	private String nombreSeccionDeDiapositiva(Map<String, Integer> secciones, int numeroDiapositiva)
	{
		// Sin secciones en el JSON no hay nombre que asignar
		if (secciones == null || secciones.isEmpty())
		{
			// Texto visible en el renglón SECCIÓN CAPÍTULO
			return "Sin sección";
		}
		// Suma de las cantidades ya recorridas. Cuando supere o iguale al número, esa sección es la suya
		int acumulado = 0;
		// El orden de recorrido es el orden en que las secciones se extrajeron del PowerPoint
		for (Map.Entry<String, Integer> entrada : secciones.entrySet())
		{
			// Cantidad de diapositivas de esta sección (el entero del JSON)
			int cantidad = entrada.getValue() == null ? 0 : entrada.getValue();
			// El tramo crece: tras un 2, acumulado vale 2; tras el 5 siguiente, vale 7
			acumulado = acumulado + cantidad;
			// La diapositiva cae en esta sección si su posición no pasa del acumulado
			if (numeroDiapositiva <= acumulado)
			{
				// Nombre que se escribe a la derecha de SECCIÓN CAPÍTULO
				return entrada.getKey() == null ? "" : entrada.getKey().trim();
			}
		}
		// La posición queda más allá de todas las secciones registradas
		return "Sin sección";
	}
	// Se queda con la fecha de textoPie y tira el resto a partir de los dos guiones "--", sin escribirlos.
	private String extraerFechaCapitulo(String textoPie)
	{
		// Sin pie no hay fecha que poner junto a FECHA CAPÍTULO
		if (textoPie == null)
		{
			// El renglón quedará con la etiqueta sola
			return "";
		}
		// El pie puede traer saltos de línea; para la cabecera se deja en un solo renglón
		String texto = textoPie.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ').trim();
		// Los dos guiones son la señal de parada: lo que va detrás no se escribe
		int corte = texto.indexOf("--");
		// Solo se recorta cuando la señal está presente
		if (corte >= 0)
		{
			// substring excluye los propios guiones, que empiezan en "corte"
			texto = texto.substring(0, corte);
		}
		// Quita el blanco que suele quedar entre la fecha y los guiones
		return texto.trim();
	}

	// Elige el tamaño de letra de textoCuerpo para que el capítulo procure caber bajo la cabecera, en una página A4.
	// Se prueba de mayor a menor. Por debajo de 8 pt se mantiene 8 y, si aun así no cabe, Word sigue en la hoja siguiente
	// en lugar de cortar el texto.
	private int calcularTamanoLetraCuerpo(String textoCuerpo)
	{
	    if (textoCuerpo == null || textoCuerpo.isBlank())
	    {
	        return 12;
	    }
	    int saltosDeLinea = 0;
	    for (int i = 0; i < textoCuerpo.length(); i++)
	    {
	        if (textoCuerpo.charAt(i) == '\n')
	        {
	            saltosDeLinea++;
	        }
	    }
	    int[] tamanos = {16, 14, 12, 11, 10, 9};
	    int[] caracteresPorLinea ={72,85,92,100,112,125};

	    // Capacidad de DOS páginas
	    int[] lineasDisponibles = {60,72,80,88,100,112};

	    for (int i = 0; i < tamanos.length; i++)
	    {
	        int porAncho = (textoCuerpo.length() / caracteresPorLinea[i]) + 1;
	        int lineasNecesarias =
	                Math.max(saltosDeLinea + 1, porAncho);
	        if (lineasNecesarias <= lineasDisponibles[i])
	        {
	            return tamanos[i];
	        }
	    }
	    return 8;
	}

	// Marco granate doble en todas las páginas, el mismo que ya se proponía en este método.
	// Se invoca al cerrar el documento para que sectPr quede como último elemento del cuerpo.
	private void aplicarMarcoGranate(XWPFDocument documentoWORD, String colorGranate)
	{
		// Propiedades de la única sección: el marco y los márgenes valen también para la página del índice
		CTSectPr sectPr = documentoWORD.getDocument().getBody().addNewSectPr();

		// Página A4. Las medidas van en twips (1440 twips = 1 pulgada = 2,54 cm)
		CTPageSz tamanoPagina = sectPr.addNewPgSz();
		// Ancho A4: 11906 twips
		tamanoPagina.setW(BigInteger.valueOf(11906));
		// Alto A4: 16838 twips
		tamanoPagina.setH(BigInteger.valueOf(16838));

		// Márgenes más anchos que el marco para que el texto quede dentro de la línea granate
		CTPageMar margenes = sectPr.addNewPgMar();
		// 1300 twips superan los 24 pt de separación del marco (24 pt = 480 twips) más el grosor de la línea
		margenes.setTop(BigInteger.valueOf(1300));
		// Mismo margen inferior
		margenes.setBottom(BigInteger.valueOf(1300));
		// Mismo margen izquierdo
		margenes.setLeft(BigInteger.valueOf(1300));
		// Mismo margen derecho
		margenes.setRight(BigInteger.valueOf(1300));

		// El marco se mide desde el borde físico de la hoja, no desde el texto
		CTPageBorders borders = sectPr.addNewPgBorders();
		// PAGE ancla la separación al borde de la página
		borders.setOffsetFrom(STPageBorderOffset.PAGE);

		// Lado superior: doble línea granate, igual que el diseño original de este método
		CTBorder top = borders.addNewTop();
		// Línea doble
		top.setVal(STBorder.DOUBLE);
		// sz va en octavos de punto: 28 equivale a 3,5 pt de grosor
		top.setSz(BigInteger.valueOf(28));
		// Separación, en puntos, entre el borde de la hoja y la línea
		top.setSpace(BigInteger.valueOf(24));
		// Granate #5C0011
		top.setColor(colorGranate);

		// Lado inferior, con las mismas medidas
		CTBorder bottom = borders.addNewBottom();
		// Línea doble
		bottom.setVal(STBorder.DOUBLE);
		// Mismo grosor que el lado superior
		bottom.setSz(BigInteger.valueOf(28));
		// Misma separación que el lado superior
		bottom.setSpace(BigInteger.valueOf(24));
		// Mismo granate
		bottom.setColor(colorGranate);

		// Lado izquierdo, con las mismas medidas
		CTBorder left = borders.addNewLeft();
		// Línea doble
		left.setVal(STBorder.DOUBLE);
		// Mismo grosor
		left.setSz(BigInteger.valueOf(28));
		// Misma separación
		left.setSpace(BigInteger.valueOf(24));
		// Mismo granate
		left.setColor(colorGranate);

		// Lado derecho, con las mismas medidas
		CTBorder right = borders.addNewRight();
		// Línea doble
		right.setVal(STBorder.DOUBLE);
		// Mismo grosor
		right.setSz(BigInteger.valueOf(28));
		// Misma separación
		right.setSpace(BigInteger.valueOf(24));
		// Mismo granate
		right.setColor(colorGranate);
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
    
	public int getTamanioFuenteCompartido()
	{
		return tamanioFuenteCompartido;
	}

	public void setTamanioFuenteCompartido(int tamanioFuenteCompartido) 
	{
		this.tamanioFuenteCompartido = tamanioFuenteCompartido;
	}
}
