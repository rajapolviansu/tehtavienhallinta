package fi.app.tehtavienhallinta;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Lataa kehityskäyttöön testidatan, jos tietokanta on tyhjä.
 */
@Configuration
public class TestDataLoader {

    private static final Logger log = LoggerFactory.getLogger(TestDataLoader.class);

    private static String resolve(String username, String configured) {
        if (configured != null && !configured.isBlank()) {
            return configured;
        }
        String generated = UUID.randomUUID().toString();
        log.warn("Käyttäjän {} generoitu salasana: {}", username, generated);
        return generated;
    }

    @Bean
    CommandLineRunner loadTestData(@Value("${APP_ADMIN_PASSWORD:}") String adminPassword,
                                   @Value("${APP_USER_PASSWORD:}") String userPassword,
                                   AppUserRepository users,
                                   PasswordEncoder passwordEncoder,
                                   ProjectRepository projects,
                                   TaskRepository tasks,
                                   TagRepository tags) {
        return args -> {
            if (projects.count() > 0 || users.count() > 0 || tags.count() > 0) {
                return;
            }

            // Tehtävänannon tunnukset Admin (ADMIN) ja User (USER). Salasanat tulevat
            // ympäristömuuttujista APP_ADMIN_PASSWORD ja APP_USER_PASSWORD, tai ne arvotaan.
            AppUser admin = new AppUser("Admin", "admin@example.com",
                    passwordEncoder.encode(resolve("Admin", adminPassword)), Role.ADMIN);
            admin.setProfile(profile("Admin Ylläpitäjä", "+358 40 123 4567", "Ylläpitäjä",
                    "Vastaa sovelluksen ylläpidosta.", "https://example.com/admin"));
            users.save(admin);
            AppUser user = new AppUser("User", "user@example.com",
                    passwordEncoder.encode(resolve("User", userPassword)), Role.USER);
            user.setProfile(profile("User Käyttäjä", "+358 50 987 6543", "Kehittäjä", null, null));
            users.save(user);

            Tag urgent = tag(tags, "kiireellinen", "#e53935", "Tila", 1);
            Tag bug = tag(tags, "bugi", "#fb8c00", "Tyyppi", 2);
            Tag feature = tag(tags, "ominaisuus", "#43a047", "Tyyppi", 3);
            Tag docs = tag(tags, "dokumentointi", "#1e88e5", "Tyyppi", 4);

            Project web = project("Verkkosivu-uudistus", "Yrityksen verkkosivujen uudistus",
                    LocalDate.now().minusDays(14), LocalDate.now().plusDays(30));
            web.setBudget(new java.math.BigDecimal("12000.00"));
            web.addTask(task("Suunnittele etusivu", "Wireframet ja värimaailma",
                    LocalDate.now().plusDays(5), false, feature));
            web.addTask(task("Korjaa yhteydenottolomake", "Lomake ei lähetä sähköpostia",
                    LocalDate.now().plusDays(1), false, bug, urgent));
            web.addTask(task("Kirjoita sisällöt", null,
                    LocalDate.now().plusDays(20), true, docs));
            projects.save(web);

            Project app = project("Mobiilisovellus", "Tehtävienhallinnan mobiiliversio",
                    LocalDate.now(), LocalDate.now().plusDays(90));
            app.setBudget(new java.math.BigDecimal("45000.00"));
            app.addTask(task("Valitse teknologia", "React Native vai Flutter",
                    LocalDate.now().plusDays(7), false, feature));
            app.addTask(task("Kirjoita käyttöohje", null, LocalDate.now().plusDays(60), false, docs));
            projects.save(app);

            Project old = project("Vanha projekti", "Arkistoitu esimerkkiprojekti",
                    LocalDate.now().minusDays(120), LocalDate.now().minusDays(30));
            old.setArchived(true);
            old.addTask(task("Viimeistele raportti", null,
                    LocalDate.now().minusDays(35), true));
            projects.save(old);
        };
    }

    private static UserProfile profile(String fullName, String phone, String jobTitle,
                                       String bio, String website) {
        UserProfile p = new UserProfile();
        p.setFullName(fullName);
        p.setPhone(phone);
        p.setJobTitle(jobTitle);
        p.setBio(bio);
        p.setWebsite(website);
        return p;
    }

    private static Tag tag(TagRepository repo, String name, String color, String category, int sortOrder) {
        Tag t = new Tag();
        t.setName(name);
        t.setColor(color);
        t.setCategory(category);
        t.setSortOrder(sortOrder);
        return repo.save(t);
    }

    private static Project project(String name, String description, LocalDate start, LocalDate due) {
        Project p = new Project();
        p.setName(name);
        p.setDescription(description);
        p.setStartDate(start);
        p.setDueDate(due);
        return p;
    }

    private static Task task(String title, String description, LocalDate due, boolean done, Tag... taskTags) {
        Task t = new Task();
        t.setTitle(title);
        t.setDescription(description);
        t.setDueDate(due);
        t.setDone(done);
        for (Tag tag : taskTags) {
            t.addTag(tag);
        }
        return t;
    }
}
