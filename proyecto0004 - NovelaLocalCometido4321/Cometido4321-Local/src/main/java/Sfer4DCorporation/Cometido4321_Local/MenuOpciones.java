package Sfer4DCorporation.Cometido4321_Local;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.Serializable;
import java.nio.file.Path;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import Sfer4DCorporation_BorradorNovela.*;   //IMPORTACIONES DE PAQUETES PROPIOS DEL PROYECTO
import Sfer4DCorporation_DisenioNovela.*;

class MenuOpciones 
{
	CuadroOpciones base= new CuadroOpciones();
}

class CuadroOpciones extends JFrame implements Serializable 
{
    private static final long serialVersionUID = 1L;	
	public CuadroOpciones()
	{
		setBounds(280,80,720,550);
		setTitle("BIENVENIDO AL EDITOR NOVELA");
		setIconImage(new ImageIcon("ficherosUtilizados/icono.png").getImage());
		setResizable(false);
		PanelHallNovela almacen = new PanelHallNovela("ficherosUtilizados/cometido4321.jpeg", 50,this);
		add(almacen);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setVisible(true);
	}
}

class PanelHallNovela extends JPanel implements ActionListener, Serializable 
{
    private static final long serialVersionUID = 1L;
	//1) DECLARACION DE ELEMENTOS USADOS EN LA INTERFAZ
	private BufferedImage imagen;
    private float alfaImagen = 1.0f; // opaco por defecto
    
    //2) DECLARACION DE TITULOS DE GRUPOS BOTONERAS
    private JLabel escritoBorrador,escritoNovela,escritoCronologia;
    
    //2) DECLARACION DE BOTONES
    private JButton borradorUnaPagina, borradorVariasPaginas, borradorIntervaloPaginas, borradorPaginasCompletas;   //caso borrador novela
    private JButton novelaUnaPagina, novelaIntervaloPaginas, novelaCompleta;  //caso novela terminada
    private JButton cronologia;     //Para el caso de sacar una cronologia
    
    //3) DECLARACION DE LAS INTERFACES SECUNDARIAS DE LOS MENUS SECUNDARIOS PARA TRATAR VISIBILIDAD INTERFACES
    private BorradorNovela paginaBorrador;
    private DisenioNovelaFinal disenio;
    
	public PanelHallNovela(String ruta,int transparencia,JFrame tableroBase)
	{
	    //1) TRATAMIENTO DE FONDO LAMINA /////////////////////
        try {
            if (ruta.startsWith("http")) {
                // URL remota
            	Path path = Path.of(ruta);
            	this.imagen = ImageIO.read(path.toFile());
            }
            else if (ruta.startsWith("file:/")) {
                // URL local absoluta
            	Path path = Path.of(ruta);
            	this.imagen = ImageIO.read(path.toFile());
            }
            else {
               // Ruta local normal (MI CASO)
                File archivo = new File(ruta);
                this.imagen = ImageIO.read(archivo);
            }
            // transparencia de 0 a 100 → alpha de 0.0 a 1.0
            this.alfaImagen = Math.max(0, Math.min(100, transparencia)) / 100f;
        } catch (Exception e) {
            e.printStackTrace();
        }	
	    //2) ESTETICA DE CAJAS-TITULOS-DESPLEGABLES-FECHAS
			setLayout(null);  //Para que respeten el setBounds
		
		//3) COLOCACION DE JLABELS DE LAS BOTONERAS
			escritoBorrador = new JLabel("MENU DE OPCIONES - BORRADOR NOVELA");
			escritoBorrador.setFont(new Font("Segoe UI", Font.BOLD, 15));
			escritoBorrador.setForeground(new Color(102, 0, 51));
			escritoBorrador.setBounds(30, 30, 450, 30);
		
			escritoNovela = new JLabel("MENU DE OPCIONES - EDICION NOVELA");
			escritoNovela.setFont(new Font("Segoe UI", Font.BOLD, 15));
			escritoNovela.setForeground(new Color(102, 0, 51));
			escritoNovela.setBounds(30, 235, 450, 30);
			
			escritoCronologia = new JLabel("MENU DE OPCIONES - CRONOLOGÍA NOVELA");
			escritoCronologia.setFont(new Font("Segoe UI", Font.BOLD, 15));
			escritoCronologia.setForeground(new Color(102, 0, 51));
			escritoCronologia.setBounds(30, 400, 450, 30);
		
			add(escritoBorrador);
			add(escritoNovela);
			add(escritoCronologia);
			
		//4) COLOCACION DE BOTONES DECLARADOS
			borradorUnaPagina= new JButton("Borrador - Selección de una página");
		    borradorVariasPaginas=new JButton("Borrador - Seleccion de varias páginas");        //caso borrador novela
		    borradorIntervaloPaginas=new JButton("Borrador - Selección intervalo de páginas");  //Caso de intervalo de paginas
		    borradorPaginasCompletas=new JButton("Borrador - Seleccion de novela completa");    //Caso de todas las paginas del fichero
		    
		    novelaUnaPagina= new JButton("Novela - Seleccion de una página");   //Novela completa en PDF
		    novelaIntervaloPaginas= new JButton("Novela - Selección de intervalo de páginas");    //Novela seleccion de paginas en PDF
		    novelaCompleta=new JButton("Novela - Selección de Novela Completa");  //caso novela terminada intervalo paginas en PDF
		    cronologia= new JButton("Sacar cronología de la Novela");     //Para el caso de sacar una cronologia en PDF de la novela
		    
		    borradorUnaPagina.setBounds(30, 75, 300, 25);
		    borradorVariasPaginas.setBounds(30, 115, 300, 25);
		    borradorIntervaloPaginas.setBounds(30, 155, 300, 25);
		    borradorPaginasCompletas.setBounds(30,195,300,25);
		    
		    novelaUnaPagina.setBounds(30, 280, 300, 25);
		    novelaIntervaloPaginas.setBounds(30, 320, 300, 25);
		    novelaCompleta.setBounds(30, 360, 300, 25);
		    
		    cronologia.setBounds(30, 445, 300, 25);
		    	    
		    add(borradorUnaPagina);
		    add(borradorVariasPaginas);
		    add(borradorIntervaloPaginas);
		    add(borradorPaginasCompletas);
		    add(novelaUnaPagina);
		    add(novelaIntervaloPaginas);
		    add(novelaCompleta);
		    add(cronologia);
	    
		//5) DECLARACION DE LOS ADD EVENTLISTENERS
		    borradorUnaPagina.addActionListener(this);
		    borradorVariasPaginas.addActionListener(this);
		    borradorIntervaloPaginas.addActionListener(this);
		    borradorPaginasCompletas.addActionListener(this);
		    
		    novelaUnaPagina.addActionListener(this);
		    novelaIntervaloPaginas.addActionListener(this);
		    novelaCompleta.addActionListener(this);
		    
		    cronologia.addActionListener(this);
	}
	public void habilitadorMenu(boolean activador)
	{
	    borradorUnaPagina.setEnabled(activador);
	    borradorVariasPaginas.setEnabled(activador);
	    borradorIntervaloPaginas.setEnabled(activador);
	    borradorPaginasCompletas.setEnabled(activador);
	    
	    novelaUnaPagina.setEnabled(activador);
	    novelaIntervaloPaginas.setEnabled(activador);
	    novelaCompleta.setEnabled(activador);
	    
	    cronologia.setEnabled(activador);
	}
	
    @Override
    protected void paintComponent(Graphics g) 
    {
        super.paintComponent(g);
        if (this.imagen != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, this.alfaImagen));
            g2.drawImage(imagen, 0, 0, getWidth(), getHeight(), this);
            g2.dispose();
        }
    }
	public void actionPerformed(ActionEvent e) 
	{
		if(e.getSource()==borradorUnaPagina)
		{	
		//1) Accionamiento de BORRADOR sacar UNA SOLA PÁGINA
		//PINTAJE DE LOS MENUS SECUNDARIOS
		    //1.1.) BORRADOR SOLO UNA PAGINA
			this.habilitadorMenu(false);  //DESHABILITA EL MENU PRINCIPAL HASTA TERMINAR EL PROCESO
			this.paginaBorrador= new BorradorNovela(this,1);
			this.paginaBorrador.desactivarInterfazBorradorNovela();
	        this.paginaBorrador.activarInterfazBorradorNovela(1);  //Con numero 1 para identificar BORRADOR y UNA PAGINA
		}
		if(e.getSource()==borradorVariasPaginas)
		{
		//2) Accionamiento de BORRADOR sacar VARIAS PAGINAS
		//PINTAJE DE LOS MENUS SECUNDARIOS
		    //2.1.) BORRADOR SOLO UNA PAGINA
			this.habilitadorMenu(false);  //DESHABILITA EL MENU PRINCIPAL HASTA TERMINAR EL PROCESO
			this.paginaBorrador= new BorradorNovela(this,2);
			this.paginaBorrador.desactivarInterfazBorradorNovela();
	        this.paginaBorrador.activarInterfazBorradorNovela(2);  //Con numero 2 para identificar BORRADOR y VARIAS PAGINA
		}
		// 3) Accionamiento de BORRADOR sacar INTERVALO DE PAGINAS
		if(e.getSource()==borradorIntervaloPaginas)
		{
		//3) Accionamiento de BORRADOR sacar INTERVALO DE PAGINAS
		//PINTAJE DE LOS MENUS SECUNDARIOS
		    //3.1.) BORRADOR INTERVALO DE PAGINAS
			this.habilitadorMenu(false);  //DESHABILITA EL MENU PRINCIPAL HASTA TERMINAR EL PROCESO
			this.paginaBorrador= new BorradorNovela(this,3);
			this.paginaBorrador.desactivarInterfazBorradorNovela();
	        this.paginaBorrador.activarInterfazBorradorNovela(3);  //Con numero 3 para identificar BORRADOR e INTERVALO DE PAGINA
			}
		// 4) Accionamiento de BORRADOR sacar NOVELA COMPLETA
		if(e.getSource()==borradorPaginasCompletas)
		{
		//4) Accionamiento de BORRADOR sacar NOVELA COMPLETA
			this.habilitadorMenu(false);  //DESHABILITA EL MENU PRINCIPAL HASTA TERMINAR EL PROCESO
			this.paginaBorrador= new BorradorNovela(this,4);
			this.paginaBorrador.desactivarInterfazBorradorNovela();
        	this.paginaBorrador.activarInterfazBorradorNovela(4);  //Con numero 4 para identificar BORRADOR NOVELA COMPLETA
		}
		// 5) Accionamiento de NOVELA sacar UNA SOLA PÁGINA
		if(e.getSource()==novelaUnaPagina)
		{
		//5) Accionamiento de DISENIO sacar UNA SOLA PÁGINA
			this.habilitadorMenu(false);  //DESHABILITA EL MENU PRINCIPAL HASTA TERMINAR EL PROCESO
			this.setDisenio(new DisenioNovelaFinal(this,1));
		}
		// 6) Accionamiento de INTERVALO DE VARIAS PAGINAS
		if(e.getSource()==novelaIntervaloPaginas)
		{
		//6) Accionamiento de DISENIO sacar INTERVALO PÁGINAS
			this.habilitadorMenu(false);  //DESHABILITA EL MENU PRINCIPAL HASTA TERMINAR EL PROCESO
			this.setDisenio(new DisenioNovelaFinal(this,2));
		}
		// 7) Accionamiento de NOVELA COMPLETA
		if(e.getSource()==novelaCompleta)
		{
		//7) Accionamiento de DISENIO sacar NOVELA COMPLETA
			this.habilitadorMenu(false);  //DESHABILITA EL MENU PRINCIPAL HASTA TERMINAR EL PROCESO
			this.setDisenio(new DisenioNovelaFinal(this,3));
		}
		// 8) Accionamiento de CRONOLOGIA DE LA NOVELA
		if(e.getSource()==cronologia)
		{
		//8) Accionamiento de DISENIO sacar CRONOLOGIA
			this.habilitadorMenu(false);  //DESHABILITA EL MENU PRINCIPAL HASTA TERMINAR EL PROCESO
			this.setDisenio(new DisenioNovelaFinal(this,4));
		}
	}
	public DisenioNovelaFinal getDisenio() 
	{
		return disenio;
	}
	public void setDisenio(DisenioNovelaFinal disenio) 
	{
		this.disenio = disenio;
	}
}


