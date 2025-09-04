package com.example.cronometro_de_toma_de_datos;

public class Registro {
    private long id;
    private String nombre;
    private String apellido;
    private String sexo;
    private String nacionalidad;
    private String tipoBiometrico;
    private Double tiempoSegundos;
    private String fechaRegistro;

    public Registro() {}

    public Registro(long id, String nombre, String apellido, String sexo, String nacionalidad,
                   String tipoBiometrico, Double tiempoSegundos, String fechaRegistro) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.sexo = sexo;
        this.nacionalidad = nacionalidad;
        this.tipoBiometrico = tipoBiometrico;
        this.tiempoSegundos = tiempoSegundos;
        this.fechaRegistro = fechaRegistro;
    }

    // Getters y Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }

    public String getNacionalidad() { return nacionalidad; }
    public void setNacionalidad(String nacionalidad) { this.nacionalidad = nacionalidad; }

    public String getTipoBiometrico() { return tipoBiometrico; }
    public void setTipoBiometrico(String tipoBiometrico) { this.tipoBiometrico = tipoBiometrico; }

    public Double getTiempoSegundos() { return tiempoSegundos; }
    public void setTiempoSegundos(Double tiempoSegundos) { this.tiempoSegundos = tiempoSegundos; }

    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public boolean tieneTiempo() {
        return tiempoSegundos != null && tiempoSegundos > 0;
    }
}
