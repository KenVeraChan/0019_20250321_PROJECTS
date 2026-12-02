package Sfer4DCorporation_BorradorNovela;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Rectangle2D;

import java.io.File;               //Manejan las rutas de archivo y la escritura
import java.io.FileInputStream;    //En disco (recuerda envolver el bloque en un try-catch 
import java.io.FileOutputStream;   //O añadir throws IOException en la firma de tu método)
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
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

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.sl.usermodel.Placeholder;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFNotes;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;   //De aqui para abajo estos tres, crean 
import org.apache.poi.xwpf.usermodel.XWPFParagraph;  //El archivo .docx, los párrafos y los bloques 
import org.apache.poi.xwpf.usermodel.XWPFRun;        //De texto con formato (negritas, saltos de línea, etc.)
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageBorders;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STPageBorderOffset;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTBorder;

import com.fasterxml.jackson.databind.ObjectMapper;   //Lee el archivo ficheroJSON.json y lo transforma en tu array Diapositiva[]


public class BorradorNovela implements ActionListener
{
    //0) DECLARACION DE TITULOS DE GRUPOS BOTONERAS Y SNIPPER SELECTOR DE DIAPOSITIVA
	    //0.1) BORRADOR UNA PAGINA y BORRADOR VARIAS PAGINAS
			private JLabel nombreSector,novelaCompletaBorrador;
		    private JButton aceptar,volver;
		    private JSpinner selectorPagina, selectorPagina2;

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
	    File fichero = selectorURL();
	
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
		            boolean semaforo=false;
		            
		            for (XSLFShape shape : slide.getShapes()) 
		            {
	            	    Rectangle2D area = shape.getAnchor();  //Definimos el ancho de la caja texto detectada
		            	if (shape instanceof XSLFTextShape textShape) 
		            	{
		            	    Placeholder tipo = textShape.getTextType();
		            	    if (tipo == Placeholder.TITLE || tipo == Placeholder.CENTERED_TITLE){continue;}
		            	    if(shape instanceof XSLFTextShape txt && area.getX()>600 && area.getY()<150)
		            	    {
		            	        comentario=txt.getText();   //Recogemos el contenido del texto de la figura
		            	        semaforo=true;
		            	    }
		            	    String texto = textShape.getText();
	
		            	    if (texto != null && !texto.isBlank() && !semaforo) {
		            	        cuerpo.append(texto).append("\n");
		            	        semaforo=false;
		            	    }
		            	}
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
	public File selectorURL()
	{
		//1) SE DECLARA EL SELECTOR DE FICHERO
	    JFileChooser chooser = new JFileChooser();
	    
	    //2) SE INVOCA UNA VENTANA DEL NAVEGADOR PARA ELEGIR UNA RUTA
	    int resultado = chooser.showOpenDialog(null);

	    //3) SE APRUEBA QUE LA SELECCION REALIZADA COINCIDA CON EL FORMATO POWER POINT
	    if (resultado == JFileChooser.APPROVE_OPTION) {
	        return chooser.getSelectedFile();  //DEVUELVE LA RUTA GENERADA POR EL USUARIO
	    }
	    return null;
	}
	
	//METODO PARA CREAR, EDITAR, ACTUALIZAR Y GUARDAR LA INFORMACION EN UN FICHERO JSON
	public void crearJSON(File fichero) throws IOException
	{
		// CREACION FICHERO JSON
		apuntador=new FileWriter(fichero.getParent().toString()+File.separator +"ficheroJSON.json");
		apuntador.write("{\"diapositivas\":[");
	}

	public void escribirJSON(InformacionDiapositivas diapositiva,boolean ultimaDiapositiva) throws IOException 
	{
	    apuntador.write(mapper.writeValueAsString(diapositiva));
	    if (!ultimaDiapositiva) 
	    {
	        apuntador.write(",\n");
	    }
	}

	public void cerrarJSON() throws IOException
	{
		apuntador.write("]}");
		apuntador.close();
	}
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
		     switch(selectorOpcion)
		     {
		     	case 1:
		     	{
		     		//ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE COINCIDEN
		     		wordSalida = new File(jsonSalida.getParent(), "Novela COMETIDO4321 - Diapositiva "+diapositivaInicial+".docx");		
		     		break;
		     	}
		     	case 2:
		     	{
			    	//ATENCION, COMO SON VARIAS DIAPOSITIVAS, EL VALOR INICIAL ES 1 Y EL FINAL ES EL ELEGIDO
		     		wordSalida = new File(jsonSalida.getParent(), "Novela COMETIDO4321 - Diapositivas "+diapositivaInicial+"-"+diapositivaFinal+".docx");		
		     		break;
		     	}
		     	case 3:
		     	{
			        //ATENCION, COMO ES UN INTERVALO DE PAGINAS SE TENDRAN UN VALOR INICIAL Y FINAL
		     		wordSalida = new File(jsonSalida.getParent(), "Novela COMETIDO4321 - Diapositivas "+diapositivaInicial+"-"+diapositivaFinal+".docx");		
		     		break;
		     	}
		     	case 4:
		     	{
		     		//ATENCION, EXTRACCOIN 
		     		wordSalida = new File(jsonSalida.getParent(), "Novela COMETIDO4321 - Diapositivas "+diapositivaInicial+"-"+diapositivaFinal+".docx");		
		     		break;
		     	}
		     	default:
		     	{
		     		//No hace nada
		     	}
		     }
	     //5) CREAR EL DOCUMENTO DE WORD EN MEMORIA Y ESCRIBIRLO EN DISCO
	       XWPFDocument documentoWORD = new XWPFDocument();

	        //5.1) CREA EL PARRAFO
	        XWPFParagraph parrafo = documentoWORD.createParagraph();
	        parrafo.setAlignment(ParagraphAlignment.CENTER);

	        //5.2) CREA EL TEXTO
	        XWPFRun texto = parrafo.createRun();

	        texto.setText("DOCUMENTO PERSONALIZADO");
	        texto.setBold(true);
	        texto.setFontFamily("Calibri");
	        texto.setFontSize(18);
	        texto.setColor("5C0011");

	        //5.3) CREA BORDE DE PAGINA
	        	//5.3.1) DETECTA EL DOCUMENTO Y LOS BORDES DEL MISMO
		        CTSectPr sectPr = documentoWORD.getDocument().getBody().addNewSectPr();
	
		        CTPageBorders borders = sectPr.addNewPgBorders();
		        borders.setOffsetFrom(STPageBorderOffset.PAGE);
	
		        //5.3.2) ESTILOS A LOS BORDES
		        CTBorder top = borders.addNewTop();
		        top.setVal(STBorder.DOUBLE);
		        top.setSz(BigInteger.valueOf(36));
		        top.setSpace(BigInteger.valueOf(24)); // separación desde el borde
		        top.setColor("5C0011");
	
		        CTBorder bottom = borders.addNewBottom();
		        bottom.setVal(STBorder.DOUBLE);
		        bottom.setSz(BigInteger.valueOf(36));
		        bottom.setSpace(BigInteger.valueOf(24)); // separación desde el borde
		        bottom.setColor("5C0011");
	
		        CTBorder left = borders.addNewLeft();
		        left.setVal(STBorder.DOUBLE);
		        left.setSz(BigInteger.valueOf(36));
		        left.setSpace(BigInteger.valueOf(24)); // separación desde el borde
		        left.setColor("5C0011");
	
		        CTBorder right = borders.addNewRight();
		        right.setVal(STBorder.DOUBLE);
		        right.setSz(BigInteger.valueOf(36));
		        right.setSpace(BigInteger.valueOf(24)); // separación desde el borde
		        right.setColor("5C0011");
	        
	        //5.4) GUARDAR EL DOCUMENTO
	        FileOutputStream saldiaDocumento = new FileOutputStream(wordSalida);
	        documentoWORD.write(saldiaDocumento);

	        //5.5) CIERRA EL FileOutputStream y EL DOCUMENTO DE WORD
	        saldiaDocumento.close();
	        documentoWORD.close();
	        
	        //System.out.println("Fichero Word creado en: " + wordSalida.getAbsolutePath());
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
class DiapositivaIterante
{
    public int numeroDiapositiva;
    public String textoTitulo;
    public String textoCuerpo;
    public String textoPie;
    public String textoFigura;
    
    public DiapositivaIterante()
    {
    	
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
