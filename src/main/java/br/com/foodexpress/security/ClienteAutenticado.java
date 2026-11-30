package br.com.foodexpress.security;

public record ClienteAutenticado(Long id, String email, String papel) { }