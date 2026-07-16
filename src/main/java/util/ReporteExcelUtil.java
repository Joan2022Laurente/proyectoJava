package util;

import model.Cita;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * PRINCIPIO: S (Single Responsibility) — Solo genera el archivo Excel.
 *            No accede a la base de datos; recibe la lista de citas como parámetro.
 * PRINCIPIO: O (Open/Closed) — Se puede extender para generar otras hojas
 *            sin modificar el método generarReporteCitas().
 *
 * Usa Apache POI para generar un reporte Excel (.xlsx) de citas médicas.
 */
public class ReporteExcelUtil {

    // -------------------------------------------------------
    // Colores del reporte
    // -------------------------------------------------------
    /** Fondo del encabezado: azul oscuro #1a3a5c → RGB(26, 58, 92) */
    private static final byte[] COLOR_HEADER_BG  = { (byte)26,  (byte)58,  (byte)92  };
    /** Texto del encabezado: blanco */
    private static final byte[] COLOR_HEADER_FG  = { (byte)255, (byte)255, (byte)255 };
    /** Fondo de filas alternas: #f0f4f8 → RGB(240, 244, 248) */
    private static final byte[] COLOR_FILA_ALTERNA = { (byte)240, (byte)244, (byte)248 };
    /** Fondo de filas normales: blanco */
    private static final byte[] COLOR_FILA_NORMAL  = { (byte)255, (byte)255, (byte)255 };

    // Columnas del reporte
    private static final String[] ENCABEZADOS = {
        "ID", "Paciente", "Médico", "Especialidad", "Fecha", "Hora", "Tipo", "Estado", "Observaciones"
    };

    // Constructor privado: clase de utilidad estática
    private ReporteExcelUtil() {}

    // -------------------------------------------------------
    // MÉTODO PRINCIPAL
    // -------------------------------------------------------

    /**
     * Genera un reporte Excel (.xlsx) con la lista de citas médicas.
     *
     * @param citas Lista de citas a incluir en el reporte
     * @return byte[] con el contenido del archivo Excel listo para descargar
     * @throws RuntimeException si hay error al generar el archivo
     *
     * PRINCIPIO: S — este método solo genera Excel, no consulta BD.
     * PRINCIPIO: POI — uso real de Apache POI para crear hoja, estilos y celdas.
     */
    public static byte[] generarReporteCitas(List<Cita> citas) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            // Crear hoja principal
            XSSFSheet sheet = workbook.createSheet("Reporte de Citas");
            sheet.setDisplayGridlines(false);
            sheet.setPrintGridlines(false);

            // Congelar primera fila (encabezado siempre visible)
            sheet.createFreezePane(0, 1);

            // -----------------------------------------------
            // Estilos
            // -----------------------------------------------
            CellStyle estiloEncabezado = crearEstiloEncabezado(workbook);
            CellStyle estiloFilaNormal = crearEstiloFila(workbook, false);
            CellStyle estiloFilaAlterna = crearEstiloFila(workbook, true);

            // -----------------------------------------------
            // Fila 0: Título del reporte (fusionado)
            // -----------------------------------------------
            Row filaTitulo = sheet.createRow(0);
            filaTitulo.setHeightInPoints(28);
            Cell celdaTitulo = filaTitulo.createCell(0);
            celdaTitulo.setCellValue("Sistema de Agendamiento de Citas Médicas — Posta Jesús Oropeza Chonta");

            XSSFCellStyle estiloTitulo = workbook.createCellStyle();
            XSSFFont fuenteTitulo = workbook.createFont();
            fuenteTitulo.setBold(true);
            fuenteTitulo.setFontHeightInPoints((short) 14);
            fuenteTitulo.setColor(new XSSFColor(new byte[]{ (byte)26, (byte)58, (byte)92 }, null));
            estiloTitulo.setFont(fuenteTitulo);
            estiloTitulo.setAlignment(HorizontalAlignment.CENTER);
            estiloTitulo.setVerticalAlignment(VerticalAlignment.CENTER);
            celdaTitulo.setCellStyle(estiloTitulo);
            // Fusionar celdas del título
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, ENCABEZADOS.length - 1));

            // -----------------------------------------------
            // Fila 1: Encabezados de columna
            // -----------------------------------------------
            Row filaEncabezado = sheet.createRow(1);
            filaEncabezado.setHeightInPoints(22);
            for (int i = 0; i < ENCABEZADOS.length; i++) {
                Cell celda = filaEncabezado.createCell(i);
                celda.setCellValue(ENCABEZADOS[i]);
                celda.setCellStyle(estiloEncabezado);
            }

            // -----------------------------------------------
            // Filas de datos
            // -----------------------------------------------
            int numFila = 2;
            for (Cita cita : citas) {
                Row fila = sheet.createRow(numFila);
                fila.setHeightInPoints(18);
                boolean esAlterna = (numFila % 2 == 0);
                CellStyle estilo = esAlterna ? estiloFilaAlterna : estiloFilaNormal;

                crearCelda(fila, 0, String.valueOf(cita.getId()), estilo);
                crearCelda(fila, 1, cita.getNombreCompletoPaciente().trim(), estilo);
                crearCelda(fila, 2, cita.getNombreCompletoMedico().trim(), estilo);
                crearCelda(fila, 3, cita.getEspecialidad(), estilo);
                crearCelda(fila, 4, cita.getFecha() != null ? cita.getFecha().toString() : "", estilo);
                crearCelda(fila, 5, cita.getHora() != null
                        ? cita.getHora().toString().substring(0, 5) : "", estilo);
                crearCelda(fila, 6, cita.getTipo(), estilo);
                crearCelda(fila, 7, cita.getEstado(), estilo);
                crearCelda(fila, 8, cita.getObservaciones() != null ? cita.getObservaciones() : "", estilo);

                numFila++;
            }

            // -----------------------------------------------
            // Autoajuste de ancho de columnas
            // -----------------------------------------------
            for (int i = 0; i < ENCABEZADOS.length; i++) {
                sheet.autoSizeColumn(i);
                // Agregar margen adicional (POI suele quedar corto)
                int anchoActual = sheet.getColumnWidth(i);
                sheet.setColumnWidth(i, anchoActual + 1024);
            }

            // -----------------------------------------------
            // Fila final: total de registros
            // -----------------------------------------------
            Row filaTotales = sheet.createRow(numFila + 1);
            XSSFCellStyle estiloTotal = workbook.createCellStyle();
            XSSFFont fuenteTotal = workbook.createFont();
            fuenteTotal.setBold(true);
            fuenteTotal.setFontHeightInPoints((short) 11);
            estiloTotal.setFont(fuenteTotal);
            Cell celdaTotal = filaTotales.createCell(0);
            celdaTotal.setCellValue("Total de citas: " + citas.size());
            celdaTotal.setCellStyle(estiloTotal);

            // -----------------------------------------------
            // Serializar a byte[]
            // -----------------------------------------------
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);

            LoggerUtil.info("ReporteExcelUtil — reporte generado con " + citas.size() + " registros");
            return baos.toByteArray();

        } catch (IOException e) {
            LoggerUtil.error("Error al generar reporte Excel", e);
            throw new RuntimeException("No se pudo generar el reporte Excel: " + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------
    // Métodos privados de apoyo — estilos POI
    // -------------------------------------------------------

    /**
     * Crea el estilo de la fila de encabezado:
     * fondo azul #1a3a5c, texto blanco en negrita.
     */
    private static CellStyle crearEstiloEncabezado(XSSFWorkbook wb) {
        XSSFCellStyle estilo = wb.createCellStyle();

        // Fondo azul oscuro
        XSSFColor colorFondo = new XSSFColor(COLOR_HEADER_BG, null);
        estilo.setFillForegroundColor(colorFondo);
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Fuente blanca y negrita
        XSSFFont fuente = wb.createFont();
        fuente.setBold(true);
        fuente.setFontHeightInPoints((short) 11);
        fuente.setColor(new XSSFColor(COLOR_HEADER_FG, null));
        estilo.setFont(fuente);

        // Alineación
        estilo.setAlignment(HorizontalAlignment.CENTER);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);

        // Bordes
        estilo.setBorderBottom(BorderStyle.THIN);
        estilo.setBottomBorderColor(new XSSFColor(new byte[]{ (byte)255, (byte)255, (byte)255 }, null));

        return estilo;
    }

    /**
     * Crea el estilo de una fila de datos.
     * @param alterna si es true → fondo #f0f4f8; si es false → fondo blanco
     */
    private static CellStyle crearEstiloFila(XSSFWorkbook wb, boolean alterna) {
        XSSFCellStyle estilo = wb.createCellStyle();

        byte[] colorFondo = alterna ? COLOR_FILA_ALTERNA : COLOR_FILA_NORMAL;
        estilo.setFillForegroundColor(new XSSFColor(colorFondo, null));
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        XSSFFont fuente = wb.createFont();
        fuente.setFontHeightInPoints((short) 10);
        estilo.setFont(fuente);

        estilo.setAlignment(HorizontalAlignment.LEFT);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);

        // Borde inferior ligero
        estilo.setBorderBottom(BorderStyle.HAIR);
        estilo.setBottomBorderColor(new XSSFColor(new byte[]{ (byte)220, (byte)220, (byte)220 }, null));

        return estilo;
    }

    /** Crea una celda de texto con el estilo dado */
    private static void crearCelda(Row fila, int columna, String valor, CellStyle estilo) {
        Cell celda = fila.createCell(columna);
        celda.setCellValue(valor != null ? valor : "");
        celda.setCellStyle(estilo);
    }
}
