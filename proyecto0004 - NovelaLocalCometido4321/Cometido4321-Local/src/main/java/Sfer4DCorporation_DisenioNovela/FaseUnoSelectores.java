package Sfer4DCorporation_DisenioNovela;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import Sfer4DCorporation_CronologiaNovela.Cronologia;

public class FaseUnoSelectores implements ActionListener
{
	//0) DECLARACION DE TITULOS DE GRUPOS BOTONERAS Y SNIPPER SELECTOR DE DIAPOSITIVA
	  //0.1) BORRADOR UNA PAGINA y BORRADOR VARIAS PAGINAS
		private JLabel nombreSectorND,novelaCompletaDisenioND,novelaCronologiaDisenioND;
		private JButton aceptarND,volverND;
		private JSpinner selectorPaginaND, selectorPagina2ND;
	    private JComboBox<String> selectCronologia = new JComboBox<>();

    //1) DECLARACION DEL JPANEL TABLERO
    private JPanel PanelHallNovela;
	
	//2) VARIABLE SELECTOR DE LLEGADA
	private int selector;
	
	//3) DECALRACION DEL MENU PARA LAS ACTIVACIONES Y DESACTIVACIONES
	FaseDosActivadoresMenus pulsador= new FaseDosActivadoresMenus();

	//4) DECLARACION DE LA EXTRACCION DE LA INFORMACION
	FaseTresFicheroJSON datosInformacion = new FaseTresFicheroJSON();
	
	//3) CONSTRUCTOR DE LA ACTUAL CLASE
	public FaseUnoSelectores()
	{
		
	}
	public void selectorOpcionNovela(JPanel PanelHallNovela,int selector)
	{
		//4) COLOCACION DE ELEMENTOS DEL SELECTOR BORRADOR-UNA SOLA PAGINA
		  //4.1) COLOCACION DEL TITULO DE PRESENTACION
		this.setSelector(selector);  //GUARDAR EL VALOR DEL SELECTOR
			switch(selector)
			{
				case 1:
				{
					nombreSectorND = new JLabel("SECTOR UNA PÁGINA");
					break;
				}
				case 2:
				{
					nombreSectorND = new JLabel("SECTOR INTERVALO PAGINAS");
					break;
				}
				case 3:
				{
					nombreSectorND = new JLabel("SECTOR DISEÑO NOVELA COMPLETA");
					break;
				}
				case 4:
				{
					nombreSectorND= new JLabel("SECTOR GENERAR LA CRONOLOGÍA");
					break;
				}
				default:
				{
					// Selector desconocido: igualmente hace falta un título para no llamar a setFont sobre null
					nombreSectorND = new JLabel("SECTOR DISEÑO");
					break;
				}
			}
		//COLOCACION DE LOS SUBMENUS
		nombreSectorND.setFont(new Font("Segoe UI", Font.BOLD, 15));
		nombreSectorND.setForeground(new Color(3, 66, 21));
		nombreSectorND.setBounds(400, 60, 300, 20);
			//SI EL SELECTOR ES EL 4 PARA GENERAR LA CRONOLOGIA CAMBIA COLOR
			if(selector==4)
			{
				//SOLO PARA EL CASO DE LA CRONOLOGIA
				nombreSectorND.setForeground(new Color(6, 3, 95));
			}
		PanelHallNovela.add(nombreSectorND);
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
	    	selectorPaginaND = new JSpinner(modelo);
	    	selectorPaginaND.setBounds(470, 100, 100, 20);
	    	PanelHallNovela.add(selectorPaginaND);
    	
	    	//JSPINNER 2
	    	selectorPagina2ND = new JSpinner(modelo2);
	    	selectorPagina2ND.setBounds(470, 100, 100, 20);
	    	PanelHallNovela.add(selectorPagina2ND);
    		
	    	// 2. Escuchamos los cambios en el primer spinner
	    	selectorPaginaND.addChangeListener(e -> {
	    	    int valor1 = (int) selectorPaginaND.getValue();
	    	    int nuevoMinimo = valor1 + 1;

	    	    // Actualizamos el límite mínimo del segundo spinner
	    	    modelo2.setMinimum(nuevoMinimo);

	    	    // Si el valor actual del segundo spinner quedó por debajo del nuevo mínimo, lo ajustamos
	    	    if ((int) selectorPagina2ND.getValue() < nuevoMinimo) {
	    	    	selectorPagina2ND.setValue(nuevoMinimo);
	    	    }
	    	});
	    	
	    	aceptarND= new JButton("ACEPTAR");
	    	aceptarND.setBounds(410, 150, 100, 20);
	    	PanelHallNovela.add(aceptarND);
	    	aceptarND.addActionListener(this);
	    	
	    	volverND= new JButton("VOLVER");
	    	volverND.setBounds(530, 150, 100, 20);
	    	PanelHallNovela.add(volverND);
	    	volverND.addActionListener(this);
    	
	    	novelaCompletaDisenioND= new JLabel("CREAR NOVELA COMPLETA");
	    	novelaCompletaDisenioND.setFont(new Font("Segoe UI", Font.BOLD, 15));
	    	novelaCompletaDisenioND.setForeground(new Color(3, 66, 21));
	    	novelaCompletaDisenioND.setBounds(405, 100, 300, 20);
			PanelHallNovela.add(novelaCompletaDisenioND);
			
	    	novelaCronologiaDisenioND= new JLabel("CREAR CRONOLOGIA COMPLETA");
	    	novelaCronologiaDisenioND.setFont(new Font("Segoe UI", Font.BOLD, 15));
	    	novelaCronologiaDisenioND.setForeground(new Color(6, 3, 95));
	    	novelaCronologiaDisenioND.setBounds(405, 100, 300, 20);
			PanelHallNovela.add(novelaCronologiaDisenioND);
	    	
			//SELECTOR DE LA CRONOLOGIA
			selectCronologia.addItem("ID + TITULOS + FECHAS");
			selectCronologia.addItem("ID + FECHAS + ARGUMENTO");
			selectCronologia.addItem("ID + TITULOS + FECHAS + ARGUMENTO");
			selectCronologia.setFont(new Font("Segoe UI", Font.BOLD, 12));
			selectCronologia.setForeground(new Color(6, 3, 95));
			selectCronologia.setBounds(400, 145, 270, 20);
			PanelHallNovela.add(selectCronologia);
			
    	//4.3) REFRESCA EL JPANEL PARA QUE APAREZCAN LOS COMPONENTES AÑADIDOS, COMO SI SE ACTUALIZARA
	    	PanelHallNovela.revalidate();
	    	PanelHallNovela.repaint();
	    
	    //4.4) SE GUARDA EL JPANEL PARA EL POSTERIOR USO
	    	this.setPanelHallNovela(PanelHallNovela);
	    	
		//4.5) ACTIVAR EL ELEMENTO QUE CORRESPONDE QUE ES EL INDICADO DE LAS OPCIONES OFRECIDAS EN EL MENU
		pulsador.activarInterfazDisenioNovela(
				selector,
				nombreSectorND,
				selectorPaginaND,
				selectorPagina2ND, 
				aceptarND, 
				volverND,
				novelaCompletaDisenioND,
				novelaCronologiaDisenioND,
				selectCronologia,
				PanelHallNovela
				);
	}
	@Override
	public void actionPerformed(ActionEvent e) 
	{
		// TODO Auto-generated method stub
		if(e.getSource()==aceptarND)
		{
			this.aceptarND.setEnabled(false);   //DESHABILITAR EL BOTÓN DE ACEPTAR HASTA HABER ACCIONADO EL BOTON DE VOLVER
			switch(this.getSelector())
			{
				case 1:
				{
					//ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE COINCIDEN
					  //ATENCION, COMO ES UNA SOLA PAGINA, TANTO EL VALOR INICIAL COMO EL FINAL COINCIDEN
					this.datosInformacion.informacionExtraida(this.getPanelHallNovela(),(Integer) selectorPaginaND.getValue(), (Integer) selectorPaginaND.getValue(),1,null);
					break;
				}
				case 2:
				{
				    //ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE SON DISTINTAS
				       //ATENCION, COMO ES UN INTERVALO DE PAGINAS SE TENDRAN UN VALOR INICIAL Y FINAL
					this.datosInformacion.informacionExtraida(this.getPanelHallNovela(),(Integer) selectorPaginaND.getValue(),(Integer) selectorPagina2ND.getValue(),2,null);
					break;
				}
				case 3:
				{
					//ACTUALIZACION DE DATOS DE DIAPOSITIVA INICIAL Y FINAL QUE COINCIDEN
				       //ATENCION, COMO ES UN INTERVALO DE PAGINAS SE TENDRAN UN VALOR INICIAL Y FINAL
					this.datosInformacion.informacionExtraida(this.getPanelHallNovela(),0,0,3,null);   //SI ES NULO AMBOS VALORES HACE QUE GENERE TODA LA NOVELA COMPLETA
					break;
				}
				case 4:
				{
					//DESPLIEGUE HACIA LA CARGA DE LOS METODOS DEL PAQUETE DE CRONOLOGIA
					new Cronologia(this.getPanelHallNovela(),0,0,4,selectCronologia);
					break;
				}
				default:
				{
					//NO HACE NADA PORQUE NO EXISTE ESA OPCION
					break;
				}
			}
		}
		if(e.getSource()==volverND)
		{
			this.aceptarND.setEnabled(true);   //HABILITANDO EL BOTÓN DE ACEPTAR HASTA TRAS ACCIONAR EL BOTON DE VOLVER
			pulsador.desactivarInterfazDisenioNovela(
					this.nombreSectorND,              //JLABEL del selector
					this.selectorPaginaND,            //JSPINNER para la pagina INICIAL
					this.selectorPagina2ND,           //JSPINNER para la pagina FINAL
					this.aceptarND,		              //JBUTTON para la aceptacion de la eleccion
					this.volverND,			          //JBUTTON para la cancelacion de la eleccion
					this.novelaCompletaDisenioND,     //JLABEL para la novela completa
					this.novelaCronologiaDisenioND,   //JLABEL para la cronologia de la novela
					this.selectCronologia,			  //JCOMBOBOX para el selector de la CRONOLOGIA	
					this.PanelHallNovela			//JPANEL para el cuadro del menu
					);  //Para los cuatro casos es igual la desactivacion por eso se redujo aun solo metodo invocado
			for(Component c : this.PanelHallNovela.getComponents())
			{
			    if(c instanceof JButton)
			    {
			        c.setEnabled(true);
			    }
			}
		}
	}
	public int getSelector() 
	{
		return selector;
	}
	public void setSelector(int selector) 
	{
		this.selector = selector;
	}
	public JPanel getPanelHallNovela() {
		return PanelHallNovela;
	}
	public void setPanelHallNovela(JPanel panelHallNovela) 
	{
		PanelHallNovela = panelHallNovela;
	}
    public JLabel getNombreSectorND() {
		return nombreSectorND;
	}
	public void setNombreSectorND(JLabel nombreSectorND) {
		this.nombreSectorND = nombreSectorND;
	}
	// Entrega a la fase del JSON la misma lectura de RAM que construyó DisenioNovelaFinal
	public void asignarLecturaRAM(FaseCuatroLecturaRAM lecturaRAM)
	{
		this.datosInformacion.setCargaDatos(lecturaRAM);
	}
	public JComboBox<String> getSelectCronologia() {
		return selectCronologia;
	}
	public void setSelectCronologia(JComboBox<String> selectCronologia) {
		this.selectCronologia = selectCronologia;
	}
}
