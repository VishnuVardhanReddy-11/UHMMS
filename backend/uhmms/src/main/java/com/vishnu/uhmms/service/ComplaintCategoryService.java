package com.vishnu.uhmms.service;

import com.vishnu.uhmms.exception.ResourceNotFoundException;
import com.vishnu.uhmms.model.ComplaintCategory;
import com.vishnu.uhmms.repository.ComplaintCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ComplaintCategoryService {
    private final ComplaintCategoryRepository repository;

    public ComplaintCategoryService(ComplaintCategoryRepository repository) {
        this.repository = repository;
    }

    //Create
    public ComplaintCategory createCategory(ComplaintCategory category) {
        return repository.save(category);
    }
    //Read
    public List<ComplaintCategory> getAllCategories() {
        return repository.findAll();
    }

    //Read by id
    public ComplaintCategory getCategoryById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

    //Delete
    public void deleteCategory(Long id) {
        repository.deleteById(id);
    }

}
