package TrajEco.example.TrajEco.Filters;

import io.jsonwebtoken.io.IOException;
import jakarta.servlet.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class DefaultAnswerFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException, java.io.IOException {
        if (response.getContentType() == null) {
            //response.setContentType("application/json");
        }
        chain.doFilter(request, response);
    }
}
