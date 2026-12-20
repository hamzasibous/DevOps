package com.devops.tp1.config;

import com.devops.tp1.dao.EvaluationRepository;
import com.devops.tp1.dao.ModelRepository;
import com.devops.tp1.dao.UserRepository;
import com.devops.tp1.model.Evaluation;
import com.devops.tp1.model.Location;
import com.devops.tp1.model.Model;
import com.devops.tp1.model.User;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.util.List;

/** Deterministic demo dataset so the API is immediately usable for the Postman screenshots. */
@Configuration
public class DataSeeder {

    @Bean
    @ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
    CommandLineRunner seed(UserRepository users, ModelRepository models,
                           EvaluationRepository evaluations) {
        return args -> {
            if (users.count() > 0) {
                return;
            }

            User alice = user("miss", "Alice", "Martin", "alice.martin@datalab.ma",
                    "DataLab", "1990-05-12", "+212 600 112 233",
                    "12 Rue Atlas", "Casablanca", "Casablanca-Settat", "Morocco", "+1:00",
                    "2025-01-10T08:30:00Z");
            User karim = user("mr", "Karim", "Benali", "karim.benali@ai-center.ma",
                    "AI Center", "1988-11-02", "+212 611 224 455",
                    "7 Avenue Royale", "Rabat", "Rabat-Sale", "Morocco", "+1:00",
                    "2025-02-14T10:15:00Z");
            User sara = user("miss", "Sara", "Idrissi", "sara.idrissi@mlfactory.ma",
                    "ML Factory", "1994-03-21", "+212 622 336 677",
                    "3 Boulevard Zerktouni", "Marrakech", "Marrakech-Safi", "Morocco", "+1:00",
                    "2025-03-22T09:05:00Z");
            User youssef = user("mr", "Youssef", "Amrani", "youssef.amrani@visionlab.ma",
                    "VisionLab", "1985-07-30", "+212 633 447 889",
                    "21 Rue des Fleurs", "Fes", "Fes-Meknes", "Morocco", "+1:00",
                    "2025-05-04T14:20:00Z");
            User lina = user("dr", "Lina", "Bouchard", "lina.bouchard@research.eu",
                    "Research Institute", "1979-09-17", "+33 1 23 45 67 89",
                    "5 Rue Victor Hugo", "Lyon", "Auvergne-Rhone-Alpes", "France", "+2:00",
                    "2025-06-18T11:45:00Z");
            users.saveAll(List.of(alice, karim, sara, youssef, lina));
            users.flush();
            List.of(alice, karim, sara, youssef, lina).forEach(User::generatePicture);
            users.saveAll(List.of(alice, karim, sara, youssef, lina));
            users.flush();

            Model sentiment = model("Sentiment-BERT", "Fine-tuned BERT classifier for French product reviews",
                    "pytorch", "1.2.0", "https://artifacts.datalab.ma/sentiment-bert-v1.2.zip",
                    342, List.of("nlp", "classification", "bert"), alice, "2025-07-01T09:00:00Z");
            Model churn = model("Churn-XGB", "Gradient boosting model predicting customer churn",
                    "xgboost", "2.0.1", "https://artifacts.aicenter.ma/churn-xgb-v2.zip",
                    128, List.of("classification", "tabular", "churn"), karim, "2025-07-12T12:00:00Z");
            Model resnet = model("ResNet-Vision", "Image classifier trained on a custom dataset",
                    "pytorch", "3.1.0", "https://artifacts.visionlab.ma/resnet-v3.zip",
                    521, List.of("computer-vision", "resnet", "classification"), youssef, "2025-07-25T08:45:00Z");
            Model forecaster = model("Demand-Forecaster", "Seasonal demand forecasting for retail chains",
                    "tensorflow", "1.0.3", "https://artifacts.mlfactory.ma/forecaster-v1.zip",
                    87, List.of("time-series", "forecasting", "regression"), sara, "2025-08-02T15:30:00Z");
            Model recommender = model("Hybrid-Reco", "Hybrid recommender combining embeddings and rules",
                    "sklearn", "0.9.2", "https://artifacts.datalab.ma/hybrid-reco.zip",
                    64, List.of("recommendation", "ranking"), alice, "2025-08-14T10:10:00Z");
            Model fraud = model("Fraud-Detector", "Anomaly detection model for banking transactions",
                    "xgboost", "4.0.0", "https://artifacts.research.eu/fraud-v4.zip",
                    203, List.of("classification", "fraud", "tabular"), lina, "2025-08-29T13:25:00Z");
            Model summarizer = model("Text-Summarizer", "Abstractive summarization fine-tuned on news articles",
                    "tensorflow", "2.1.0", "https://artifacts.mlfactory.ma/summarizer-v2.zip",
                    156, List.of("nlp", "summarization"), sara, "2025-09-05T07:55:00Z");
            Model baseline = model("Baseline-LR", "Simple logistic regression baseline for binary tasks",
                    "sklearn", "1.0.0", "https://artifacts.datalab.ma/baseline-lr.zip",
                    42, List.of("classification", "baseline", "tabular"), karim, "2025-09-12T16:40:00Z");
            models.saveAll(List.of(sentiment, churn, resnet, forecaster, recommender, fraud, summarizer, baseline));
            models.flush();

            evaluations.saveAll(List.of(
                    evaluation("accuracy", 0.94, "reviews-fr-2025", "Strong result on the held-out test set",
                            alice, sentiment, "2025-07-03T09:00:00Z"),
                    evaluation("f1", 0.91, "reviews-fr-2025", "Macro F1 on three classes",
                            alice, sentiment, "2025-07-03T09:05:00Z"),
                    evaluation("auc", 0.96, "churn-eval-2025", "Good separation between classes",
                            karim, churn, "2025-07-14T11:00:00Z"),
                    evaluation("rmse", 0.42, "churn-eval-2025", "Calibration still to be improved",
                            karim, churn, "2025-07-14T11:10:00Z"),
                    evaluation("accuracy", 0.89, "vision-benchmark", "Top-1 accuracy",
                            youssef, resnet, "2025-07-27T10:00:00Z"),
                    evaluation("mae", 0.31, "retail-demand-q3", "Mean absolute error in units",
                            sara, forecaster, "2025-08-04T09:30:00Z"),
                    evaluation("rmse", 0.55, "retail-demand-q3", "Error increases on holidays",
                            sara, forecaster, "2025-08-04T09:35:00Z"),
                    evaluation("accuracy", 0.78, "reco-offline", "Offline click-through prediction",
                            alice, recommender, "2025-08-16T14:00:00Z"),
                    evaluation("auc", 0.98, "fraud-simulated", "Simulated fraud dataset",
                            lina, fraud, "2025-08-31T08:20:00Z"),
                    evaluation("f1", 0.83, "news-summary", "ROUGE-based proxy reported as F1",
                            sara, summarizer, "2025-09-07T12:00:00Z"),
                    evaluation("accuracy", 0.74, "binary-tasks", "Baseline to beat",
                            karim, baseline, "2025-09-14T10:00:00Z"),
                    evaluation("f1", 0.71, "binary-tasks", "Baseline macro F1",
                            karim, baseline, "2025-09-14T10:05:00Z")
            ));
            evaluations.flush();
        };
    }

    private User user(String title, String firstName, String lastName, String email, String organization,
                      String dateOfBirth, String phone, String street, String city, String state,
                      String country, String timezone, String registerDate) {
        User user = new User();
        user.setTitle(title);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setOrganization(organization);
        user.setDateOfBirth(dateOfBirth);
        user.setPhone(phone);
        user.setLocation(new Location(street, city, state, country, timezone));
        user.setRegisterDate(Instant.parse(registerDate));
        return user;
    }

    private Model model(String name, String description, String framework, String version,
                        String artifactUrl, int downloads, List<String> tags, User owner, String publishDate) {
        Model model = new Model();
        model.setName(name);
        model.setDescription(description);
        model.setFramework(framework);
        model.setVersion(version);
        model.setArtifactUrl(artifactUrl);
        model.setDownloads(downloads);
        model.setTags(tags);
        model.setOwner(owner);
        model.setPublishDate(Instant.parse(publishDate));
        return model;
    }

    private Evaluation evaluation(String metric, double value, String datasetName, String comment,
                                  User author, Model model, String publishDate) {
        Evaluation evaluation = new Evaluation();
        evaluation.setMetric(metric);
        evaluation.setValue(value);
        evaluation.setDatasetName(datasetName);
        evaluation.setComment(comment);
        evaluation.setAuthor(author);
        evaluation.setModel(model);
        evaluation.setPublishDate(Instant.parse(publishDate));
        return evaluation;
    }
}
