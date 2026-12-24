package devops.devoir01;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "API REST - Registre de modèles ML",
                version = "1.0",
                description = """
                        API REST permettant la gestion des utilisateurs,
                        des modèles de Machine Learning, des évaluations
                        et des tags.

                        Master Data et Intelligence Artificielle - INPT
                        """,
                contact = @Contact(
                        name = "Ouaomar Marouane et Basma Arroug",
                        url = "https://github.com/marouane-ouaomar/Devoir-01-API-REST"
                )
        )
)
public class Devoir01Application {

    public static void main(String[] args) {
        SpringApplication.run(Devoir01Application.class, args);
    }
}