package learning.assignment_insurance.service.geography;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GeographyStartupLoader implements ApplicationRunner {

    private final GeographyImportService geographyImportService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        ClassPathResource resource = new ClassPathResource("geography.csv");
        if (!resource.exists()) {
            return;
        }
        geographyImportService.importIfEmpty(resource.getInputStream());
    }
}
