package Sfer4DCorporation_DisenioNovela;

import javax.swing.JOptionPane;

//ADICIONAR
//0) METER TODO EL CODIGO ANTERIOR PARA EL BORRADOR PERO AÑADIR LO SIGUIENTE:
//1) UNA PAGINA NUEVA EN BLANCO POR CADA SECCION NUEVA QUE CONTENGA UN CONJUNTO DE DIAPOSITIVAS
// 	 USANDO: parrafoSeccion.setStyle("Heading1"); o parrafoSeccion.setStyle("Título 1");
//2) PROGRAMAR UNA Apache POI puede insertar el campo TOC (Table Of Contents), pero 
//	 no puede actualizarlo visualmente como hace Word. El índice se generará cuando 
//	 el usuario abra el DOCX en Word y pulse "Actualizar campos" o si Word está 
//	 configurado para actualizarlos automáticamente.


public class DisenioNovelaUnaPagina 
{
	public DisenioNovelaUnaPagina()
	{
		
	}
	public void selectorDisenio(int selector)
	{
		switch(selector)
		{
			case 1:
			{
		        JOptionPane.showMessageDialog(null,"Ha seleccionado DISENIO UNA PAGINA ");
				break;
			}
			case 2:
			{
		        JOptionPane.showMessageDialog(null,"Ha seleccionado DISENIO INTERVALO PAGINAS ");
				break;
			}
			case 3:
			{
		        JOptionPane.showMessageDialog(null,"Ha seleccionado DISENIO NOVELA COMPLETA ");
				break;
			}
			case 4:
			{
		        JOptionPane.showMessageDialog(null,"Ha seleccionado DISENIO CRONOLOGIA NOVELA ");
				break;
			}	
			default:
			{
				break;
			}
		}
	}

}
