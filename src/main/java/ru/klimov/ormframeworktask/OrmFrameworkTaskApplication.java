package ru.klimov.ormframeworktask;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import ru.klimov.ormframeworktask.enitty.*;
import ru.klimov.ormframeworktask.enitty.Module;
import ru.klimov.ormframeworktask.enitty.enums.Role;
import ru.klimov.ormframeworktask.repository.*;
import ru.klimov.ormframeworktask.service.CourseService;

@SpringBootApplication
public class OrmFrameworkTaskApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrmFrameworkTaskApplication.class, args);
    }

    @Bean
    public ApplicationRunner runner(CourseRepository courseRepository,
                                    CategoryRepository categoryRepository,
                                    TagRepository tagRepository,
                                    UserRepository userRepository,
                                    ModuleRepository moduleRepository) {
        return args -> {
//            Category category = new Category();
//            category.setName("Programming");
//            category.setDescription("All programming related courses");
//            categoryRepository.save(category);
//            System.out.println("Saved category with ID: " + category.getId());
//
//            User teacher = new User();
//            teacher.setName("John Doe");
//            teacher.setEmail("test@mail.com");
//            teacher.setRole(Role.TEACHER);
//            userRepository.save(teacher);
//            System.out.println("Saved user with ID: " + teacher.getId());
//
//            Tag tag1 = new Tag();
//            tag1.setName("Java");
//            tagRepository.save(tag1);
//            System.out.println("Saved tag with ID: " + tag1.getId());
//
//            Tag tag2 = new Tag();
//            tag2.setName("Spring");
//            tagRepository.save(tag2);
//            System.out.println("Saved tag with ID: " + tag2.getId());
//
//            Course course = new Course();
//            course.setTitle("Java");
//            course.setDescription("Java course description");
//            course.setDuration(120);
//            course.setStartDate(java.time.LocalDate.now());
//            course.setTeacher(teacher);
//            course.setCategory(category);
//            courseRepository.save(course);
//            System.out.println("Saved course with ID: " + course.getId());;
//
//            Module module = new Module();
//            module.setTitle("Module 1");
//            module.setDescription("Module description");
//            module.setOrderIndex(1);
//            module.setCourse(course);
//            moduleRepository.save(module);
//            System.out.println("Saved module with ID: " + module.getId());
        };
    }
}
