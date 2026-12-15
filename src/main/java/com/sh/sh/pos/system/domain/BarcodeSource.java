package com.sh.sh.pos.system.domain;

/** Where a barcode comes from / what standard it follows. */
public enum BarcodeSource {
    INTERNAL,   // generated in-store (our "20"-prefixed EAN-13s)
    MANUFACTURER,
    SUPPLIER,   // printed by the supplier on the packaging

}
