/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import controlador.InventarioController;
import modelo.*;
import java.io.FileOutputStream;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Generador de reportes en PDF para BIKES DERSA
 * Utiliza la librería iText para crear documentos PDF
 */
public class ReporteGenerator {
    
    private InventarioController controller;
    private SimpleDateFormat sdf;
    
    // Colores corporativos
    private static final BaseColor COLOR_HEADER = new BaseColor(41, 128, 185);
    private static final BaseColor COLOR_ALTERNADO = new BaseColor(236, 240, 241);
    
    public ReporteGenerator() {
        this.controller = new InventarioController();
        this.sdf = new SimpleDateFormat("dd/MM/yyyy");
    }
    
    /**
     * Genera un reporte de inventario completo
     */
    public boolean generarReporteInventario(String rutaArchivo) {
        try {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(rutaArchivo));
            document.open();
            
            // Encabezado
            agregarEncabezado(document, "REPORTE DE INVENTARIO");
            
            // Resumen
            Paragraph resumen = new Paragraph();
            resumen.setAlignment(Element.ALIGN_CENTER);
            resumen.add(new Chunk("Resumen General\n\n", 
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            
            List<Material> materiales = controller.listarMateriales();
            List<Material> stockBajo = controller.obtenerMaterialesStockBajo();
            double valorTotal = materiales.stream()
                .mapToDouble(Material::getValorTotal)
                .sum();
            
            resumen.add(new Chunk(
                "Total de materiales: " + materiales.size() + "\n" +
                "Materiales con stock bajo: " + stockBajo.size() + "\n" +
                "Valor total del inventario: S/ " + String.format("%.2f", valorTotal) + "\n\n",
                FontFactory.getFont(FontFactory.HELVETICA, 11)
            ));
            
            document.add(resumen);
            document.add(new Paragraph("\n"));
            
            // Tabla de materiales
            PdfPTable tabla = new PdfPTable(6);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{1f, 3f, 2f, 1.5f, 1.5f, 2f});
            
            // Encabezados de tabla
            agregarCeldaHeader(tabla, "ID");
            agregarCeldaHeader(tabla, "Nombre");
            agregarCeldaHeader(tabla, "Tipo");
            agregarCeldaHeader(tabla, "Stock");
            agregarCeldaHeader(tabla, "Precio");
            agregarCeldaHeader(tabla, "Valor Total");
            
            // Datos
            boolean alternado = false;
            for (Material m : materiales) {
                BaseColor bgColor = alternado ? COLOR_ALTERNADO : BaseColor.WHITE;
                
                agregarCelda(tabla, String.valueOf(m.getIdMaterial()), bgColor);
                agregarCelda(tabla, m.getNombre(), bgColor);
                agregarCelda(tabla, m.getTipo(), bgColor);
                
                // Resaltar stock bajo en rojo
                PdfPCell cellStock = new PdfPCell(new Phrase(
                    String.valueOf(m.getCantidadActual()),
                    FontFactory.getFont(FontFactory.HELVETICA, 10)
                ));
                cellStock.setBackgroundColor(bgColor);
                if (m.necesitaReabastecimiento()) {
                    cellStock.setBackgroundColor(new BaseColor(231, 76, 60));
                    cellStock.getPhrase().getFont().setColor(BaseColor.WHITE);
                }
                cellStock.setPadding(5);
                tabla.addCell(cellStock);
                
                agregarCelda(tabla, "S/ " + String.format("%.2f", m.getPrecioUnitario()), bgColor);
                agregarCelda(tabla, "S/ " + String.format("%.2f", m.getValorTotal()), bgColor);
                
                alternado = !alternado;
            }
            
            document.add(tabla);
            
            // Pie de página
            agregarPiePagina(document);
            
            document.close();
            return true;
            
        } catch (Exception e) {
            System.err.println("Error al generar reporte de inventario: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Genera un reporte de entradas de materiales
     */
    public boolean generarReporteEntradas(String rutaArchivo, Date fechaInicio, Date fechaFin) {
        try {
            Document document = new Document(PageSize.A4.rotate()); // Horizontal
            PdfWriter.getInstance(document, new FileOutputStream(rutaArchivo));
            document.open();
            
            // Encabezado
            agregarEncabezado(document, "REPORTE DE ENTRADAS DE MATERIALES");
            
            // Período
            Paragraph periodo = new Paragraph(
                "Período: " + sdf.format(fechaInicio) + " - " + sdf.format(fechaFin) + "\n\n",
                FontFactory.getFont(FontFactory.HELVETICA, 11)
            );
            periodo.setAlignment(Element.ALIGN_CENTER);
            document.add(periodo);
            
            // Obtener datos
            List<EntradaMaterial> entradas = controller.buscarEntradasPorFecha(fechaInicio, fechaFin);
            double totalInvertido = controller.calcularInversion(fechaInicio, fechaFin);
            
            // Resumen
            Paragraph resumen = new Paragraph(
                "Total de entradas: " + entradas.size() + "\n" +
                "Inversión total: S/ " + String.format("%.2f", totalInvertido) + "\n\n",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11)
            );
            resumen.setAlignment(Element.ALIGN_CENTER);
            document.add(resumen);
            
            // Tabla
            PdfPTable tabla = new PdfPTable(7);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{1f, 2.5f, 2.5f, 1.5f, 1.5f, 2f, 2f});
            
            agregarCeldaHeader(tabla, "ID");
            agregarCeldaHeader(tabla, "Material");
            agregarCeldaHeader(tabla, "Proveedor");
            agregarCeldaHeader(tabla, "Cantidad");
            agregarCeldaHeader(tabla, "Precio");
            agregarCeldaHeader(tabla, "Total");
            agregarCeldaHeader(tabla, "Fecha");
            
            boolean alternado = false;
            for (EntradaMaterial e : entradas) {
                BaseColor bgColor = alternado ? COLOR_ALTERNADO : BaseColor.WHITE;
                
                agregarCelda(tabla, String.valueOf(e.getIdEntrada()), bgColor);
                agregarCelda(tabla, e.getNombreMaterial(), bgColor);
                agregarCelda(tabla, e.getNombreProveedor(), bgColor);
                agregarCelda(tabla, String.valueOf(e.getCantidad()), bgColor);
                agregarCelda(tabla, "S/ " + String.format("%.2f", e.getPrecioCompra()), bgColor);
                agregarCelda(tabla, "S/ " + String.format("%.2f", e.getMontoTotal()), bgColor);
                agregarCelda(tabla, sdf.format(e.getFechaEntrada()), bgColor);
                
                alternado = !alternado;
            }
            
            document.add(tabla);
            agregarPiePagina(document);
            document.close();
            return true;
            
        } catch (Exception e) {
            System.err.println("Error al generar reporte de entradas: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Genera un reporte de salidas de materiales
     */
    public boolean generarReporteSalidas(String rutaArchivo, Date fechaInicio, Date fechaFin) {
        try {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(rutaArchivo));
            document.open();
            
            agregarEncabezado(document, "REPORTE DE SALIDAS DE MATERIALES");
            
            Paragraph periodo = new Paragraph(
                "Período: " + sdf.format(fechaInicio) + " - " + sdf.format(fechaFin) + "\n\n",
                FontFactory.getFont(FontFactory.HELVETICA, 11)
            );
            periodo.setAlignment(Element.ALIGN_CENTER);
            document.add(periodo);
            
            List<SalidaMaterial> salidas = controller.buscarSalidasPorFecha(fechaInicio, fechaFin);
            
            Paragraph resumen = new Paragraph(
                "Total de salidas: " + salidas.size() + "\n\n",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11)
            );
            resumen.setAlignment(Element.ALIGN_CENTER);
            document.add(resumen);
            
            PdfPTable tabla = new PdfPTable(5);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{1f, 3f, 1.5f, 2.5f, 2f});
            
            agregarCeldaHeader(tabla, "ID");
            agregarCeldaHeader(tabla, "Material");
            agregarCeldaHeader(tabla, "Cantidad");
            agregarCeldaHeader(tabla, "Motivo");
            agregarCeldaHeader(tabla, "Fecha");
            
            boolean alternado = false;
            for (SalidaMaterial s : salidas) {
                BaseColor bgColor = alternado ? COLOR_ALTERNADO : BaseColor.WHITE;
                
                agregarCelda(tabla, String.valueOf(s.getIdSalida()), bgColor);
                agregarCelda(tabla, s.getNombreMaterial(), bgColor);
                agregarCelda(tabla, String.valueOf(s.getCantidad()), bgColor);
                agregarCelda(tabla, s.getMotivo(), bgColor);
                agregarCelda(tabla, sdf.format(s.getFechaSalida()), bgColor);
                
                alternado = !alternado;
            }
            
            document.add(tabla);
            agregarPiePagina(document);
            document.close();
            return true;
            
        } catch (Exception e) {
            System.err.println("Error al generar reporte de salidas: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Genera un reporte de proveedores
     */
    public boolean generarReporteProveedores(String rutaArchivo) {
        try {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(rutaArchivo));
            document.open();
            
            agregarEncabezado(document, "REPORTE DE PROVEEDORES");
            
            List<Proveedor> proveedores = controller.listarProveedores();
            
            Paragraph resumen = new Paragraph(
                "Total de proveedores registrados: " + proveedores.size() + "\n\n",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11)
            );
            resumen.setAlignment(Element.ALIGN_CENTER);
            document.add(resumen);
            
            PdfPTable tabla = new PdfPTable(5);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{1f, 2.5f, 1.5f, 2f, 2f});
            
            agregarCeldaHeader(tabla, "ID");
            agregarCeldaHeader(tabla, "Nombre");
            agregarCeldaHeader(tabla, "RUC");
            agregarCeldaHeader(tabla, "Teléfono");
            agregarCeldaHeader(tabla, "Total Compras");
            
            boolean alternado = false;
            for (Proveedor p : proveedores) {
                BaseColor bgColor = alternado ? COLOR_ALTERNADO : BaseColor.WHITE;
                double totalCompras = controller.obtenerTotalComprasProveedor(p.getIdProveedor());
                
                agregarCelda(tabla, String.valueOf(p.getIdProveedor()), bgColor);
                agregarCelda(tabla, p.getNombre(), bgColor);
                agregarCelda(tabla, p.getRuc(), bgColor);
                agregarCelda(tabla, p.getTelefono(), bgColor);
                agregarCelda(tabla, "S/ " + String.format("%.2f", totalCompras), bgColor);
                
                alternado = !alternado;
            }
            
            document.add(tabla);
            agregarPiePagina(document);
            document.close();
            return true;
            
        } catch (Exception e) {
            System.err.println("Error al generar reporte de proveedores: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Genera un reporte de materiales con stock bajo
     */
    public boolean generarReporteStockBajo(String rutaArchivo) {
        try {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(rutaArchivo));
            document.open();
            
            agregarEncabezado(document, "ALERTA: MATERIALES CON STOCK BAJO");
            
            List<Material> stockBajo = controller.obtenerMaterialesStockBajo();
            
            Paragraph alerta = new Paragraph(
                "⚠ ATENCIÓN: " + stockBajo.size() + " material(es) necesitan reabastecimiento\n\n",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Font.NORMAL, new BaseColor(231, 76, 60))
            );
            alerta.setAlignment(Element.ALIGN_CENTER);
            document.add(alerta);
            
            PdfPTable tabla = new PdfPTable(5);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{1f, 3f, 1.5f, 1.5f, 1.5f});
            
            agregarCeldaHeader(tabla, "ID");
            agregarCeldaHeader(tabla, "Material");
            agregarCeldaHeader(tabla, "Stock Actual");
            agregarCeldaHeader(tabla, "Stock Mínimo");
            agregarCeldaHeader(tabla, "Diferencia");
            
            for (Material m : stockBajo) {
                agregarCelda(tabla, String.valueOf(m.getIdMaterial()), new BaseColor(255, 235, 235));
                agregarCelda(tabla, m.getNombre(), new BaseColor(255, 235, 235));
                agregarCelda(tabla, String.valueOf(m.getCantidadActual()), new BaseColor(255, 235, 235));
                agregarCelda(tabla, String.valueOf(m.getStockMinimo()), new BaseColor(255, 235, 235));
                agregarCelda(tabla, String.valueOf(m.getStockMinimo() - m.getCantidadActual()), 
                    new BaseColor(255, 235, 235));
            }
            
            document.add(tabla);
            
            Paragraph recomendacion = new Paragraph(
                "\n\nRecomendación: Se sugiere realizar pedidos urgentes de los materiales listados " +
                "para evitar desabastecimiento y pérdida de ventas.\n",
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10)
            );
            document.add(recomendacion);
            
            agregarPiePagina(document);
            document.close();
            return true;
            
        } catch (Exception e) {
            System.err.println("Error al generar reporte de stock bajo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // ===================== MÉTODOS AUXILIARES =====================
    
    private void agregarEncabezado(Document document, String titulo) throws DocumentException {
        // Logo o nombre de la empresa
        Paragraph empresa = new Paragraph(
            "BIKES DERSA\n",
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, COLOR_HEADER)
        );
        empresa.setAlignment(Element.ALIGN_CENTER);
        document.add(empresa);
        
        Paragraph subtitulo = new Paragraph(
            "Sistema de Gestión de Inventario\n",
            FontFactory.getFont(FontFactory.HELVETICA, 10)
        );
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        document.add(subtitulo);
        
        // Título del reporte
        Paragraph tituloReporte = new Paragraph(
            titulo + "\n\n",
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)
        );
        tituloReporte.setAlignment(Element.ALIGN_CENTER);
        document.add(tituloReporte);
        
        // Fecha de generación
        Paragraph fecha = new Paragraph(
            "Fecha de generación: " + sdf.format(new java.util.Date()) + "\n\n",
            FontFactory.getFont(FontFactory.HELVETICA, 9, Font.ITALIC)
        );
        fecha.setAlignment(Element.ALIGN_RIGHT);
        document.add(fecha);
    }
    
    private void agregarPiePagina(Document document) throws DocumentException {
        Paragraph pie = new Paragraph(
            "\n\n_______________________________________________________\n" +
            "BIKES DERSA | Sechura 238, Villa María del Triunfo, Lima - Perú\n" +
            "Reporte generado automáticamente por el Sistema de Gestión de Inventario",
            FontFactory.getFont(FontFactory.HELVETICA, 8, Font.ITALIC, BaseColor.GRAY)
        );
        pie.setAlignment(Element.ALIGN_CENTER);
        document.add(pie);
    }
    
    private void agregarCeldaHeader(PdfPTable tabla, String texto) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, 
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE)));
        celda.setBackgroundColor(COLOR_HEADER);
        celda.setPadding(8);
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        tabla.addCell(celda);
    }
    
    private void agregarCelda(PdfPTable tabla, String texto, BaseColor bgColor) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, 
            FontFactory.getFont(FontFactory.HELVETICA, 9)));
        celda.setBackgroundColor(bgColor);
        celda.setPadding(5);
        tabla.addCell(celda);
    }
}