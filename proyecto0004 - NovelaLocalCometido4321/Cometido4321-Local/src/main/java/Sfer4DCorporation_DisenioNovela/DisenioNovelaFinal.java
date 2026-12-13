package Sfer4DCorporation_DisenioNovela;

import javax.swing.JPanel;

public class DisenioNovelaFinal 
{
	public DisenioNovelaFinal(JPanel PanelHallNovela,int selector)
	{
		//1) INVOCACION DEL SELECTOR Y EXPOSICION DE SUBMENU
		FaseUnoSelectores selectores= new FaseUnoSelectores();
		selectores.selectorOpcionNovela(PanelHallNovela, selector);	

		//2) La lectura de RAM usa el panel y el título ya creados.
		//   Si la extracción usara otra instancia vacía, mostrarRAM añadiría un componente nulo y se cortaría antes del JSON y del Word.
		FaseCuatroLecturaRAM lecturaRAM= new FaseCuatroLecturaRAM(PanelHallNovela,selectores.getNombreSectorND());
		selectores.asignarLecturaRAM(lecturaRAM);
	}
}
