package cl.duoc.zapatillas.modelo;

public class ZapatillaUrbana extends Zapatilla {

    private String material;
    private boolean edicionLimitada;

    public ZapatillaUrbana(String codigo, String marca, String modelo, int talla,
                           double precioBase, String estado, Proveedor proveedor,
                           String material, boolean edicionLimitada) {
        super(codigo, marca, modelo, talla, precioBase, estado, proveedor);
        this.material = material;
        this.edicionLimitada = edicionLimitada;
    }

    @Override
    public String getTipo() {
        return "URBANA";
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase();
        if ("Cuero".equalsIgnoreCase(material)) {
            precio += 10000.0;
        } else if ("Gamuzado".equalsIgnoreCase(material)) {
            precio += 7000.0;
        }
        if (edicionLimitada) {
            precio += 25000.0;
        }
        return precio;
    }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public boolean isEdicionLimitada() { return edicionLimitada; }
    public void setEdicionLimitada(boolean edicionLimitada) { this.edicionLimitada = edicionLimitada; }
}