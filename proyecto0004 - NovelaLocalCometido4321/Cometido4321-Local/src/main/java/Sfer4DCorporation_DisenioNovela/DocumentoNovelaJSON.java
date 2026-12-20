package Sfer4DCorporation_DisenioNovela;

import java.util.List;
import java.util.Map;

public class DocumentoNovelaJSON {
	private Map<String,Integer> secciones;
    private List<InformacionDiapositivasNovela> diapositivas;

    public DocumentoNovelaJSON()
    {

    }

    public DocumentoNovelaJSON(Map<String,Integer> secciones,List<InformacionDiapositivasNovela> diapositivas)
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

    public List<InformacionDiapositivasNovela> getDiapositivas()
    {
        return diapositivas;
    }

    public void setDiapositivas(List<InformacionDiapositivasNovela> diapositivas)
    {
        this.diapositivas = diapositivas;
    }
}
