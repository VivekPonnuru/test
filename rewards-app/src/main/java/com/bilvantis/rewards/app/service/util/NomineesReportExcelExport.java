package com.bilvantis.rewards.app.service.util;

import com.bilvantis.rewards.data.model.NomineeDTO;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.util.List;

import static com.bilvantis.rewards.api.service.RewardApiConstant.*;

public class NomineesReportExcelExport {

    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private List<NomineeDTO> nomineList;

    private HttpServletResponse response;

    public NomineesReportExcelExport(List<NomineeDTO> nomineList, HttpServletResponse response) {
        this.nomineList = nomineList;
        this.response = response;
        workbook = new XSSFWorkbook();
    }

    private void createCell(Row row, int columnCount, Object value, CellStyle style) {
        sheet.autoSizeColumn(columnCount);
        Cell cell = row.createCell(columnCount);
        if (value instanceof Integer) {
            cell.setCellValue((Integer) value);
        } else if (value instanceof Double) {
            cell.setCellValue((Double) value);
        } else if (value instanceof String) {
            cell.setCellValue((String) value);
        }
        cell.setCellStyle(style);
    }

    private void createHeaderRow() {
        sheet = workbook.createSheet(NOMINEES_RECORDS);
        Row row = sheet.createRow(ZERO);
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints(TEN);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.LEFT);

        createCell(row, ZERO, SERIAL_NUMBER, style);
        createCell(row, ONE, EMPLOYEE_NAME, style);
        createCell(row, TWO, EMPLOYEE_ID, style);
        createCell(row, THREE, NOMINATED_BY, style);
        createCell(row, FOUR, AWARD_NAME, style);
        createCell(row, FIVE, AVERAGE_RATING, style);
        createCell(row, SIX, COMMENTS, style);
        createCell(row, SEVEN, QUARTERLY+"/"+MONTHLY, style);
        createCell(row, EIGHT, QUARTER_NAME+"/"+MONTH, style);
        createCell(row, NINE, YEAR, style);


    }

    private void writeFeedbackRecords() {
        int rowCount = ONE;
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontHeightInPoints(TEN);
        style.setFont(font);

        for (NomineeDTO record : nomineList) {
            Row row = sheet.createRow(rowCount);
            int columnCount = ZERO;

            createCell(row, columnCount++, rowCount, style);
            createCell(row, columnCount++, record.getNomineeEmployee().getFirstName() + " " + record.getNomineeEmployee().getLastName(), style);
            createCell(row, columnCount++, record.getNomineeEmployee().getEmployeeId(), style);
            createCell(row, columnCount++, record.getNominatedByEmployee().getFirstName() + " " + record.getNominatedByEmployee().getLastName(), style);
            createCell(row, columnCount++, record.getAward().getName(), style);
            createCell(row, columnCount++, record.getAverageRating() + " ", style);
            createCell(row, columnCount++, record.getComments(), style);
            createCell(row, columnCount++, record.getAward().getFrequency().getName(), style);
            if(StringUtils.equals(record.getAward().getFrequency().getName(), QUARTERLY)) {
                createCell(row, columnCount++, record.getQuarter().getName(), style);
            } else {
                createCell(row, columnCount++, record.getMonth().getName(), style);
            }
            createCell(row, columnCount, record.getQuarter().getYear(), style);

            rowCount++;
        }
    }

    public void generateExcel() throws IOException {
        fetchNomineesToExcel();
        createHeaderRow();
        writeFeedbackRecords();
        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();
    }

    public void fetchNomineesToExcel() {
        response.setContentType(APPLICATION);
        String headerKey = CONTENT_DISPOSITION;
        String headerValue = REWARDS_NOMINEES;
        response.setHeader(headerKey, headerValue);
    }

}
