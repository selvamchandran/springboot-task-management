package com.selvam.taskmanagement.controller;

import com.selvam.taskmanagement.dto.ApiResponseDto;
import com.selvam.taskmanagement.dto.request.CategoryRequest;
import com.selvam.taskmanagement.dto.response.CategoryResponse;
import com.selvam.taskmanagement.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    /*@PostMapping
    public ResponseEntity<ApiResponseDto> createCategory(@RequestBody CategoryRequest request,
                                                      Principal principal) {
        Long userId = Long.parseLong(principal.getName());
        return ResponseEntity.ok(new ApiResponseDto("Category created successfully!",categoryService.createCategory(userId, request)));
    }*/

    //Create a category
    @Operation(summary = "Create new category", description = "Creates a category for the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Category created successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid category payload", content = @Content),
            @ApiResponse(responseCode = "409", description = "Duplicate category name", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PostMapping
    public ResponseEntity<ApiResponseDto> createCategory(
            @Valid @RequestBody CategoryRequest request) {
//        System.out.println("Principal: " + principal.getName());
        CategoryResponse response = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponseDto("Category created successfully",response,HttpStatus.CREATED));
//        return ResponseEntity.ok(response);
    }

    //Retrieve a category
    @Operation(summary = "Get all categories")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categories retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping
    public ResponseEntity<ApiResponseDto> getCategories() {
//        Long userId = Long.parseLong(principal.getName());
        List<CategoryResponse> categories = categoryService.getCategories();
        return ResponseEntity.ok(new ApiResponseDto("Categories retrieved successfully",categories));
    }

    //Delete a category
    @Operation(summary = "Delete a category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Category deleted successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Category not found", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized – JWT missing or invalid", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto> deleteCategory(@PathVariable Long id) {
//        Long userId = Long.parseLong(principal.getName());
        categoryService.deleteCategory(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(new ApiResponseDto("Category deleted successfully", null, HttpStatus.NO_CONTENT));
    }
}
