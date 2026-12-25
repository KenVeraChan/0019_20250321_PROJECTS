package Sfer4DCorporation_DisenioNovela;

import java.awt.Component;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;

public class FaseDosActivadoresMenus {

	private int semaforoBorrador;
	
	public FaseDosActivadoresMenus()
	{
		
	}
	public void desactivarInterfazDisenioNovela(
			JLabel nombreSector, 
			JSpinner selectorPagina, 
			JSpinner selectorPagina2, 
			JButton aceptar, 
			JButton volver,
			JLabel novelaCompletaDisenio,
			JLabel novelaCronologiaDisenio,
			JComboBox<String> selectCronologia,
			JPanel PanelHallNovela
			)
	{
	    //1) DESACTIVACION DE BOTONES DEL SUBMENU BORRADOR UNA PAGINA
	    nombreSector.setVisible(false);
	    
	    //2) DECLARACION DE SNIPPER SELECTOR DE DIAPOSITIVA
	    selectorPagina.setVisible(false);
		selectorPagina2.setVisible(false);
   
		//3) DECLARACION DE BOTONES IMPLICADOS
	    aceptar.setVisible(false);
	    volver.setVisible(false);
	    novelaCompletaDisenio.setVisible(false);
	    novelaCronologiaDisenio.setVisible(false);
	    
	    //4) DECLARACION DE JLABELS QUE SE DESACTIVARAON
		for(Component componente : PanelHallNovela.getComponents())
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
		
		//5) DECLARACION DEL JCOMBOBOX QUE SE DESACTIVARAN
		selectCronologia.setVisible(false);
	}
	public void activarInterfazDisenioNovela(
		int selector,
		JLabel nombreSector,
		JSpinner selectorPagina,
		JSpinner selectorPagina2, 
		JButton aceptar, 
		JButton volver,
		JLabel novelaCompletaDisenio,
		JLabel novelaCronologiaDisenio,
		JComboBox<String> selectCronologia,
		JPanel PanelHallNovela
		)
	{
		//0) ELEMENTOS QUE SE INVOCAN EN COMUN
			//BORRADOR DE UNA SOLA PAGINA
			//BORRADOR DE VARIAS PAGINAS
			//BORRADOR DE INTERVALO DE PAGINAS
			//BORRADOR DE NOVELA COMPLETA
	    //DECLARACION DE TITULOS DE GRUPOS BOTONERAS
	    nombreSector.setVisible(true);
	       
	    //DECLARACION DE BOTONES IMPLICADOS
	    aceptar.setVisible(true);
	    volver.setVisible(true);
	    
		switch(selector)
		{
			case 1:
			{
				//BORRADOR DE UNA SOLA PAGINA y BORRADOR DE VARIAS PAGINAS
			    //DECLARACION DE SNIPPER SELECTOR DE DIAPOSITIVA
				selectorPagina.setVisible(true);
				novelaCompletaDisenio.setVisible(false);
				novelaCronologiaDisenio.setVisible(false);
				selectCronologia.setVisible(false);
				break;
			}
			case 2:
			{
				//NOVELA DE VARIAS PAGINAS: ADICIONALMENTE POSICIONA LOS SELECTORES
		    	//MODIFICAMOS LA COLOCACION DE ESTOS DOS SPINNERS PARRA QUE QUEDE ORGANIZADO
				selectorPagina.setBounds(405, 100, 100, 20);
		    	selectorPagina2.setBounds(535, 100, 100, 20);
		    	
		    	//SE HACEN VISIBLES LOS DOS SPINNERS PRIMERO Y SEGUNDO INVOCADOS
		    	selectorPagina.setVisible(true);
			    selectorPagina2.setVisible(true);
				novelaCompletaDisenio.setVisible(false);
				novelaCronologiaDisenio.setVisible(false);
				selectCronologia.setVisible(false);
				break;
			}
			case 3:
			{
				//BORRADOR DE NOVELA COMPLETA
		    	selectorPagina.setVisible(false);
			    selectorPagina2.setVisible(false);
				novelaCompletaDisenio.setVisible(true);
				novelaCronologiaDisenio.setVisible(false);
				selectCronologia.setVisible(false);
				break;
			}
			case 4:
			{
				// La cronología no elige páginas ni confirma la novela completa
		    	selectorPagina.setVisible(false);
			    selectorPagina2.setVisible(false);
				novelaCompletaDisenio.setVisible(false);
				novelaCronologiaDisenio.setVisible(true);
				selectCronologia.setVisible(true);

		    	aceptar.setBounds(410, 190, 100, 20);
		    	volver.setBounds(530, 190, 100, 20);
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
	public int getSemaforoBorrador()
	{
		return this.semaforoBorrador;
	}
	public void setSemaforoBorrador(int semaforoBorrador)
	{
		this.semaforoBorrador=semaforoBorrador;
	}
}
