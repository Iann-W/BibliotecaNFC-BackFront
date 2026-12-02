//Son DTOs (record) que sirven como moldes limpios para recibir únicamente los datos que manda
// la app Android en formato JSON (matrícula, contraseña o el UID del chip NFC) sin exponer
// directamente nuestras entidades de base de datos.

package mx.edu.utez.biblioteca.dto;

public record VincularTagRequest(String nfcTagId, String titulo, String autor, String categoria) {}