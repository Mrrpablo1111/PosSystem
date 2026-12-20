package com.sh.sh.pos.system.goodreceipt.service;

import com.sh.sh.pos.system.goodreceipt.service.pdf.language.PdfLanguage;
import com.sh.sh.pos.system.goodreceipt.model.GoodsReceipt;

public interface GoodsReceiptPdfService {
    byte[] generatePdf(GoodsReceipt goodsReceipt);
    byte[] generatePdf(GoodsReceipt receipt, PdfLanguage language);
    byte[] generatePdfById(Long id, PdfLanguage language);
}
