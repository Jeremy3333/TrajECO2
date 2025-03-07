package TrajEco.example.TrajEco.Servlets;

import TrajEco.example.TrajEco.TrajEcoApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Généré par Spring Initializr.
 */
public class ServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(TrajEcoApplication.class);
    }

}
