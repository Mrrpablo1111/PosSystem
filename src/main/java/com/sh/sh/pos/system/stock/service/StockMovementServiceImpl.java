package com.sh.sh.pos.system.stock.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.StockStatus;
import com.sh.sh.pos.system.stock.mapper.StockMovementMapper;
import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.product.model.ProductBatch;
import com.sh.sh.pos.system.product.model.ProductVariant;
import com.sh.sh.pos.system.stock.model.StockMovement;
import com.sh.sh.pos.system.stock.dto.StockMovementDTO;
import com.sh.sh.pos.system.branch.repository.BranchRepository;
import com.sh.sh.pos.system.product.repository.ProductBatchRepository;
import com.sh.sh.pos.system.product.repository.ProductRepository;
import com.sh.sh.pos.system.product.repository.ProductVariantRepository;
import com.sh.sh.pos.system.stock.repository.StockMovementRepository;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StockMovementServiceImpl implements StockMovementService {
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductBatchRepository productBatchRepository;
    private final StockMovementRepository movementRepository;

    @Transactional
    @Override
    public StockMovementDTO create(StockMovementDTO dto) {
        Branch branch = branchRepository.findById(dto.getBranchId()).orElseThrow(
            ()-> new EntityNotFoundException("Branch not found")
        );
        Product product = productRepository.findById(dto.getProductId()).orElseThrow(
            ()-> new EntityNotFoundException("Product not found")
        );
        ProductVariant variant= null;
        if(dto.getBatchId() != null){
            variant = variantRepository.findById(dto.getVariantId())
                    .orElseThrow(()-> new EntityNotFoundException("Variant not found"));

        } 

        ProductBatch batch = null;
        if(dto.getBatchId() != null){
            batch = productBatchRepository.findById(dto.getBatchId())
                    .orElseThrow(()-> new EntityNotFoundException("Batch not found"));
        }
         StockMovement movement = StockMovementMapper.toEntity(
                dto,
                branch,
                product,
                variant,
                batch
        );

        return StockMovementMapper.toDTO(movementRepository.save(movement));
    }

    @Override
    public StockMovementDTO get(Long id) {
        StockMovement movement = movementRepository.findById(id).orElseThrow(
            ()-> new EntityNotFoundException("Stock movement not found"));

            return StockMovementMapper.toDTO(movement);
        
    }

    @Override
    public List<StockMovementDTO> getAll() {
        return movementRepository.findAll().stream().map(StockMovementMapper::toDTO).toList();
    }

    @Override
    public List<StockMovementDTO> getByBranch(Long branchId) {
       return movementRepository.findByBranchId(branchId)
                .stream()
                .map(StockMovementMapper::toDTO)
                .toList();
    }

    @Override
    public List<StockMovementDTO> getByProduct(Long productId) {
        return movementRepository.findByProductId(productId)
                .stream()
                .map(StockMovementMapper::toDTO)
                .toList();
    }

    @Override
    public List<StockMovementDTO> getByVariant(Long variantId) {
        return movementRepository.findByVariantId(variantId)
                .stream()
                .map(StockMovementMapper::toDTO)
                .toList();
    }

    @Override
    public List<StockMovementDTO> getByBatch(Long batchId) {
        return movementRepository.findByBatchId(batchId)
                .stream()
                .map(StockMovementMapper::toDTO)
                .toList();
    }

    @Override
    public List<StockMovementDTO> getByType(StockStatus movementType) {
        return movementRepository.findByMovementType(movementType)
                .stream()
                .map(StockMovementMapper::toDTO)
                .toList();
    }

    @Override
    public List<StockMovementDTO> getByDateRange(LocalDateTime start, LocalDateTime end) {
        return movementRepository.findByCreatedAtBetween(start, end)
                .stream()
                .map(StockMovementMapper::toDTO)
                .toList();
    }
    
}
