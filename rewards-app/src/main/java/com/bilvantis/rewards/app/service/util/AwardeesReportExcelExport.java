package com.bilvantis.rewards.app.service.util;

import com.bilvantis.rewards.data.model.AwardeesDTO;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static com.bilvantis.rewards.api.service.RewardApiConstant.*;

public class AwardeesReportExcelExport {

    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private List<AwardeesDTO> awardeesList;
    private HttpServletResponse response;

    public AwardeesReportExcelExport(List<AwardeesDTO> awardeesList, HttpServletResponse response) {
        this.awardeesList = awardeesList;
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
        sheet = workbook.createSheet(AWARDEES_RECORDS);
        Row row = sheet.createRow(ZERO);
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints(TEN);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.LEFT);

        createCell(row, ZERO, SERIAL_NUMBER, style);
        createCell(row, ONE, EMPLOYEE_ID, style);
        createCell(row, TWO, EMPLOYEE_NAME, style);
        createCell(row, THREE, AWARD_NAME, style);
        createCell(row, FOUR, QUARTERLY+"/"+MONTHLY, style);
        createCell(row, FIVE, QUARTER_NAME+"/"+MONTH, style);
        createCell(row, SIX, YEAR, style);
        createCell(row, SEVEN, TEAM, style);
        createCell(row, EIGHT, CREATED_BY, style);
        createCell(row, NINE, UPDATED_BY, style);
    }

    private void writeFeedbackRecords() {
        int rowCount = ONE;
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontHeightInPoints(TEN);
        style.setFont(font);

        for (AwardeesDTO record : awardeesList) {
            Row row = sheet.createRow(rowCount);
            int columnCount = ZERO;

            createCell(row, columnCount++, rowCount, style);
            if(Objects.nonNull(record.getEmployee())) {
                createCell(row, columnCount++, record.getEmployee().getEmployeeId(), style);
                createCell(row, columnCount++, record.getEmployee().getFirstName() + " " + record.getEmployee().getLastName(), style);
            } else {
                createCell(row, columnCount++, null, style);
                createCell(row, columnCount++, null, style);
            }
            createCell(row, columnCount++, record.getAward().getName(), style);
            createCell(row, columnCount++, record.getAward().getFrequency().getName(), style);
            if(StringUtils.equals(record.getAward().getFrequency().getName(), QUARTERLY)) {
                createCell(row, columnCount++, record.getQuarter().getName(), style);
            } else {
                createCell(row, columnCount++, record.getMonth().getName(), style);
            }
            createCell(row, columnCount++, record.getQuarter().getYear(), style);
            createCell(row, columnCount++, record.getTeamName(), style);
            createCell(row, columnCount++, record.getCreatedBy(), style);
            createCell(row, columnCount, record.getUpdatedBy(), style);

            rowCount++;
        }
    }

    public void generateExcel() throws IOException {
        fetchAwardeesToExcel();
        createHeaderRow();
        writeFeedbackRecords();
        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();
    }

    private void fetchAwardeesToExcel() {
        response.setContentType(APPLICATION);
        String headerKey = CONTENT_DISPOSITION;
        String headerValue = REWARDS_AWARDEES;
        response.setHeader(headerKey, headerValue);
    }
}

