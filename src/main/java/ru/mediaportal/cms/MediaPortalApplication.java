package ru.mediaportal.cms;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(
        title = "Медиапортал",
        version = "1.0",
        description = "Управление статьями, видео и подкастами. Длительность указывается в секундах. "
                + "При замене подкаста передавайте полный список эпизодов."))
public class MediaPortalApplication {
    public static void main(String[] args) {
        SpringApplication.run(MediaPortalApplication.class, args);
    }
}
