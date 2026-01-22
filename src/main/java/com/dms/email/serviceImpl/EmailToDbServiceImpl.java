package com.dms.email.serviceImpl;
import com.dms.email.dto.EmailExcelAttachment;
import com.dms.email.entity.SalesEntity;
import com.dms.email.repository.SalesRepository;
import com.dms.email.service.IEmailReaderService;
import com.dms.email.service.IEmailToDbService;
import com.dms.email.service.IExcelService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.List;

@Service
public class EmailToDbServiceImpl implements IEmailToDbService {

    private final IEmailReaderService emailReaderService;
    private final IExcelService excelService;
    private final SalesRepository salesRepository;

    public EmailToDbServiceImpl(IEmailReaderService emailReaderService,
                                IExcelService excelService,
                                SalesRepository salesRepository) {
        this.emailReaderService = emailReaderService;
        this.excelService = excelService;
        this.salesRepository = salesRepository;
    }

    @Transactional
    @Override
    public void processEmails() throws Exception {
        List<EmailExcelAttachment> files = emailReaderService.getExcelAttachments();
        for (EmailExcelAttachment is : files) {
            List<SalesEntity> sales = excelService.readExcel(is);
            salesRepository.saveAll(sales);
        }
    }
}