
package com.dms.email.serviceImpl;

import com.dms.email.dto.EmailExcelAttachment;
import com.dms.email.service.IEmailReaderService;
import com.sun.mail.imap.IMAPFolder;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

@Service
public class EmailReaderServiceImpl implements IEmailReaderService {

    @Value("${mail.imap.host}")
    private String host;

    @Value("${mail.imap.username}")
    private String username;

    @Value("${mail.imap.password}")
    private String password;

//    @Value("${email.subject-keywords}")
//    private List<String> keywords;


    // Keywords to filter email subjects
    private final List<String> keywords = Arrays.asList(
            "tour details",
            "flight info",
            "booking confirmation",
            "vaccination"
    );

    // Maximum number of recent emails to check per folder
    private final int maxEmails = 50;

    @Override
    public List<EmailExcelAttachment> getExcelAttachments() throws Exception {

        List<EmailExcelAttachment> excelFiles = new ArrayList<>();

        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");
        Session session = Session.getInstance(props);

        try (Store store = session.getStore("imaps")) {
            store.connect(host, username, password);

            String[] foldersToSearch = {"INBOX", "[Gmail]/Spam"};

            for (String folderName : foldersToSearch) {
                Folder folder = store.getFolder(folderName);
                if (!folder.exists()) continue;

                folder.open(Folder.READ_ONLY);
                IMAPFolder imapFolder = (IMAPFolder) folder;

                int messageCount = imapFolder.getMessageCount();
                if (messageCount == 0) continue;

                int fetchCount = Math.min(20, messageCount);
                int start = Math.max(1, messageCount - fetchCount + 1);
                Message[] messages = imapFolder.getMessages(start, messageCount);

                FetchProfile fp = new FetchProfile();
                fp.add(FetchProfile.Item.ENVELOPE);
                imapFolder.fetch(messages, fp);

                for (Message msg : messages) {

                    if (msg.isSet(Flags.Flag.SEEN)) continue;

                    String subject = msg.getSubject();
                    if (subject == null) continue;

                    boolean matches = keywords.stream()
                            .anyMatch(k -> subject.toLowerCase().contains(k.toLowerCase()));
                    if (!matches) continue;

                    String senderEmail =
                            ((InternetAddress) msg.getFrom()[0]).getAddress();

                    LocalDateTime receivedAt =
                            msg.getReceivedDate()
                                    .toInstant()
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDateTime();

                    if (msg.isMimeType("multipart/*")) {
                        Multipart multipart = (Multipart) msg.getContent();

                        for (int i = 0; i < multipart.getCount(); i++) {
                            BodyPart part = multipart.getBodyPart(i);
                            String fileName = part.getFileName();

                            if (fileName != null && fileName.toLowerCase().endsWith(".xlsx")) {

                                try (InputStream is = part.getInputStream();
                                     ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

                                    byte[] buffer = new byte[4096];
                                    int read;
                                    while ((read = is.read(buffer)) != -1) {
                                        bos.write(buffer, 0, read);
                                    }

                                    excelFiles.add(
                                            new EmailExcelAttachment(
                                                    new ByteArrayInputStream(bos.toByteArray()),
                                                    senderEmail,
                                                    receivedAt,
                                                    subject
                                            )
                                    );
                                }
                            }
                        }
                    }
                }
                folder.close(false);
            }
        }
        return excelFiles;
    }

}
