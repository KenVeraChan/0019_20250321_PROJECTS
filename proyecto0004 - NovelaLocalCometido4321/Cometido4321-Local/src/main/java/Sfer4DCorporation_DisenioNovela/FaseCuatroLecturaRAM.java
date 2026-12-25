package Sfer4DCorporation_DisenioNovela;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class FaseCuatroLecturaRAM 
{
	//ENTEROS PARA LA DIAPOSITIVA INICIAL Y FINAL
	private int diapositivaInicial,diapositivaFinal;
	
	//CONSUMO DE MEMORIA RAM Y DISCO
	private JLabel mensajeDinamico,usadaRAM,libreRAM,reservadaRAM,mensajeDiapositivas;
	
    //DECLARACION DEL JPANEL TABLERO
    private JPanel PanelHallNovela;
    private JLabel nombreSectorND;
    
    public FaseCuatroLecturaRAM()
    {
    	
    }
	public FaseCuatroLecturaRAM(JPanel PanelHallNovela, JLabel nombreSectorND)
	{
		this.PanelHallNovela=PanelHallNovela;
		this.setNombreSectorND(nombreSectorND);
		this.setPanelHallNovela(PanelHallNovela);  //SE GUARDA EL VALOR DEL JPANEL
	}
	//METODO PARA MOSTRAR EL TRATAMIENTO DE LA MEMORIA INTERNA Y LA RAM
	@SuppressWarnings("unused")
	public void mostrarRAM(JPanel PanelHallNovela, String mensaje,int sincronizado, int opcionSeleccionada)
	{
		//SE DEFINE LA DETECCION DEL TIPO DE SELECCION REALIZADA
		int descensoAdicional=0;
		if(opcionSeleccionada==4)
		{
			descensoAdicional=40;
		}
		else
		{
			descensoAdicional=0;
		}
		
		JPanel panelMensajes=PanelHallNovela;
		// sincronizado 0 era "MAXIMA RAM JVM" y se ha retirado. Siguen 1, 2 y 3 tal como estaban.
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
			mensajeDinamico.setBounds(410, 160+20*sincronizado+descensoAdicional, 250, 20);
			mensajeDinamico.setName("estudioRAM");
			panelMensajes.add(mensajeDinamico);
			
			//MEMORIA RAM USADA: ANTES, DURANTE Y DESPUES DEL PROCESO
			usadaRAM= new JLabel("RAM usada: " + memoriaUsada + " MB");
			usadaRAM.setBounds(410, 160+40*sincronizado+descensoAdicional, 250, 20);
			usadaRAM.setName("estudioRAM");
			panelMensajes.add(usadaRAM);
			
			//MEMORIA RAM LIBRE: ANTES, DURANTE Y DESPUES DEL PROCESO
			libreRAM= new JLabel("RAM libre: " + memoriaLibre + " MB");
			libreRAM.setBounds(410, 160+60*sincronizado+descensoAdicional, 250, 20);
			libreRAM.setName("estudioRAM");
			panelMensajes.add(libreRAM);
			
			//MEMORIA RAM TOTAL: ANTES, DURANTE Y DESPUES DEL PROCESO
			reservadaRAM= new JLabel("RAM reservada JVM: " + memoriaTotal + " MB");
			reservadaRAM.setBounds(410, 160+80*sincronizado+descensoAdicional, 250, 20);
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
			mensajeDinamico.setBounds(410, 160+20+90*(sincronizado-1)+descensoAdicional, 250, 20);
			mensajeDinamico.setName("estudioRAM");
			panelMensajes.add(mensajeDinamico);
			
			//MEMORIA RAM USADA: ANTES, DURANTE Y DESPUES DEL PROCESO
			usadaRAM= new JLabel("RAM usada: " + memoriaUsada + " MB");
			usadaRAM.setBounds(410, 160+40+90*(sincronizado-1)+descensoAdicional, 250, 20);
			usadaRAM.setName("estudioRAM");
			panelMensajes.add(usadaRAM);
			
			//MEMORIA RAM LIBRE: ANTES, DURANTE Y DESPUES DEL PROCESO
			libreRAM= new JLabel("RAM libre: " + memoriaLibre + " MB");
			libreRAM.setBounds(410,160+60+90*(sincronizado-1)+descensoAdicional, 250, 20);
			libreRAM.setName("estudioRAM");
			panelMensajes.add(libreRAM);
			
			//MEMORIA RAM TOTAL: ANTES, DURANTE Y DESPUES DEL PROCESO
			reservadaRAM= new JLabel("RAM reservada JVM: " + memoriaTotal + " MB");
			reservadaRAM.setBounds(410,160+80+90*(sincronizado-1)+descensoAdicional, 250, 20);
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
			mensajeDinamico.setBounds(410, 160+20+90*(sincronizado-1)+descensoAdicional, 250, 20);
			mensajeDinamico.setName("estudioRAM");
			panelMensajes.add(mensajeDinamico);
			
			//MEMORIA RAM USADA: ANTES, DURANTE Y DESPUES DEL PROCESO
			usadaRAM= new JLabel("RAM usada: " + memoriaUsada + " MB");
			usadaRAM.setBounds(410, 160+40+90*(sincronizado-1)+descensoAdicional, 250, 20);
			usadaRAM.setName("estudioRAM");
			panelMensajes.add(usadaRAM);
			
			//MEMORIA RAM LIBRE: ANTES, DURANTE Y DESPUES DEL PROCESO
			libreRAM= new JLabel("RAM libre: " + memoriaLibre + " MB");
			libreRAM.setBounds(410,160+60+90*(sincronizado-1)+descensoAdicional, 250, 20);
			libreRAM.setName("estudioRAM");
			panelMensajes.add(libreRAM);
			
			//MEMORIA RAM TOTAL: ANTES, DURANTE Y DESPUES DEL PROCESO
			reservadaRAM= new JLabel("RAM reservada JVM: " + memoriaTotal + " MB");
			reservadaRAM.setBounds(410,160+80+90*(sincronizado-1)+descensoAdicional, 250, 20);
			reservadaRAM.setName("estudioRAM");
			panelMensajes.add(reservadaRAM);
			
			//DIAPOSITIVAS IMPLICADAS INICIO Y FINAL
			mensajeDiapositivas= new JLabel("INICIAL: "+(Integer)this.getDiapositivaInicial()+" FINAL: "+(Integer)this.getDiapositivaFinal());
			mensajeDiapositivas.setBounds(410, 160+100+90*(sincronizado-1)+descensoAdicional, 250, 20);
			mensajeDiapositivas.setName("estudioRAM");
			panelMensajes.add(mensajeDiapositivas);
			
	    	//REFRESCA EL JPANEL PARA QUE APAREZCAN LOS COMPONENTES AÑADIDOS, COMO SI SE ACTUALIZARA
	    	PanelHallNovela.revalidate();
	    	PanelHallNovela.repaint();
		}
	}
	public JPanel getPanelHallNovela() 
	{
		return PanelHallNovela;
	}
	public void setPanelHallNovela(JPanel panelHallNovela) 
	{
		PanelHallNovela = panelHallNovela;
	}
	public int getDiapositivaInicial() {
		return diapositivaInicial;
	}
	public void setDiapositivaInicial(int diapositivaInicial) {
		this.diapositivaInicial = diapositivaInicial;
	}
	public int getDiapositivaFinal() {
		return diapositivaFinal;
	}
	public void setDiapositivaFinal(int diapositivaFinal) {
		this.diapositivaFinal = diapositivaFinal;
	}
	public JLabel getNombreSectorND() 
	{
		return nombreSectorND;
	}
	public void setNombreSectorND(JLabel nombreSectorND) 
	{
		this.nombreSectorND = nombreSectorND;
	}
}
