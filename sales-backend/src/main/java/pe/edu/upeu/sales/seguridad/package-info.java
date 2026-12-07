/**
 * Módulo de seguridad (semana 10): usuarios, roles, inicio de sesión y emisión/validación de JWT.
 * Los demás módulos NO dependen de este: solo leen el usuario autenticado a través de Spring Security
 * (Authentication.getName() = claim "sub" del token). Este módulo solo usa las excepciones comunes.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Seguridad",
        allowedDependencies = {"exception"})
package pe.edu.upeu.sales.seguridad;
