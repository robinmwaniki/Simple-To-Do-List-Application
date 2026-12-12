package com.example.simpletodolistapplication.service;

import com.example.simpletodolistapplication.model.Category;
import com.example.simpletodolistapplication.model.Status;
import com.example.simpletodolistapplication.model.Task;
import com.example.simpletodolistapplication.repository.CategoryRepository;
import com.example.simpletodolistapplication.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private RestClient restClient;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTaskWithoutCategoryPersistsTask() {
        Task task = new Task();
        task.setTitle("Prepare project report");
        when(taskRepository.save(task)).thenReturn(task);

        Task created = taskService.createTask(task, null);

        assertSame(task, created);
        verify(taskRepository).save(task);
    }

    @Test
    void createTaskWithCategoryAssignsExistingCategory() {
        Task task = new Task();
        Category category = new Category();
        category.setId(7L);
        when(categoryRepository.findById(7L)).thenReturn(Optional.of(category));
        when(taskRepository.save(task)).thenReturn(task);

        Task created = taskService.createTask(task, 7L);

        assertSame(task, created);
        assertSame(category, created.getCategory());
        verify(taskRepository).save(task);
    }

    @Test
    void createTaskWithUnknownCategoryFailsWithoutSaving() {
        Task task = new Task();
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> taskService.createTask(task, 99L));

        verify(taskRepository, org.mockito.Mockito.never()).save(task);
    }

    @Test
    void updateTaskStatusPersistsTheNewStatus() {
        Task task = new Task();
        when(taskRepository.findById(3L)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);

        Task updated = taskService.updateTaskStatus(3L, Status.COMPLETED);

        assertSame(task, updated);
        org.junit.jupiter.api.Assertions.assertEquals(Status.COMPLETED, updated.getStatus());
        verify(taskRepository).save(task);
    }

    @Test
    void deleteTaskRejectsUnknownId() {
        when(taskRepository.existsById(404L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> taskService.deleteTask(404L));

        verify(taskRepository, org.mockito.Mockito.never()).deleteById(404L);
    }
}
