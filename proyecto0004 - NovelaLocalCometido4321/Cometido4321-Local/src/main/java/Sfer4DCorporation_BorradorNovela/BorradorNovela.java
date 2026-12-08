package Sfer4DCorporation_BorradorNovela;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.io.File;               //Manejan las rutas de archivo y la escritura
import java.io.FileInputStream;    //En disco (recuerda envolver el bloque en un try-catch 
import java.io.FileOutputStream;   //O añadir throws IOException en la firma de tu método)
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.sl.usermodel.Placeholder;
import org.apache.poi.sl.usermodel.ShapeType;
import org.apache.poi.util.IOUtils;
import org.apache.poi.util.Units;
import org.apache.poi.wp.usermodel.HeaderFooterType;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFAutoShape;
import org.apache.poi.xslf.usermodel.XSLFNotes;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;   //De aqui para abajo estos tres, crean 
import org.apache.poi.xwpf.usermodel.XWPFFooter;
import org.apache.poi.xwpf.usermodel.XWPFHeader;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;  //El archivo .docx, los párrafos y los bloques 
import org.apache.poi.xwpf.usermodel.Borders;
import org.apache.poi.xwpf.usermodel.BreakType;
import org.apache.poi.xwpf.usermodel.LineSpacingRule; //Regla de interlineado del párrafo (simple, 1,15, etc.)
import org.apache.poi.xwpf.usermodel.XWPFRun;        //De texto con formato (negritas, saltos de línea, etc.)
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageBorders;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSimpleField;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STPageBorderOffset;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTBorder;

import com.fasterxml.jackson.databind.ObjectMapper;   //Lee el archivo ficheroJSON.json y lo transforma en tu array Diapositiva[]


public class BorradorNovela implements ActionListener
{
    //0) DECLARACION DE TITULOS DE GRUPOS BOTONERAS Y SNIPPER SELECTOR DE DIAPOSITIVA
	  //0.1) BORRADOR UNA PAGINA y BORRADOR VARIAS PAGINAS
		private JLabel nombreSector,novelaCompletaBorrador;
		private JButton aceptar,volver;
		private JSpinner selectorPagina, selectorPagina2;
		private String titulo="COMETIDO 4321";
		private String rutaImagen="";
	    private String colorGranate = "5C0011";
	    private String colorDorado= "6F700E";
	    private int tamanioFuenteCompartido=0;

    //1) DECLARACION DEL JPANEL TABLERO
    private JPanel PanelHallNovela;
    
    //2) DECLARACION DE VARIABLE SELECTOR DE OPERACIÓN DEL BORRADOR Y DIAPOSITIVAS
    private int semaforoBorrador;
    private boolean mensajeFueraRango=false;
    private int diapositivaInicial, diapositivaFinal;
    private Map<String,Integer> secciones = new LinkedHashMap<>();   //Para el guardado del nombre de la seccion y el numero de diapositivas
    
    //3) FICHERO JSON Y CONSUMO DE MEMORIA RAM Y DISCO
	    //3.1) FICHERO JSON
	    private FileWriter apuntador; 
		private final ObjectMapper mapper = new ObjectMapper();   //Para el uso de JACKSON no JSON
		//3.2) CONSUMO DE MEMORIA RAM Y DISCO
		private JLabel maxRAM,mensajeDinamico,usadaRAM,libreRAM,reservadaRAM,mensajeDiapositivas;

	public BorradorNovela(JPanel PanelHallNovela,int selector)
	{		
		//4) COLOCACION DE ELEMENTOS DEL SELECTOR BORRADOR-UNA SOLA PAGINA
		  //4.1) COLOCACION DEL TITULO DE PRESENTACION
			switch(selector)
			{
				case 1:
				{
					nombreSector = new JLabel("SECTOR UNA PÁGINA");
					break;
				}
				case 2:
				{
					nombreSector = new JLabel("SECTOR VARIAS PÁGINAS");
					break;
				}
				case 3:
				{
					nombreSector = new JLabel("SECTOR INTERVALO PAGINAS");
					break;
				}
				case 4:
				{
					nombreSector = new JLabel("SECTOR BORRADOR NOVELA COMPLETA");
					break;
				}
				default:
				{
					//no hace nada porque esta fuera del selector
				}
			}
			nombreSector.setFont(new Font("Segoe UI", Font.BOLD, 15));
			nombreSector.setForeground(new Color(102, 0, 102));
			nombreSector.setBounds(400, 60, 300, 20);
			PanelHallNovela.add(nombreSector);
			
			//4.2) COLOCA LOS NUEVOS COMPONENTES SOBRE EL MISMO MENU DE OPCIONES: SPINNER Y BOTONES
		    	SpinnerNumberModel modelo = new SpinnerNumberModel(
		    	        1,    // valor inicial
		    	        1,    // mínimo
		    	        5000,  // máximo
		    	        1     // incremento
		    	);
		    	SpinnerNumberModel modelo2 = new SpinnerNumberModel(
		    			2,    // valor inicial
		    			1,    // mínimo
		    	        5000,  // máximo
		    	        1     // incremento
		    	);

		    	//SELECTOR DE PAGINAS:
		    	//CASO 1: EL MISMO VALOR PARA EL INICIAL Y FINAL
		    	//CASO 2: EL VALOR SOLO PARA EL FINAL, PUES EL INICIAL VALE 1
		    	//CASO 3: EL VALOR PARA EL INICIAL PERO SE DEBE INVOCAR OTRO JSPINNER PARA EL VALOR FINAL
		    	//CASO 4: NO SERA NECESARIO UN JSPINNER PUES ES NOVELA COMPLETA
		    	
		    	//JSPINNER 1
		    	selectorPagina = new JSpinner(modelo);
		    	selectorPagina.setBounds(470, 100, 100, 20);
		    	PanelHallNovela.add(selectorPagina);
	    	
		    	//JSPINNER 2
		    	selectorPagina2 = new JSpinner(modelo2);
		    	selectorPagina2.setBounds(470, 100, 100, 20);
		    	PanelHallNovela.add(selectorPagina2);
	    		
		    	// 2. Escuchamos los cambios en el primer spinner
		    	selectorPagina.addChangeListener(e -> {
		    	    int valor1 = (int) selectorPagina.getValue();
		    	    int nuevoMinimo = valor1 + 1;

		    	    // Actualizamos el límite mínimo del segundo spinner
		    	    modelo2.setMinimum(nuevoMinimo);

		    	    // Si el valor actual del segundo spinner quedó por debajo del nuevo mínimo, lo ajustamos
		    	    if ((int) selectorPagina2.getValue() < nuevoMinimo) {
		    	    	selectorPagina2.setValue(nuevoMinimo);
		    	    }
		    	});
		    	
		    	aceptar= new JButton("ACEPTAR");
		    	aceptar.setBounds(410, 150, 100, 20);
		    	PanelHallNovela.add(aceptar);
		    	aceptar.addActionListener(this);
		    	
		    	volver= new JButton("VOLVER");
		    	volver.setBounds(530, 150, 100, 20);
		    	PanelHallNovela.add(volver);
		    	volver.addActionListener(this);
	    	
		    	novelaCompletaBorrador= new JLabel("CONFIRMAR NOVELA COMPLETA");
		    	novelaCompletaBorrador.setFont(new Font("Segoe UI", Font.BOLD, 15));
		    	novelaCompletaBorrador.setForeground(new Color(102, 0, 102));
		    	novelaCompletaBorrador.setBounds(405, 100, 300, 20);
				PanelHallNovela.add(novelaCompletaBorrador);
		    	
	    	//4.3) REFRESCA EL JPANEL PARA QUE APAREZCAN LOS COMPONENTES AÑADIDOS, COMO SI SE ACTUALIZARA
		    	PanelHallNovela.revalidate();
		    	PanelHallNovela.repaint();
		    
		    //4.4) SE GUARDA EL JPANEL PARA EL POSTERIOR USO
		    	this.setPanelHallNovela(PanelHallNovela);		    	
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub
		if(e.getSource()==aceptar)
		{
			this.aceptar.setEnabled(false);   //DESHABILITAR EL BOTÓN DE ACEPTAR HASTA HABER ACCIONADO EL BOTON DE VOLVER
			switch(this.getSemaforoBorrador())
			{
				case 1,2:
				{
				    if(this.getSemaforoBorrador()==1)
				    {
					//ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE COINCIDEN
					  //ATENCION, COMO ES UNA SOLA PAGINA, TANTO EL VALOR INICIAL COMO EL FINAL COINCIDEN
						this.informacionExtraida((Integer) selectorPagina.getValue(), (Integer) selectorPagina.getValue(),1);
				    }
				    else
				    {
					 //ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE COINCIDEN
					   //ATENCION, COMO SON VARIAS DIAPOSITIVAS, EL VALOR INICIAL ES 1 Y EL FINAL ES EL ELEGIDO
						this.informacionExtraida(1,(Integer) selectorPagina.getValue(),2);
				    }
					break;
				}
				case 3:
				{
				    //ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE COINCIDEN
				       //ATENCION, COMO ES UN INTERVALO DE PAGINAS SE TENDRAN UN VALOR INICIAL Y FINAL
					this.informacionExtraida((Integer) selectorPagina.getValue(),(Integer) selectorPagina2.getValue(),3);
					break;
				}
				case 4:
				{
					//ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE COINCIDEN
				       //ATENCION, COMO ES UN INTERVALO DE PAGINAS SE TENDRAN UN VALOR INICIAL Y FINAL
					this.informacionExtraida(0,0,4);   //SI ES NULO AMBOS VALORES HACE QUE GENERE TODA LA NOVELA COMPLETA
					break;
				}
				default:
				{
					//NO HACE NADA PORQUE NO EXISTE ESA OPCION
					break;
				}
			}
		}
		if(e.getSource()==volver)
		{
			this.aceptar.setEnabled(true);   //HABILITANDO EL BOTÓN DE ACEPTAR HASTA TRAS ACCIONAR EL BOTON DE VOLVER
			switch(this.getSemaforoBorrador())
			{
				case 1:{this.desactivarInterfazBorradorNovela(1);break;}
				case 2:{this.desactivarInterfazBorradorNovela(2);break;}
				case 3:{this.desactivarInterfazBorradorNovela(3);break;}
				case 4:{this.desactivarInterfazBorradorNovela(4);break;}
			}
			for(Component c : PanelHallNovela.getComponents())
			{
			    if(c instanceof JButton)
			    {
			        c.setEnabled(true);
			    }
			}
		}
	}
	
	public int getSemaforoBorrador()
	{
		return this.semaforoBorrador;
	}
	public void setSemaforoBorrador(int semaforoBorrador)
	{
		this.semaforoBorrador=semaforoBorrador;
	}
	public JPanel getPanelHallNovela()
	{
		return this.PanelHallNovela;
	}
	public void setPanelHallNovela(JPanel PanelHallNovela)
	{
		this.PanelHallNovela=PanelHallNovela;
	}
    public int getDiapositivaInicial()
    {
    	return this.diapositivaInicial;
    }
    public void setDiapositivaInicial(int diapositivaInicial)
    {
    	this.diapositivaInicial=diapositivaInicial;
    }
    public int getDiapositivaFinal()
    {
    	return this.diapositivaFinal;
    }
    public void setDiapositivaFinal(int diapositivaFinal)
    {
    	this.diapositivaFinal=diapositivaFinal;
    }
    //Tamanio fuente que se compartirá con el texto cuerpo y la que se expondrá con el resumen clave
	public int getTamanioFuenteCompartido()
	{
		return this.tamanioFuenteCompartido;
	}
	public void setTamanioFuenteCompartido(int tamanioFuenteCompartido)
	{
		this.tamanioFuenteCompartido=tamanioFuenteCompartido;
	}
	
	public void desactivarInterfazBorradorNovela(int selector)
	{
		switch(selector)
		{
			case 1,2,3,4:
			{
			    //1) DESACTIVACION DE BOTONES DEL SUBMENU BORRADOR UNA PAGINA
			    this.nombreSector.setVisible(false);
			    
			    //2) DECLARACION DE SNIPPER SELECTOR DE DIAPOSITIVA
			    this.selectorPagina.setVisible(false);
			    this.selectorPagina2.setVisible(false);
   
			    //3) DECLARACION DE BOTONES IMPLICADOS
			    this.aceptar.setVisible(false);
			    this.volver.setVisible(false);
			    this.novelaCompletaBorrador.setVisible(false);
			    
			    //4) DECLARACION DE JLABELS QUE SE DESACTIVARAON
				for(Component componente : this.getPanelHallNovela().getComponents())
				{
				    if(componente instanceof JLabel)
				    {
				        JLabel lbl = (JLabel) componente;
				        if("estudioRAM".equals(lbl.getName()))
				        {
				            lbl.setVisible(false);
				        }
				    }
				}
			break;
			}
			default:
			{
				break;
			}
		}
	}
	public void activarInterfazBorradorNovela(int selector)
	{
		//0) ELEMENTOS QUE SE INVOCAN EN COMUN
			//BORRADOR DE UNA SOLA PAGINA
			//BORRADOR DE VARIAS PAGINAS
			//BORRADOR DE INTERVALO DE PAGINAS
			//BORRADOR DE NOVELA COMPLETA
	    //DECLARACION DE TITULOS DE GRUPOS BOTONERAS
	    this.nombreSector.setVisible(true);
	       
	    //DECLARACION DE BOTONES IMPLICADOS
	    this.aceptar.setVisible(true);
	    this.volver.setVisible(true);
	    
		switch(selector)
		{
			case 1,2:
			{
				//BORRADOR DE UNA SOLA PAGINA y BORRADOR DE VARIAS PAGINAS
			    //DECLARACION DE SNIPPER SELECTOR DE DIAPOSITIVA
			    this.selectorPagina.setVisible(true);
				break;
			}
			case 3:
			{
				//BORRADOR DE INTERVALO DE PAGINAS
				//BORRADOR DE VARIAS PAGINAS: ADICIONALMENTE POSICIONA LOS SELECTORES
			    
		    	//MODIFICAMOS LA COLOCACION DE ESTOS DOS SPINNERS PARRA QUE QUEDE ORGANIZADO
		    	this.selectorPagina.setBounds(405, 100, 100, 20);
		    	this.selectorPagina2.setBounds(535, 100, 100, 20);
		    	
		    	//SE HACEN VISIBLES LOS DOS SPINNERS PRIMERO Y SEGUNDO INVOCADOS
			    this.selectorPagina.setVisible(true);
			    this.selectorPagina2.setVisible(true);
				break;
			}
			case 4:
			{
				//BORRADOR DE NOVELA COMPLETA
				this.novelaCompletaBorrador.setVisible(true);
				break;
			}
			default:
			{
				//NO HACE NADA
				break;
			}
		}
	    //4) ACTUALIZA EL SELECTOR QUE SE HA ELEGIDO
	    this.setSemaforoBorrador(selector);
	}
	
	//BLOQUE A: FICHERO JSON
	public void informacionExtraida(int numInicial,int numFinal,int selectorOpcion) 
	{
		//0) ALMACENAJE DE LAS VARIABLES DE LA DIAPOSITIVA INICIAL, FINAL Y FICHERO CREADO
		setDiapositivaInicial(numInicial);
		setDiapositivaFinal(numFinal);		
		File jsonSalida=null;
		
		//1) COMPROBAMOS LA MEMORIA RAM INICIALMENTE DISPONIBLE
		mostrarRAM("MAXIMA RAM JVM",0);
        mostrarRAM("ANTES DE PROCESAR PPT",1);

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
	    	List<InformacionDiapositivas> diapositivas = null;  //DECLARACION DE LA COLECCION QUE ALMACENARA LOS DATOS
	    	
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
		            InformacionDiapositivas diapositiva =
		                    new InformacionDiapositivas(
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
		            DocumentoJSON documento = new DocumentoJSON(this.secciones,diapositivas);

		            // GUARDAR JSON
		            mapper.writerWithDefaultPrettyPrinter().writeValue(jsonSalida,documento);
		            JOptionPane.showMessageDialog(null,"JSON generado correctamente.");
		        }
	       } catch (Exception e) {
	         e.printStackTrace();
	         JOptionPane.showMessageDialog(null,"Error al procesar el PowerPoint.");
	    }
	    
	    //6) MOSTRAR LA MEMORIA ANTES DE SER LIMPIADA TRAS EL PROCESO DE MOVER INFORMACION DEL POWER POINT AL FICHERO JSON
	     mostrarRAM("ANTES DE LIMPIAR MEMORIA",2);
	     diapositivas.clear();   //SE LIMPIA LA COLECCION DE DATOS EXTRAIDOS
	     diapositivas = null;    //SE LIMPIA DEL TODO
	     System.gc();            //SE LIBERA LA MEMORIA DEL SISTEMA
	     try {
			Thread.sleep(3000);  //ESPERA 3 SEGUNDOS MIENTRAS TERMINA DE LIMPIARSE
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	    
	    //7) SE MOSTRARA LA MEMORIA UTILIZADA TRAS LA LIMPIEZA QUE DEBERA QUEDAR SIMILAR AL INICIO O IGUAL
	     mostrarRAM("DESPUES DE LIMPIAR MEMORIA",3);
	    
	    //8) CREACION DEL MAPA PARA LA CONSIDERACION DE LA SECCION Y EL NUMERO DE DIAPOSITIVAS DE CADA SECCION
	     this.secciones=getSeccionesPowerPoint(jsonSalida,fichero);   //Mapa de datos de la seccion guardados. Se meterian al JSON

	    //9) SE CARGARA EL JSON PARA COMENZAR A ESCRIBIR EL FICHERO WORD
	     try {
			this.crearFicheroWord(fichero,selectorOpcion,this.getDiapositivaInicial(),this.getDiapositivaFinal());
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				System.out.println("ERROR CARGA FICHERO JSON");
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
	public void escribirJSON(InformacionDiapositivas diapositiva,boolean ultimaDiapositiva) throws IOException 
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
	
	//METODO PARA MOSTRAR EL TRATAMIENTO DE LA MEMORIA INTERNA Y LA RAM
	private void mostrarRAM(String mensaje,int sincronizado)
	{
		JPanel panelMensajes=this.getPanelHallNovela();
		if(sincronizado==0)
		{
			maxRAM= new JLabel(mensaje+ Runtime.getRuntime().maxMemory()
				      / 1024 / 1024
					    + " MB");
			maxRAM.setBounds(500, 250, 100, 20);
			maxRAM.setName("estudioRAM");
			panelMensajes.add(nombreSector);
		}
		if(sincronizado==1)
		{
			//CALCULO DE LA OCUPACION DE LOS RECURSOS DEL PC
		    Runtime runtime = Runtime.getRuntime();

		    long memoriaUsada =
		            (runtime.totalMemory() - runtime.freeMemory())
		            / 1024 / 1024;

		    long memoriaTotal =
		            runtime.totalMemory()
		            / 1024 / 1024;

		    long memoriaLibre =
		            runtime.freeMemory()
		            / 1024 / 1024;
		    
		    //MENSAJE DINAMICO
			mensajeDinamico=new JLabel("=== " + mensaje + " ===");
			mensajeDinamico.setBounds(410, 160+20*sincronizado, 250, 20);
			mensajeDinamico.setName("estudioRAM");
			panelMensajes.add(mensajeDinamico);
			
			//MEMORIA RAM USADA: ANTES, DURANTE Y DESPUES DEL PROCESO
			usadaRAM= new JLabel("RAM usada: " + memoriaUsada + " MB");
			usadaRAM.setBounds(410, 160+40*sincronizado, 250, 20);
			usadaRAM.setName("estudioRAM");
			panelMensajes.add(usadaRAM);
			
			//MEMORIA RAM LIBRE: ANTES, DURANTE Y DESPUES DEL PROCESO
			libreRAM= new JLabel("RAM libre: " + memoriaLibre + " MB");
			libreRAM.setBounds(410, 160+60*sincronizado, 250, 20);
			libreRAM.setName("estudioRAM");
			panelMensajes.add(libreRAM);
			
			//MEMORIA RAM TOTAL: ANTES, DURANTE Y DESPUES DEL PROCESO
			reservadaRAM= new JLabel("RAM reservada JVM: " + memoriaTotal + " MB");
			reservadaRAM.setBounds(410, 160+80*sincronizado, 250, 20);
			reservadaRAM.setName("estudioRAM");
			panelMensajes.add(reservadaRAM);
			
	    	//REFRESCA EL JPANEL PARA QUE APAREZCAN LOS COMPONENTES AÑADIDOS, COMO SI SE ACTUALIZARA
	    	PanelHallNovela.revalidate();
	    	PanelHallNovela.repaint();
		}
		if(sincronizado==2)
		{
			//CALCULO DE LA OCUPACION DE LOS RECURSOS DEL PC
		    Runtime runtime = Runtime.getRuntime();

		    long memoriaUsada =
		            (runtime.totalMemory() - runtime.freeMemory())
		            / 1024 / 1024;

		    long memoriaTotal =
		            runtime.totalMemory()
		            / 1024 / 1024;

		    long memoriaLibre =
		            runtime.freeMemory()
		            / 1024 / 1024;
		    
		    //MENSAJE DINAMICO
			mensajeDinamico=new JLabel("=== " + mensaje + " ===");
			mensajeDinamico.setBounds(410, 160+20+90*(sincronizado-1), 250, 20);
			mensajeDinamico.setName("estudioRAM");
			panelMensajes.add(mensajeDinamico);
			
			//MEMORIA RAM USADA: ANTES, DURANTE Y DESPUES DEL PROCESO
			usadaRAM= new JLabel("RAM usada: " + memoriaUsada + " MB");
			usadaRAM.setBounds(410, 160+40+90*(sincronizado-1), 250, 20);
			usadaRAM.setName("estudioRAM");
			panelMensajes.add(usadaRAM);
			
			//MEMORIA RAM LIBRE: ANTES, DURANTE Y DESPUES DEL PROCESO
			libreRAM= new JLabel("RAM libre: " + memoriaLibre + " MB");
			libreRAM.setBounds(410,160+60+90*(sincronizado-1), 250, 20);
			libreRAM.setName("estudioRAM");
			panelMensajes.add(libreRAM);
			
			//MEMORIA RAM TOTAL: ANTES, DURANTE Y DESPUES DEL PROCESO
			reservadaRAM= new JLabel("RAM reservada JVM: " + memoriaTotal + " MB");
			reservadaRAM.setBounds(410,160+80+90*(sincronizado-1), 250, 20);
			reservadaRAM.setName("estudioRAM");
			panelMensajes.add(reservadaRAM);
			
	    	//REFRESCA EL JPANEL PARA QUE APAREZCAN LOS COMPONENTES AÑADIDOS, COMO SI SE ACTUALIZARA
	    	PanelHallNovela.revalidate();
	    	PanelHallNovela.repaint();
		}
		if(sincronizado==3)
		{
			//CALCULO DE LA OCUPACION DE LOS RECURSOS DEL PC
		    Runtime runtime = Runtime.getRuntime();

		    long memoriaUsada =
		            (runtime.totalMemory() - runtime.freeMemory())
		            / 1024 / 1024;

		    long memoriaTotal =
		            runtime.totalMemory()
		            / 1024 / 1024;

		    long memoriaLibre =
		            runtime.freeMemory()
		            / 1024 / 1024;
		    
		    //MENSAJE DINAMICO
			mensajeDinamico=new JLabel("=== " + mensaje + " ===");
			mensajeDinamico.setBounds(410, 160+20+90*(sincronizado-1), 250, 20);
			mensajeDinamico.setName("estudioRAM");
			panelMensajes.add(mensajeDinamico);
			
			//MEMORIA RAM USADA: ANTES, DURANTE Y DESPUES DEL PROCESO
			usadaRAM= new JLabel("RAM usada: " + memoriaUsada + " MB");
			usadaRAM.setBounds(410, 160+40+90*(sincronizado-1), 250, 20);
			usadaRAM.setName("estudioRAM");
			panelMensajes.add(usadaRAM);
			
			//MEMORIA RAM LIBRE: ANTES, DURANTE Y DESPUES DEL PROCESO
			libreRAM= new JLabel("RAM libre: " + memoriaLibre + " MB");
			libreRAM.setBounds(410,160+60+90*(sincronizado-1), 250, 20);
			libreRAM.setName("estudioRAM");
			panelMensajes.add(libreRAM);
			
			//MEMORIA RAM TOTAL: ANTES, DURANTE Y DESPUES DEL PROCESO
			reservadaRAM= new JLabel("RAM reservada JVM: " + memoriaTotal + " MB");
			reservadaRAM.setBounds(410,160+80+90*(sincronizado-1), 250, 20);
			reservadaRAM.setName("estudioRAM");
			panelMensajes.add(reservadaRAM);
			
			//DIAPOSITIVAS IMPLICADAS INICIO Y FINAL
			mensajeDiapositivas= new JLabel("INICIAL: "+(Integer)this.getDiapositivaInicial()+" FINAL: "+(Integer)this.getDiapositivaFinal());
			mensajeDiapositivas.setBounds(410, 160+100+90*(sincronizado-1), 250, 20);
			mensajeDiapositivas.setName("estudioRAM");
			panelMensajes.add(mensajeDiapositivas);
			
	    	//REFRESCA EL JPANEL PARA QUE APAREZCAN LOS COMPONENTES AÑADIDOS, COMO SI SE ACTUALIZARA
	    	PanelHallNovela.revalidate();
	    	PanelHallNovela.repaint();
		}
	}
	
	//BLOQUE B: FICHERO WORD
	public void crearFicheroWord(File fichero, int selectorOpcion, int diapositivaInicial, int diapositivaFinal) throws IOException
	{
	  //1) RECEPCION DEL FICHERO JSON PARA PREPARARLO	
		File jsonSalida = new File(fichero.getParent() + File.separator + "ficheroJSON.json");  //SE CREA EL FICHERO JSON		

      //2) LEER EL FICHERO JSON CON JACKSON (EN UNA SOLA LINEA)
        ObjectMapper mapper = new ObjectMapper();
        DocumentoJSON documento = mapper.readValue(jsonSalida,DocumentoJSON.class);
        
      //3) SE GUARDAN LOS DATOS DE DIAPOSITIVAS Y DE LAS SECCIONES
        List<InformacionDiapositivas> diapositivas = documento.getDiapositivas();
        Map<String,Integer> secciones = documento.getSecciones();
        
      //4) OBTENER EL DIRECTORIO PADRE DONDE ESTÁ EL FICHERO JSON Y DEFINIMOS EL FICHERO WORD
	     //4.1)CREACION DEL FICHERO DE WORD
	     	File wordSalida = null;  //SE INICIA LA VARIABLE FICHERO FILE
	     //4.2) NOMBRAMIENTO DEL FICHERO DE WORD
 			//4.2.1) Consideraremos que las dos primeras diapositivas son solo indice de manera que no tienen contenido y se ignorarán
	     	int detectorIndice=0;  //Se pone a cero y se recorreran dos diapositivas
		     switch(selectorOpcion)
		     {
		     	case 1:
		     	{
		     		//ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE COINCIDEN
		     		wordSalida = new File(jsonSalida.getParent(), "Novela COMETIDO4321 - Diapositiva "+diapositivaInicial+".docx");		
		     		detectorIndice=2;   //Al ser solo una diapositiva se extrae directamente porque el indice tiene 2 diapositivas vacias, contándose 0 y 1 previamente
		     		break;
		     	}
		     	case 2:
		     	{
			    	//ATENCION, COMO SON VARIAS DIAPOSITIVAS, EL VALOR INICIAL ES 1 Y EL FINAL ES EL ELEGIDO
		     		wordSalida = new File(jsonSalida.getParent(), "Novela COMETIDO4321 - Diapositivas "+diapositivaInicial+"-"+diapositivaFinal+".docx");		
		     		detectorIndice=0;  //Al ser varias diapositivas comenzando desde la primera del power point se comenzara a contar desde 0 y 1, vacias
		     		break;
		     	}
		     	case 3:
		     	{
			        //ATENCION, COMO ES UN INTERVALO DE PAGINAS SE TENDRAN UN VALOR INICIAL Y FINAL
		     		wordSalida = new File(jsonSalida.getParent(), "Novela COMETIDO4321 - Diapositivas "+diapositivaInicial+"-"+diapositivaFinal+".docx");		
		     		//ESTUDIO DE CASOS POSIBLES ELEGIDOS POR EL USUARIO
			     		if(diapositivaInicial==1 && diapositivaFinal==2)
			     		{
			     			//CASO 1: EL USUARIO ELIGE DIAPOSITIVAS ENTRE LA 1 Y LA 2 ---> NO SE IMPRIMRA NADA
			     			detectorIndice=0;  //se pondra a 0 para inicar el contaje desde 0 aunque no salga nada
			     		}
			     		if(diapositivaInicial==2 && diapositivaFinal==3)
			     		{
			     			//CASO 2: EL USUARIO ELIGE DIAPOSITIVAS ENTRE LA 2 Y LA 3 ---> SE IMPRIMIRA UNA PAGINA, LA PRIMERA CORRESPONDIENTE A LA DIAPOSITIVA 3
			     			detectorIndice=1;  //se pondra a 0 para inicar el contaje desde 0 aunque no salga nada
			     		}
			     		if(diapositivaInicial>2)
			     		{
			     			//CASO 2: EL USUARIO ELIGE DIAPOSITIVAS ENTRE LA 3 Y LA ULTIMA ELEGIDA ---> SE IMPRIMIRA VARIAS PAGINAS DESDE LA PRIMERA CORRESPONDIENTE A LA DIAPOSITIVA 3
			     			detectorIndice=2;  //se pondra a 2 para inicar el contaje desde 2 hasta la ultima elegida, sin el indice
			     		}
		     		break;
		     	}
		     	case 4:
		     	{
		     		//ATENCION, EXTRACCION DE LA NOVELA COMPLETA
		     		//Sólo en este caso el Word llevará, como primera página, el índice de secciones del JSON
		     		wordSalida = new File(jsonSalida.getParent(), "Novela COMETIDO4321 - Diapositivas "+diapositivaInicial+"-"+diapositivaFinal+".docx");		
		     		detectorIndice=0;  //Al ser todas las diapositivas comenzando desde la primera del power point se comenzara a contar desde 0 y 1, vacias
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
						this.portadaProyectoLibro(documentoWORD,titulo,colorGranate);
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
	     		
	     		//5.2.2) El índice de secciones del JSON solo aparece en la extracción de la novela completa
	     		if (selectorOpcion == 4)
	     		{
	     			// Primera página del Word: nombres de sección y el tramo de diapositivas que cubre cada una
	     			this.escribirIndiceSecciones(documentoWORD, secciones, colorGranate);
	     		}

	     		//5.2.3) Recorre las diapositivas que el JSON guardó para la opción elegida en el switch
	     		boolean primeraPaginaDeCapitulo = true;
	     		// Sin lista no hay capítulos que volcar (el índice del caso 4, si tocaba, ya está escrito)
	     		if (diapositivas != null)
	     		{
	     			// Cada elemento es una diapositiva del PowerPoint ya pasada al JSON
	     			for (InformacionDiapositivas diapositiva : diapositivas)
	     			{
	     				if(detectorIndice>1)
	     				{
		     				// Un hueco nulo dentro de la lista no se puede pintar
		     				if (diapositiva == null)
		     				{
		     					// Se pasa a la siguiente entrada del JSON
		     					continue;
		     				}
		     				// numeroDiapositiva es la posición de esa lámina dentro del PowerPoint (1, 2, 3...)
		     				int numero = diapositiva.getNumeroDiapositiva();
		     				// El rango del switch deja fuera cualquier diapositiva que no pidió el usuario
		     				if (numero < diapositivaInicial || numero > diapositivaFinal)
		     				{
		     					// Esta lámina no entra en el documento de esta opción
		     					continue;
		     				}
		     				// Hay salto de página si ya se escribió el índice o si este no es el primer capítulo
		     				boolean saltoDePagina = (selectorOpcion == 4) || !primeraPaginaDeCapitulo;
		     				// Zona superior (título, sección y fecha) más el cuerpo de textoCuerpo
		     				this.escribirDiapositivaWord(documentoWORD, diapositiva, secciones, colorGranate, saltoDePagina);
		     				// A partir de aquí cualquier otro capítulo debe empezar en una página nueva
		     				primeraPaginaDeCapitulo = false;
	     				}
	     				else 
	     				{
	     					//NO HACE NADA PORQUE ES EL INDICE CON SUS DOS DIAPOSITIVAS, QUE NO SE INCLUIRÁN
	     				}
	     				detectorIndice++;  //Se incrementa el contador
	     			}
	     		}
	     		
	     		//5.2.4) El marco se aplica al final: en OOXML las propiedades de sección tienen que ser lo último del cuerpo
	     		this.aplicarMarcoGranate(documentoWORD, colorGranate);

	     		//5.2.5) Aplicación del ENCABEZADO y PIE de página
	     		this.encabezadoPiePagina(documentoWORD,colorGranate);
	     		
	     		//5.2.6) Vuelca el documento ya relleno en la ruta que decidió el switch
	     		try (FileOutputStream salidaDocumento = new FileOutputStream(wordSalida))
	     		{
	     			// Escribe todos los párrafos, el índice y el marco en el .docx
	     			documentoWORD.write(salidaDocumento);
	     			
	     			
	     			//////////////////////////////////////////////////
	     			//LLAMADA A LA OTRA CLASE PARA NOVELA DEFINITIVA//
	     			//////////////////////////////////////////////////
	     			
	     		}
	     	}
	     	//5.3) Aviso de que el Word de esta opción ya está escrito en disco
	     	JOptionPane.showMessageDialog(null, "Documento Word generado correctamente:\n" + wordSalida.getAbsolutePath());
	}
	//METODO PARA GENERAR LA PORTADA DEL FICHERO WORD
	private void portadaProyectoLibro(XWPFDocument documentoWORD,String titulo,String colorGranate) throws Exception 
	{
    //SE SOLICITA EL FICHERO QUE SE PROCESARA DE TIPO POWER POINT
	    File fichero = selectorURL(2);   //SE SELECCIONA EL NUMERO 1 PORQUE ES RECOGER LA RUTA DEL FICHERO POWER POINT
	    rutaImagen=fichero.getPath();
	    String tipoFichero = Files.probeContentType(fichero.toPath());
	    
	    if(rutaImagen==null || !tipoFichero.startsWith("image/"))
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
		//1) CREA LA CABECERA DEL DOCUMENTO PARA TODO EL PROYECTO
		XWPFHeader cabecera = documentoWORD.createHeader(HeaderFooterType.DEFAULT);
			//CREA EL PARRAFO PARA METERLO EN EL PARRAFO
			XWPFParagraph tituloIndice = cabecera.createParagraph();
			// El encabezado se presenta centrado, como portadilla de la novela completa
			tituloIndice.setAlignment(ParagraphAlignment.CENTER);
			// La palabra del título de esta página
			tituloIndice.createRun().setText("Historia de la familia Wissangel Rousher".toUpperCase());
			// Destacado para que se lea como encabezado de la novela
			tituloIndice.createRun().setBold(true);
			// Misma familia que el resto del documento
			tituloIndice.createRun().setFontFamily("Calibri");
			// Tamaño de la letra de la frase
			tituloIndice.createRun().setFontSize(14);
		
		//2) SE REDEFINE LA CABECERA DEL DOCUMENTO PARA SOLO LA PRIMERA PAGINA
		cabecera = documentoWORD.createHeader(HeaderFooterType.FIRST);
			//CREA EL PARRAFO PARA METERLO EN EL PARRAFO
			tituloIndice = cabecera.createParagraph();
			// El encabezado se presenta centrado, como portadilla de la novela completa
			tituloIndice.setAlignment(ParagraphAlignment.CENTER);
			// La palabra del título de esta página: primera pagina debe quedar vacio
			tituloIndice.createRun().setText("");
			// Destacado para que se lea como encabezado de la novela
			tituloIndice.createRun().setBold(true);
			// Misma familia que el resto del documento
			tituloIndice.createRun().setFontFamily("Calibri");
			// Tamaño de la letra de la frase
			tituloIndice.createRun().setFontSize(14);
	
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
	// Escribe la primera página del caso 4 con las secciones guardadas en el JSON.
	// El entero de cada sección es cuántas diapositivas contiene, no el número final:
	// un 2 cubre las diapositivas 1 y 2; el siguiente 5 cubre las cinco siguientes (3, 4, 5, 6 y 7).
	//METODO PARA CREAR EL ÍNDICE DEL DOCUMENTO WORD
	private void escribirIndiceSecciones(XWPFDocument documentoWORD, Map<String, Integer> secciones, String colorGranate)
	{
		// Párrafo del título de la página de índice
		XWPFParagraph tituloIndice = documentoWORD.createParagraph();
		// El índice se presenta centrado, como portadilla de la novela completa
		tituloIndice.setAlignment(ParagraphAlignment.CENTER);
		// Separación respecto de la primera sección listada debajo
		tituloIndice.setSpacingAfter(400);

		// Texto "ÍNDICE": mayúsculas, más grande y en el granate del marco
		XWPFRun tituloRun = tituloIndice.createRun();
		// La palabra del título de esta página
		tituloRun.setText("ÍNDICE DE LA NOVELA");
		// Destacado para que se lea como encabezado de la novela
		tituloRun.setBold(true);
		// Misma familia que el resto del documento
		tituloRun.setFontFamily("Calibri");
		// Tamaño de portadilla, por encima de las etiquetas de cada capítulo
		tituloRun.setFontSize(22);
		// Mismo granate que el marco de página
		tituloRun.setColor(colorGranate);

		// Sin mapa de secciones no hay entradas que listar: la página queda solo con el título
		if (secciones == null || secciones.isEmpty())
		{
			// Párrafo que explica la ausencia de secciones en el JSON
			XWPFParagraph vacio = documentoWORD.createParagraph();
			// Alineado a la izquierda, igual que las entradas cuando sí existen
			vacio.setAlignment(ParagraphAlignment.LEFT);
			// Run con el aviso
			XWPFRun aviso = vacio.createRun();
			// Texto visible para no dejar la página en blanco bajo el título
			aviso.setText("No hay secciones registradas en el JSON.");
			// Familia común del documento
			aviso.setFontFamily("Calibri");
			// Tamaño de lectura normal
			aviso.setFontSize(12);
			// Negro, para distinguirlo del título granate
			aviso.setColor("000000");
			// No se sigue recorriendo un mapa vacío
			return;
		}

		// El primer tramo de la novela empieza en la diapositiva 1 del PowerPoint
		int inicioTramo = 1;
		// LinkedHashMap (el que escribe y relee Jackson) conserva el orden de las secciones del PowerPoint
		for (Map.Entry<String, Integer> entrada : secciones.entrySet())
		{
			// Nombre de la sección tal como viene en la clave del JSON
			String nombre = entrada.getKey() == null ? "" : entrada.getKey().trim();
			// Entero que sigue al nombre: cantidad de diapositivas de ESA sección, no un acumulado
			int cantidad = entrada.getValue() == null ? 0 : entrada.getValue();
			// Última diapositiva del tramo. Con cantidad 2 e inicio 1, el fin es 2
			int finTramo = inicioTramo + cantidad - 1;

			// Párrafo con el nombre de la sección
			XWPFParagraph parrafoNombre = documentoWORD.createParagraph();
			// Las entradas del índice se leen de izquierda a derecha
			parrafoNombre.setAlignment(ParagraphAlignment.LEFT);
			// Sangría para que el bloque se vea como lista bajo el título
			parrafoNombre.setIndentationLeft(400);
			// Poca separación: el rango de diapositivas va justo debajo del nombre
			parrafoNombre.setSpacingBefore(160);
			parrafoNombre.setSpacingAfter(0);

			// Nombre de la sección en granate, como el resto de rótulos del documento
			XWPFRun nombreRun = parrafoNombre.createRun();
			// El nombre puede venir vacío si la clave del JSON lo estaba
			nombreRun.setText(nombre);
			// Negrita para separarlo del renglón del rango
			nombreRun.setBold(true);
			// Familia común
			nombreRun.setFontFamily("Calibri");
			// Un poco mayor que el renglón del rango, sin llegar al título ÍNDICE
			nombreRun.setFontSize(14);
			// Granate del marco
			nombreRun.setColor(colorGranate);

			// Párrafo con el tramo de diapositivas que explica el entero del JSON
			XWPFParagraph parrafoRango = documentoWORD.createParagraph();
			// Misma alineación que el nombre
			parrafoRango.setAlignment(ParagraphAlignment.LEFT);
			// Misma sangría que el nombre para que nombre y rango formen una sola entrada
			parrafoRango.setIndentationLeft(400);
			// Cierre de la entrada antes de la sección siguiente
			parrafoRango.setSpacingAfter(80);

			// Texto del rango. Una sola diapositiva no se escribe como intervalo
			String textoRango;
			// Cantidad 0: la sección está en el JSON pero no aporta láminas
			if (cantidad <= 0)
			{
				// No hay números que acotar
				textoRango = "Sin diapositivas en esta sección";
			}
			// Cantidad 1: el inicio y el fin coinciden
			else if (inicioTramo == finTramo)
			{
				// Una única diapositiva, la del número inicioTramo
				textoRango = "Diapositiva " + inicioTramo;
			}
			else
			{
				// Ejemplo: inicio 3 y cantidad 5 producen "Diapositivas 3 - 7"
				textoRango = "Diapositivas " + inicioTramo + " - " + finTramo;
			}

			// Run del rango, en negro y más pequeño que el nombre
			XWPFRun rangoRun = parrafoRango.createRun();
			// El texto ya decidido según la cantidad
			rangoRun.setText(textoRango);
			// Sin negrita: es el dato, no el rótulo
			rangoRun.setBold(false);
			// Familia común
			rangoRun.setFontFamily("Calibri");
			// Tamaño de lectura del dato
			rangoRun.setFontSize(12);
			// Negro para contrastar con el nombre granate
			rangoRun.setColor("000000");

			// La sección siguiente empieza justo después de este tramo
			if (cantidad > 0)
			{
				// Con el ejemplo del 2 y luego el 5, aquí inicioTramo pasa de 1 a 3 y después a 8
				inicioTramo = finTramo + 1;
			}
		}
	}
	//METODO PARA ESCRIBIR EN EL DOCUMENTO WORD: Pinta una diapositiva en su propia página: tres renglones de presentación y, debajo, textoCuerpo.
	private void escribirDiapositivaWord(XWPFDocument documentoWORD, InformacionDiapositivas diapositiva, Map<String, Integer> secciones, String colorGranate, boolean saltoDePagina)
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
	public Map<String,Integer> getSeccionesPowerPoint(File jsonSalida,File fichero)
	{
		//0) CCREA NUA VARIABLE QUE LUEGO SE ENVIARÁ TRAS FINALIZAR EL METODO
	     Map<String,Integer> seccionesDoc = new LinkedHashMap<>();
	
		//1) CARGA DEL FICHERO DE POWER POINT
			ZipFile zip=null;
			try {
				zip = new ZipFile(fichero);
			} catch (ZipException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				System.out.println("Fallo en APERTURA del ZIP correspondiente al POWER POINT");
			} catch (IOException e) {
				// TODO Auto-generated catch block
				System.out.println("Fallo CARGA y TRATAMIENTO del fichero POWER POINT");
				e.printStackTrace();
			}
		//2) EXTRACCION DEL FICHERO XML ADJUNTO
			ZipEntry entrada = zip.getEntry("ppt/presentation.xml");  //CARGA EL POWER POINT PARA SACAR EL FICHERO XML
			  if(entrada == null)    //SI LA CARGA FALLA
			   {
				 JOptionPane.showMessageDialog(null,"No se encontró presentation.xml en el PowerPoint.");
				 return seccionesDoc;
			   }
			InputStream is = null;
			try {
				is = zip.getInputStream(entrada);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			String xmlCompleto = null;
			try {
				xmlCompleto = new String(is.readAllBytes(),StandardCharsets.UTF_8);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		
		//3) DETECCION DE ELEMENTOS FUNDAMENTALES EN EL FICHERO XML CARGADO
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
			    seccionesDoc.put(nombreSeccion,total);   //Rellena el MAP con el nombre de las secciones y el numero de las diapositivas
			}
		return seccionesDoc;
	}
}
class InformacionDiapositivas
{
	private int numeroDiapositiva;   //ZONA NUMERO DE LA DIAPOSITIVA
	private String textoTitulo;      //ZONA TEXTO DEL TITULO
	private String textoCuerpo;      //ZONA TEXTO DEL CUERPO GUARDADO COMO STRINBUILDER PARA POSTERIOR TRATAMIENTO DE TEXTO
	private String textoPie;         //ZONA INFERIOR COMENTARIOS
	private String textoFigura;		 //ZONA TEXTO UBICADO EN POSICIÓN SUPERIOR DERECHA
	
	public InformacionDiapositivas()
	{

	}
	public InformacionDiapositivas(int numeroDiapositiva,String textoTitulo, String textoCuerpo, String textoPie, String textoFigura)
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
class DocumentoJSON
{
    private Map<String,Integer> secciones;
    private List<InformacionDiapositivas> diapositivas;

    public DocumentoJSON()
    {

    }

    public DocumentoJSON(Map<String,Integer> secciones,List<InformacionDiapositivas> diapositivas)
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

    public List<InformacionDiapositivas> getDiapositivas()
    {
        return diapositivas;
    }

    public void setDiapositivas(List<InformacionDiapositivas> diapositivas)
    {
        this.diapositivas = diapositivas;
    }
}
