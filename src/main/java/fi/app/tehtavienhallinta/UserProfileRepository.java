package fi.app.tehtavienhallinta;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    List<UserProfile> findByFullNameContainingIgnoreCase(String fullName);
}
