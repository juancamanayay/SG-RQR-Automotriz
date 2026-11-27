package pe.rqr.automotriz.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import pe.rqr.automotriz.security.AutenticacionInterceptor;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(new AutenticacionInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns("/", "/nosotros", "/servicios", "/galeria",      
                        "/login", "/registro", "/css/**", "/img/**", "/error", "/favicon.ico");
    }

    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
