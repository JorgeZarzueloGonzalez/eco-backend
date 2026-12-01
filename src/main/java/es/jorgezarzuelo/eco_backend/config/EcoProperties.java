package es.jorgezarzuelo.eco_backend.config;

import java.nio.file.Path;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;

@Validated
@ConfigurationProperties(prefix = "eco")
public record EcoProperties(@NotNull Storage storage) {

    public record Storage(@NotNull Path raw, @NotNull Path library, @NotNull Path covers) {
    }

}
