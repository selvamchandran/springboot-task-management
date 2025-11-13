package com.selvam.taskmanagement.service;

import com.selvam.taskmanagement.dto.request.CategoryRequest;
import com.selvam.taskmanagement.dto.response.CategoryResponse;
import com.selvam.taskmanagement.entity.Category;
import com.selvam.taskmanagement.entity.User;
import com.selvam.taskmanagement.exceptions.DuplicateResourceException;
import com.selvam.taskmanagement.exceptions.ResourceNotFoundException;
import com.selvam.taskmanagement.repository.CategoryRepository;
import com.selvam.taskmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public String getCurrentUserEmail() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//        System.out.println(">>> Principal = " + principal.getName());
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername(); //email
        }
        return principal.toString();
    }

    @Override
    public CategoryResponse createCategory(CategoryRequest request) {
        //    System.out.println("Principal: " + principal.getName());
//        String email = principal.getName();
        System.out.println(">>> Inside createCategory with request = " + request.name());
//        System.out.println(">>> Principal = " + principal.getName());
        String email = getCurrentUserEmail();
        System.out.println(">>> Email = " + email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        //  Check for duplicates before saving
        if (categoryRepository.existsByNameAndUser(request.name(), user)) {
            throw new DuplicateResourceException("Category already exists: " + request.name());
        }
        Category category = Category.builder()
                .name(request.name())
                .user(user)
                .build();


        Category saved = categoryRepository.save(category);

        return new CategoryResponse(saved.getId(), saved.getName(), saved.getUser().getEmail());
    }

   /* @Override
    public CategoryResponse createCategory(Long userId, CategoryRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Category category = Category.builder()
                .name(request.name())
                .user(user)
                .build();
        Category saved = categoryRepository.save(category);
        return new CategoryResponse(saved.getId(), saved.getName());
    }*/

    @Override
    public List<CategoryResponse> getCategories() {
        String email = getCurrentUserEmail();
        System.out.println(">>> Email = " + email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return categoryRepository.findByUserId(user.getId())
                .stream()
                .map(c -> new CategoryResponse(c.getId(), c.getName(), c.getUser().getEmail()))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteCategory(Long categoryId) {
        String email = getCurrentUserEmail();
        System.out.println(">>> Email = " + email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Category category = categoryRepository.findByIdAndUserId(categoryId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        categoryRepository.delete(category);
    }
}
