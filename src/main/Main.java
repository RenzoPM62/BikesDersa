/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main;

/**
 *
 * @author renzo
 */
import config.Conexion;
import controlador.InventarioController;
import modelo.Material;
import modelo.EntradaMaterial;
import modelo.SalidaMaterial;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

/**
 * Clase principal para probar el sistema de gestión de inventario
 * BIKES DERSA
 */
public class Main {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  SISTEMA DE GESTIÓN DE INVENTARIO");
        System.out.println("         BIKES DERSA");
        System.out.println("========================================\n");
        
        // Probar conexión a la base de datos
        if (!Conexion.probarConexion()) {
            System.err.println("✗ No se pudo conectar a la base de datos");
            System.err.println("Verifica que MySQL esté corriendo y las credenciales sean correctas");
            return;
        }
        
        // Crear instancia del controlador
        InventarioController controller = new InventarioController();
        
        // ===== EJEMPLO 1: Registrar un nuevo material =====
        System.out.println("\n1. REGISTRANDO NUEVO MATERIAL");
        System.out.println("--------------------------------");
        boolean materialRegistrado = controller.registrarMaterial(
            "Llanta Michelin 17\"",  // nombre
            "Repuesto",               // tipo
            0,                        // cantidad inicial
            180.00,                   // precio
            2                         // stock mínimo
        );
        
        if (materialRegistrado) {
            System.out.println("✓ Material registrado exitosamente");
        }
        
        // ===== EJEMPLO 2: Listar todos los materiales =====
        System.out.println("\n2. LISTADO DE MATERIALES");
        System.out.println("--------------------------------");
        List<Material> materiales = controller.listarMateriales();
        
        if (materiales.isEmpty()) {
            System.out.println("No hay materiales registrados");
        } else {
            System.out.printf("%-5s %-30s %-15s %-10s %-10s%n", 
                "ID", "NOMBRE", "TIPO", "STOCK", "PRECIO");
            System.out.println("─".repeat(75));
            
            for (Material m : materiales) {
                System.out.printf("%-5d %-30s %-15s %-10d S/ %-10.2f%n",
                    m.getIdMaterial(),
                    m.getNombre(),
                    m.getTipo(),
                    m.getCantidadActual(),
                    m.getPrecioUnitario()
                );
            }
        }
        
        // ===== EJEMPLO 3: Registrar entrada de material =====
        if (!materiales.isEmpty()) {
            System.out.println("\n3. REGISTRANDO ENTRADA DE MATERIAL");
            System.out.println("--------------------------------");
            
            int idMaterial = materiales.get(0).getIdMaterial();
            Date fechaHoy = Date.valueOf(LocalDate.now());
            
            boolean entradaRegistrada = controller.registrarEntrada(
                idMaterial,                   // id del material
                1,                            // id del proveedor
                10,                           // cantidad
                25.50,                        // precio de compra
                fechaHoy,                     // fecha
                "FAC-2025-001",              // número de factura
                "Primera compra del mes"      // observaciones
            );
            
            if (entradaRegistrada) {
                System.out.println("✓ Entrada registrada exitosamente");
                
                // Verificar que el stock se actualizó
                Material materialActualizado = controller.obtenerMaterial(idMaterial);
                System.out.println("Stock actual: " + materialActualizado.getCantidadActual() + " unidades");
            }
        }
        
        // ===== EJEMPLO 4: Registrar salida de material =====
        if (!materiales.isEmpty()) {
            System.out.println("\n4. REGISTRANDO SALIDA DE MATERIAL");
            System.out.println("--------------------------------");
            
            int idMaterial = materiales.get(0).getIdMaterial();
            Date fechaHoy = Date.valueOf(LocalDate.now());
            
            boolean salidaRegistrada = controller.registrarSalida(
                idMaterial,                   // id del material
                3,                            // cantidad
                fechaHoy,                     // fecha
                "Servicio de mantenimiento",  // motivo
                null,                         // id servicio (opcional)
                "Cliente: Juan Pérez"         // observaciones
            );
            
            if (salidaRegistrada) {
                System.out.println("✓ Salida registrada exitosamente");
                
                // Verificar stock actualizado
                Material materialActualizado = controller.obtenerMaterial(idMaterial);
                System.out.println("Stock actual: " + materialActualizado.getCantidadActual() + " unidades");
            }
        }
        
        // ===== EJEMPLO 5: Consultar materiales con stock bajo =====
        System.out.println("\n5. MATERIALES CON STOCK BAJO");
        System.out.println("--------------------------------");
        List<Material> stockBajo = controller.obtenerMaterialesStockBajo();
        
        if (stockBajo.isEmpty()) {
            System.out.println("✓ Todos los materiales tienen stock adecuado");
        } else {
            System.out.println("⚠ ALERTA: Los siguientes materiales necesitan reabastecimiento:");
            for (Material m : stockBajo) {
                System.out.printf("- %s: %d unidades (Mínimo: %d)%n",
                    m.getNombre(),
                    m.getCantidadActual(),
                    m.getStockMinimo()
                );
            }
        }
        
        // ===== EJEMPLO 6: Listar historial de entradas =====
        System.out.println("\n6. HISTORIAL DE ENTRADAS");
        System.out.println("--------------------------------");
        List<EntradaMaterial> entradas = controller.listarEntradas();
        
        if (entradas.isEmpty()) {
            System.out.println("No hay entradas registradas");
        } else {
            System.out.printf("%-5s %-25s %-20s %-10s %-12s%n",
                "ID", "MATERIAL", "PROVEEDOR", "CANTIDAD", "FECHA");
            System.out.println("─".repeat(75));
            
            for (EntradaMaterial e : entradas) {
                System.out.printf("%-5d %-25s %-20s %-10d %-12s%n",
                    e.getIdEntrada(),
                    e.getNombreMaterial(),
                    e.getNombreProveedor(),
                    e.getCantidad(),
                    e.getFechaEntrada()
                );
            }
        }
        
        // ===== EJEMPLO 7: Listar historial de salidas =====
        System.out.println("\n7. HISTORIAL DE SALIDAS");
        System.out.println("--------------------------------");
        List<SalidaMaterial> salidas = controller.listarSalidas();
        
        if (salidas.isEmpty()) {
            System.out.println("No hay salidas registradas");
        } else {
            System.out.printf("%-5s %-25s %-10s %-25s %-12s%n",
                "ID", "MATERIAL", "CANTIDAD", "MOTIVO", "FECHA");
            System.out.println("─".repeat(80));
            
            for (SalidaMaterial s : salidas) {
                System.out.printf("%-5d %-25s %-10d %-25s %-12s%n",
                    s.getIdSalida(),
                    s.getNombreMaterial(),
                    s.getCantidad(),
                    s.getMotivo(),
                    s.getFechaSalida()
                );
            }
        }
        
        // ===== EJEMPLO 8: Generar resumen del inventario =====
        System.out.println("\n8. RESUMEN DEL INVENTARIO");
        System.out.println("--------------------------------");
        String resumen = controller.generarResumenInventario();
        System.out.println(resumen);
        
        // ===== EJEMPLO 9: Buscar materiales =====
        System.out.println("\n9. BUSCAR MATERIALES");
        System.out.println("--------------------------------");
        String textoBusqueda = "Aceite";
        List<Material> resultados = controller.buscarMateriales(textoBusqueda);
        
        System.out.println("Buscando: '" + textoBusqueda + "'");
        if (resultados.isEmpty()) {
            System.out.println("No se encontraron resultados");
        } else {
            System.out.println("Se encontraron " + resultados.size() + " resultado(s):");
            for (Material m : resultados) {
                System.out.println("- " + m.getNombre() + " (Stock: " + m.getCantidadActual() + ")");
            }
        }
        
        // Cerrar conexión
        System.out.println("\n========================================");
        Conexion.cerrarConexion();
    }
}
