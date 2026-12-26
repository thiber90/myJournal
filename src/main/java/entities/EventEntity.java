package entities;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Entity
@Table(name = "EVENT")
public class EventEntity {

    @Id
    @Column(name = "IDEV", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(name = "TITLE", length = 100)
    private String title;

    @Column(name = "AUTHOR", length = 100)
    private String author;

    @Column(name = "EVAL")
    private Integer evaluation;

    @Column(name = "PLACE", length = 100)
    private String place;

    @Enumerated(EnumType.STRING)
    @Column(name = "TYPEEV", length = 15)
    private TypeEnum eventType;

    @Column(name = "COMMENTEV", length = 255)
    private String comment;

    @Temporal(TemporalType.DATE)
    @Column(name = "DATEEV")
    private Date eventDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "DATECREATION")
    private Date creationDate;

    // Constructors

    public EventEntity() {
    }

    @Transient
    private BooleanProperty selected = new SimpleBooleanProperty(false);


    public BooleanProperty selectedProperty() {
        return selected;
    }

    public boolean isSelected() {
        return selected.get();
    }

    public void setSelected(boolean selected) {
        this.selected.set(selected);
    }


    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Integer getEvaluation() {
        return evaluation;
    }

    public void setEvaluation(Integer evaluation) {
        this.evaluation = evaluation;
    }

    public String getPlace() {
        return place;
    }

    public void setPlace(String place) {
        this.place = place;
    }

    public TypeEnum getEventType() {
        return eventType;
    }

    public void setEventType(TypeEnum eventType) {
        this.eventType = eventType;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Date getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = Date.from(eventDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());;
    }

    public void setEventDate(Date eventDate) {
        this.eventDate = eventDate;;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDate creationDate) {
        this.creationDate = Date.from(creationDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;;
    }

    // You might want to override equals(), hashCode(), and toString() methods
}