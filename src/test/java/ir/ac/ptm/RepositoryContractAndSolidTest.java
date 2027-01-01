package ir.ac.ptm;

import ir.ac.ptm.model.User;
import ir.ac.ptm.repository.DataAccessException;
import ir.ac.ptm.repository.TaskListRepository;
import ir.ac.ptm.repository.TaskRepository;
import ir.ac.ptm.repository.UserRepository;
import ir.ac.ptm.repository.memory.InMemoryTaskListRepository;
import ir.ac.ptm.repository.memory.InMemoryTaskRepository;
import ir.ac.ptm.repository.memory.InMemoryUserRepository;
import ir.ac.ptm.service.PasswordHasher;
import ir.ac.ptm.service.SessionContext;
import ir.ac.ptm.service.Sha256PasswordHasher;
import ir.ac.ptm.service.TaskListService;
import ir.ac.ptm.service.UserService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryContractAndSolidTest {

    @Test
    void emptyResultIsDistinctFromDataAccessException() {
        UserRepository inMemory = new InMemoryUserRepository();
        assertTrue(inMemory.findByUsername("missing").isEmpty());

        TaskListRepository listRepo = new InMemoryTaskListRepository();
        assertTrue(listRepo.findById(999L).isEmpty());
        assertTrue(listRepo.findByOwnerId(1L).isEmpty());

        TaskRepository taskRepo = new InMemoryTaskRepository();
        assertTrue(taskRepo.findById(999L).isEmpty());
        assertTrue(taskRepo.findByListId(1L).isEmpty());

        UserRepository failingUserRepo = new UserRepository() {
            @Override
            public User save(User user) {
                throw new DataAccessException("خطا در ذخیره‌سازی");
            }

            @Override
            public Optional<User> findByUsername(String username) {
                throw new DataAccessException("خطا در اتصال به مخزن");
            }

            @Override
            public boolean existsByUsername(String username) {
                throw new DataAccessException("خطا در اتصال به مخزن");
            }

            @Override
            public long nextId() {
                throw new DataAccessException("خطا در تولید شناسه");
            }

            @Override
            public int count() {
                return 0;
            }
        };

        UserService userService = new UserService(failingUserRepo, new Sha256PasswordHasher(), new SessionContext());
        assertThrows(DataAccessException.class, () -> userService.login("pouria", "password123"));
        assertThrows(DataAccessException.class, () -> userService.register("pouria", "password123"));
    }

    @Test
    void supportsSwappablePasswordHasherStrategyForOcpAndDip() {
        PasswordHasher customHasher = new PasswordHasher() {
            @Override
            public String hash(String rawPassword) {
                return "CUSTOM:" + rawPassword;
            }

            @Override
            public boolean matches(String rawPassword, String storedHash) {
                return ("CUSTOM:" + rawPassword).equals(storedHash);
            }
        };

        UserRepository userRepo = new InMemoryUserRepository();
        SessionContext session = new SessionContext();
        UserService userService = new UserService(userRepo, customHasher, session);

        User registered = userService.register("pouria", "password123");
        assertEquals("CUSTOM:password123", registered.getPasswordHash());
        assertEquals(registered.getId(), userService.login("pouria", "password123").getId());
    }

    @Test
    void taskListServiceDependsOnlyOnRepositoryInterfaces() {
        TaskListRepository listRepo = new InMemoryTaskListRepository();
        TaskRepository taskRepo = new InMemoryTaskRepository();
        SessionContext session = new SessionContext();
        session.login(new User(1L, "pouria", "hash"));

        TaskListService service = new TaskListService(listRepo, taskRepo, session);
        assertTrue(service.getUserLists().isEmpty());
    }
}
