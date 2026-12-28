package com.sigap.backend.Auth.Dto;

public class LoginResponse {

    private String tokenAcceso;
    private String correoElectronico;
    private String rolUsuario;

    public LoginResponse(String tokenAcceso, String correoElectronico, String rolUsuario) {
        this.tokenAcceso = tokenAcceso;
        this.correoElectronico = correoElectronico;
        this.rolUsuario = rolUsuario;
    }

    public String getTokenAcceso() {
        return tokenAcceso;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public String getRolUsuario() {
        return rolUsuario;
    }
}
