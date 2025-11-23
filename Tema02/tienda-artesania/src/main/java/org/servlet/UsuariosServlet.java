package org.servlet;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.dao.UsuarioDAO;
import org.dao.UsuarioDAOImpl;
import org.model.Usuario;
import org.utils.Utils;

import java.io.IOException;
import java.util.Optional;

@WebServlet(name = "UsuariosServlet", value = "/tienda/usuarios/*")
public class UsuariosServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        RequestDispatcher dispatcher;
        UsuarioDAO usuarioDAO = new UsuarioDAOImpl();

        String pathInfo = request.getPathInfo();

        if (pathInfo == null || "/".equals(pathInfo)) {

            request.setAttribute("listaUsuarios", usuarioDAO.getAll());
            dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/usuarios/usuarios.jsp");

        } else {

            pathInfo = pathInfo.replaceAll("/$", "");
            String[] pathParts = pathInfo.split("/");

            // /usuarios/crear
            if (pathParts.length == 2 && "crear".equals(pathParts[1])) {

                dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/usuarios/crear-usuario.jsp");

                // /usuarios/{id}
            } else if (pathParts.length == 2) {

                try {
                    int id = Integer.parseInt(pathParts[1]);
                    Optional<Usuario> opt = usuarioDAO.find(id);

                    if (opt.isPresent()) {
                        request.setAttribute("usuario", opt.get());
                        dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/usuarios/detalle-usuario.jsp");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/tienda/usuarios");
                        return;
                    }

                } catch (Exception e) {
                    response.sendRedirect(request.getContextPath() + "/tienda/usuarios");
                    return;
                }

                // /usuarios/editar/{id}
            } else if (pathParts.length == 3 && "editar".equals(pathParts[1])) {

                try {
                    int id = Integer.parseInt(pathParts[2]);
                    Optional<Usuario> opt = usuarioDAO.find(id);

                    if (opt.isPresent()) {
                        request.setAttribute("usuario", opt.get());
                        dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/usuarios/editar-usuario.jsp");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/tienda/usuarios");
                        return;
                    }

                } catch (Exception e) {
                    response.sendRedirect(request.getContextPath() + "/tienda/usuarios");
                    return;
                }

            } else {
                dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/usuarios/usuarios.jsp");
            }
        }

        dispatcher.forward(request, response);
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
        String method = request.getParameter("__method__");

        // Crear usuario
        if (method == null) {

            String usuario = request.getParameter("usuario");
            String password = request.getParameter("password");
            String rol = request.getParameter("rol");

            String passwordHash = "";
            try {
                passwordHash = Utils.hashPassword(password);
            } catch (Exception e) { }

            Usuario nuevo = new Usuario();
            nuevo.setUsuario(usuario);
            nuevo.setPassword(passwordHash);
            nuevo.setRol(rol);

            usuarioDAO.create(nuevo);

            // Actualizar
        } else if ("put".equalsIgnoreCase(method)) {

            doPut(request, response);
            return;

            // Borrar
        } else if ("delete".equalsIgnoreCase(method)) {

            doDelete(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/tienda/usuarios");
    }


    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        UsuarioDAO usuarioDAO = new UsuarioDAOImpl();

        int id = Integer.parseInt(request.getParameter("id"));
        String usuario = request.getParameter("usuario");
        String rol = request.getParameter("rol");

        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setUsuario(usuario);
        u.setRol(rol);

        usuarioDAO.update(u);

        response.sendRedirect(request.getContextPath() + "/tienda/usuarios");
    }


    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
        int id = Integer.parseInt(request.getParameter("id"));

        usuarioDAO.delete(id);

        response.sendRedirect(request.getContextPath() + "/tienda/usuarios");
    }
}
