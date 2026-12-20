
package com.sh.sh.pos.system.goodreceipt.service.pdf;

import java.io.IOException;

import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class GoodsReceiptPdfFontProvider {

    public PdfFont getNormalFont() throws IOException {
        return load("fonts/NotoSansKhmer-Regular.otf");
    }

    public PdfFont getBoldFont() throws IOException {
        return load("fonts/NotoSansKhmer-Bold.otf");
    }

    private PdfFont load(String path) throws IOException {
        ClassPathResource resource = new ClassPathResource(path);

        if (!resource.exists()) {
            throw new IOException("PDF font not found: " + path);
        }

        try (var inputStream = resource.getInputStream()) {
            byte[] fontBytes = inputStream.readAllBytes();

            return PdfFontFactory.createFont(
                    fontBytes,
                    PdfEncodings.IDENTITY_H,
                    PdfFontFactory.EmbeddingStrategy.FORCE_EMBEDDED
            );
        }
    }
}
