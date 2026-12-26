package daos;


import entities.EventEntity;
import config.JPAUtil;
import entities.TypeEnum;
import org.junit.jupiter.api.*;

        import javax.persistence.EntityManager;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class EventDaoTest {

    private static EventDao eventDao;
    private static EntityManager em;


    @BeforeEach
    void setupEach() {
        em = JPAUtil.getEntityManager();
        eventDao = new EventDao(em);
    }

    @AfterEach
    void tearDownEach() {
        if(em.getTransaction()!=null && em.getTransaction().isActive()){
            em.getTransaction().rollback();
        }
    }

    @Test
    void testSaveEvent() {
        EventEntity event = createSampleEvent();
        eventDao.save(event);

        assertNotNull(event.getId());
        EventEntity savedEvent = em.find(EventEntity.class, event.getId());
        assertThat(savedEvent, is(notNullValue()));
        assertThat(savedEvent.getTitle(), is(event.getTitle()));
    }

    @Test
    void testFindById() {
        EventEntity event = createSampleEvent();
        em.getTransaction().begin();
        em.persist(event);
        em.flush();


        EventEntity foundEvent = eventDao.findById(event.getId());
        assertThat(foundEvent, is(notNullValue()));
        assertThat(foundEvent.getId(), is(event.getId()));
        assertThat(foundEvent.getTitle(), is(event.getTitle()));
    }

    @Test
    void testFindAll() {
        EventEntity event1 = createSampleEvent();
        EventEntity event2 = createSampleEvent();
        event2.setTitle("Another Event");
        em.getTransaction().begin();
        em.persist(event1);
        em.persist(event2);
        em.flush();

        List<EventEntity> events = eventDao.findAllByType(TypeEnum.SERIE);
        assertThat(events, hasSize(greaterThanOrEqualTo(2)));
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
        event.setEventDate(new Date());
        event.setCreationDate(new Date());
        return event;
    }
}