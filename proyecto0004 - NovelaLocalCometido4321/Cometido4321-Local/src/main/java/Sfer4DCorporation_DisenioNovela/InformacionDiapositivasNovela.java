package Sfer4DCorporation_DisenioNovela;

public class InformacionDiapositivasNovela 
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
