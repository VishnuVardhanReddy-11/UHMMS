package com.vishnu.uhmms.controller;

import com.vishnu.uhmms.model.ComplaintCategory;
import com.vishnu.uhmms.service.ComplaintCategoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class ComplaintCategoryController {

    private final ComplaintCategoryService service;

    public ComplaintCategoryController(ComplaintCategoryService service) {
        this.service = service;
    }

    @PostMapping
    public ComplaintCategory createCategory(@Valid @RequestBody ComplaintCategory category) {
        return service.createCategory(category);
    }

    @GetMapping
    public List<ComplaintCategory> getAllCategories() {
        return service.getAllCategories();
    }

    @GetMapping("/{id}")
    public ComplaintCategory getCategoryById(@PathVariable Long id) {
        return service.getCategoryById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteCategory(@PathVariable Long id) {
        service.deleteCategory(id);
    }
}