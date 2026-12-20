package com.sh.sh.pos.system.goodreceipt.service.pdf;

public class PdfLicenseException extends RuntimeException {

    public PdfLicenseException(String message) {
        super(message);
    }

    public PdfLicenseException(String message, Throwable cause) {
        super(message, cause);
    }
}