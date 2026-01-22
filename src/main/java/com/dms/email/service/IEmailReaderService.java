package com.dms.email.service;

import com.dms.email.dto.EmailExcelAttachment;

import java.io.InputStream;
import java.util.List;

public interface IEmailReaderService {
    List<EmailExcelAttachment> getExcelAttachments() throws Exception;
}
