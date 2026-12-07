package co.boleteriacentral.boleteria_api.exception;

public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException() {

        super("Correo o contraseña incorrectos");
    }
}
