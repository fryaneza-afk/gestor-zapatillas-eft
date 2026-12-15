package cl.duoc.zapatillas.modelo;

public abstract class Zapatilla implements Calculable {

    private String codigo;
    private String marca;
    private String modelo;
    private int talla;
    private double precioBase;
    private String estado;
    private Proveedor proveedor;

    public Zapatilla(String codigo, String marca, String modelo, int talla,
                     double precioBase, String estado, Proveedor proveedor) {
        this.codigo = codigo;
        this.marca = marca;
        this.modelo = modelo;
        this.talla = talla;
        this.precioBase = precioBase;
        this.estado = estado;
        this.proveedor = proveedor;
    }

    public abstract String getTipo();

    @Override
    public abstract double calcularPrecioFinal();

    public double calcularPrecioFinal(double porcentajeDescuento) {
        double precio = calcularPrecioFinal();
        if (porcentajeDescuento > 0 && porcentajeDescuento <= 100) {
            return precio * (1.0 - (porcentajeDescuento / 100.0));
        }
        return precio;
    }

    @Override
    public String obtenerResumen() {
        return String.format("[%s] %s %s (Talla %d) - %s", codigo, marca, modelo, talla, estado);
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public int getTalla() { return talla; }
    public void setTalla(int talla) { this.talla = talla; }

    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double precioBase) { this.precioBase = precioBase; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Proveedor getProveedor() { return proveedor; }
    public void setProveedor(Proveedor proveedor) { this.proveedor = proveedor; }
}