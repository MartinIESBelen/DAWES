package org.iesbelen.servlet;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.iesbelen.dao.*;
import org.iesbelen.model.Usuario;
import org.iesbelen.utils.Hash;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

@WebServlet(name = "usuariosServlet", value = "/tienda/usuarios/*")
public class UsuariosServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * HTTP Method: GET
     * Paths:
     * 		/usuarios/
     * 		/usuarios/{id}
     * 		/usuarios/editar{id}
     * 		/usuarios/crear
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        RequestDispatcher dispatcher;

        String pathInfo = request.getPathInfo(); //

        if (pathInfo == null || "/".equals(pathInfo)) {
            UsuarioDAO userDAO = new UsuarioDAOImpl();


            //GET
            //	/productos/
            //	/productos

            request.setAttribute("listaUsuarios", userDAO.getAll());
            dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/usuarios/usuarios.jsp");

        } else {
            // GET
            // 		/usuarios/{id}
            // 		/usuarios/{id}/
            // 		/usuarios/edit/{id}
            // 		/usuarios/edit/{id}/
            // 		/usuarios/crear
            // 		/usuarios/crear/

            pathInfo = pathInfo.replaceAll("/$", "");
            String[] pathParts = pathInfo.split("/");

            if (pathParts.length == 2 && "crear".equals(pathParts[1])) {


                // GET
                // /usuarios/crear
                dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/usuarios/crear-usuario.jsp");


            } else if(pathParts.length == 2 && "login".equals(pathParts[1])){

                //GET
                // /usuarios/login

                dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/usuarios/login.jsp");

            }else if (pathParts.length == 2) {
                UsuarioDAO userDAO = new UsuarioDAOImpl();
                // GET
                // /usuarios/{id}
                try {
                    request.setAttribute("usuario",userDAO.findById(Integer.parseInt(pathParts[1])));
                    dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/detalle-usuario.jsp");

                } catch (NumberFormatException nfe) {
                    nfe.printStackTrace();
                    dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/usuarios/usuarios.jsp");
                }

            } else if (pathParts.length == 3 && "editar".equals(pathParts[1]) ) {
                UsuarioDAO userDAO = new UsuarioDAOImpl();

                // GET
                // /usuarios/editar/{id}
                try {
                    request.setAttribute("usuario",userDAO.findById(Integer.parseInt(pathParts[2])));
                    dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/editar-producto.jsp");

                } catch (NumberFormatException nfe) {
                    nfe.printStackTrace();
                    dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/usuarios/usuarios.jsp");
                }


            } else {

                System.out.println("Opción POST no soportada.");
                dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/usuarios/usuarios.jsp");

            }

        }

        dispatcher.forward(request, response);

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        RequestDispatcher dispatcher;
        String __method__ = request.getParameter("__method__");

        String pathInfo = request.getPathInfo();
        if(pathInfo == null ){
            pathInfo = "";
        }else {
            pathInfo = pathInfo.replaceAll("/$", "");
        }

        String[] pathParts = pathInfo.split("/");

        if (__method__ == null) {
            // Crear uno nuevo
            UsuarioDAO userDAO = new UsuarioDAOImpl();

            String nombre = request.getParameter("usuario");
            String password = request.getParameter("password");
            String rol = request.getParameter("rol");

            Usuario nuevoUser = new Usuario();
            nuevoUser.setUsuario(nombre);

            try {
                nuevoUser.setPassword(Hash.hashPassword(password));
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException(e);
            }

            nuevoUser.setRol(rol);

            userDAO.create(nuevoUser);

        } else if (pathParts.length == 2 && "login".equals(pathParts[1])) {
            // POST
            // /usuarios/login/

            UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
            Optional<Usuario> optUsuarioLogin = usuarioDAO.findByName(request.getParameter("usuario"));

            try {
                if (optUsuarioLogin.isPresent() &&
                        optUsuarioLogin.get().getPassword().equals(Hash.hashPassword(request.getParameter("password")))) {

                    HttpSession session = request.getSession(true);
                    session.setAttribute("user-login", optUsuarioLogin.get());

                    response.sendRedirect(request.getContextPath());
                } else {
                    request.setAttribute("error", "Usuario o contraseña incorrecto");
                    dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/usuarios/login.jsp");
                    dispatcher.forward(request, response);
                }
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException(e);
            }
            return;

        } else if (pathParts.length == 2 && "logout".equals(pathParts[1])) {
            HttpSession session = request.getSession(false);

            if (session != null ) {
                session.invalidate();
            }

            response.sendRedirect(request.getContextPath() + "/tienda/usuarios/login");
            return;

        } else if (__method__ != null && "put".equalsIgnoreCase(__method__)) {
            // Actualizar uno existente
            //Dado que los forms de html sólo soportan method GET y POST utilizo parámetro oculto para indicar la operación de actulización PUT.
            doPut(request, response);

        } else if (__method__ != null && "delete".equalsIgnoreCase(__method__)) {
            // Actualizar uno existente
            //Dado que los forms de html sólo soportan method GET y POST utilizo parámetro oculto para indicar la operación de actulización DELETE.
            doDelete(request, response);

        } else {
            System.out.println("Opción POST no soportada.");
        }

        //response.sendRedirect("../../../tienda/usuarios");
        response.sendRedirect(request.getContextPath() + "/tienda/usuarios");
    }


    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        UsuarioDAO userDAO = new UsuarioDAOImpl();
        String codigo = request.getParameter("codigo");
        String nombre = request.getParameter("usuario");
        String password = request.getParameter("password");
        String rol = request.getParameter("rol");
        Usuario user = new Usuario();

        try {

            int id = Integer.parseInt(codigo);
            user.setIdUsuario(id);
            user.setUsuario(nombre);
            user.setPassword(Hash.hashPassword(password));
            user.setRol(rol);
            userDAO.update(user);

        } catch (NumberFormatException nfe) {
            nfe.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
    {
        RequestDispatcher dispatcher;
        UsuarioDAO userDAO = new UsuarioDAOImpl();
        String codigo = request.getParameter("codigo");

        try {

            int id = Integer.parseInt(codigo);

            userDAO.delete(id);

        } catch (NumberFormatException nfe) {
            nfe.printStackTrace();
        }
    }
}
