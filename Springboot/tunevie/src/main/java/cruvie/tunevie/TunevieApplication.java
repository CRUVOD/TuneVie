package cruvie.tunevie;
import cruvie.tunevie.configuration.MusicProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableConfigurationProperties(MusicProperties.class)
@SpringBootApplication
public class TunevieApplication {
	
	public static void main(String[] args) {
		SpringApplication.run(TunevieApplication.class, args);
	}

}
