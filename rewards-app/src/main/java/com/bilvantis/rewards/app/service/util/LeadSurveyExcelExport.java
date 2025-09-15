package com.bilvantis.rewards.app.service.util;


import com.bilvantis.rewards.data.model.LeadSurveyDTO;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static com.bilvantis.rewards.api.service.RewardApiConstant.*;

public class LeadSurveyExcelExport {
    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private List<LeadSurveyDTO> leadSurveyList;
    private HttpServletResponse response;


    public LeadSurveyExcelExport(List<LeadSurveyDTO> leadSurveyList, HttpServletResponse response) {
        this.leadSurveyList = leadSurveyList;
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
        createCell(row, THREE, MENTORING, style);
        createCell(row, FOUR, INPUTS_FEEDBACK, style);
        createCell(row, FIVE, DISCUSS_ISSUES, style);
        createCell(row, SIX, FUNCTIONAL_TECHNICAL_ASPECTS, style);
        createCell(row, SEVEN, TRANSPARENCY, style);
        createCell(row, EIGHT, MOTIVATION, style);
        createCell(row, NINE, UPDATE_SKILLS, style);
        createCell(row, TEN, DISCUSS_CHALLENGES, style);
        createCell(row, ELEVEN, FLEXIBLE_WORKHOURS, style);
        createCell(row, TWELVE, EMPLOYEE_ENGAGEMENT_INITIATIVES, style);
        createCell(row, THIRTEEN, AREAS_GOOD, style);
        createCell(row, FOURTEEN, AREAS_ENHANCE, style);
        createCell(row, FIFTEEN, COMMENTS, style);
        createCell(row, SIXTEEN, MANAGER_NAME, style);
        createCell(row, SEVENTEEN, HALF_YEARLY_NAME, style);
        createCell(row, EIGHTEEN, CREATED_BY,style);
        createCell(row, NINETEEN, UPDATED_BY,style);
    }

    private void writeFeedbackRecords() {
        int rowCount = 1;
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 10);
        style.setFont(font);

        for (LeadSurveyDTO record : leadSurveyList) {
            Row row = sheet.createRow(rowCount);
            int columnCount = ZERO;

            createCell(row, columnCount++, rowCount, style);
            if(Objects.nonNull(record.getEmployeeId())) {
                createCell(row, columnCount++, record.getEmployeeId().getEmployeeId(), style);
                createCell(row, columnCount++, record.getEmployeeId().getFirstName() + " " + record.getEmployeeId().getLastName(), style);
            } else {
                createCell(row, columnCount++, null, style);
                createCell(row, columnCount++, null, style);
            }
            createCell(row, columnCount++, record.getMentoring().toString(), style);
            createCell(row, columnCount++, record.getInputsFeedback().toString(), style);
            createCell(row, columnCount++, record.getDiscussIssues().toString(), style);
            createCell(row, columnCount++, record.getFunctionalTechnicalAspects().toString(), style);
            createCell(row, columnCount++, record.getTransparency().toString(), style);
            createCell(row, columnCount++, record.getMotivation().toString(), style);
            createCell(row, columnCount++, record.getUpdateSkills().toString(), style);
            createCell(row, columnCount++, record.getDiscussChallenges().toString(), style);
            createCell(row, columnCount++, record.getFlexibleWorkHours().toString(), style);
            createCell(row, columnCount++, record.getEmployeeEngagementInitiatives().toString(), style);
            createCell(row, columnCount++, record.getAreasGood(), style);
            createCell(row, columnCount++, record.getAreasEnhance(), style);
            createCell(row, columnCount++, record.getComments(), style);
            createCell(row, columnCount++, record.getManagerId().getFirstName() + " " + record.getManagerId().getLastName(), style);
            createCell(row, columnCount++, record.getHalfYearly().getName(), style);
            createCell(row, columnCount++, record.getCreatedBy(), style);
            createCell(row, columnCount, record.getUpdatedBy(), style);

            rowCount++;
        }
    }

    public void fetchLeadSurveysFromDatabase() throws IOException {
        fetchLeadSurveyToExcel();
        createHeaderRow();
        writeFeedbackRecords();
        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();
    }

    private void fetchLeadSurveyToExcel() {
        response.setContentType(APPLICATION);
        String headerKey = CONTENT_DISPOSITION;
        String headerValue = REWARDS_LEAD_SURVEY;
        response.setHeader(headerKey, headerValue);
    }
}
