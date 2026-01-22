package com.dms.email.serviceImpl;

import com.dms.email.dto.EmailExcelAttachment;
import com.dms.email.entity.SalesEntity;
import com.dms.email.service.IExcelService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ExcelServiceImpl implements IExcelService {

    @Override
    public List<SalesEntity> readExcel(EmailExcelAttachment attachment) throws Exception {
        byte[] bytes = toByteArray(attachment.getInputStream());
        Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes));

        List<SalesEntity> list = new ArrayList<>();
        Sheet sheet = workbook.getSheetAt(0);

        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;

            SalesEntity sale = new SalesEntity();

            // Product
            Cell productCell = row.getCell(0);
            if (productCell != null) {
                productCell.setCellType(CellType.STRING);
                sale.setProduct(productCell.getStringCellValue());
            }

            // Amount
            Cell amountCell = row.getCell(1);
            if (amountCell != null) {
                if (amountCell.getCellType() == CellType.NUMERIC) {
                    sale.setAmount(amountCell.getNumericCellValue());
                } else if (amountCell.getCellType() == CellType.STRING) {
                    try {
                        sale.setAmount(Double.parseDouble(amountCell.getStringCellValue()));
                    } catch (NumberFormatException e) {
                        sale.setAmount(0.0);
                    }
                }
            }

            // Date from Excel (optional)
            Cell dateCell = row.getCell(2);
//            if (dateCell != null && dateCell.getCellType() == CellType.NUMERIC) {
//                sale.setDate(dateCell.getLocalDateTimeCellValue().toLocalDate());
//            }

            // ✅ Email metadata
            sale.setSenderEmail(attachment.getSenderEmail());
            sale.setReceivedAt(attachment.getReceivedAt());
            sale.setEmailSubject(attachment.getSubject());
            sale.setDate(new Date());
            list.add(sale);
        }

        workbook.close();
        return list;
    }

    public byte[] toByteArray(InputStream is) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[1024];
        while ((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        buffer.flush();
        return buffer.toByteArray();
    }


//    public List<SalesEntity> readExcel(InputStream is) throws Exception {
//        List<SalesEntity> list = new ArrayList<>();
//        Workbook workbook = new XSSFWorkbook(is);
//        Sheet sheet = workbook.getSheetAt(0);
//
//        for (Row row : sheet) {
//            if (row.getRowNum() == 0) continue; // skip header
//            SalesEntity sale = new SalesEntity();
//            sale.setProduct(row.getCell(0).getStringCellValue());
//            sale.setAmount(row.getCell(1).getNumericCellValue());
//            sale.setDate(LocalDate.now());
//            list.add(sale);
//        }
//
//        workbook.close();
//        return list;
//    }
}
