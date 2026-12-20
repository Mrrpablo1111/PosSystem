
package com.sh.sh.pos.system.goodreceipt.service.pdf.language;

import org.springframework.stereotype.Component;

@Component
public class PdfLanguageProvider {

    private static final PdfLanguage DEFAULT_LANGUAGE =
            PdfLanguage.KHMER_ENGLISH;

    public PdfLabels getGoodsReceiptLabels(PdfLanguage language) {

        PdfLanguage selectedLanguage =
                language != null ? language : DEFAULT_LANGUAGE;

        return switch (selectedLanguage) {

            case KHMER -> khmerLabels();

            case ENGLISH -> englishLabels();

            case KHMER_ENGLISH -> khmerEnglishLabels();
        };
    }

    private PdfLabels khmerLabels() {

        return new PdfLabels(
                "ប័ណ្ណទទួលទំនិញ",
                "លេខប័ណ្ណទទួលទំនិញ",
                "បានបញ្ចប់",
                "ស្ថានភាព",
                "កាលបរិច្ឆេទទទួល",
                "អ្នកផ្គត់ផ្គង់",
                "អ្នកទំនាក់ទំនង",
                "អាសយដ្ឋាន",
                "លេខអត្តសញ្ញាណពន្ធ",
                "លេខទូរស័ព្ទ",
                "លេខបញ្ជាទិញ",
                "អ្នកទទួល",
                "លេខសម្គាល់ GRN",
                "សាខា",
                "ឃ្លាំង",
                "កំណត់ចំណាំ",
                "រៀបចំដោយ",
                "ត្រួតពិនិត្យដោយ",
                "អ្នកទទួលហត្ថលេខា",
                "លេខកូដ SKU",
                "ផលិតផល",
                "ជម្រើសផលិតផល",
                "លេខបាច់",
                "ចំនួនទទួល",
                "ចំនួនទទួលយក",
                "ចំនួនខូច",
                "ចំនួនបដិសេធ",
                "តម្លៃក្នុងមួយឯកតា",
                "តម្លៃសរុបដែលទទួលយក",
                "មិនមានទំនិញ",
                "ចំនួនទទួលសរុប",
                "ចំនួនទទួលយកសរុប",
                "ចំនួនខូចសរុប",
                "ចំនួនបដិសេធសរុប",
                "តម្លៃសរុបដែលទទួលយក",
                "បង្កើតនៅ",
                "ទំព័រ"
        );
    }

    private PdfLabels englishLabels() {

        return new PdfLabels(
                "GOODS RECEIPT NOTE",
                "GRN Number",
                "COMPLETED",
                "Status",
                "Received Date",
                "Supplier",
                "Contact Person",
                "Address",
                "Tax Identification Number",
                "Phone",
                "Purchase Order",
                "Received By",
                "GRN ID",
                "Branch",
                "Warehouse",
                "Note",
                "Prepared By",
                "Checked By",
                "Received By (Signature)",
                "SKU",
                "Product",
                "Variant",
                "Batch Number",
                "Received",
                "Accepted",
                "Damaged",
                "Rejected",
                "Unit Cost",
                "Accepted Value",
                "No goods receipt items",
                "Total Received",
                "Total Accepted",
                "Total Damaged",
                "Total Rejected",
                "Total Accepted Value",
                "Generated",
                "Page"
        );
    }

    private PdfLabels khmerEnglishLabels() {

        return new PdfLabels(
                "ប័ណ្ណទទួលទំនិញ / GOODS RECEIPT NOTE",
                "លេខប័ណ្ណទទួលទំនិញ / GRN Number",
                "បានបញ្ចប់ / COMPLETED",
                "ស្ថានភាព / Status",
                "កាលបរិច្ឆេទទទួល / Received Date",
                "អ្នកផ្គត់ផ្គង់ / Supplier",
                "អ្នកទំនាក់ទំនង / Contact Person",
                "អាសយដ្ឋាន / Address",
                "លេខអត្តសញ្ញាណពន្ធ / Tax ID",
                "លេខទូរស័ព្ទ / Phone",
                "លេខបញ្ជាទិញ / Purchase Order",
                "អ្នកទទួល / Received By",
                "លេខសម្គាល់ GRN / GRN ID",
                "សាខា / Branch",
                "ឃ្លាំង / Warehouse",
                "កំណត់ចំណាំ / Note",
                "រៀបចំដោយ / Prepared By",
                "ត្រួតពិនិត្យដោយ / Checked By",
                "អ្នកទទួលហត្ថលេខា / Received By",
                "លេខកូដ SKU / SKU",
                "ផលិតផល / Product",
                "ជម្រើសផលិតផល / Variant",
                "លេខបាច់ / Batch Number",
                "ចំនួនទទួល / Received",
                "ចំនួនទទួលយក / Accepted",
                "ចំនួនខូច / Damaged",
                "ចំនួនបដិសេធ / Rejected",
                "តម្លៃក្នុងមួយឯកតា / Unit Cost",
                "តម្លៃដែលទទួលយក / Accepted Value",
                "មិនមានទំនិញ / No goods receipt items",
                "ចំនួនទទួលសរុប / Total Received",
                "ចំនួនទទួលយកសរុប / Total Accepted",
                "ចំនួនខូចសរុប / Total Damaged",
                "ចំនួនបដិសេធសរុប / Total Rejected",
                "តម្លៃទទួលយកសរុប / Total Accepted Value",
                "បង្កើតនៅ / Generated",
                "ទំព័រ / Page"
        );
    }
}
