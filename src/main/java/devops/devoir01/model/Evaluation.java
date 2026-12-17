package devops.devoir01.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "evaluations")
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String metric;

    @Column(name = "metric_value")
    private double value;

    private String datasetName;

    @Column(length = 500)
    private String comment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private UserFull author;

    @ManyToOne(optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private Model model;

    private Instant publishDate;

    @PrePersist
    public void onCreate() {
        publishDate = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getMetric() { return metric; }
    public void setMetric(String metric) { this.metric = metric; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    public String getDatasetName() { return datasetName; }
    public void setDatasetName(String datasetName) { this.datasetName = datasetName; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public UserFull getAuthor() { return author; }
    public void setAuthor(UserFull author) { this.author = author; }
    public Model getModel() { return model; }
    public void setModel(Model model) { this.model = model; }
    public Instant getPublishDate() { return publishDate; }
    public void setPublishDate(Instant publishDate) { this.publishDate = publishDate; }
}
