package com.dam2.examenpruebarest.ui.interceptor;

import com.dam2.examenpruebarest.domain.modelo.Usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        RequiresAuth requiereAuth =
                handlerMethod.getMethodAnnotation(RequiresAuth.class);

        if (requiereAuth == null) {
            requiereAuth = handlerMethod.getBeanType()
                    .getAnnotation(RequiresAuth.class);
        }

        if (requiereAuth == null) {
            return true;
        }

        HttpSession session = request.getSession(false);

        if (session != null &&
                session.getAttribute("usuario") instanceof Usuario) {
            return true;
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
                "{\"mensaje\":\"Debes iniciar sesión para realizar esta operación\"}"
        );

        return false;
    }
}