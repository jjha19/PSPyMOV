package com.dam2.examenpruebarest.ui.interceptor;

import com.dam2.examenpruebarest.domain.modelo.Usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Se ejecuta ANTES de cada método de controlador de /rest/** (ver WebConfig).
 *   - return true  -> la petición sigue hasta el controlador.
 *   - return false -> la petición se corta aquí y se responde 401.
 *
 * Solo bloquea los métodos (o controladores) marcados con @RequiresAuth,
 * y deja pasar si en la sesión está el atributo "usuario", que solo se
 * guarda al terminar el paso 3 del login (/api/auth/login/finalizar).
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // Recursos que no son métodos de controlador (p. ej. estáticos): pasan
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // 1. ¿Lleva @RequiresAuth el método? Si no, ¿la clase?
        RequiresAuth requiereAuth =
                handlerMethod.getMethodAnnotation(RequiresAuth.class);

        if (requiereAuth == null) {
            requiereAuth = handlerMethod.getBeanType()
                    .getAnnotation(RequiresAuth.class);
        }

        // Ninguno de los dos la lleva -> ruta pública
        if (requiereAuth == null) {
            return true;
        }

        // 2. ¿Hay usuario logueado en la sesión?
        //    getSession(false): devuelve la sesión si existe, pero NO crea una nueva.
        HttpSession session = request.getSession(false);

        if (session != null &&
                session.getAttribute("usuario") instanceof Usuario) {
            return true;
        }

        // 3. No hay sesión o no ha terminado el login -> 401 y cortamos
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
                "{\"mensaje\":\"Debes iniciar sesión para realizar esta operación\"}"
        );

        return false;
    }
}