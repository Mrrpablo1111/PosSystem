package com.sh.sh.pos.system.barcode.service;

import com.sh.sh.pos.system.barcode.dto.response.BarcodeLookupDTO;

public interface BarcodeLookupService {
    BarcodeLookupDTO lookup(String barcode, Long warehouseId);
}
