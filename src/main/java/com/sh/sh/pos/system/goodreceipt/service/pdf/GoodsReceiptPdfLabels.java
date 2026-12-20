package com.sh.sh.pos.system.goodreceipt.service.pdf;

public class GoodsReceiptPdfLabels {
    private GoodsReceiptPdfLabels() {
    }

    public static String bilingual(String khmer, String english) {
        return khmer + " / " + english;
    }

    public static final String TITLE =
            bilingual("ប័ណ្ណទទួលទំនិញ", "GOODS RECEIPT NOTE");
    public static final String COMPLETED =
            bilingual("បានបញ្ចប់", "COMPLETED");
    public static final String STATUS =
            bilingual("ស្ថានភាព", "STATUS");
    public static final String RECEIVED_DATE =
            bilingual("កាលបរិច្ឆេទទទួល", "RECEIVED DATE");
    public static final String SUPPLIER =
            bilingual("អ្នកផ្គត់ផ្គង់", "SUPPLIER");
    public static final String CONTACT_PERSON =
            bilingual("អ្នកទំនាក់ទំនង", "CONTACT PERSON");
    public static final String ADDRESS =
            bilingual("អាសយដ្ឋាន", "ADDRESS");
    public static final String TIN =
            bilingual("លេខអត្តសញ្ញាណពន្ធ", "TIN");
    public static final String PHONE =
            bilingual("លេខទូរស័ព្ទ", "PHONE");
    public static final String GRN_NUMBER =
            bilingual("លេខប័ណ្ណទទួល", "GRN NO.");
    public static final String PURCHASE_ORDER =
            bilingual("បញ្ជាទិញ", "PURCHASE ORDER");
    public static final String RECEIVED_BY =
            bilingual("អ្នកទទួល", "RECEIVED BY");
    public static final String GRN_ID =
            bilingual("លេខសម្គាល់ GRN", "GRN ID");
    public static final String BRANCH =
            bilingual("សាខា", "BRANCH");
    public static final String WAREHOUSE =
            bilingual("ឃ្លាំង", "WAREHOUSE");
    public static final String NOTE =
            bilingual("កំណត់ចំណាំ", "NOTE");

    public static final String SKU = "SKU";
    public static final String PRODUCT =
            bilingual("ទំនិញ", "PRODUCT");
    public static final String VARIANT =
            bilingual("ជម្រើស", "VARIANT");
    public static final String BATCH =
            bilingual("លេខឡូត៍", "BATCH");
    public static final String RECEIVED =
            bilingual("ទទួល", "RECEIVED");
    public static final String ACCEPTED =
            bilingual("យល់ព្រម", "ACCEPTED");
    public static final String DAMAGED =
            bilingual("ខូច", "DAMAGED");
    public static final String REJECTED =
            bilingual("បដិសេធ", "REJECTED");
    public static final String UNIT_COST =
            bilingual("ថ្លៃឯកតា", "UNIT COST");
    public static final String ACCEPTED_VALUE =
            bilingual("តម្លៃទទួលយក", "ACCEPTED VALUE");

    public static final String TOTAL_RECEIVED =
            bilingual("សរុបទទួល", "TOTAL RECEIVED");
    public static final String TOTAL_ACCEPTED =
            bilingual("សរុបទទួលយក", "TOTAL ACCEPTED");
    public static final String TOTAL_DAMAGED =
            bilingual("សរុបខូច", "TOTAL DAMAGED");
    public static final String TOTAL_REJECTED =
            bilingual("សរុបបដិសេធ", "TOTAL REJECTED");
    public static final String TOTAL_ACCEPTED_VALUE =
            bilingual("តម្លៃសរុបទទួលយក", "TOTAL ACCEPTED VALUE");

    public static final String PREPARED_BY =
            bilingual("រៀបចំដោយ", "PREPARED BY");
    public static final String CHECKED_BY =
            bilingual("ត្រួតពិនិត្យដោយ", "CHECKED BY");
    public static final String SIGNATURE_RECEIVED_BY =
            bilingual("ទទួលដោយ", "RECEIVED BY");

    public static final String GENERATED =
            bilingual("បង្កើតនៅ", "GENERATED");
    public static final String PAGE =
            bilingual("ទំព័រ", "PAGE");
    public static final String NO_ITEMS =
            bilingual("មិនមានទំនិញ", "NO GOODS RECEIPT ITEMS");
    public static final String DATE =
            bilingual("កាលបរិច្ឆេទ", "DATE");
}
