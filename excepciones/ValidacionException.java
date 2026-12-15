package cl.duoc.zapatillas.excepciones;

public class ValidacionException extends Exception {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }

    public ValidacionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}