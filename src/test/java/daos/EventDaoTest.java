package daos;

import entities.EventEntity;
import entities.TypeEnum;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

class EventDaoTest {

    @TempDir
    Path tempDir;

    private EntityManagerFactory emf;
    private EntityManager em;
    private EventDao eventDao;

    @BeforeEach
    void setupEach() throws IOException {
        Path sourceDb = Paths.get("myjournal.db");
        Path testDb = tempDir.resolve("myjournal-test.db");
        Files.copy(sourceDb, testDb, StandardCopyOption.REPLACE_EXISTING);

        Map<String, String> properties = new HashMap<>();
        properties.put("javax.persistence.jdbc.url",
                "jdbc:sqlite:" + testDb.toAbsolutePath() + "?date_class=TEXT&date_string_format=yyyy-MM-dd");
        properties.put("javax.persistence.jdbc.user", "");
        properties.put("javax.persistence.jdbc.password", "");
        properties.put("javax.persistence.jdbc.driver", "org.sqlite.JDBC");
        properties.put("hibernate.dialect", "org.sqlite.hibernate.dialect.SQLiteDialect");
        properties.put("hibernate.hbm2ddl.auto", "none");

        emf = Persistence.createEntityManagerFactory("myJournalPU", properties);
        em = emf.createEntityManager();
        eventDao = new EventDao(em);
    }

    @AfterEach
    void tearDownEach() {
        if (em != null && em.isOpen()) {
            if (em.getTransaction() != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    @Test
    void testReadExistingMigratedData() {
        List<EventEntity> films = eventDao.findAllByType(TypeEnum.FILM);
        List<EventEntity> spectacles = eventDao.findAllByType(TypeEnum.SPECTACLE);

        assertThat(films, hasSize(7));
        assertThat(spectacles, hasSize(1));
        assertThat(spectacles.get(0).getTitle(), is("Triggerfinger + Von Deeper"));
        assertNotNull(spectacles.get(0).getEventDate());
    }

    @Test
    void testSaveEvent() {
        EventEntity event = createSampleEvent();
        eventDao.save(event);

        assertNotNull(event.getId());
        assertThat(event.getId(), is(16L));
        EventEntity savedEvent = em.find(EventEntity.class, event.getId());
        assertThat(savedEvent, is(notNullValue()));
        assertThat(savedEvent.getTitle(), is(event.getTitle()));
        assertNotNull(savedEvent.getEventDate());
    }

    @Test
    void testFindById() {
        EventEntity event = createSampleEvent();
        eventDao.save(event);

        EventEntity foundEvent = eventDao.findById(event.getId());
        assertThat(foundEvent, is(notNullValue()));
        assertThat(foundEvent.getId(), is(event.getId()));
        assertThat(foundEvent.getTitle(), is(event.getTitle()));
    }

    @Test
    void testUpdateEvent() {
        EventEntity event = eventDao.findById(10L);
        assertNotNull(event);
        event.setEvaluation(5);
        eventDao.update(event);

        em.clear();
        EventEntity updated = eventDao.findById(10L);
        assertThat(updated.getEvaluation(), is(5));
    }

    @Test
    void testDeleteById() {
        EventEntity event = createSampleEvent();
        eventDao.save(event);
        Long id = event.getId();

        eventDao.deleteById(id);

        em.clear();
        assertNull(eventDao.findById(id));
    }

    @Test
    void testFindAll() {
        EventEntity event1 = createSampleEvent();
        EventEntity event2 = createSampleEvent();
        event2.setTitle("Another Event");
        eventDao.save(event1);
        eventDao.save(event2);

        List<EventEntity> events = eventDao.findAllByType(TypeEnum.SERIE);
        assertThat(events, hasSize(2));
        assertThat(events, hasItems(
                hasProperty("title", is(event1.getTitle())),
                hasProperty("title", is(event2.getTitle()))
        ));
    }

    private EventEntity createSampleEvent() {
        EventEntity event = new EventEntity();
        event.setTitle("Test Event");
        event.setAuthor("Test Author");
        event.setEvaluation(5);
        event.setPlace("Test Place");
        event.setEventType(TypeEnum.SERIE);
        event.setComment("Test Comment");
        event.setEventDate(LocalDate.of(2026, 12, 26));
        event.setCreationDate(LocalDate.of(2026, 12, 26));
        return event;
    }
}
