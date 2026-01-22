package com.dms.email.service;

import com.dms.email.dto.EmailExcelAttachment;
import com.dms.email.entity.SalesEntity;

import java.io.InputStream;
import java.util.List;

public interface IExcelService {
    List<SalesEntity> readExcel(EmailExcelAttachment attachment) throws Exception;
}
