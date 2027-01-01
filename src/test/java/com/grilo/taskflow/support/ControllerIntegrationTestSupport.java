package com.grilo.taskflow.support;

import com.grilo.taskflow.comment.entity.Comment;
import com.grilo.taskflow.comment.repository.CommentRepository;
import com.grilo.taskflow.enums.Priority;
import com.grilo.taskflow.enums.Status;
import com.grilo.taskflow.project.entity.Project;
import com.grilo.taskflow.project.repository.ProjectRepository;
import com.grilo.taskflow.task.entity.Task;
import com.grilo.taskflow.task.repository.TaskRepository;
import com.grilo.taskflow.user.entity.User;
import com.grilo.taskflow.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest
@Transactional
public abstract class ControllerIntegrationTestSupport {

    protected MockMvc mockMvc;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected ProjectRepository projectRepository;

    @Autowired
    protected TaskRepository taskRepository;

    @Autowired
    protected CommentRepository commentRepository;

    @BeforeEach
    void setUpMockMvc() {
        mockMvc = webAppContextSetup(context).apply(springSecurity()).build();
    }

    protected String json(Object value) {
        return objectMapper.writeValueAsString(value);
    }

    protected MockHttpServletRequestBuilder body(MockHttpServletRequestBuilder request, Object value) {
        return request.contentType(MediaType.APPLICATION_JSON).content(json(value));
    }

    protected User saveUser() {
        User user = new User();
        user.setName("test");
        user.setEmail("test@gmail.com");
        user.setPassword("password");
        return userRepository.save(user);
    }

    protected Project saveProject(User user) {
        Project project = new Project();
        project.setName("test");
        project.setDescription("description");
        project.setUser(user);
        return projectRepository.save(project);
    }

    protected Task saveTask(Project project) {
        Task task = new Task();
        task.setTitle("test");
        task.setDescription("description");
        task.setPriority(Priority.LOW);
        task.setStatus(Status.PENDING);
        task.setProject(project);
        return taskRepository.save(task);
    }

    protected Comment saveComment(User user, Task task) {
        Comment comment = new Comment();
        comment.setContent("comment");
        comment.setUser(user);
        comment.setTask(task);
        return commentRepository.save(comment);
    }
}