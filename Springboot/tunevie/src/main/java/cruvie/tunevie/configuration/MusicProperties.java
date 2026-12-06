package cruvie.tunevie.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "music")
public record MusicProperties(
        String libraryPath
) {}
