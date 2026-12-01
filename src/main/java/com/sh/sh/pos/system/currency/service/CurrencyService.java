package com.sh.sh.pos.system.currency.service;



import java.util.List;

import com.sh.sh.pos.system.currency.dto.CurrencyDTO;
import com.sh.sh.pos.system.currency.dto.CurrencyRequestDTO;

public interface CurrencyService {

    List<CurrencyDTO> getAll();
 
    List<CurrencyDTO> getActive();
 
    CurrencyDTO getById(Long id);
 
    CurrencyDTO getByCode(String code);
 
    CurrencyDTO create(CurrencyRequestDTO req);
 
    CurrencyDTO update(Long id, CurrencyRequestDTO req);
 
    CurrencyDTO setActive(Long id, boolean active);
 
    void delete(Long id);
}