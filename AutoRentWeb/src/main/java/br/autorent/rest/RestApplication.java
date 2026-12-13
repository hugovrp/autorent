package br.autorent.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Ativa o JAX-RS no AutoRentWeb. Todos os recursos ficam sob /AutoRentWeb/api.
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
}
