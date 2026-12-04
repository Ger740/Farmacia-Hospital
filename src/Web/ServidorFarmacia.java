package Web;

import Datos.daoAlerta;
import Datos.daoDispensacion;
import Datos.daoFarmaceutico;
import Datos.daoLote;
import Datos.daoMedicamento;
import Datos.daoReceta;
import Logica.Alerta;
import Logica.DetalleDispensacion;
import Logica.DetalleReceta;
import Logica.Dispensacion;
import Logica.Farmaceutico;
import Logica.Lote;
import Logica.Medicamento;
import Logica.RecetaMedica;
import Logica.lFarmacia;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ServidorFarmacia {

    private static final int PUERTO = 8080;
    private static final daoMedicamento dMedicamento = new daoMedicamento();
    private static final daoLote dLote = new daoLote();
    private static final daoAlerta dAlerta = new daoAlerta();
    private static final daoReceta dReceta = new daoReceta();
    private static final daoDispensacion dDispensacion = new daoDispensacion();
    private static final daoFarmaceutico dFarmaceutico = new daoFarmaceutico();
    private static final lFarmacia logicaFarmacia = new lFarmacia();
    private static final Map<String, Farmaceutico> sesiones = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PUERTO), 0);

        server.createContext("/", ServidorFarmacia::manejarInicio);
        server.createContext("/img/", ServidorFarmacia::servirImagen);
        server.createContext("/login", ServidorFarmacia::manejarLogin);
        server.createContext("/logout", ServidorFarmacia::manejarLogout);
        server.createContext("/guardar-medicamento", ServidorFarmacia::guardarMedicamento);
        server.createContext("/guardar-lote", ServidorFarmacia::guardarLote);
        server.createContext("/dispensar-receta", ServidorFarmacia::dispensarReceta);
        server.createContext("/auditar-alertas", ServidorFarmacia::auditarAlertas);
        server.createContext("/atender-alerta", ServidorFarmacia::atenderAlerta);

        server.setExecutor(null);
        server.start();
        System.out.println("Servidor iniciado en http://localhost:" + PUERTO);
    }

    private static Farmaceutico obtenerSesion(HttpExchange exchange) {
        String cookies = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookies == null) return null;
        for (String c : cookies.split(";")) {
            String[] kv = c.trim().split("=", 2);
            if (kv.length == 2 && "SESSION_ID".equals(kv[0])) {
                return sesiones.get(kv[1]);
            }
        }
        return null;
    }

    private static void manejarLogin(HttpExchange exchange) throws IOException {
        if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            String query = exchange.getRequestURI().getQuery();
            String err = (query != null && query.contains("error=1"))
                    ? "<div class='error'>Usuario o contraseña incorrectos</div>" : "";
            Path loginPath = Paths.get("web/login.html");
            String html = Files.exists(loginPath)
                    ? Files.readString(loginPath, StandardCharsets.UTF_8).replace("{{ERROR_LOGIN}}", err)
                    : "<h1>No se encontró web/login.html</h1>";
            enviarHtml(exchange, 200, html);
            return;
        }

        Map<String, String> params = leerFormulario(exchange);
        try {
            Farmaceutico farm = dFarmaceutico.autenticar(
                    params.getOrDefault("usuario", "").trim(),
                    params.getOrDefault("password", "").trim()
            );
            if (farm != null) {
                String token = UUID.randomUUID().toString();
                sesiones.put(token, farm);
                exchange.getResponseHeaders().add("Set-Cookie", "SESSION_ID=" + token + "; Path=/; HttpOnly");
                redirigir(exchange, "/");
                return;
            }
        } catch (Exception ex) {
            System.err.println("Error en login: " + ex.getMessage());
        }
        redirigir(exchange, "/login?error=1");
    }

    private static void manejarLogout(HttpExchange exchange) throws IOException {
        String cookies = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookies != null) {
            for (String c : cookies.split(";")) {
                String[] kv = c.trim().split("=", 2);
                if (kv.length == 2 && "SESSION_ID".equals(kv[0])) {
                    sesiones.remove(kv[1]);
                }
            }
        }
        exchange.getResponseHeaders().add("Set-Cookie", "SESSION_ID=; Path=/; Max-Age=0");
        redirigir(exchange, "/login");
    }

    private static void servirImagen(HttpExchange exchange) throws IOException {
        String uriPath = exchange.getRequestURI().getPath();
        if (uriPath.contains("..")) {
            exchange.sendResponseHeaders(403, -1);
            exchange.close();
            return;
        }
        String relativo = uriPath.startsWith("/") ? uriPath.substring(1) : uriPath;
        Path imgPath = Paths.get("web", relativo);
        if (!Files.exists(imgPath) || Files.isDirectory(imgPath)) {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
            return;
        }
        String lower = relativo.toLowerCase();
        String contentType = "application/octet-stream";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) contentType = "image/jpeg";
        else if (lower.endsWith(".png")) contentType = "image/png";
        else if (lower.endsWith(".ico")) contentType = "image/x-icon";

        byte[] data = Files.readAllBytes(imgPath);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, data.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
    }

    private static void manejarInicio(HttpExchange exchange) throws IOException {
        String requestPath = exchange.getRequestURI().getPath();
        if (!"/".equals(requestPath)) {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
            return;
        }

        Farmaceutico usuarioActual = obtenerSesion(exchange);
        if (usuarioActual == null) {
            redirigir(exchange, "/login");
            return;
        }

        Path htmlPath = Paths.get("web/index.html");
        String html = Files.exists(htmlPath)
                ? Files.readString(htmlPath, StandardCharsets.UTF_8)
                : "<h1>No se encontró web/index.html en la raíz del proyecto</h1>";

        // 1. Alertas pendientes
        StringBuilder filasAlertas = new StringBuilder();
        try {
            List<Alerta> alertas = dAlerta.listarPendientes();
            if (alertas.isEmpty()) {
                filasAlertas.append("<tr class='empty-state-row'><td colspan='5'>No hay alertas pendientes.</td></tr>");
            } else {
                for (Alerta a : alertas) {
                    filasAlertas.append("<tr>")
                        .append("<td>").append(a.getIdAlerta()).append("</td>")
                        .append("<td><span class='badge'>").append(escapar(a.getTipo())).append("</span></td>")
                        .append("<td>").append(escapar(a.getMensaje())).append("</td>")
                        .append("<td>").append(a.getFecha()).append("</td>")
                        .append("<td>")
                        .append("<form method='POST' action='/atender-alerta' style='margin:0;'>")
                        .append("<input type='hidden' name='idAlerta' value='").append(a.getIdAlerta()).append("'/>")
                        .append("<button type='submit' class='btn-sm'>Marcar atendida</button>")
                        .append("</form>")
                        .append("</td>")
                        .append("</tr>");
                }
            }
        } catch (Exception ex) {
            filasAlertas.append("<tr><td colspan='5'>Error al cargar alertas: ")
                        .append(escapar(ex.getMessage())).append("</td></tr>");
        }

        // 2. Medicamentos y Lotes
        StringBuilder filasMed = new StringBuilder();
        StringBuilder filasLotes = new StringBuilder();
        LocalDate hoy = LocalDate.now();
        int totalLotes = 0;

        try {
            List<Medicamento> meds = dMedicamento.listarTodos();
            if (meds.isEmpty()) {
                filasMed.append("<tr class='empty-state-row'><td colspan='5'>Sin medicamentos registrados.</td></tr>");
            } else {
                for (Medicamento m : meds) {
                    filasMed.append("<tr>")
                        .append("<td>").append(m.getIdMedicamento()).append("</td>")
                        .append("<td><strong>").append(escapar(m.getNombre())).append("</strong><br><small style='color:#64748b;'>")
                        .append(escapar(m.getDescripcion())).append("</small></td>")
                        .append("<td>").append(m.calcularStockTotal()).append("</td>")
                        .append("<td>").append(m.getStockMinimo()).append("</td>")
                        .append("</tr>");

                    for (Lote l : m.getLotes()) {
                        totalLotes++;
                        long dias = ChronoUnit.DAYS.between(hoy, l.getFechaVencimiento());
                        String estadoLote;
                        if (l.getCantidad() == 0) {
                            estadoLote = "<span class='status-tag tag-out'>Agotado</span>";
                        } else if (dias < 0) {
                            estadoLote = "<span class='status-tag tag-out'>Vencido</span>";
                        } else if (dias <= 30) {
                            estadoLote = "<span class='status-tag tag-low'>Vence en " + dias + "d</span>";
                        } else {
                            estadoLote = "<span class='status-tag tag-ok'>Vigente (" + dias + "d)</span>";
                        }

                        filasLotes.append("<tr>")
                            .append("<td>").append(l.getIdLote()).append("</td>")
                            .append("<td>").append(escapar(m.getNombre())).append("</td>")
                            .append("<td><code>").append(escapar(l.getNumeroLote())).append("</code></td>")
                            .append("<td>").append(l.getFechaVencimiento()).append(" ").append(estadoLote).append("</td>")
                            .append("<td><strong>").append(l.getCantidad()).append("</strong> unid.</td>")
                            .append("</tr>");
                    }
                }
            }
            if (totalLotes == 0) {
                filasLotes.append("<tr class='empty-state-row'><td colspan='5'>Sin lotes registrados.</td></tr>");
            }
        } catch (Exception ex) {
            filasMed.append("<tr><td colspan='5'>Error al cargar medicamentos: ")
                    .append(escapar(ex.getMessage())).append("</td></tr>");
        }

        // 3. Recetas vigentes para dispensación rápida
        StringBuilder opcionesRecetas = new StringBuilder();
        try {
            List<RecetaMedica> recetas = dReceta.listarVigentes();
            for (RecetaMedica r : recetas) {
                if (!r.getDetalles().isEmpty()) {
                    DetalleReceta d = r.getDetalles().get(0);
                    opcionesRecetas.append("<option value='").append(r.getIdReceta()).append("'>")
                        .append("Receta #").append(r.getIdReceta())
                        .append(" — Paciente: ").append(escapar(r.getPaciente().getNombre()))
                        .append(" | Med: ").append(escapar(d.getMedicamento().getNombre()))
                        .append(" (Cant: ").append(d.getCantidadPrescrita()).append(")")
                        .append("</option>");
                }
            }
        } catch (Exception ex) {
            opcionesRecetas.append("<option value=''>Error cargando recetas</option>");
        }

        html = html.replace("{{FILAS_ALERTAS}}", filasAlertas.toString())
                   .replace("{{FILAS_MEDICAMENTOS}}", filasMed.toString())
                   .replace("{{FILAS_LOTES}}", filasLotes.toString())
                   .replace("{{OPCIONES_RECETAS}}", opcionesRecetas.toString());

        enviarHtml(exchange, 200, html);
    }

    private static void guardarMedicamento(HttpExchange exchange) throws IOException {
        Farmaceutico usuarioActual = obtenerSesion(exchange);
        if (usuarioActual == null) {
            redirigir(exchange, "/login");
            return;
        }
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            redirigir(exchange, "/");
            return;
        }
        Map<String, String> params = leerFormulario(exchange);
        try {
            String nombre = params.getOrDefault("nombre", "").trim();
            String descripcion = params.getOrDefault("descripcion", "").trim();
            int stockMinimo = Integer.parseInt(params.getOrDefault("stockMinimo", "10").trim());

            if (!nombre.isEmpty() && stockMinimo >= 0) {
                dMedicamento.insertar(new Medicamento(0, nombre, descripcion, stockMinimo));
                logicaFarmacia.auditarInventario(30);
            }
        } catch (Exception ex) {
            System.err.println("Error al guardar medicamento: " + ex.getMessage());
        }
        redirigir(exchange, "/");
    }

    private static void guardarLote(HttpExchange exchange) throws IOException {
        Farmaceutico usuarioActual = obtenerSesion(exchange);
        if (usuarioActual == null) {
            redirigir(exchange, "/login");
            return;
        }
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            redirigir(exchange, "/");
            return;
        }
        Map<String, String> params = leerFormulario(exchange);
        try {
            int idMedicamento = Integer.parseInt(params.getOrDefault("idMedicamento", "0").trim());
            String numeroLote = params.getOrDefault("numeroLote", "").trim();
            LocalDate fechaVenc = LocalDate.parse(params.getOrDefault("fechaVencimiento", "").trim());
            int cantidad = Integer.parseInt(params.getOrDefault("cantidad", "0").trim());

            if (idMedicamento > 0 && !numeroLote.isEmpty() && cantidad > 0) {
                dLote.insertar(new Lote(0, idMedicamento, numeroLote, fechaVenc, cantidad));
                logicaFarmacia.auditarInventario(30);
            }
        } catch (Exception ex) {
            System.err.println("Error al guardar lote: " + ex.getMessage());
        }
        redirigir(exchange, "/");
    }

    private static void dispensarReceta(HttpExchange exchange) throws IOException {
        Farmaceutico usuarioActual = obtenerSesion(exchange);
        if (usuarioActual == null) {
            redirigir(exchange, "/login");
            return;
        }
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            redirigir(exchange, "/");
            return;
        }
        Map<String, String> params = leerFormulario(exchange);
        try {
            int idReceta = Integer.parseInt(params.getOrDefault("idReceta", "0").trim());

            RecetaMedica receta = dReceta.buscarPorId(idReceta);
            if (receta != null && receta.validarReceta() && !receta.getDetalles().isEmpty()) {
                DetalleReceta detRec = receta.getDetalles().get(0);
                Medicamento med = detRec.getMedicamento();
                List<Lote> disponibles = med.obtenerLotesDisponibles(); // FEFO automático

                int restante = detRec.getCantidadPrescrita();
                int stockDisp = disponibles.stream().mapToInt(Lote::getCantidad).sum();

                if (stockDisp >= restante) {
                    Dispensacion disp = new Dispensacion(0, LocalDateTime.now(), receta, usuarioActual);

                    for (Lote l : disponibles) {
                        if (restante <= 0) break;
                        int tomar = Math.min(l.getCantidad(), restante);
                        disp.agregarDetalle(new DetalleDispensacion(0, med, l, tomar));
                        restante -= tomar;
                    }

                    logicaFarmacia.procesarDispensacion(disp, 30);
                    dDispensacion.insertar(disp);
                }
            }
        } catch (Exception ex) {
            System.err.println("Error al dispensar receta: " + ex.getMessage());
        }
        redirigir(exchange, "/");
    }

    private static void auditarAlertas(HttpExchange exchange) throws IOException {
        Farmaceutico usuarioActual = obtenerSesion(exchange);
        if (usuarioActual == null) {
            redirigir(exchange, "/login");
            return;
        }
        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            try {
                logicaFarmacia.auditarInventario(30);
            } catch (Exception ex) {
                System.err.println("Error al auditar inventario: " + ex.getMessage());
            }
        }
        redirigir(exchange, "/");
    }

    private static void atenderAlerta(HttpExchange exchange) throws IOException {
        Farmaceutico usuarioActual = obtenerSesion(exchange);
        if (usuarioActual == null) {
            redirigir(exchange, "/login");
            return;
        }
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            redirigir(exchange, "/");
            return;
        }
        Map<String, String> params = leerFormulario(exchange);
        try {
            int idAlerta = Integer.parseInt(params.getOrDefault("idAlerta", "0").trim());
            if (idAlerta > 0) {
                dAlerta.marcarAtendida(idAlerta);
            }
        } catch (Exception ex) {
            System.err.println("Error al atender alerta: " + ex.getMessage());
        }
        redirigir(exchange, "/");
    }

    private static Map<String, String> leerFormulario(HttpExchange exchange) throws IOException {
        Map<String, String> map = new HashMap<>();
        try (InputStream is = exchange.getRequestBody()) {
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            for (String par : body.split("&")) {
                String[] kv = par.split("=", 2);
                if (kv.length == 2) {
                    String clave = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
                    String valor = URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
                    map.put(clave, valor);
                }
            }
        }
        return map;
    }

    private static void enviarHtml(HttpExchange exchange, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void redirigir(HttpExchange exchange, String ubicacion) throws IOException {
        exchange.getResponseHeaders().set("Location", ubicacion);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    private static String escapar(String texto) {
        if (texto == null) return "";
        return texto.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;");
    }
}