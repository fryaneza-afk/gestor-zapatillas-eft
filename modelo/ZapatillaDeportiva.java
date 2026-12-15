package cl.duoc.zapatillas.modelo;

public class ZapatillaDeportiva extends Zapatilla {

    private String disciplina;
    private String amortiguacion;

    public ZapatillaDeportiva(String codigo, String marca, String modelo, int talla,
                              double precioBase, String estado, Proveedor proveedor,
                              String disciplina, String amortiguacion) {
        super(codigo, marca, modelo, talla, precioBase, estado, proveedor);
        this.disciplina = disciplina;
        this.amortiguacion = amortiguacion;
    }

    @Override
    public String getTipo() {
        return "DEPORTIVA";
    }

    @Override
    public double calcularPrecioFinal() {
        double recargo = 0.0;
        if ("Aire".equalsIgnoreCase(amortiguacion)) {
            recargo = 15000.0;
        } else if ("Gel".equalsIgnoreCase(amortiguacion)) {
            recargo = 10000.0;
        } else if ("Espuma EVA".equalsIgnoreCase(amortiguacion)) {
            recargo = 5000.0;
        }
        return getPrecioBase() + recargo;
    }

    public String getDisciplina() { return disciplina; }
    public void setDisciplina(String disciplina) { this.disciplina = disciplina; }

    public String getAmortiguacion() { return amortiguacion; }
    public void setAmortiguacion(String amortiguacion) { this.amortiguacion = amortiguacion; }
}