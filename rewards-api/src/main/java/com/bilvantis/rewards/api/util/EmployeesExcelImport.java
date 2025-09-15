package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.data.model.EmployeesExcelImportDTO;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.bilvantis.rewards.api.util.RewardsApiConstant.*;

public class EmployeesExcelImport {
    /**
     *
     * @param file
     * @return boolean based on file type extension
     */
    public static boolean isValidExcelFile(MultipartFile file){
        return Objects.equals(file.getContentType(), "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" );
    }

    /**
     *
     * @param inputStream
     * @return EmployeesExcelImportDTO list
     */
    public static List<EmployeesExcelImportDTO> getEmployeesDataFromExcel(InputStream inputStream){
        List<EmployeesExcelImportDTO> employeesExcelImportDTOSList = new ArrayList<>();
        try {
            XSSFWorkbook workbook = new XSSFWorkbook(inputStream);
            XSSFSheet sheet = workbook.getSheetAt(0);
            if(isSheetEmpty(sheet)){
                throw new ApplicationException(EMPTY_EXCEL_SHEET);
            }
          Row headerRow = sheet.getRow(0);
            Iterator<Cell> cellIterator = headerRow.iterator();
            List<String> headers = new ArrayList<>();
            while (cellIterator.hasNext()) {
                Cell headerCell = cellIterator.next();
                headers.add(headerCell.getStringCellValue());
            }
            if(!headers.containsAll(EXCEL_HEADERS)){
                throw new ApplicationException(EXCEL_IMPROPER_FORMAT);
            }
            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (row == null) continue;

               EmployeesExcelImportDTO employeesExcelImportDTO = new EmployeesExcelImportDTO();
                for (int cellIndex = 0; cellIndex <= 12; cellIndex++) {

                    Cell cell = row.getCell(cellIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);

                    switch (cellIndex){
                        case 0 ->{
                            if(!ObjectUtils.isEmpty(cell)) {
                                if(!ObjectUtils.isEmpty(handleCellValue(cell))) {
                                    if(!ObjectUtils.isEmpty(handleCellValue(cell))) {
                                        employeesExcelImportDTO.setEmployeeId(handleCellValue(cell));
                                    }
                                }
                                else{
                                   return  employeesExcelImportDTOSList;
                                }
                            }
                        }
                        case 1 -> {
                            if(!ObjectUtils.isEmpty(cell)) {

                                    employeesExcelImportDTO.setFirstName(handleCellValue(cell));
                            }
                        }
                        case 2 ->{
                            if(!ObjectUtils.isEmpty(cell)) {

                                    employeesExcelImportDTO.setMiddleName(handleCellValue(cell));
                            }
                        }
                        case 3 ->{
                            if(!ObjectUtils.isEmpty(cell)) {

                                    employeesExcelImportDTO.setLastName(handleCellValue(cell));
                            }
                        }
                        case 4 ->{

                        }
                        case 5 ->{
                            if(!ObjectUtils.isEmpty(cell)) {

                                    employeesExcelImportDTO.setEmployeeType(handleCellValue(cell));
                            }
                        }
                        case 6 ->{
                            if(!ObjectUtils.isEmpty(cell)) {

                                    employeesExcelImportDTO.setEmail(handleCellValue(cell));
                            }
                        }
                        case 7 ->{
                            if(!ObjectUtils.isEmpty(cell)) {
                                if(!ObjectUtils.isEmpty(handleCellValue(cell))) {
                                    employeesExcelImportDTO.setDateOfBirth(handleCellValue(cell));
                                }
                            }
                        }
                        case 8 ->{
                            if(!ObjectUtils.isEmpty(cell)) {

                                    employeesExcelImportDTO.setGender(handleCellValue(cell));
                            }
                        }
                        case 9 ->{
                            if(!ObjectUtils.isEmpty(cell)) {

                                    employeesExcelImportDTO.setMobileNumber(handleCellValue(cell));
                            }
                        }
                        case 10 ->{
                            if(!ObjectUtils.isEmpty(cell)) {

                                    employeesExcelImportDTO.setJobTitle(handleCellValue(cell));
                            }
                        }
                        case 11 ->{
                            if(!ObjectUtils.isEmpty(cell)) {
                                    employeesExcelImportDTO.setReportingTo(handleCellValue(cell));
                            }
                        }
                        case 12 -> {
                            if (!ObjectUtils.isEmpty(cell)) {
                                if(!ObjectUtils.isEmpty(handleCellValue(cell))) {
                                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                                    Date date = sdf.parse(handleCellValue(cell));
                                    employeesExcelImportDTO.setDateOfJoining(date);
                                }
                            }
                        }
                    }
                }
                if(!StringUtils.isEmpty(employeesExcelImportDTO.getEmployeeId())) {
                    employeesExcelImportDTOSList.add(employeesExcelImportDTO);
                }
            }
        } catch (IOException e) {
            e.getStackTrace();
        } catch (ParseException e) {
            e.getStackTrace();
            throw new RuntimeException(e);
        }
        catch (ApplicationException e){
            e.getStackTrace();
            throw new ApplicationException(e.getMessage());
        }
        return employeesExcelImportDTOSList;
    }
    private static String handleCellValue(Cell cell) {
        if (!ObjectUtils.isEmpty(cell)) {
            if (cell.getCellType() == CellType.STRING) {
                return cell.getStringCellValue();
            } else if (cell.getCellType() == CellType.NUMERIC) {
                if (DateUtil.isCellDateFormatted(cell)) {
                    // Format the date as needed, here using a standard format
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); // Adjust format as needed
                    Date date = cell.getDateCellValue();
                    return sdf.format(date);
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
    }
    public static boolean isSheetEmpty(Sheet sheet) {
        if (sheet.getPhysicalNumberOfRows() == 0) {
            return true;
        }

        for (Row row : sheet) {
            for (Cell cell : row) {
                if (cell.getCellType() != CellType.BLANK) {
                    return false;
                }
            }
        }

        return true;
    }
}
