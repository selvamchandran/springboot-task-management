package com.selvam.taskmanagement.unit.service;

import com.selvam.taskmanagement.dto.request.CategoryRequest;
import com.selvam.taskmanagement.dto.response.CategoryResponse;
import com.selvam.taskmanagement.entity.Category;
import com.selvam.taskmanagement.entity.User;
import com.selvam.taskmanagement.exceptions.DuplicateResourceException;
import com.selvam.taskmanagement.exceptions.ResourceNotFoundException;
import com.selvam.taskmanagement.repository.CategoryRepository;
import com.selvam.taskmanagement.repository.UserRepository;
import com.selvam.taskmanagement.security.jwt.JwtUtil;
import com.selvam.taskmanagement.service.CategoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ActiveProfiles("test-old")
@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authenticationManager;
    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Mock
    private UserDetails userDetails;
    @Mock
    private Authentication authentication;
    @Mock
    private SecurityContext securityContext;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("user@example.com");

        // Mock SecurityContextHolder for current user email
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn(testUser.getEmail());
    }

    // Test: Create category successfully
    @Test
    void createCategory_shouldSucceed_whenValid() {
        //Arrange
        CategoryRequest request = new CategoryRequest("Work");
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(categoryRepository.existsByNameAndUser(request.name(), testUser)).thenReturn(false);

        Category savedCategory = Category.builder()
                .id(1L)
                .name(request.name())
                .user(testUser)
                .build();

        when(categoryRepository.save(any(Category.class)))
                .thenReturn(savedCategory);
        //Act
        CategoryResponse response = categoryService.createCategory(request);

        //Assert
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Work");
        assertThat(response.email()).isEqualTo("user@example.com");
        verify(categoryRepository).save(any(Category.class));
    }

    //  Test: Duplicate category name
    @Test
    void createCategory_shouldThrowException_whenDuplicateName() {
        //Arrange
        CategoryRequest request = new CategoryRequest("Work");
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(categoryRepository.existsByNameAndUser(request.name(), testUser)).thenReturn(true);

        //Act and Assert
        assertThrows(DuplicateResourceException.class,
                () -> categoryService.createCategory(request));
    }

    // Test: User not found during create
    @Test
    void createCategory_shouldThrowException_whenUserNotFound() {
        //Arrange
        CategoryRequest request = new CategoryRequest("Work");
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.empty());

        //Act and Assert
        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.createCategory(request));
    }

    // Test: Get categories successfully
    @Test
    void getCategories_shouldReturnList_whenUserHasCategories() {
        //Arrange
        Category cat1 = Category.builder().id(1L).name("Work").user(testUser).build();
        Category cat2 = Category.builder().id(2L).name("Home").user(testUser).build();

        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(categoryRepository.findByUserId(testUser.getId())).thenReturn(List.of(cat1, cat2));

        //Act
        List<CategoryResponse> responses = categoryService.getCategories();

        //Assert
        assertThat(responses.size() == 2);
        assertThat(responses.get(0).name()).isEqualTo("Work");
        verify(categoryRepository).findByUserId(testUser.getId());
    }

    // Test: Get categories - User not found
    @Test
    void getCategories_shouldThrowException_whenUserNotFound() {
        //Arrange
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.empty());

        //Act and Assert
        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.getCategories());
    }

    // Test: Delete category successfully
    @Test
    void deleteCategory_shouldSucceed_whenCategoryExists() {
        //Arrange
        Long categoryId = 1L;
        Category category = Category.builder().id(categoryId).name("Work").user(testUser).build();

        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(categoryRepository.findByIdAndUserId(categoryId, testUser.getId()))
                .thenReturn(Optional.of(category));

        //Act
        categoryService.deleteCategory(categoryId);

        //Assert
        verify(categoryRepository).delete(category);
    }

    // Test: Delete category - not found
    @Test
    void deleteCategory_shouldThrowException_whenCategoryNotFound() {
        //Arrange
        Long categoryId = 1L;
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(categoryRepository.findByIdAndUserId(categoryId, testUser.getId()))
                .thenReturn(Optional.empty());

        //Act and Assert
        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.deleteCategory(categoryId));
    }
}