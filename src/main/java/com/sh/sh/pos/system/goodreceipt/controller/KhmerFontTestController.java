package com.sh.sh.pos.system.goodreceipt.controller;

import com.sh.sh.pos.system.goodreceipt.service.pdf.fop.FopPdfRenderer;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dev/pdf")
@RequiredArgsConstructor
@Profile("local")
public class KhmerFontTestController {

    private final FopPdfRenderer fopPdfRenderer;

    @GetMapping(
            value = "/khmer-font-test",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    public ResponseEntity<byte[]> downloadKhmerFontTest() {

        String foContent = """
                <?xml version="1.0" encoding="UTF-8"?>
                <fo:root
                    xmlns:fo="http://www.w3.org/1999/XSL/Format">

                    <fo:layout-master-set>
                        <fo:simple-page-master
                            master-name="A4"
                            page-height="297mm"
                            page-width="210mm"
                            margin="20mm">

                            <fo:region-body/>
                        </fo:simple-page-master>
                    </fo:layout-master-set>

                    <fo:page-sequence master-reference="A4">
                        <fo:flow flow-name="xsl-region-body">

                            <fo:block
                                font-family="NotoSansKhmer"
                                font-weight="bold"
                                font-size="20pt"
                                text-align="center"
                                space-after="15pt">
                                SH-POS Khmer Font Test
                            </fo:block>

                            <fo:block
                                font-family="NotoSansKhmer"
                                font-size="16pt"
                                space-after="10pt">
                                English: Goods Receipt
                            </fo:block>

                            <fo:block
                                font-family="NotoSansKhmer"
                                font-size="18pt"
                                space-after="12pt">
                                Khmer: ប័ណ្ណទទួលទំនិញ
                            </fo:block>

                            <fo:block
                                font-family="NotoSansKhmer"
                                font-size="18pt"
                                space-after="12pt">
                                សួស្តី! ខ្ញុំស្រឡាញ់ការសរសេរភាសាខ្មែរ។
                            </fo:block>

                            <fo:block
                                font-family="NotoSansKhmer"
                                font-size="18pt"
                                space-after="12pt">
                                កម្ពុជា ភាសាខ្មែរ និងការគ្រប់គ្រងស្តុក
                            </fo:block>

                            <fo:block
                                font-family="NotoSansKhmer"
                                font-weight="bold"
                                font-size="18pt"
                                space-after="12pt">
                                អក្សរខ្មែរដិត (Bold Khmer Text)
                            </fo:block>

                        </fo:flow>
                    </fo:page-sequence>
                </fo:root>
                """;

        byte[] pdf = fopPdfRenderer.render(foContent);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData(
                "inline",
                "khmer-font-test.pdf"
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }
}