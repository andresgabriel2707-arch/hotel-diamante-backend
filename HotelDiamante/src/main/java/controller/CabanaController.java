package com.diamante.controller;

import com.diamante.dao.CabanaDAO;
import com.diamante.model.Cabana;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.stream.Collectors;

// Esta línea le dice a Tomcat que esta clase maneja la URL /api/cabanas
@WebServlet("/api/cabanas")
public class CabanaController extends HttpServlet {

    private final CabanaDAO cabanaDAO = new CabanaDAO();
    private final Gson gson = new Gson();

    // ══════════════════════════════════════════════════════════
    //  READ — Listar todas las cabañas (GET)
    // ══════════════════════════════════════════════════════════
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Configurar la respuesta para que el frontend sepa que es un JSON
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        // Para evitar problemas de CORS si tu frontend está en otro puerto
        response.setHeader("Access-Control-Allow-Origin", "*"); 
        
        PrintWriter out = response.getWriter();

        try {
            List<Cabana> cabanas = cabanaDAO.listarTodas();
            
            // Adaptar campos al formato que espera el frontend
            List<Map<String, Object>> resultado = cabanas.stream().map(c -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("_id", String.valueOf(c.getId()));
                m.put("id", c.getId());
                m.put("nombre", c.getNombre());
                m.put("descripcion", c.getDescripcion());
                m.put("tipo", c.getTipo());
                m.put("capacidad", c.getCapacidad());
                m.put("precio", "$" + String.format("%,.0f", c.getPrecio()) + "/noche");
                m.put("estado", c.getEstado());
                m.put("fotos", List.of(
                    "images/cabana-" + c.getId() + "-1.jpg",
                    "images/cabana-" + c.getId() + "-2.jpg",
                    "images/cabana-" + c.getId() + "-3.jpg",
                    "images/cabana-" + c.getId() + "-4.jpg"
                ));
                return m;
            }).collect(Collectors.toList());

            // Enviar respuesta exitosa (Código 200)
            response.setStatus(HttpServletResponse.SC_OK);
            out.print(gson.toJson(resultado));
            
        } catch (Exception e) {
            // Enviar error (Código 500)
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(Map.of("success", false, "error", e.getMessage())));
        } finally {
            out.flush();
        }
    }

    // ══════════════════════════════════════════════════════════
    //  CREATE — Guardar una nueva cabaña (POST)
    // ══════════════════════════════════════════════════════════
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = response.getWriter();

        try {
            // Leer el cuerpo de la petición (JSON) y convertirlo al objeto Cabana
            Cabana nuevaCabana = gson.fromJson(request.getReader(), Cabana.class);
            
            boolean insertado = cabanaDAO.insertar(nuevaCabana);
            
            if (insertado) {
                response.setStatus(HttpServletResponse.SC_CREATED); // Código 201
                out.print(gson.toJson(Map.of("success", true, "message", "Cabaña creada con éxito")));
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(Map.of("success", false, "message", "No se pudo insertar la cabaña")));
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(Map.of("success", false, "error", e.getMessage())));
        } finally {
            out.flush();
        }
    }

    // ══════════════════════════════════════════════════════════
    //  UPDATE — Modificar una cabaña existente (PUT)
    // ══════════════════════════════════════════════════════════
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = response.getWriter();

        try {
            // Convertir el JSON recibido en un objeto Cabana para actualizar
            Cabana cabanaEditar = gson.fromJson(request.getReader(), Cabana.class);
            
            boolean actualizado = cabanaDAO.actualizar(cabanaEditar);
            
            if (actualizado) {
                response.setStatus(HttpServletResponse.SC_OK); // Código 200
                out.print(gson.toJson(Map.of("success", true, "message", "Cabaña actualizada con éxito")));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(gson.toJson(Map.of("success", false, "message", "Cabaña no encontrada o sin cambios")));
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(Map.of("success", false, "error", e.getMessage())));
        } finally {
            out.flush();
        }
    }

    // ══════════════════════════════════════════════════════════
    //  DELETE — Eliminar una cabaña por ID (DELETE)
    // ══════════════════════════════════════════════════════════
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = response.getWriter();

        try {
            // El ID a eliminar suele venir como parámetro en la URL: ?id=3
            String idParam = request.getParameter("id");
            
            if (idParam != null) {
                int id = Integer.parseInt(idParam);
                boolean eliminado = cabanaDAO.eliminar(id);
                
                if (eliminado) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    out.print(gson.toJson(Map.of("success", true, "message", "Cabaña eliminada correctamente")));
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print(gson.toJson(Map.of("success", false, "message", "El ID especificado no existe")));
                }
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(Map.of("success", false, "message", "Falta el parámetro 'id' en la URL")));
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(Map.of("success", false, "error", e.getMessage())));
        } finally {
            out.flush();
        }
    }
    // ══════════════════════════════════════════════════════════
    //  OPTIONS — Permiso de seguridad para CORS (El pase VIP)
    // ══════════════════════════════════════════════════════════
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Le decimos al navegador: "Sí, acepto peticiones de cualquier lado, con estos métodos y con JSON"
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        response.setStatus(HttpServletResponse.SC_OK);
    }
}