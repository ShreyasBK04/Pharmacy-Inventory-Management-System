package com.shreyas.InventoryManagment.service;

import com.shreyas.InventoryManagment.Repository.SupplierRepository;
import com.shreyas.InventoryManagment.dto.SupplierDTO;
import com.shreyas.InventoryManagment.entity.Supplier;
import com.shreyas.InventoryManagment.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class SupplierService {

    @Autowired
    private SupplierRepository supplierRepository;

    public Supplier addSupplier(SupplierDTO supplierDTO) {
        Supplier supplier = Supplier.builder()
                .name(supplierDTO.getName())
                .contactNumber(supplierDTO.getContactNumber())
                .email(supplierDTO.getEmail())
                .address(supplierDTO.getAddress())
                .build();

        return supplierRepository.save(supplier);
    }

    public Supplier updateSupplier(Integer supplierId, SupplierDTO supplierDTO) {
        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + supplierId));

        supplier.setName(supplierDTO.getName());
        supplier.setContactNumber(supplierDTO.getContactNumber());
        supplier.setEmail(supplierDTO.getEmail());
        supplier.setAddress(supplierDTO.getAddress());

        return supplierRepository.save(supplier);
    }

    public Supplier getSupplierById(Integer supplierId) {
        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + supplierId));
    }

    public Page<Supplier> getAllSuppliers(Pageable pageable) {
        return supplierRepository.findAll(pageable);
    }

    public void deleteSupplier(Integer supplierId) {
        Supplier supplier = getSupplierById(supplierId);
        supplierRepository.delete(supplier);
    }
}