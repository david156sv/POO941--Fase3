package com.banco.controlador;

import com.banco.dao.CuentaDAO;
import com.banco.dao.UsuarioDAO;
import com.banco.modelo.Cuenta;
import com.banco.modelo.EstadoCuenta;
import com.banco.modelo.EstadoUsuario;
import com.banco.modelo.PaginaPortal;
import com.banco.modelo.Rol;
import com.banco.modelo.TipoCuenta;
import com.banco.modelo.Usuario;
import com.banco.util.MensajesFlash;
import com.banco.util.SesionUtil;
import com.banco.util.log.ControlLog;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.logging.log4j.Logger;

@WebServlet(name = "AdminServlet", urlPatterns = {"/admin/inicio", "/admin/clientes", "/admin/cuentas", "/admin/usuarios"})
public class AdminServlet extends HttpServlet {

    private static final Logger log = ControlLog.getLog(AdminServlet.class);
    private static final String TOKEN = "adminCsrf";
    private final UsuarioDAO usuarios = new UsuarioDAO();
    private final CuentaDAO cuentas = new CuentaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String vista;
        try {
            switch (request.getServletPath()) {
                case "/admin/usuarios":
                    vista = "usuarios";
                    request.setAttribute("usuarios", usuarios.listarUsuarios());
                    String seleccionado = request.getParameter("editar");
                    if (seleccionado != null) {
                        Usuario usuario = usuarios.obtenerPorId(idPositivo(seleccionado));
                        if (usuario == null) {
                            response.sendError(HttpServletResponse.SC_NOT_FOUND);
                            return;
                        }
                        request.setAttribute("usuarioEditado", usuario);
                    }
                    prepararFormulario(request);
                    break;
                case "/admin/clientes":
                    vista = "clientes";
                    List<Usuario> clientes = usuarios.listarClientes();
                    request.setAttribute("clientes", clientes);
                    String editar = request.getParameter("editar");
                    if (editar != null) {
                        int id = idPositivo(editar);
                        Usuario cliente = clientes.stream().filter(u -> u.getIdUsuario() == id)
                                .findFirst().orElse(null);
                        if (cliente == null) {
                            response.sendError(HttpServletResponse.SC_NOT_FOUND);
                            return;
                        }
                        request.setAttribute("clienteEditado", cliente);
                    }
                    prepararFormulario(request);
                    break;
                case "/admin/cuentas":
                    vista = "cuentas";
                    String filtro = parametro(request, "estado");
                    EstadoCuenta estado = filtro.isEmpty() ? null : EstadoCuenta.valueOf(filtro);
                    request.setAttribute("estadoSeleccionado", estado);
                    request.setAttribute("cuentas", cuentas.listarTodas(estado));
                    request.setAttribute("clientes", usuarios.listarClientes());
                    prepararFormulario(request);
                    break;
                default:
                    vista = "inicio";
            }
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        } catch (SQLException e) {
            throw new ServletException("No se pudo consultar el módulo administrativo.", e);
        }
        request.getRequestDispatcher("/WEB-INF/vistas/admin/" + vista + ".jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String ruta = request.getServletPath();
        if ("/admin/inicio".equals(ruta)) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        request.setCharacterEncoding("UTF-8");
        HttpSession sesion = request.getSession(false);
        Object token = sesion == null ? null : sesion.getAttribute(TOKEN);
        if (token == null || !token.equals(request.getParameter(TOKEN))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        boolean moduloUsuarios = "/admin/usuarios".equals(ruta);
        boolean registrar = moduloUsuarios && "registrar".equals(request.getParameter("accion"));
        int nuevoId = 0;
        try {
            String operacion;
            if (registrar) {
                Usuario usuario = leerUsuario(request, 0);
                usuario.setRol(opcion(request, "rol", Rol.class));
                nuevoId = usuarios.registrarUsuario(usuario);
                operacion = "Usuario registrado";
            } else if (moduloUsuarios) {
                Usuario usuario = usuarios.obtenerPorId(idPositivo(request.getParameter("idUsuario")));
                if (usuario == null) {
                    throw new IllegalArgumentException("El usuario seleccionado ya no está disponible.");
                }
                Integer permisos = leerPermisos(request, usuario.getRol());
                if (!usuarios.guardarPermisos(usuario.getIdUsuario(), usuario.getRol(), permisos)) {
                    throw new IllegalArgumentException("El usuario cambió de rol. Vuelva a abrir su configuración.");
                }
                log.info("Permisos actualizados para {}", usuario.getCodigoUsuario());
                operacion = "Permisos de usuario actualizados";
            } else if ("/admin/clientes".equals(ruta)) {
                Usuario cliente = leerCliente(request);
                if (!usuarios.guardarCliente(cliente)) {
                    throw new IllegalArgumentException("El cliente seleccionado ya no está disponible.");
                }
                operacion = cliente.getIdUsuario() == 0 ? "Cliente registrado" : "Cliente actualizado";
            } else if ("abrir".equals(request.getParameter("accion"))) {
                Cuenta cuenta = new Cuenta();
                cuenta.setIdUsuario(idPositivo(request.getParameter("idUsuario")));
                cuenta.setNumeroCuenta(parametro(request, "numero"));
                cuenta.setTipoCuenta(opcion(request, "tipo", TipoCuenta.class));
                if (!cuenta.getNumeroCuenta().matches("[0-9]{10,20}")) {
                    throw new IllegalArgumentException("El número de cuenta debe tener entre 10 y 20 dígitos.");
                }
                if (!cuentas.abrirCuenta(cuenta)) {
                    throw new IllegalArgumentException("Seleccione un cliente activo para abrir la cuenta.");
                }
                operacion = "Cuenta abierta";
            } else if ("estado".equals(request.getParameter("accion"))) {
                int id = idPositivo(request.getParameter("idCuenta"));
                EstadoCuenta estado = opcion(request, "estado", EstadoCuenta.class);
                if (!cuentas.actualizarEstado(id, estado)) {
                    throw new IllegalArgumentException("La cuenta seleccionada ya no está disponible.");
                }
                operacion = "Estado de cuenta actualizado";
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            log.info("{} por {}", operacion, SesionUtil.usuarioActual(request).getCodigoUsuario());
            MensajesFlash.exito(request, operacion + ".");
        } catch (IllegalArgumentException e) {
            MensajesFlash.error(request, e.getMessage());
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                MensajesFlash.error(request, moduloUsuarios || "/admin/clientes".equals(ruta)
                        ? "El código, DUI o correo ya está registrado." : "Ese número de cuenta ya está registrado.");
            } else {
                log.error("Error al guardar cambios administrativos", e);
                MensajesFlash.error(request, "No se pudo guardar el cambio. Inténtelo de nuevo.");
            }
        }
        String idEditado = parametro(request, "idUsuario");
        if (registrar) {
            ruta += nuevoId > 0 ? "?editar=" + nuevoId + "#permisos" : "?nuevo=1#nuevo-usuario";
        } else if (("/admin/clientes".equals(ruta) || moduloUsuarios)
                && idEditado.matches("[1-9][0-9]{0,9}")) {
            ruta += "?editar=" + idEditado;
        }
        response.sendRedirect(request.getContextPath() + ruta);
    }

    private Integer leerPermisos(HttpServletRequest request, Rol rol) {
        if ("predeterminados".equals(request.getParameter("accion"))) {
            return null;
        }
        if (!"guardar".equals(request.getParameter("accion"))) {
            throw new IllegalArgumentException("Seleccione una acción válida.");
        }
        int permisos = 0;
        String[] paginas = request.getParameterValues("pagina");
        if (paginas != null) {
            for (String nombre : paginas) {
                PaginaPortal pagina;
                try {
                    pagina = PaginaPortal.valueOf(nombre);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Seleccione únicamente páginas del rol del usuario.");
                }
                if (pagina.getRol() != rol || !pagina.isConfigurable()) {
                    throw new IllegalArgumentException("Seleccione únicamente páginas configurables del rol del usuario.");
                }
                permisos |= pagina.getBit();
            }
        }
        return permisos;
    }

    private void prepararFormulario(HttpServletRequest request) {
        HttpSession sesion = request.getSession();
        synchronized (sesion) {
            if (sesion.getAttribute(TOKEN) == null) {
                sesion.setAttribute(TOKEN, UUID.randomUUID().toString());
            }
            request.setAttribute(TOKEN, sesion.getAttribute(TOKEN));
        }
        MensajesFlash.leer(request);
    }

    private Usuario leerCliente(HttpServletRequest request) {
        String id = parametro(request, "idUsuario");
        return leerUsuario(request, id.isEmpty() ? 0 : idPositivo(id));
    }

    private Usuario leerUsuario(HttpServletRequest request, int idUsuario) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(idUsuario);
        String codigo = parametro(request, "codigo");
        String dui = parametro(request, "dui");
        String nombre = parametro(request, "nombre");
        String telefono = parametro(request, "telefono");
        String correo = parametro(request, "correo");
        String direccion = parametro(request, "direccion");
        if (codigo.isEmpty() || codigo.length() > 10 || !dui.matches("[0-9]{8}-[0-9]")
                || nombre.isEmpty() || nombre.length() > 100 || telefono.length() > 15
                || correo.length() > 100 || !correo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")
                || direccion.length() > 200) {
            throw new IllegalArgumentException("Revise los datos del formulario. Use el formato 12345678-9 para el DUI.");
        }
        usuario.setCodigoUsuario(codigo);
        usuario.setDui(dui);
        usuario.setNombreCompleto(nombre);
        usuario.setTelefono(telefono);
        usuario.setCorreo(correo);
        usuario.setDireccion(direccion);
        usuario.setEstado(opcion(request, "estado", EstadoUsuario.class));
        if (idUsuario == 0) {
            String clave = request.getParameter("clave");
            if (clave == null || clave.length() < 8 || clave.length() > 100 || clave.isBlank()) {
                throw new IllegalArgumentException("La contraseña inicial requiere entre 8 y 100 caracteres.");
            }
            usuario.setClave(clave);
        }
        return usuario;
    }

    private static String parametro(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    private static <E extends Enum<E>> E opcion(HttpServletRequest request, String nombre, Class<E> tipo) {
        try {
            return Enum.valueOf(tipo, parametro(request, nombre));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Seleccione una opción válida.");
        }
    }

    private static int idPositivo(String valor) {
        try {
            int id = Integer.parseInt(valor);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException e) {
            // Se devuelve el mismo mensaje para cualquier identificador inválido.
        }
        throw new IllegalArgumentException("Seleccione un registro válido.");
    }
}
