package com.sh.sh.pos.system.price.service;

import java.util.List;

import com.sh.sh.pos.system.price.dto.PriceGroupDTO;

public interface PriceGroupService {
    PriceGroupDTO create(PriceGroupDTO dto);

    PriceGroupDTO update(Long id, PriceGroupDTO dto);

    PriceGroupDTO get(Long id);

    List<PriceGroupDTO> getAll();

    void delete(Long id);
}
